package com.luishugomod01.oguh.tornados;

import com.luishugomod01.network.TornadosAbismoSyncPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.oguh.bunker.BunkerOguhSavedData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class TornadosAbismoManager {

    public static final int DURACION_MEGA_CICLON_TICKS = 50;
    private static final double MIN_SPEED_PER_TICK = 3.0D / 20.0D;
    private static final double MAX_SPEED_PER_TICK = 3.6D / 20.0D;
    private static final double WATER_SPEED_PER_TICK = 2.2D / 20.0D;
    private static final double BUNKER_EXCLUSION_RADIUS = 24.0D;
    private static final double STAIR_EXCLUSION_RADIUS = 20.0D;
    private static final double OUTER_RING_RADIUS = 19.0D;
    private static final double INNER_RING_RADIUS = 9.5D;
    private static final double LIFT_RING_RADIUS = 7.0D;
    private static final double DEBRIS_DAMAGE_RADIUS = 8.5D;
    private static final double MAX_LIFT_HEIGHT = 12.5D;
    private static final int MAX_CORE_HOLD_TICKS = 44;
    private static final int SUCTION_IMMUNITY_TICKS = 130;
    private static final long DEBRIS_DAMAGE_INTERVAL_TICKS = 50L;
    private static final long MIN_EVADE_TICKS = 120L;
    private static final long MAX_EVADE_TICKS = 141L;
    private static final double CLUSTER_RADIUS = 90.0D;
    private static final double MAX_HUNTER_TARGET_DIST = 160.0D;
    private static final int MAX_TORNADOS = 4;

    private static final class TornadoState {
        final int id;
        final boolean hunter;
        final int seed;
        final double orbitSign;
        double patrolRadius;
        double patrolAngle;
        double x;
        double yGround;
        double z;
        double vx;
        double vz;
        float baseRadius;
        float height;
        float intensity;
        float spinPhase;
        int groundBlockColorRgb;
        int lightningTicksLeft;
        long nextLightningTick;
        long evadeUntilTick;
        double evadeDirX;
        double evadeDirZ;

        TornadoState(
                int id,
                boolean hunter,
                int seed,
                double orbitSign,
                double patrolRadius,
                double patrolAngle,
                double x,
                double yGround,
                double z,
                double vx,
                double vz,
                float baseRadius,
                float height,
                float intensity,
                int groundBlockColorRgb,
                long nextLightningTick
        ) {
            this.id = id;
            this.hunter = hunter;
            this.seed = seed;
            this.orbitSign = orbitSign;
            this.patrolRadius = patrolRadius;
            this.patrolAngle = patrolAngle;
            this.x = x;
            this.yGround = yGround;
            this.z = z;
            this.vx = vx;
            this.vz = vz;
            this.baseRadius = baseRadius;
            this.height = height;
            this.intensity = intensity;
            this.spinPhase = seed * 0.37f;
            this.groundBlockColorRgb = groundBlockColorRgb;
            this.lightningTicksLeft = 0;
            this.nextLightningTick = nextLightningTick;
            this.evadeUntilTick = 0L;
            this.evadeDirX = 0.0D;
            this.evadeDirZ = 0.0D;
        }
    }

    private static boolean active = false;
    private static long tickInicio = 0L;
    private static long tickCambioFase = 0L;
    private static long tickFin = 0L;
    private static int duracionFase1Ticks = 3600;
    private static boolean megaCiclonSonidoDisparado = false;
    private static boolean megaCiclonCastigoAplicado = false;
    private static boolean megaCiclonCastigoVerificado = false;
    private static boolean compuertaReabierta = false;
    private static int ultimaAlarmaSeg = -1;
    private static int ultimaFilaCompuerta = 4;
    private static int ultimaFaseEnviada = -1;

    private static boolean climaGuardado = false;
    private static boolean origRaining = false;
    private static boolean origThundering = false;
    private static int origClearTime = 0;
    private static int origRainTime = 0;
    private static int origThunderTime = 0;

    private static final List<TornadoState> TORNADOS = new ArrayList<>();
    private static final Set<UUID> EN_BUNKER_PREVIO = new HashSet<>();
    private static final Map<UUID, Vec3> ULTIMA_POS_SEGURA_OVERWORLD = new HashMap<>();
    private static final Map<UUID, Integer> TIEMPO_DENTRO_NUCLEO_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> INMUNIDAD_SUCCION_TICKS = new HashMap<>();
    private static final Map<UUID, Long> LAUNCHED_FALL_CAP_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_DANO_ESCOMBROS = new HashMap<>();
    private static final Map<UUID, Vec3> ULTIMA_POS_JUGADOR = new HashMap<>();

    private TornadosAbismoManager() {
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isPortalBloqueado() {
        return active && !compuertaReabierta;
    }

    public static int getDuracionFase1Ticks() {
        return duracionFase1Ticks;
    }

    public static int getDuracionMegaCiclonTicks() {
        return DURACION_MEGA_CICLON_TICKS;
    }

    public static long getTickCambioFase() {
        return tickCambioFase;
    }

    public static long getTickFin() {
        return tickFin;
    }

    public static void limpiarEstadoEnMemoria() {
        active = false;
        tickInicio = 0L;
        tickCambioFase = 0L;
        tickFin = 0L;
        duracionFase1Ticks = 3600;
        megaCiclonSonidoDisparado = false;
        megaCiclonCastigoAplicado = false;
        megaCiclonCastigoVerificado = false;
        compuertaReabierta = false;
        ultimaAlarmaSeg = -1;
        ultimaFilaCompuerta = 4;
        ultimaFaseEnviada = -1;
        climaGuardado = false;
        origRaining = false;
        origThundering = false;
        origClearTime = 0;
        origRainTime = 0;
        origThunderTime = 0;
        TORNADOS.clear();
        EN_BUNKER_PREVIO.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        TIEMPO_DENTRO_NUCLEO_TICKS.clear();
        INMUNIDAD_SUCCION_TICKS.clear();
        LAUNCHED_FALL_CAP_UNTIL.clear();
        ULTIMO_DANO_ESCOMBROS.clear();
        ULTIMA_POS_JUGADOR.clear();
    }

    public static void iniciar(MinecraftServer srv, List<ServerPlayer> vivos, long currentTick) {
        limpiarEstadoEnMemoria();
        if (srv == null) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        active = true;
        tickInicio = currentTick;

        List<ServerPlayer> ovPlayers = new ArrayList<>();
        boolean hayEnNether = false;
        if (vivos != null) {
            for (ServerPlayer sp : vivos) {
                if (sp != null && sp.level().dimension().equals(Level.OVERWORLD)) {
                    ovPlayers.add(sp);
                } else if (sp != null && sp.level().dimension().equals(Level.NETHER)) {
                    hayEnNether = true;
                }
            }
        }

        BlockPos bunkerPos = BunkerOguhManager.generarBunkerNuevo(srv, vivos, true);

        int duracionSeg;
        if (ovPlayers.isEmpty()) {
            duracionSeg = 270;
        } else {
            List<Double> dists = new ArrayList<>(ovPlayers.size());
            double bx = bunkerPos.getX() + 0.5D;
            double bz = bunkerPos.getZ() + 0.5D;
            for (ServerPlayer sp : ovPlayers) {
                dists.add(Math.hypot(sp.getX() - bx, sp.getZ() - bz));
            }
            dists.sort(Double::compareTo);
            int n = dists.size();
            double refDist = (n <= 4)
                    ? dists.get(n - 1)
                    : dists.get(Math.min(n - 1, (int) Math.floor(n * 0.88D)));
            if (refDist <= 650.0D) {
                duracionSeg = 180;
            } else {
                double raw = refDist / 4.8D + 25.0D;
                int rounded15 = ((int) Math.ceil(raw / 15.0D)) * 15;
                duracionSeg = Math.clamp(rounded15, 180, 300);
            }
            if (hayEnNether && duracionSeg < 240) {
                duracionSeg = 240;
            }
        }

        duracionFase1Ticks = duracionSeg * 20;
        tickCambioFase = currentTick + duracionFase1Ticks;
        tickFin = tickCambioFase + DURACION_MEGA_CICLON_TICKS + 20L;

        guardarYActivarTormenta(srv, overworld);
        generarTornadosIniciales(overworld, ovPlayers, bunkerPos, currentTick);

        int nx = Math.floorDiv(bunkerPos.getX(), 8);
        int nz = Math.floorDiv(bunkerPos.getZ(), 8);
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.level().dimension().equals(Level.NETHER)) {
                sp.sendSystemMessage(Component.literal(
                        "§e[Tornados del Abismo] Vuelve al Overworld! Coordenadas aprox. en Nether -> X:" + nx
                                + " Z:" + nz + " (Bunker Overworld X:" + bunkerPos.getX()
                                + " Y:" + bunkerPos.getY() + " Z:" + bunkerPos.getZ() + ")."
                ));
            }
            if (sp.level().dimension().equals(Level.OVERWORLD)) {
                ULTIMA_POS_SEGURA_OVERWORLD.put(sp.getUUID(), sp.position());
                ULTIMA_POS_JUGADOR.put(sp.getUUID(), sp.position());
            }
        }

        ultimaFaseEnviada = TornadosAbismoSyncPayload.FASE_TORMENTA;
        sincronizarClientes(srv, currentTick);
    }

    public static void detener(MinecraftServer srv) {
        if (srv != null) {
            BunkerOguhManager.setEventoRefugioActivo(false);
            if (BunkerOguhManager.esPuertaCerrada(srv.overworld())) {
                BunkerOguhManager.abrirCompuerta(srv);
            }
            BunkerOguhManager.programarExpiracionUnDia(srv);
            restaurarClimaOriginal(srv);
            TornadosAbismoSyncPayload inactivo = TornadosAbismoSyncPayload.inactivo();
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(sp, inactivo);
            }
        }
        limpiarEstadoEnMemoria();
    }

    public static void sincronizarJugador(ServerPlayer player) {
        if (!active || player == null || player.hasDisconnected()) {
            return;
        }
        MinecraftServer srv = player.level().getServer();
        if (srv == null) {
            return;
        }
        ServerPlayNetworking.send(player, construirPayload(srv, player, srv.getTickCount()));
    }

    public static boolean tick(MinecraftServer srv, long currentTick) {
        if (!active || srv == null) {
            return true;
        }
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData bunkerData = BunkerOguhSavedData.get(overworld);
        BlockPos bunkerOrigin = bunkerData.getOrigin();
        Direction facing = bunkerData.getFacing();
        double bx = bunkerOrigin.getX() + 0.5D;
        double bz = bunkerOrigin.getZ() + 0.5D;
        BlockPos stairPos = bunkerOrigin.relative(facing, 18);
        double sx = stairPos.getX() + 0.5D;
        double sz = stairPos.getZ() + 0.5D;

        if (!compuertaReabierta) {
            manejarPortalesYEntradaBunker(srv, overworld, bunkerOrigin, currentTick);
        }

        long megaCiclonEndTick = tickCambioFase + DURACION_MEGA_CICLON_TICKS;
        boolean enClimax = currentTick < tickCambioFase && (tickCambioFase - currentTick) <= 240L;
        boolean enMegaCiclon = currentTick >= tickCambioFase && currentTick < megaCiclonEndTick;

        actualizarTornados(srv, overworld, bx, bz, sx, sz, currentTick, enClimax, enMegaCiclon);

        if (currentTick < megaCiclonEndTick) {
            aplicarFisicaJugadores(srv, overworld, currentTick);
        }

        int faseActual;
        if (currentTick < tickCambioFase) {
            long remTicks = tickCambioFase - currentTick;
            faseActual = remTicks <= 240L
                    ? TornadosAbismoSyncPayload.FASE_SELLANDO
                    : TornadosAbismoSyncPayload.FASE_TORMENTA;

            if (remTicks <= 160L) {
                int seg = (int) ((remTicks + 19L) / 20L);
                if (seg != ultimaAlarmaSeg && seg > 0) {
                    ultimaAlarmaSeg = seg;
                    for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                        ServerLevel sLvl = (ServerLevel) sp.level();
                        sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0F, 0.58F + (8 - seg) * 0.06F);
                    }
                    overworld.playSound(null, bunkerOrigin, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 2.2F, 0.6F);
                }
                int targetFilas = remTicks <= 40L ? 1 : (remTicks <= 80L ? 2 : (remTicks <= 120L ? 3 : 4));
                if (targetFilas < ultimaFilaCompuerta) {
                    ultimaFilaCompuerta = targetFilas;
                    BunkerOguhManager.actualizarCompuertaPorFilas(overworld, targetFilas);
                }
            }
        } else if (currentTick < megaCiclonEndTick) {
            faseActual = TornadosAbismoSyncPayload.FASE_MEGA_CICLON;
            long detElapsed = currentTick - tickCambioFase;
            if (!megaCiclonSonidoDisparado) {
                megaCiclonSonidoDisparado = true;
                ultimaFilaCompuerta = 0;
                BunkerOguhManager.actualizarCompuertaPorFilas(overworld, 0);
                for (TornadoState t : TORNADOS) {
                    t.lightningTicksLeft = Math.max(t.lightningTicksLeft, 18);
                }
                reproducirEstruendoMegaCiclon(srv);
            }
            if ((!megaCiclonCastigoAplicado && detElapsed >= 12L)
                    || (!megaCiclonCastigoVerificado && detElapsed >= 26L)) {
                if (!megaCiclonCastigoAplicado) {
                    megaCiclonCastigoAplicado = true;
                } else {
                    megaCiclonCastigoVerificado = true;
                }
                aplicarCastigoMegaCiclon(srv);
            }
        } else {
            faseActual = TornadosAbismoSyncPayload.FASE_TORMENTA;
            if (!compuertaReabierta) {
                compuertaReabierta = true;
                ultimaFilaCompuerta = 4;
                BunkerOguhManager.abrirCompuerta(srv);
                BunkerOguhManager.programarExpiracionUnDia(srv);
                BunkerOguhManager.setEventoRefugioActivo(false);
                restaurarClimaOriginal(srv);
                srv.getPlayerList().broadcastSystemMessage(
                        Component.literal("§eEl Mega-Ciclon se ha disipado. La compuerta del bunker esta abierta."),
                        false
                );
            }
        }

        if (faseActual != ultimaFaseEnviada || currentTick % 2L == 0L) {
            ultimaFaseEnviada = faseActual;
            sincronizarClientes(srv, currentTick);
        }

        return currentTick >= tickFin;
    }

    private static void guardarYActivarTormenta(MinecraftServer srv, ServerLevel overworld) {
        WeatherData wd = overworld.getWeatherData();
        climaGuardado = true;
        origRaining = wd.isRaining();
        origThundering = wd.isThundering();
        origClearTime = wd.getClearWeatherTime();
        origRainTime = wd.getRainTime();
        origThunderTime = wd.getThunderTime();
        srv.setWeatherParameters(0, duracionFase1Ticks + 600, true, true);
    }

    private static void restaurarClimaOriginal(MinecraftServer srv) {
        if (!climaGuardado || srv == null) {
            return;
        }
        climaGuardado = false;
        srv.setWeatherParameters(origClearTime, origRainTime, origRaining, origThundering);
        WeatherData wd = srv.overworld().getWeatherData();
        wd.setThunderTime(origThunderTime);
        wd.setDirty();
    }

    private static void generarTornadosIniciales(
            ServerLevel overworld,
            List<ServerPlayer> ovPlayers,
            BlockPos bunkerPos,
            long currentTick
    ) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        BunkerOguhSavedData bunkerData = BunkerOguhSavedData.get(overworld);
        double bx = bunkerPos.getX() + 0.5D;
        double bz = bunkerPos.getZ() + 0.5D;
        BlockPos stairPos = bunkerPos.relative(bunkerData.getFacing(), 18);
        double sx = stairPos.getX() + 0.5D;
        double sz = stairPos.getZ() + 0.5D;

        int nextId = 1;
        if (ovPlayers.size() <= 3) {
            double cx = bx;
            double cz = bz;
            if (!ovPlayers.isEmpty()) {
                double sumX = 0.0D;
                double sumZ = 0.0D;
                for (ServerPlayer sp : ovPlayers) {
                    sumX += sp.getX();
                    sumZ += sp.getZ();
                }
                cx = sumX / ovPlayers.size();
                cz = sumZ / ovPlayers.size();
            }
            double toBunkerAngle = Math.atan2(bz - cz, bx - cx);
            double sideSign = rng.nextBoolean() ? 1.0D : -1.0D;
            double hunterAngle = toBunkerAngle + sideSign * (Math.PI * 0.5D + rng.nextDouble(-0.35D, 0.35D));
            double hunterDist = rng.nextDouble(55.0D, 80.0D);
            Vec3 hunterPos = ajustarFueraDeExclusion(
                    cx + Math.cos(hunterAngle) * hunterDist,
                    cz + Math.sin(hunterAngle) * hunterDist,
                    bx, bz, sx, sz, 32.0D, 26.0D
            );
            TORNADOS.add(crearTornado(overworld, nextId++, true, hunterPos.x, hunterPos.z, rng.nextDouble(45.0D, 75.0D), currentTick));

            double sentinelAngle = rng.nextDouble(0.0D, Math.PI * 2.0D);
            double sentinelRadius = rng.nextDouble(45.0D, 75.0D);
            Vec3 sentinelPos = ajustarFueraDeExclusion(
                    bx + Math.cos(sentinelAngle) * sentinelRadius,
                    bz + Math.sin(sentinelAngle) * sentinelRadius,
                    bx, bz, sx, sz, 34.0D, 26.0D
            );
            TORNADOS.add(crearTornado(overworld, nextId, false, sentinelPos.x, sentinelPos.z, sentinelRadius, currentTick));
            return;
        }

        List<List<ServerPlayer>> clusters = agruparEnClusters(ovPlayers);
        clusters.sort(Comparator.comparingInt((List<ServerPlayer> c) -> c.size()).reversed());

        int hunterCount = Math.min(3, Math.max(2, clusters.size()));
        for (int i = 0; i < hunterCount && TORNADOS.size() < MAX_TORNADOS - 1; i++) {
            List<ServerPlayer> cluster = clusters.get(i % clusters.size());
            double cx = 0.0D;
            double cz = 0.0D;
            for (ServerPlayer sp : cluster) {
                cx += sp.getX();
                cz += sp.getZ();
            }
            cx /= cluster.size();
            cz /= cluster.size();
            double baseAng = Math.atan2(bz - cz, bx - cx);
            double side = (i % 2 == 0) ? 1.0D : -1.0D;
            double ang = baseAng + side * (Math.PI * 0.5D + rng.nextDouble(-0.4D, 0.4D));
            double dist = rng.nextDouble(55.0D, 80.0D);
            Vec3 pos = ajustarFueraDeExclusion(
                    cx + Math.cos(ang) * dist,
                    cz + Math.sin(ang) * dist,
                    bx, bz, sx, sz, 32.0D, 26.0D
            );
            TORNADOS.add(crearTornado(overworld, nextId++, true, pos.x, pos.z, rng.nextDouble(40.0D, 65.0D), currentTick));
        }

        double sentinelAngle = rng.nextDouble(0.0D, Math.PI * 2.0D);
        double sentinelRadius = rng.nextDouble(45.0D, 75.0D);
        Vec3 sentinelPos = ajustarFueraDeExclusion(
                bx + Math.cos(sentinelAngle) * sentinelRadius,
                bz + Math.sin(sentinelAngle) * sentinelRadius,
                bx, bz, sx, sz, 34.0D, 26.0D
        );
        TORNADOS.add(crearTornado(overworld, nextId, false, sentinelPos.x, sentinelPos.z, sentinelRadius, currentTick));
    }

    private static List<List<ServerPlayer>> agruparEnClusters(List<ServerPlayer> players) {
        List<List<ServerPlayer>> clusters = new ArrayList<>();
        for (ServerPlayer sp : players) {
            List<ServerPlayer> best = null;
            double bestDistSq = CLUSTER_RADIUS * CLUSTER_RADIUS;
            for (List<ServerPlayer> cluster : clusters) {
                ServerPlayer anchor = cluster.getFirst();
                double dx = sp.getX() - anchor.getX();
                double dz = sp.getZ() - anchor.getZ();
                double dSq = dx * dx + dz * dz;
                if (dSq <= bestDistSq) {
                    bestDistSq = dSq;
                    best = cluster;
                }
            }
            if (best != null) {
                best.add(sp);
            } else {
                List<ServerPlayer> created = new ArrayList<>();
                created.add(sp);
                clusters.add(created);
            }
        }
        return clusters;
    }

    private static Vec3 ajustarFueraDeExclusion(
            double x,
            double z,
            double bx,
            double bz,
            double sx,
            double sz,
            double bunkerMin,
            double stairMin
    ) {
        double rx = x;
        double rz = z;
        for (int i = 0; i < 2; i++) {
            double dbx = rx - bx;
            double dbz = rz - bz;
            double db = Math.hypot(dbx, dbz);
            if (db < bunkerMin) {
                double nx = db > 0.001D ? dbx / db : 1.0D;
                double nz = db > 0.001D ? dbz / db : 0.0D;
                rx = bx + nx * bunkerMin;
                rz = bz + nz * bunkerMin;
            }
            double dsx = rx - sx;
            double dsz = rz - sz;
            double ds = Math.hypot(dsx, dsz);
            if (ds < stairMin) {
                double nx = ds > 0.001D ? dsx / ds : 0.0D;
                double nz = ds > 0.001D ? dsz / ds : 1.0D;
                rx = sx + nx * stairMin;
                rz = sz + nz * stairMin;
            }
        }
        return new Vec3(rx, 0.0D, rz);
    }

    private static TornadoState crearTornado(
            ServerLevel overworld,
            int id,
            boolean hunter,
            double x,
            double z,
            double patrolRadius,
            long currentTick
    ) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int ix = Mth.floor(x);
        int iz = Mth.floor(z);
        overworld.getChunk(ix >> 4, iz >> 4);
        double yGround = Math.max(overworld.getSeaLevel(), overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz));
        float baseRadius = 3.3f + rng.nextFloat() * 0.7f;
        float height = 68.0f + rng.nextFloat() * 14.0f;
        int seed = rng.nextInt(1, 100000);
        double orbitSign = rng.nextBoolean() ? 1.0D : -1.0D;
        double initAng = rng.nextDouble(0.0D, Math.PI * 2.0D);
        double speed = MIN_SPEED_PER_TICK;
        int rgb = muestrearColorSuelo(overworld, x, yGround, z);
        long nextFlash = currentTick + rng.nextLong(60L, 140L);
        return new TornadoState(
                id, hunter, seed, orbitSign, patrolRadius, initAng,
                x, yGround, z,
                Math.cos(initAng) * speed, Math.sin(initAng) * speed,
                baseRadius, height, 1.0f, rgb, nextFlash
        );
    }

    private static void manejarPortalesYEntradaBunker(
            MinecraftServer srv,
            ServerLevel overworld,
            BlockPos bunkerOrigin,
            long currentTick
    ) {
        int bx = bunkerOrigin.getX();
        int bz = bunkerOrigin.getZ();
        int nx = Math.floorDiv(bx, 8);
        int nz = Math.floorDiv(bz, 8);

        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.isAlive() && !sp.isSpectator() && !sp.isCreative()
                    && sp.level().dimension().equals(Level.OVERWORLD)) {
                BlockState at = sp.level().getBlockState(sp.blockPosition());
                if (at.is(Blocks.NETHER_PORTAL) || at.is(Blocks.END_PORTAL)) {
                    sp.setPortalCooldown(80);
                    Vec3 safe = ULTIMA_POS_SEGURA_OVERWORLD.get(sp.getUUID());
                    if (safe != null) {
                        BunkerOguhManager.ejecutarConBypassTeletransporte(sp.getUUID(), () ->
                                sp.teleportTo(overworld, safe.x, safe.y, safe.z, Set.of(), sp.getYRot(), sp.getXRot(), true));
                    }
                    sp.sendOverlayMessage(Component.literal("§cPortales sellados durante los Tornados del Abismo."));
                } else if (currentTick % 10L == 0L) {
                    ULTIMA_POS_SEGURA_OVERWORLD.put(sp.getUUID(), sp.position());
                }
            }

            boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
            boolean estaba = EN_BUNKER_PREVIO.contains(sp.getUUID());
            if (enBunker) {
                if (currentTick < tickCambioFase) {
                    BunkerOguhManager.registrarLlegadaBunkerEvento(srv, sp);
                }
                if (!estaba || currentTick % 20L == 0L) {
                    sp.sendOverlayMessage(Component.literal("§aDENTRO DEL BUNKER - PROTEGIDO"));
                }
                EN_BUNKER_PREVIO.add(sp.getUUID());
            } else {
                if (estaba) {
                    EN_BUNKER_PREVIO.remove(sp.getUUID());
                }
                if (currentTick < tickCambioFase && currentTick % 20L == 0L
                        && sp.level().dimension().equals(Level.NETHER)) {
                    sp.sendOverlayMessage(Component.literal(
                            "§eVuelve al Overworld! Nether aprox. X:" + nx + " Z:" + nz
                                    + " | Bunker X:" + bx + " Z:" + bz
                    ));
                }
            }
        }
    }

    private static void actualizarTornados(
            MinecraftServer srv,
            ServerLevel overworld,
            double bx,
            double bz,
            double sx,
            double sz,
            long currentTick,
            boolean enClimax,
            boolean enMegaCiclon
    ) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        List<ServerPlayer> outsideTargets = new ArrayList<>();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.isAlive() && !sp.isSpectator() && !sp.isCreative() && !sp.hasDisconnected()
                    && sp.level().dimension().equals(Level.OVERWORLD)
                    && !BunkerOguhManager.estaProtegidoEnBunker(sp)
                    && INMUNIDAD_SUCCION_TICKS.getOrDefault(sp.getUUID(), 0) <= 0) {
                outsideTargets.add(sp);
            }
        }

        float targetIntensity = enMegaCiclon ? 1.5f : (enClimax ? 1.0f + 0.5f * (1.0f - Mth.clamp((tickCambioFase - currentTick) / 240.0f, 0.0f, 1.0f)) : 1.0f);

        for (TornadoState t : TORNADOS) {
            t.intensity = Mth.lerp(0.08f, t.intensity, targetIntensity);
            int tix = Mth.floor(t.x);
            int tiz = Mth.floor(t.z);
            boolean overWater = false;
            if (overworld.hasChunk(tix >> 4, tiz >> 4)) {
                BlockPos fluidPos = new BlockPos(tix, Math.max(overworld.getMinY() + 1, Mth.floor(t.yGround) - 1), tiz);
                overWater = !overworld.getFluidState(fluidPos).isEmpty();
            }
            double desiredSpeed = overWater
                    ? WATER_SPEED_PER_TICK
                    : Mth.lerp(
                            Mth.clamp((t.intensity - 1.0f) / 0.5f, 0.0f, 1.0f),
                            MIN_SPEED_PER_TICK,
                            MAX_SPEED_PER_TICK
                    );

            double dirX = t.vx;
            double dirZ = t.vz;
            double curLen = Math.hypot(dirX, dirZ);
            if (curLen < 0.001D) {
                dirX = 1.0D;
                dirZ = 0.0D;
            } else {
                dirX /= curLen;
                dirZ /= curLen;
            }

            double toX;
            double toZ;
            double wobbleAmp;
            if (currentTick < t.evadeUntilTick) {
                toX = t.evadeDirX;
                toZ = t.evadeDirZ;
                wobbleAmp = 0.28D;
            } else {
                double targetX;
                double targetZ;
                ServerPlayer chosen = null;
                if (t.hunter && !enMegaCiclon) {
                    double bestDistSq = MAX_HUNTER_TARGET_DIST * MAX_HUNTER_TARGET_DIST;
                    for (ServerPlayer sp : outsideTargets) {
                        double dx = sp.getX() - t.x;
                        double dz = sp.getZ() - t.z;
                        double dSq = dx * dx + dz * dz;
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            chosen = sp;
                        }
                    }
                }

                if (chosen != null && !(enClimax && Math.hypot(chosen.getX() - bx, chosen.getZ() - bz) < 30.0D)) {
                    targetX = chosen.getX();
                    targetZ = chosen.getZ();
                } else {
                    double radius = (enClimax || enMegaCiclon)
                            ? (25.0D + (t.seed % 6))
                            : (t.hunter ? 38.0D + (t.seed % 12) : t.patrolRadius);
                    t.patrolAngle += t.orbitSign * (desiredSpeed / Math.max(24.0D, radius));
                    targetX = bx + Math.cos(t.patrolAngle) * radius;
                    targetZ = bz + Math.sin(t.patrolAngle) * radius;
                }

                toX = targetX - t.x;
                toZ = targetZ - t.z;
                double toLen = Math.hypot(toX, toZ);
                if (toLen > 0.001D) {
                    toX /= toLen;
                    toZ /= toLen;
                } else {
                    toX = dirX;
                    toZ = dirZ;
                }
                wobbleAmp = 0.48D;
            }

            double wobble = Math.sin(currentTick * 0.045D + t.seed * 0.13D) * wobbleAmp;
            double perpX = -toZ;
            double perpZ = toX;
            double steerX = toX + perpX * wobble;
            double steerZ = toZ + perpZ * wobble;

            for (TornadoState other : TORNADOS) {
                if (other == t) {
                    continue;
                }
                double ox = t.x - other.x;
                double oz = t.z - other.z;
                double od = Math.hypot(ox, oz);
                if (od > 0.001D && od < 22.0D) {
                    double push = (22.0D - od) / 22.0D;
                    steerX += (ox / od) * push * 1.4D;
                    steerZ += (oz / od) * push * 1.4D;
                }
            }

            double dbx = t.x - bx;
            double dbz = t.z - bz;
            double db = Math.hypot(dbx, dbz);
            if (db < BUNKER_EXCLUSION_RADIUS + 6.0D && db > 0.001D) {
                double nx = dbx / db;
                double nz = dbz / db;
                double tx = -nz * t.orbitSign;
                double tz = nx * t.orbitSign;
                double w = Mth.clamp((BUNKER_EXCLUSION_RADIUS + 6.0D - db) / 6.0D, 0.0D, 1.0D);
                steerX = Mth.lerp(w, steerX, tx + nx * 0.35D);
                steerZ = Mth.lerp(w, steerZ, tz + nz * 0.35D);
            }

            double dsx = t.x - sx;
            double dsz = t.z - sz;
            double ds = Math.hypot(dsx, dsz);
            if (ds < STAIR_EXCLUSION_RADIUS + 6.0D && ds > 0.001D) {
                double nx = dsx / ds;
                double nz = dsz / ds;
                double tx = -nz * t.orbitSign;
                double tz = nx * t.orbitSign;
                double w = Mth.clamp((STAIR_EXCLUSION_RADIUS + 6.0D - ds) / 6.0D, 0.0D, 1.0D);
                steerX = Mth.lerp(w, steerX, tx + nx * 0.45D);
                steerZ = Mth.lerp(w, steerZ, tz + nz * 0.45D);
            }

            double steerLen = Math.hypot(steerX, steerZ);
            if (steerLen > 0.001D) {
                steerX /= steerLen;
                steerZ /= steerLen;
            }

            double blendedX = Mth.lerp(0.045D, dirX, steerX);
            double blendedZ = Mth.lerp(0.045D, dirZ, steerZ);
            double blendedLen = Math.hypot(blendedX, blendedZ);
            if (blendedLen > 0.001D) {
                t.vx = (blendedX / blendedLen) * desiredSpeed;
                t.vz = (blendedZ / blendedLen) * desiredSpeed;
            }

            t.x += t.vx;
            t.z += t.vz;

            double ndbx = t.x - bx;
            double ndbz = t.z - bz;
            double ndb = Math.hypot(ndbx, ndbz);
            if (ndb < BUNKER_EXCLUSION_RADIUS) {
                double nx = ndb > 0.001D ? ndbx / ndb : 1.0D;
                double nz = ndb > 0.001D ? ndbz / ndb : 0.0D;
                t.x = bx + nx * BUNKER_EXCLUSION_RADIUS;
                t.z = bz + nz * BUNKER_EXCLUSION_RADIUS;
                t.vx = -nz * t.orbitSign * desiredSpeed;
                t.vz = nx * t.orbitSign * desiredSpeed;
            }

            double ndsx = t.x - sx;
            double ndsz = t.z - sz;
            double nds = Math.hypot(ndsx, ndsz);
            if (nds < STAIR_EXCLUSION_RADIUS) {
                double nx = nds > 0.001D ? ndsx / nds : 0.0D;
                double nz = nds > 0.001D ? ndsz / nds : 1.0D;
                t.x = sx + nx * STAIR_EXCLUSION_RADIUS;
                t.z = sz + nz * STAIR_EXCLUSION_RADIUS;
                t.vx = -nz * t.orbitSign * desiredSpeed;
                t.vz = nx * t.orbitSign * desiredSpeed;
            }

            int ix = Mth.floor(t.x);
            int iz = Mth.floor(t.z);
            if (overworld.hasChunk(ix >> 4, iz >> 4)) {
                double targetY = Math.max(overworld.getSeaLevel(), overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz));
                t.yGround = Mth.lerp(0.25D, t.yGround, targetY);
                if (currentTick % 10L == 0L) {
                    t.groundBlockColorRgb = muestrearColorSuelo(overworld, t.x, t.yGround, t.z);
                }
            }

            t.spinPhase += 0.14f + 0.08f * t.intensity;
            if (t.spinPhase > 10000.0f) {
                t.spinPhase -= 10000.0f;
            }

            if (t.lightningTicksLeft > 0) {
                t.lightningTicksLeft--;
            } else if (currentTick >= t.nextLightningTick) {
                t.lightningTicksLeft = 5;
                if (enClimax || enMegaCiclon) {
                    t.nextLightningTick = currentTick + rng.nextLong(20L, 45L);
                } else {
                    t.nextLightningTick = currentTick + rng.nextLong(70L, 160L);
                }
            }

            if (currentTick % 4L == 0L && overworld.hasChunk(ix >> 4, iz >> 4)) {
                overworld.sendParticles(ParticleTypes.LARGE_SMOKE,
                        t.x, t.yGround + 1.2D, t.z, 3, 3.2D, 0.8D, 3.2D, 0.05D);
            }
        }
    }

    private static int muestrearColorSuelo(ServerLevel overworld, double x, double yGround, double z) {
        int ix = Mth.floor(x);
        int iy = Mth.floor(yGround) - 1;
        int iz = Mth.floor(z);
        BlockPos pos = new BlockPos(ix, Math.max(overworld.getMinY() + 1, iy), iz);
        BlockState state = overworld.getBlockState(pos);
        if (state.isAir() && pos.getY() > overworld.getMinY() + 1) {
            pos = pos.below();
            state = overworld.getBlockState(pos);
        }
        if (state.is(Blocks.GRASS_BLOCK)) {
            return 0x4E7538;
        }
        if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL)) {
            return 0x6E4E34;
        }
        if (state.is(Blocks.SAND)) {
            return 0xC2AD77;
        }
        if (state.is(Blocks.RED_SAND)) {
            return 0xA85832;
        }
        if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) {
            return 0xCBD5E1;
        }
        if (state.is(Blocks.DEEPSLATE) || state.is(Blocks.COBBLED_DEEPSLATE)) {
            return 0x3B3E47;
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE)) {
            return 0x6B7280;
        }
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS)) {
            return 0x6B4A2E;
        }
        if (state.is(BlockTags.LEAVES)) {
            return 0x3E6431;
        }
        MapColor mc = state.getMapColor(overworld, pos);
        int col = mc != null ? mc.col : 0;
        return col != 0 ? (col & 0xFFFFFF) : 0x595149;
    }

    private static void aplicarFisicaJugadores(MinecraftServer srv, ServerLevel overworld, long currentTick) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (!sp.isAlive() || sp.isSpectator() || sp.isCreative() || sp.hasDisconnected()) {
                continue;
            }
            if (!sp.level().dimension().equals(Level.OVERWORLD)) {
                continue;
            }
            UUID id = sp.getUUID();
            if (BunkerOguhManager.estaProtegidoEnBunker(sp)) {
                LAUNCHED_FALL_CAP_UNTIL.remove(id);
                TIEMPO_DENTRO_NUCLEO_TICKS.remove(id);
                INMUNIDAD_SUCCION_TICKS.remove(id);
                ULTIMA_POS_JUGADOR.put(id, sp.position());
                continue;
            }

            Vec3 prevPos = ULTIMA_POS_JUGADOR.getOrDefault(id, sp.position());
            double horizMove = Math.hypot(sp.getX() - prevPos.x, sp.getZ() - prevPos.z);
            ULTIMA_POS_JUGADOR.put(id, sp.position());

            Long fallCapUntil = LAUNCHED_FALL_CAP_UNTIL.get(id);
            if (fallCapUntil != null) {
                if (currentTick > fallCapUntil || sp.onGround()) {
                    if (sp.onGround() && currentTick > fallCapUntil - 80L) {
                        sp.fallDistance = Math.min(sp.fallDistance, 8.5f);
                        LAUNCHED_FALL_CAP_UNTIL.remove(id);
                    } else if (currentTick > fallCapUntil) {
                        LAUNCHED_FALL_CAP_UNTIL.remove(id);
                    }
                } else {
                    sp.fallDistance = Math.min(sp.fallDistance, 8.5f);
                }
            }

            Integer imm = INMUNIDAD_SUCCION_TICKS.get(id);
            if (imm != null && imm > 0) {
                if (imm == 1) {
                    INMUNIDAD_SUCCION_TICKS.remove(id);
                } else {
                    INMUNIDAD_SUCCION_TICKS.put(id, imm - 1);
                }
                TIEMPO_DENTRO_NUCLEO_TICKS.remove(id);
                continue;
            }

            TornadoState nearest = null;
            double nearestDist = Double.MAX_VALUE;
            for (TornadoState t : TORNADOS) {
                double d = Math.hypot(sp.getX() - t.x, sp.getZ() - t.z);
                if (d < nearestDist) {
                    nearestDist = d;
                    nearest = t;
                }
            }
            if (nearest == null || nearestDist > OUTER_RING_RADIUS) {
                TIEMPO_DENTRO_NUCLEO_TICKS.remove(id);
                continue;
            }

            double dx = nearest.x - sp.getX();
            double dz = nearest.z - sp.getZ();
            double inv = nearestDist > 0.001D ? (1.0D / nearestDist) : 1.0D;
            double rx = nearestDist > 0.001D ? (dx * inv) : 1.0D;
            double rz = nearestDist > 0.001D ? (dz * inv) : 0.0D;
            double tx = -rz * nearest.orbitSign;
            double tz = rx * nearest.orbitSign;

            Vec3 vel = sp.getDeltaMovement();
            double addX = 0.0D;
            double addY = 0.0D;
            double addZ = 0.0D;
            float intScale = Mth.clamp(nearest.intensity, 1.0f, 1.5f);
            boolean enAgua = sp.isInWater();

            if (nearestDist > INNER_RING_RADIUS) {
                TIEMPO_DENTRO_NUCLEO_TICKS.remove(id);
                double factor = 1.0D - ((nearestDist - INNER_RING_RADIUS) / (OUTER_RING_RADIUS - INNER_RING_RADIUS));
                double waterMult = enAgua ? 0.50D : 1.0D;
                addX = (tx * 0.022D + rx * 0.011D) * factor * intScale * waterMult;
                addZ = (tz * 0.022D + rz * 0.011D) * factor * intScale * waterMult;
                if (currentTick % 4L == 0L) {
                    overworld.sendParticles(ParticleTypes.ASH,
                            sp.getX(), sp.getY() + 1.0D, sp.getZ(), 2, 0.8D, 0.6D, 0.8D, 0.03D);
                    overworld.sendParticles(ParticleTypes.CLOUD,
                            sp.getX(), sp.getY() + 0.3D, sp.getZ(), 1, 0.6D, 0.2D, 0.6D, 0.04D);
                }
                sp.setDeltaMovement(vel.x + addX, vel.y, vel.z + addZ);
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                continue;
            }

            int coreTicks = TIEMPO_DENTRO_NUCLEO_TICKS.getOrDefault(id, 0) + 1;
            TIEMPO_DENTRO_NUCLEO_TICKS.put(id, coreTicks);

            double relY = sp.getY() - nearest.yGround;
            if (coreTicks >= MAX_CORE_HOLD_TICKS || (nearestDist <= LIFT_RING_RADIUS && relY >= MAX_LIFT_HEIGHT)) {
                double ejectX = -rx * 0.72D + tx * 0.36D;
                double ejectZ = -rz * 0.72D + tz * 0.36D;
                double ejectY = enAgua ? 0.30D : 0.24D;
                sp.setDeltaMovement(ejectX, ejectY, ejectZ);
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                TIEMPO_DENTRO_NUCLEO_TICKS.remove(id);
                INMUNIDAD_SUCCION_TICKS.put(id, SUCTION_IMMUNITY_TICKS);
                LAUNCHED_FALL_CAP_UNTIL.put(id, currentTick + 100L);
                sp.fallDistance = Math.min(sp.fallDistance, 8.5f);

                double baseAng = Math.atan2(nearest.z - sp.getZ(), nearest.x - sp.getX());
                ThreadLocalRandom rng = ThreadLocalRandom.current();
                double turnSign = rng.nextBoolean() ? 1.0D : -1.0D;
                double evadeAng = baseAng + turnSign * Math.toRadians(rng.nextDouble(75.0D, 130.0D));
                nearest.evadeDirX = Math.cos(evadeAng);
                nearest.evadeDirZ = Math.sin(evadeAng);
                nearest.evadeUntilTick = currentTick + rng.nextLong(MIN_EVADE_TICKS, MAX_EVADE_TICKS);

                overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                        SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.WEATHER, 0.75F, 0.85F);
                continue;
            }

            double waterCoreMult = enAgua ? 0.65D : 1.0D;
            double innerFactor = 1.0D - (nearestDist / INNER_RING_RADIUS);
            double pullStrength = nearestDist < 2.2D ? 0.015D : (0.032D + 0.042D * innerFactor);
            double swirlStrength = 0.055D + 0.080D * innerFactor;
            addX = (rx * pullStrength + tx * swirlStrength) * intScale * waterCoreMult;
            addZ = (rz * pullStrength + tz * swirlStrength) * intScale * waterCoreMult;

            if (nearestDist <= LIFT_RING_RADIUS) {
                double liftFactor = 1.0D - (nearestDist / LIFT_RING_RADIUS);
                double targetVy = Math.min(0.44D, Math.max(vel.y + 0.08D + 0.07D * liftFactor, 0.20D));
                addY = targetVy - vel.y;
                LAUNCHED_FALL_CAP_UNTIL.put(id, currentTick + 100L);
                sp.fallDistance = Math.min(sp.fallDistance, 8.5f);
            }

            if (nearestDist < DEBRIS_DAMAGE_RADIUS) {
                boolean bajoTecho = !overworld.canSeeSky(sp.blockPosition());
                boolean quieto = horizMove < 0.08D;
                if (quieto || bajoTecho) {
                    ThreadLocalRandom rng = ThreadLocalRandom.current();
                    addX += (rx * 0.030D + rng.nextDouble(-0.025D, 0.025D)) * waterCoreMult;
                    addZ += (rz * 0.030D + rng.nextDouble(-0.025D, 0.025D)) * waterCoreMult;
                    if (currentTick % 5L == 0L) {
                        overworld.sendParticles(ParticleTypes.SMOKE,
                                sp.getX(), sp.getY() + 0.8D, sp.getZ(), 4, 0.5D, 0.6D, 0.5D, 0.04D);
                    }
                }
                long lastDmg = ULTIMO_DANO_ESCOMBROS.getOrDefault(id, 0L);
                if (currentTick - lastDmg >= DEBRIS_DAMAGE_INTERVAL_TICKS) {
                    ULTIMO_DANO_ESCOMBROS.put(id, currentTick);
                    sp.hurtServer(overworld, overworld.damageSources().flyIntoWall(), 1.0F);
                    sp.sendOverlayMessage(Component.literal("§cEscombros del tornado te golpean! Corre al bunker."));
                }
            }

            double nextVx = Mth.clamp(vel.x + addX, -0.78D, 0.78D);
            double nextVz = Mth.clamp(vel.z + addZ, -0.78D, 0.78D);
            double nextVy = Mth.clamp(vel.y + addY, -1.2D, 0.48D);
            sp.setDeltaMovement(nextVx, nextVy, nextVz);
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    private static void reproducirEstruendoMegaCiclon(MinecraftServer srv) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
            float scale = enBunker ? 0.50F : 1.0F;
            float pitchScale = enBunker ? 0.62F : 0.85F;
            ServerLevel sLvl = (ServerLevel) sp.level();
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 3.8F * scale, pitchScale * 0.9F);
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.WEATHER, 3.2F * scale, pitchScale * 0.75F);
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F * scale, pitchScale * 0.78F);
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.2F * scale, pitchScale * 0.82F);
        }
    }

    private static void aplicarCastigoMegaCiclon(MinecraftServer srv) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (!sp.isAlive() || sp.isSpectator() || sp.isCreative() || sp.hasDisconnected()) {
                continue;
            }
            if (!BunkerOguhManager.estaProtegidoEnBunker(sp)) {
                ServerLevel sLvl = (ServerLevel) sp.level();
                sLvl.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 18, 0.9D, 0.8D, 0.9D, 0.14D);
                sLvl.sendParticles(ParticleTypes.LARGE_SMOKE, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 12, 0.7D, 0.6D, 0.7D, 0.08D);
                MomentoOguhServerManager.aplicarCastigoFatalOguh(
                        sp,
                        "§cMEGA-CICLON LETAL - QUEDASTE FUERA DEL BUNKER",
                        Component.literal(sp.getScoreboardName() + " fue devorado por el Mega-Ciclon de Oguh")
                );
            }
        }
    }

    private static void sincronizarClientes(MinecraftServer srv, long currentTick) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, construirPayload(srv, sp, currentTick));
        }
    }

    private static TornadosAbismoSyncPayload construirPayload(MinecraftServer srv, ServerPlayer sp, long currentTick) {
        long megaCiclonEndTick = tickCambioFase + DURACION_MEGA_CICLON_TICKS;
        int fase;
        int remTicks;
        float intensidad01;
        if (currentTick < tickCambioFase) {
            remTicks = (int) Math.max(0L, tickCambioFase - currentTick);
            fase = remTicks <= 240L
                    ? TornadosAbismoSyncPayload.FASE_SELLANDO
                    : TornadosAbismoSyncPayload.FASE_TORMENTA;
            float baseProg = Mth.clamp(1.0f - ((float) remTicks / Math.max(1.0f, duracionFase1Ticks)), 0.0f, 1.0f);
            intensidad01 = remTicks <= 240L ? Mth.lerp(1.0f - remTicks / 240.0f, 0.72f, 1.0f) : baseProg * 0.72f;
        } else if (currentTick < megaCiclonEndTick) {
            remTicks = 0;
            fase = TornadosAbismoSyncPayload.FASE_MEGA_CICLON;
            intensidad01 = 1.0f;
        } else {
            remTicks = 0;
            fase = TornadosAbismoSyncPayload.FASE_TORMENTA;
            intensidad01 = Mth.clamp((float) (tickFin - currentTick) / 20.0f, 0.0f, 1.0f) * 0.5f;
        }

        BlockPos bunkerOrigin = BunkerOguhManager.getBunkerOrigin(srv);
        boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
        boolean enNether = sp.level().dimension().equals(Level.NETHER);
        List<TornadosAbismoSyncPayload.TornadoData> list = new ArrayList<>(Math.min(MAX_TORNADOS, TORNADOS.size()));
        for (int i = 0; i < TORNADOS.size() && i < MAX_TORNADOS; i++) {
            TornadoState t = TORNADOS.get(i);
            list.add(new TornadosAbismoSyncPayload.TornadoData(
                    t.id,
                    t.x,
                    t.yGround,
                    t.z,
                    t.baseRadius,
                    t.height,
                    t.spinPhase,
                    t.groundBlockColorRgb,
                    t.lightningTicksLeft > 0
            ));
        }

        return new TornadosAbismoSyncPayload(
                true,
                fase,
                intensidad01,
                enBunker,
                enNether,
                bunkerOrigin.getX(),
                bunkerOrigin.getZ(),
                remTicks,
                list
        );
    }
}
