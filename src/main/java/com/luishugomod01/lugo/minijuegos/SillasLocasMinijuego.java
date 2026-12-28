package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.SillasLocasSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SillasLocasMinijuego implements MinijuegoLugo {

    public static final String SEAT_TAG = "sillas_locas_seat";

    private static final int TOTAL_BOTS_SOLO = 5;
    private static final int TECHO_REL_Y = 22;
    private static final int TICKS_AMAGUE_MIN = 11;
    private static final int TICKS_AMAGUE_RANGE = 5;
    private static final int TICKS_BUSCAR_MAX = 150;
    private static final int TICKS_VEREDICTO_FOCO = 18;
    private static final int TICKS_VEREDICTO_TOTAL = 64;
    private static final int TICKS_CELEBRACION = 64;
    private static final int TICKS_COOLDOWN_EMPUJE = 16;
    private static final int VENTANA_ANGULAR_TICKS = 30;
    private static final int TICKS_GRACIA_RONDA = 14;
    private static final int CAMP_NIVEL_1_TICKS = 24;
    private static final int CAMP_NIVEL_2_TICKS = 44;
    private static final int CAMP_NIVEL_3_TICKS = 76;
    private static final int CANDADO_SILLA_TICKS = 50;
    private static final double MIN_ANGULO_GIRO_DEG = 22.0D;
    private static final int TICKS_SYNC_SOLO = 4;
    private static final int TICKS_SYNC_MULTI = 10;
    private static final double DIST_SENTARSE = 3.8D;
    private static final double EMPUJE_HORIZ = 0.58D;
    private static final double EMPUJE_VERT = 0.22D;
    private static final double VY_COHETE = 1.38D;
    private static final double VR_COHETE = 0.22D;
    private static final double ALTURA_EXPLOSION_REL = 9.5D;
    private static final double VEL_GIRO_SILLAS_DEG_PER_TICK = 26.0D / 20.0D;

    private static final int[] COLORES_SILLAS_RGB = {
            0xFF2AE8, 0x00F0FF, 0xFFD12E, 0x2BFF78,
            0x9D4EDD, 0xFF6B35, 0x3A86FF, 0xFF4D6D
    };

    private static final int[] COLORES_BOTS_RGB = {
            0xFF2AE8, 0x00F0FF, 0xFFD12E, 0x2BFF78, 0x9D4EDD
    };

    private static final float[][] BASS_PATTERNS = {
            {0.667F, 0.667F, 0.794F, 0.891F, 0.667F, 0.667F, 1.0F, 0.891F},
            {0.595F, 0.595F, 0.891F, 0.595F, 0.749F, 0.749F, 1.0F, 0.891F},
            {0.707F, 0.891F, 1.059F, 0.891F, 0.707F, 0.794F, 0.944F, 0.794F}
    };

    private static final float[][] MELODY_PATTERNS = {
            {1.335F, 1.498F, 1.682F, 1.498F, 1.335F, 1.189F, 1.0F, 1.189F, 1.335F, 1.682F, 1.782F, 1.682F, 1.498F, 1.335F, 1.189F, 1.498F},
            {1.189F, 1.498F, 1.782F, 1.498F, 1.189F, 1.498F, 1.999F, 1.782F, 1.335F, 1.587F, 1.888F, 1.587F, 1.498F, 1.335F, 1.189F, 1.0F},
            {1.414F, 1.587F, 1.782F, 1.587F, 1.414F, 1.260F, 1.414F, 1.782F, 1.888F, 1.782F, 1.587F, 1.414F, 1.260F, 1.122F, 1.260F, 1.414F}
    };

    private static final class Silla {
        final int chairId;
        double x;
        double z;
        float yawDeg;
        double orbitR;
        double orbitAngle;
        final boolean esUltimaDorada;
        final int colorRgb;
        boolean desbloqueada;
        boolean ocupada;
        UUID ocupantePlayer;
        int ocupanteBotId = -1;
        ArmorStand seatEntity;

        Silla(int chairId, double x, double z, float yawDeg, boolean esUltimaDorada, int colorRgb) {
            this.chairId = chairId;
            this.x = x;
            this.z = z;
            this.yawDeg = yawDeg;
            this.esUltimaDorada = esUltimaDorada;
            this.colorRgb = colorRgb;
        }
    }

    private static final class DatosJugador {
        boolean sentado;
        int chairId = -1;
        boolean eliminado;
        boolean lanzando;
        boolean exploto;
        int ticksLanzando;
        double pinX;
        double pinY;
        double pinZ;
        double prevPolarAngleDeg;
        boolean tienePolar;
        final double[] deltaRing = new double[VENTANA_ANGULAR_TICKS];
        int ringIdx;
        int ringCount;
        boolean lanzandoEnBaile;
        double angularSumDeg;
        int campTicks;
        int campNivel;
        int sillaBloqueadaTicks;
        boolean avisoCamp;
        boolean enRitmo;
        boolean prevSwinging;
        boolean promptVisible;
    }

    private static final class BotDisco {
        final int botId;
        final int colorRgb;
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        float yawDeg;
        double orbitAngle;
        double orbitRadius;
        double orbitSpeed;
        double moveSpeed;
        int reactionDelay;
        int targetChairId = -1;
        int stunTicks;
        boolean sentado;
        boolean lanzando;
        int ticksLanzando;
        boolean eliminado;

        BotDisco(int botId, int colorRgb, double orbitAngle, double orbitRadius, double orbitSpeed, double moveSpeed) {
            this.botId = botId;
            this.colorRgb = colorRgb;
            this.orbitAngle = orbitAngle;
            this.orbitRadius = orbitRadius;
            this.orbitSpeed = orbitSpeed;
            this.moveSpeed = moveSpeed;
        }
    }

    private final RandomSource random = RandomSource.create();
    private final List<Silla> sillas = new ArrayList<>();
    private final List<ArmorStand> asientosActivos = new ArrayList<>();
    private final Map<UUID, DatosJugador> datosJugadores = new HashMap<>();
    private final Map<UUID, Integer> pushCooldown = new HashMap<>();
    private final List<BotDisco> bots = new ArrayList<>();
    private final List<UUID> eliminadosEnRonda = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();

    private int ox;
    private int oz;
    private int baseY;
    private double centerX;
    private double floorY;
    private double centerZ;
    private boolean coordenadasCalculadas;

    private int arenaRadius = 13;
    private double centerZoneR = 6.2D;
    private double danceRingMinR = 7.28D;

    private boolean modoUnJugador;
    private int cupoGanadores = 1;
    private int rondaActual = 1;
    private int modificadorRonda = SillasLocasSyncPayload.MOD_NORMAL;
    private int fase = SillasLocasSyncPayload.FASE_INACTIVO;
    private int tiempoFaseRestanteTicks;
    private int tiempoFaseTotalTicks = 1;
    private int ticksEnFase;
    private int ticksRondaBaile;
    private int beatCounter;
    private int musicTickTimer;
    private int dropTickTimer;
    private int alertaEvento = SillasLocasSyncPayload.ALERTA_NINGUNA;
    private int ticksAlertaRestantes;
    private boolean amagueUsadoEnRonda;
    private boolean lanzamientoDisparado;
    private boolean empateTotal;
    private boolean derrotaSoloPendiente;
    private boolean ultimaSillaJugada;
    private int ticksDesdeSync;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.SILLAS_LOCAS;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.arenaRadius = (totalParticipantes <= 8) ? 13 : 16;
        this.centerZoneR = (this.arenaRadius == 13) ? 6.2D : 7.5D;
        this.danceRingMinR = this.arenaRadius * 0.56D;
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.ox = origen.getX();
        this.oz = origen.getZ();
        this.baseY = Math.max(level.getMinY() + 18, Math.min(origen.getY(), level.getMaxY() - 32));
        this.centerX = this.ox + 0.5D;
        this.floorY = this.baseY + 1.0D;
        this.centerZ = this.oz + 0.5D;
        this.coordenadasCalculadas = true;
    }

    private void enviarSonidoGlobal(ServerLevel level, SoundEvent sound, float vol, float pitch) {
        if (level == null || sound == null) {
            return;
        }
        float effVol = Math.max(3.5F, vol);
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            viewer.connection.send(new ClientboundSoundPacket(
                    holder,
                    SoundSource.MASTER,
                    viewer.getX(),
                    viewer.getY(),
                    viewer.getZ(),
                    effVol,
                    effPitch,
                    level.getRandom().nextLong()
            ));
        }
    }

    private void enviarSonidoPosicional(ServerLevel level, double x, double y, double z, SoundEvent sound, float vol, float pitch) {
        if (level == null || sound == null) {
            return;
        }
        float effVol = Math.max(3.5F, vol);
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            viewer.connection.send(new ClientboundSoundPacket(
                    holder,
                    SoundSource.MASTER,
                    x, y, z,
                    effVol,
                    effPitch,
                    level.getRandom().nextLong()
            ));
        }
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);

        BlockState blackConc = Blocks.CONCRETE.black().defaultBlockState();
        BlockState grayConc = Blocks.CONCRETE.gray().defaultBlockState();
        BlockState polishedBlackstone = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState polishedDeepslate = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState tintedGlass = Blocks.TINTED_GLASS.defaultBlockState();
        BlockState grayGlass = Blocks.STAINED_GLASS.gray().defaultBlockState();
        BlockState noteBlock = Blocks.NOTE_BLOCK.defaultBlockState();
        BlockState barrier = Blocks.BARRIER.defaultBlockState();
        BlockState playerLight = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 6);

        int outerWallBound = this.arenaRadius + 3;
        for (int x = this.ox - outerWallBound; x <= this.ox + outerWallBound; x++) {
            for (int z = this.oz - outerWallBound; z <= this.oz + outerWallBound; z++) {
                double dx = (x + 0.5D) - this.centerX;
                double dz = (z + 0.5D) - this.centerZ;
                double r = Math.hypot(dx, dz);

                if (r <= this.centerZoneR) {
                    BlockState top;
                    if (r >= this.centerZoneR - 0.85D) {
                        top = obsidian;
                    } else if (((x + z) & 1) == 0) {
                        top = polishedBlackstone;
                    } else {
                        top = deepslateTiles;
                    }
                    level.setBlock(new BlockPos(x, this.baseY, z), top, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 1, z), obsidian, 2);
                } else if (r <= this.arenaRadius + 0.15D) {
                    BlockState top;
                    if (r >= this.arenaRadius - 0.75D) {
                        top = obsidian;
                    } else {
                        int gx = Math.floorMod(x, 3);
                        int gz = Math.floorMod(z, 3);
                        if (gx == 0 && gz == 0) {
                            top = grayConc;
                        } else if (gx == 0 || gz == 0) {
                            top = polishedDeepslate;
                        } else if (((Math.floorDiv(x, 3) + Math.floorDiv(z, 3)) & 1) == 0) {
                            top = blackConc;
                        } else {
                            top = deepslateTiles;
                        }
                    }
                    level.setBlock(new BlockPos(x, this.baseY, z), top, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 1, z), obsidian, 2);
                } else if (r <= this.arenaRadius + 1.2D) {
                    level.setBlock(new BlockPos(x, this.baseY, z), polishedBlackstone, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 1, z), obsidian, 2);
                    level.setBlock(new BlockPos(x, this.baseY + 1, z), barrier, 2);
                    level.setBlock(new BlockPos(x, this.baseY + 2, z), barrier, 2);
                } else if (r <= this.arenaRadius + 2.4D) {
                    double ang = Math.atan2(dz, dx);
                    double sectorMod = Math.abs(Math.sin(ang * 4.0D));
                    boolean esPilar = sectorMod < 0.14D;
                    for (int y = this.baseY - 1; y <= this.baseY + TECHO_REL_Y; y++) {
                        BlockState wall;
                        if (y == this.baseY || y == this.baseY + TECHO_REL_Y) {
                            wall = obsidian;
                        } else if (esPilar) {
                            wall = (y % 4 == 0) ? obsidian : polishedBlackstone;
                        } else if (y >= this.baseY + 5 && y <= this.baseY + 14 && sectorMod > 0.45D && sectorMod < 0.85D) {
                            wall = (y % 2 == 0) ? tintedGlass : grayGlass;
                        } else {
                            wall = (y % 5 == 0) ? polishedDeepslate : blackConc;
                        }
                        level.setBlock(new BlockPos(x, y, z), wall, 2);
                    }
                }

                if (r <= this.arenaRadius + 2.5D) {
                    BlockState roof = (r <= 2.5D || r >= this.arenaRadius + 1.0D) ? obsidian : blackConc;
                    level.setBlock(new BlockPos(x, this.baseY + TECHO_REL_Y, z), roof, 2);
                }
            }
        }

        int djZ = this.oz - this.arenaRadius;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(this.ox + dx, this.baseY, djZ + dz), obsidian, 2);
                level.setBlock(new BlockPos(this.ox + dx, this.baseY + 1, djZ + dz), polishedBlackstone, 2);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            level.setBlock(new BlockPos(this.ox + dx, this.baseY + 2, djZ), noteBlock, 2);
            level.setBlock(new BlockPos(this.ox + dx, this.baseY + 2, djZ + 1), tintedGlass, 2);
        }
        for (int side = -3; side <= 3; side += 6) {
            level.setBlock(new BlockPos(this.ox + side, this.baseY + 2, djZ), blackConc, 2);
            level.setBlock(new BlockPos(this.ox + side, this.baseY + 3, djZ), polishedBlackstone, 2);
            level.setBlock(new BlockPos(this.ox + side, this.baseY + 4, djZ), obsidian, 2);
            level.setBlock(new BlockPos(this.ox + side, this.baseY + 2, djZ + 1), noteBlock, 2);
            level.setBlock(new BlockPos(this.ox + side, this.baseY + 3, djZ + 1), noteBlock, 2);
        }

        int lightRad = this.arenaRadius - 1;
        for (int x = this.ox - lightRad; x <= this.ox + lightRad; x += 5) {
            for (int z = this.oz - lightRad; z <= this.oz + lightRad; z += 5) {
                double dx = (x + 0.5D) - this.centerX;
                double dz = (z + 0.5D) - this.centerZ;
                if (Math.hypot(dx, dz) <= this.arenaRadius - 0.5D) {
                    BlockPos lp = new BlockPos(x, this.baseY + 2, z);
                    if (level.getBlockState(lp).isAir()) {
                        level.setBlock(lp, playerLight, 2);
                    }
                }
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarAsientos(level);
        int clearRad = this.arenaRadius + 6;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = this.ox - clearRad; x <= this.ox + clearRad; x++) {
            for (int z = this.oz - clearRad; z <= this.oz + clearRad; z++) {
                for (int y = this.baseY - 4; y <= this.baseY + 25; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    private void limpiarAsientos(ServerLevel level) {
        for (ArmorStand seat : this.asientosActivos) {
            if (seat != null && !seat.isRemoved()) {
                seat.discard();
            }
        }
        this.asientosActivos.clear();
        if (level != null) {
            int clearRad = this.arenaRadius + 6;
            AABB box = new AABB(
                    this.ox - clearRad, this.baseY - 4, this.oz - clearRad,
                    this.ox + clearRad + 1, this.baseY + 25, this.oz + clearRad + 1
            );
            for (ArmorStand stand : level.getEntitiesOfClass(ArmorStand.class, box, s -> s.entityTags().contains(SEAT_TAG))) {
                stand.discard();
            }
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        int total = Math.max(1, totalJugadores);
        double ang = (Math.PI * 2.0D * indiceJugador) / total;
        double spawnR = this.danceRingMinR + 2.2D;
        double fy = this.coordenadasCalculadas ? this.floorY : origen.getY() + 1.0D;
        return new Vec3(
                origen.getX() + 0.5D + Math.cos(ang) * spawnR,
                fy,
                origen.getZ() + 0.5D + Math.sin(ang) * spawnR
        );
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        int total = Math.max(1, totalJugadores);
        double ang = (Math.PI * 2.0D * indiceJugador) / total;
        double dx = -Math.cos(ang);
        double dz = -Math.sin(ang);
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    private void inicializarBotsSolo() {
        this.bots.clear();
        int totalTodos = TOTAL_BOTS_SOLO + 1;
        for (int i = 0; i < TOTAL_BOTS_SOLO; i++) {
            double ang = (Math.PI * 2.0D * (i + 1)) / totalTodos;
            double r = this.danceRingMinR + 1.8D + (i % 2) * 1.2D;
            double speed = 0.036D + (i % 3) * 0.008D;
            double moveSpd = 0.23D + (i % 3) * 0.0125D;
            BotDisco bot = new BotDisco(i + 1, COLORES_BOTS_RGB[i % COLORES_BOTS_RGB.length], ang, r, speed, moveSpd);
            bot.x = this.centerX + Math.cos(ang) * r;
            bot.y = this.floorY;
            bot.z = this.centerZ + Math.sin(ang) * r;
            bot.yawDeg = (float) Math.toDegrees(Math.atan2(-Math.cos(ang), Math.sin(ang)));
            this.bots.add(bot);
        }
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        ServerLevel level = MomentoLugoServerManager.obtenerArenaLevel(server);
        if (level == null) {
            return;
        }
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, MomentoLugoServerManager.obtenerArenaOrigen(server));
        }
        this.modoUnJugador = participantes.size() == 1;
        this.rondaActual = 1;
        this.modificadorRonda = SillasLocasSyncPayload.MOD_NORMAL;
        this.fase = SillasLocasSyncPayload.FASE_PREPARACION;
        this.tiempoFaseRestanteTicks = 100;
        this.tiempoFaseTotalTicks = 100;
        this.ticksEnFase = 0;
        this.ticksRondaBaile = 0;
        this.beatCounter = 0;
        this.alertaEvento = SillasLocasSyncPayload.ALERTA_NINGUNA;
        this.ticksAlertaRestantes = 0;
        this.ultimaSillaJugada = false;
        this.empateTotal = false;
        this.derrotaSoloPendiente = false;
        this.datosJugadores.clear();
        this.pushCooldown.clear();
        this.eliminadosEnRonda.clear();
        this.ganadoresPendientes.clear();
        this.sillas.clear();
        limpiarAsientos(level);

        for (ServerPlayer sp : participantes) {
            this.datosJugadores.put(sp.getUUID(), new DatosJugador());
            sp.stopRiding();
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setNoGravity(false);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
        }

        if (this.modoUnJugador) {
            inicializarBotsSolo();
        } else {
            this.bots.clear();
        }

        generarFormacionSillas(calcularCantidadSillas(contarActivos(server)));
        enviarSyncTodos(server, level);
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        calcularCoordenadas(level, origen);
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.modoUnJugador = participantes.size() == 1;
        this.rondaActual = 1;
        if (this.datosJugadores.isEmpty()) {
            for (ServerPlayer sp : participantes) {
                this.datosJugadores.put(sp.getUUID(), new DatosJugador());
            }
        }
        if (this.modoUnJugador && this.bots.isEmpty()) {
            inicializarBotsSolo();
        }
        MomentoLugoServerManager.broadcast(server, "§d[Sillas Locas] §fBaila alrededor de la pista y da Clic Der. en una silla al parar la musica!");
        iniciarFaseBaile(server, level, false);
    }

    private int contarActivos(MinecraftServer server) {
        int c = 0;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || !dj.eliminado) {
                c++;
            }
        }
        if (this.modoUnJugador) {
            for (BotDisco b : this.bots) {
                if (!b.eliminado) {
                    c++;
                }
            }
        }
        return c;
    }

    private int calcularCantidadSillas(int activos) {
        if (activos <= 1) {
            return 1;
        }
        if (activos >= 13) {
            return Math.max(1, activos - 3);
        }
        if (activos >= 7) {
            return Math.max(1, activos - 2);
        }
        return Math.max(1, activos - 1);
    }

    private void generarFormacionSillas(int cantidad) {
        this.sillas.clear();
        int n = Math.max(1, Math.min(20, cantidad));
        if (n == 1) {
            Silla dorada = new Silla(0, this.centerX, this.centerZ, 0.0F, true, 0xFFD700);
            dorada.orbitR = 0.0D;
            dorada.orbitAngle = 0.0D;
            this.sillas.add(dorada);
            return;
        }

        int estilo = (this.rondaActual <= 2 || this.modificadorRonda == SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS)
                ? 0
                : this.random.nextInt(4);
        double maxR = this.centerZoneR - 1.5D;

        if (estilo == 1) {
            int filaA = (n + 1) / 2;
            int filaB = n - filaA;
            double spacingA = Math.min(2.1D, (maxR * 1.85D) / Math.max(1, filaA));
            for (int i = 0; i < filaA; i++) {
                double sx = this.centerX + (i - (filaA - 1) * 0.5D) * spacingA;
                this.sillas.add(new Silla(i, sx, this.centerZ - 1.7D, 180.0F, false, COLORES_SILLAS_RGB[i % COLORES_SILLAS_RGB.length]));
            }
            double spacingB = Math.min(2.1D, (maxR * 1.85D) / Math.max(1, filaB));
            for (int i = 0; i < filaB; i++) {
                double sx = this.centerX + (i - (filaB - 1) * 0.5D) * spacingB;
                int id = filaA + i;
                this.sillas.add(new Silla(id, sx, this.centerZ + 1.7D, 0.0F, false, COLORES_SILLAS_RGB[id % COLORES_SILLAS_RGB.length]));
            }
        } else if (estilo == 2) {
            for (int i = 0; i < n; i++) {
                int arm = i % 4;
                int step = i / 4;
                double dist = Math.min(maxR, 1.6D + step * 1.55D);
                double ang = arm * (Math.PI * 0.5D) + (this.rondaActual * 0.35D);
                double ux = Math.cos(ang);
                double uz = Math.sin(ang);
                float yaw = (float) Math.toDegrees(Math.atan2(-ux, uz));
                this.sillas.add(new Silla(i, this.centerX + ux * dist, this.centerZ + uz * dist, yaw, false, COLORES_SILLAS_RGB[i % COLORES_SILLAS_RGB.length]));
            }
        } else if (estilo == 3) {
            int created = 0;
            int intentos = 0;
            while (created < n && intentos < 240) {
                intentos++;
                double r = 1.1D + this.random.nextDouble() * Math.max(0.8D, maxR - 1.1D);
                double ang = this.random.nextDouble() * Math.PI * 2.0D;
                double cx = this.centerX + Math.cos(ang) * r;
                double cz = this.centerZ + Math.sin(ang) * r;
                boolean muyCerca = false;
                for (Silla s : this.sillas) {
                    if (Math.hypot(s.x - cx, s.z - cz) < 1.95D) {
                        muyCerca = true;
                        break;
                    }
                }
                if (muyCerca) {
                    continue;
                }
                float yaw = (float) Math.toDegrees(Math.atan2(-Math.cos(ang), Math.sin(ang)));
                this.sillas.add(new Silla(created, cx, cz, yaw, false, COLORES_SILLAS_RGB[created % COLORES_SILLAS_RGB.length]));
                created++;
            }
            while (created < n) {
                double ang = (Math.PI * 2.0D * created) / n;
                double ux = Math.cos(ang);
                double uz = Math.sin(ang);
                float yaw = (float) Math.toDegrees(Math.atan2(-ux, uz));
                this.sillas.add(new Silla(created, this.centerX + ux * Math.max(2.6D, maxR * 0.72D), this.centerZ + uz * Math.max(2.6D, maxR * 0.72D), yaw, false, COLORES_SILLAS_RGB[created % COLORES_SILLAS_RGB.length]));
                created++;
            }
        } else {
            double ringR = (n <= 4) ? Math.min(2.8D, maxR) : Math.min(4.8D, maxR);
            for (int i = 0; i < n; i++) {
                double ang = (Math.PI * 2.0D * i) / n;
                double ux = Math.cos(ang);
                double uz = Math.sin(ang);
                float yaw = (float) Math.toDegrees(Math.atan2(-ux, uz));
                Silla s = new Silla(i, this.centerX + ux * ringR, this.centerZ + uz * ringR, yaw, false, COLORES_SILLAS_RGB[i % COLORES_SILLAS_RGB.length]);
                s.orbitR = ringR;
                s.orbitAngle = ang;
                this.sillas.add(s);
            }
        }

        for (Silla s : this.sillas) {
            if (s.orbitR <= 0.01D && !s.esUltimaDorada) {
                double dx = s.x - this.centerX;
                double dz = s.z - this.centerZ;
                s.orbitR = Math.hypot(dx, dz);
                s.orbitAngle = Math.atan2(dz, dx);
            }
        }
    }

    private int elegirModificadorRonda(int numSillas) {
        if (this.rondaActual < 3 || numSillas <= 1) {
            return SillasLocasSyncPayload.MOD_NORMAL;
        }
        int roll = this.random.nextInt(3);
        return switch (roll) {
            case 0 -> SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS;
            case 1 -> SillasLocasSyncPayload.MOD_HORA_LOCA;
            default -> SillasLocasSyncPayload.MOD_APAGON_RELAMPAGO;
        };
    }

    private void iniciarFaseBaile(MinecraftServer server, ServerLevel level, boolean desdeAmague) {
        this.fase = SillasLocasSyncPayload.FASE_BAILE;
        this.ticksEnFase = 0;
        this.musicTickTimer = 0;
        this.dropTickTimer = 0;
        this.ticksDesdeSync = 0;
        if (!desdeAmague) {
            int activos = contarActivos(server);
            int numSillas = calcularCantidadSillas(activos);
            this.ultimaSillaJugada = (numSillas == 1);
            this.modificadorRonda = elegirModificadorRonda(numSillas);
            generarFormacionSillas(numSillas);
            this.amagueUsadoEnRonda = false;
            this.ticksRondaBaile = 0;
            this.tiempoFaseTotalTicks = 110 + this.random.nextInt(81);
            this.tiempoFaseRestanteTicks = this.tiempoFaseTotalTicks;
            activarAlerta(SillasLocasSyncPayload.ALERTA_NINGUNA, 0);
            if (this.ultimaSillaJugada) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§lUltima Silla Dorada", 2, 14, 4);
            } else if (this.modificadorRonda == SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§d§lSillas Giratorias", 2, 14, 4);
            } else if (this.modificadorRonda == SillasLocasSyncPayload.MOD_HORA_LOCA) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§lHora Loca", 2, 14, 4);
            } else if (this.modificadorRonda == SillasLocasSyncPayload.MOD_APAGON_RELAMPAGO) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§b§lApagon Relampago", 2, 14, 4);
            }
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                sp.removeEffect(MobEffects.SLOWNESS);
                DatosJugador dj = this.datosJugadores.get(sp.getUUID());
                if (dj != null) {
                    dj.sentado = false;
                    dj.chairId = -1;
                    dj.lanzando = false;
                    dj.lanzandoEnBaile = false;
                    dj.exploto = false;
                    dj.ticksLanzando = 0;
                    dj.tienePolar = false;
                    dj.ringIdx = 0;
                    dj.ringCount = 0;
                    dj.angularSumDeg = 0.0D;
                    java.util.Arrays.fill(dj.deltaRing, 0.0D);
                    dj.campTicks = 0;
                    dj.campNivel = 0;
                    dj.sillaBloqueadaTicks = 0;
                    dj.avisoCamp = false;
                    dj.enRitmo = false;
                    dj.promptVisible = false;
                }
                sp.sendOverlayMessage(Component.empty());
            }
            if (this.modoUnJugador) {
                for (BotDisco b : this.bots) {
                    if (!b.eliminado) {
                        b.sentado = false;
                        b.targetChairId = -1;
                        b.lanzando = false;
                        b.stunTicks = 0;
                    }
                }
            }
            enviarHudBaile(server);
        } else {
            this.tiempoFaseTotalTicks = 50 + this.random.nextInt(41);
            this.tiempoFaseRestanteTicks = this.tiempoFaseTotalTicks;
            activarAlerta(SillasLocasSyncPayload.ALERTA_NINGUNA, 0);
            enviarHudBaile(server);
        }
        enviarSyncTodos(server, level);
    }

    private void enviarHudBaile(MinecraftServer server) {
        String modTxt = switch (this.modificadorRonda) {
            case SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS -> " | Giratorias";
            case SillasLocasSyncPayload.MOD_HORA_LOCA -> " | Hora Loca";
            case SillasLocasSyncPayload.MOD_APAGON_RELAMPAGO -> " | Apagon";
            default -> "";
        };
        int elapsedSeg = this.ticksRondaBaile / 20;
        MomentoLugoServerManager.enviarHudPersonalizado(
                server,
                "Ronda " + this.rondaActual + " | Sillas: " + this.sillas.size() + (this.ultimaSillaJugada ? " (Dorada)" : "") + modTxt,
                elapsedSeg,
                Math.max(12, elapsedSeg + 1),
                0xFF2AE8
        );
    }

    private void activarAlerta(int tipo, int ticks) {
        this.alertaEvento = tipo;
        this.ticksAlertaRestantes = ticks;
    }

    private int getBeatIntervalTicks() {
        if (this.modificadorRonda == SillasLocasSyncPayload.MOD_HORA_LOCA || this.rondaActual >= 4 || this.ultimaSillaJugada) {
            return 3;
        }
        return 4;
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        decrementarCooldownEmpuje();
        this.ticksEnFase++;
        if (this.ticksAlertaRestantes > 0) {
            this.ticksAlertaRestantes--;
            if (this.ticksAlertaRestantes == 0) {
                this.alertaEvento = SillasLocasSyncPayload.ALERTA_NINGUNA;
            }
        }

        if (this.fase == SillasLocasSyncPayload.FASE_BAILE) {
            tickBaile(server, level);
        } else if (this.fase == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA) {
            tickAmague(server, level);
        } else if (this.fase == SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
            tickBuscarSilla(server, level);
        } else if (this.fase == SillasLocasSyncPayload.FASE_VEREDICTO) {
            tickVeredicto(server, level);
        } else if (this.fase == SillasLocasSyncPayload.FASE_CELEBRACION) {
            tickCelebracion(server, level);
        }
    }

    private void tickBaile(MinecraftServer server, ServerLevel level) {
        this.tiempoFaseRestanteTicks = Math.max(0, this.tiempoFaseRestanteTicks - 1);
        this.ticksRondaBaile++;

        int beatInterval = getBeatIntervalTicks();
        int patIdx = (this.rondaActual - 1) % BASS_PATTERNS.length;
        float[] bassLine = BASS_PATTERNS[patIdx];
        float[] melodyLine = MELODY_PATTERNS[patIdx];

        this.musicTickTimer++;
        if (this.musicTickTimer >= beatInterval) {
            this.musicTickTimer = 0;
            this.beatCounter++;
            int bIdx = this.beatCounter % bassLine.length;
            int mIdx = this.beatCounter % melodyLine.length;
            float pitchBoost = this.modificadorRonda == SillasLocasSyncPayload.MOD_HORA_LOCA ? 1.08F : 1.0F;
            enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_BASS.value(), 3.9F, Mth.clamp(bassLine[bIdx] * pitchBoost, 0.5F, 2.0F));
            if ((this.beatCounter & 1) == 0) {
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 4.3F, 0.96F);
            } else {
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_HAT.value(), 3.6F, 1.38F);
            }
            enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_HARP.value(), 3.5F, Mth.clamp(melodyLine[mIdx] * 0.75F * pitchBoost, 0.5F, 2.0F));
            if ((this.beatCounter % 2) == 0) {
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_CHIME.value(), 3.6F, Mth.clamp(melodyLine[mIdx] * pitchBoost, 0.5F, 2.0F));
            }
            if ((this.beatCounter % 4) == 0) {
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_BELL.value(), 3.7F, Mth.clamp(melodyLine[mIdx] * pitchBoost, 0.5F, 2.0F));
            }
        }

        boolean dropActivo = (this.amagueUsadoEnRonda || this.rondaActual < 3)
                && this.tiempoFaseRestanteTicks <= 16
                && this.tiempoFaseRestanteTicks > 0;
        if (dropActivo) {
            this.dropTickTimer++;
            if (this.dropTickTimer >= 2) {
                this.dropTickTimer = 0;
                float prog = (16 - this.tiempoFaseRestanteTicks) / 16.0F;
                float snarePitch = 0.95F + prog * 0.85F;
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_SNARE.value(), 4.0F, snarePitch);
                enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_HAT.value(), 3.6F, snarePitch + 0.1F);
            }
        }

        if (this.modificadorRonda == SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS) {
            double radStep = Math.toRadians(VEL_GIRO_SILLAS_DEG_PER_TICK);
            for (Silla s : this.sillas) {
                if (s.esUltimaDorada || s.orbitR <= 0.1D) {
                    continue;
                }
                s.orbitAngle += radStep;
                double ux = Math.cos(s.orbitAngle);
                double uz = Math.sin(s.orbitAngle);
                s.x = this.centerX + ux * s.orbitR;
                s.z = this.centerZ + uz * s.orbitR;
                s.yawDeg = (float) Math.toDegrees(Math.atan2(-ux, uz));
            }
        }

        boolean syncCampCambio = false;
        boolean hayLanzandoEnBaile = false;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || dj.eliminado) {
                continue;
            }
            if (dj.lanzandoEnBaile) {
                hayLanzandoEnBaile = true;
                if (tickCoheteJugadorBaile(server, level, sp, dj)) {
                    return;
                }
                continue;
            }
            repelerDelCentro(sp);
            if (tickGiroAngular(server, level, sp, dj)) {
                syncCampCambio = true;
            }
        }
        if (hayLanzandoEnBaile) {
            syncCampCambio = true;
        }

        if (this.modoUnJugador) {
            tickBotsBaile();
        }

        if (!this.amagueUsadoEnRonda && this.rondaActual >= 3 && this.tiempoFaseRestanteTicks <= 55 && this.tiempoFaseRestanteTicks >= 35) {
            if (this.random.nextInt(100) < 35) {
                this.amagueUsadoEnRonda = true;
                iniciarFaseAmague(server, level);
                return;
            }
            this.amagueUsadoEnRonda = true;
        }

        if (this.ticksRondaBaile % 20 == 0) {
            enviarHudBaile(server);
        }

        if (this.tiempoFaseRestanteTicks <= 0) {
            iniciarFaseBuscarSilla(server, level);
            return;
        }

        this.ticksDesdeSync++;
        int syncInt = (this.modificadorRonda == SillasLocasSyncPayload.MOD_SILLAS_GIRATORIAS || this.modoUnJugador)
                ? TICKS_SYNC_SOLO
                : TICKS_SYNC_MULTI;
        if (syncCampCambio || this.ticksDesdeSync >= syncInt) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level);
        }
    }

    private void repelerDelCentro(ServerPlayer sp) {
        double dx = sp.getX() - this.centerX;
        double dz = sp.getZ() - this.centerZ;
        double r = Math.hypot(dx, dz);
        if (r < this.danceRingMinR) {
            double nx = r < 1.0E-4D ? 1.0D : dx / r;
            double nz = r < 1.0E-4D ? 0.0D : dz / r;
            sp.setDeltaMovement(nx * 0.42D, Math.max(0.06D, sp.getDeltaMovement().y), nz * 0.42D);
            sp.needsSync = true;
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    private boolean tickGiroAngular(MinecraftServer server, ServerLevel level, ServerPlayer sp, DatosJugador dj) {
        double dx = sp.getX() - this.centerX;
        double dz = sp.getZ() - this.centerZ;
        double curAngleDeg = Math.toDegrees(Math.atan2(dz, dx));
        if (!dj.tienePolar) {
            dj.prevPolarAngleDeg = curAngleDeg;
            dj.tienePolar = true;
            return false;
        }
        double rawDelta = curAngleDeg - dj.prevPolarAngleDeg;
        while (rawDelta > 180.0D) {
            rawDelta -= 360.0D;
        }
        while (rawDelta < -180.0D) {
            rawDelta += 360.0D;
        }
        dj.prevPolarAngleDeg = curAngleDeg;
        if (Math.abs(rawDelta) > 45.0D) {
            rawDelta = 0.0D;
        }
        dj.angularSumDeg -= dj.deltaRing[dj.ringIdx];
        dj.deltaRing[dj.ringIdx] = rawDelta;
        dj.angularSumDeg += rawDelta;
        dj.ringIdx = (dj.ringIdx + 1) % VENTANA_ANGULAR_TICKS;
        if (dj.ringCount < VENTANA_ANGULAR_TICKS) {
            dj.ringCount++;
        }
        if (this.ticksRondaBaile < TICKS_GRACIA_RONDA) {
            return false;
        }

        int prevNivel = dj.campNivel;
        boolean prevRitmo = dj.enRitmo;
        boolean girando = dj.ringCount >= 18 && Math.abs(dj.angularSumDeg) >= MIN_ANGULO_GIRO_DEG;

        if (girando) {
            dj.campTicks = Math.max(0, dj.campTicks - 2);
            if (dj.sillaBloqueadaTicks > 0) {
                dj.sillaBloqueadaTicks--;
            }
            if (dj.sillaBloqueadaTicks > 0) {
                dj.campNivel = 2;
                dj.avisoCamp = true;
                dj.enRitmo = false;
            } else if (dj.campTicks >= CAMP_NIVEL_1_TICKS) {
                dj.campNivel = 1;
                dj.avisoCamp = true;
                dj.enRitmo = false;
            } else {
                dj.campNivel = 0;
                dj.avisoCamp = false;
                dj.enRitmo = (dj.campTicks == 0);
                if (prevNivel > 0) {
                    sp.sendOverlayMessage(Component.empty());
                }
            }
            return prevNivel != dj.campNivel || prevRitmo != dj.enRitmo;
        }

        dj.enRitmo = false;
        dj.campTicks++;

        if (dj.campTicks >= CAMP_NIVEL_3_TICKS) {
            lanzarDescalificacionEnBaile(server, level, sp, dj, dx, dz);
            return true;
        }

        if (dj.campTicks >= CAMP_NIVEL_2_TICKS) {
            boolean recienEntra = prevNivel < 2;
            dj.campNivel = 2;
            dj.avisoCamp = true;
            dj.sillaBloqueadaTicks = CANDADO_SILLA_TICKS;
            if (recienEntra || (dj.campTicks - CAMP_NIVEL_2_TICKS) % 24 == 0) {
                double r = Math.max(0.1D, Math.hypot(dx, dz));
                double oxDir = dx / r;
                double ozDir = dz / r;
                sp.setDeltaMovement(oxDir * 0.72D, 0.24D, ozDir * 0.72D);
                sp.needsSync = true;
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2, false, false, true));
                enviarSonidoPosicional(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), 4.2F, 0.52F);
                enviarSonidoPosicional(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, 3.8F, 0.58F);
                sp.sendOverlayMessage(Component.literal("§c¡Silla bloqueada por no bailar! (2.5s)"));
            }
            return prevNivel != 2;
        }

        if (dj.campTicks >= CAMP_NIVEL_1_TICKS) {
            boolean recienEntra = prevNivel < 1;
            dj.campNivel = 1;
            dj.avisoCamp = true;
            if (recienEntra) {
                enviarSonidoPosicional(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), 3.8F, 1.28F);
                enviarSonidoPosicional(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), 3.6F, 0.96F);
                sp.sendOverlayMessage(Component.literal("§e¡Sigue girando por la pista!"));
            }
            return prevNivel != 1;
        }

        return prevRitmo;
    }

    private void lanzarDescalificacionEnBaile(MinecraftServer server, ServerLevel level, ServerPlayer sp, DatosJugador dj, double dx, double dz) {
        dj.campNivel = 3;
        dj.avisoCamp = true;
        dj.lanzando = true;
        dj.lanzandoEnBaile = true;
        dj.exploto = false;
        dj.ticksLanzando = 0;
        sp.stopRiding();
        double r = Math.hypot(dx, dz);
        double oxDir = r > 0.2D ? dx / r : 1.0D;
        double ozDir = r > 0.2D ? dz / r : 0.0D;
        sp.setDeltaMovement(oxDir * VR_COHETE, VY_COHETE, ozDir * VR_COHETE);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        enviarSonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), 4.3F, 0.50F);
        enviarSonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 4.3F, 1.05F);
        sp.sendOverlayMessage(Component.empty());
        MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " salio volando por no bailar!");
        enviarSyncTodos(server, level);
    }

    private boolean tickCoheteJugadorBaile(MinecraftServer server, ServerLevel level, ServerPlayer sp, DatosJugador dj) {
        double expY = this.floorY + ALTURA_EXPLOSION_REL;
        dj.ticksLanzando++;
        if (!dj.exploto) {
            level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY(), sp.getZ(), 5, 0.15D, 0.2D, 0.15D, 0.02D);
            level.sendParticles(ParticleTypes.FIREWORK, sp.getX(), sp.getY(), sp.getZ(), 4, 0.18D, 0.2D, 0.18D, 0.05D);
            if (sp.getY() >= expY || dj.ticksLanzando >= 12) {
                dj.exploto = true;
                dj.lanzandoEnBaile = false;
                dj.lanzando = false;
                dj.campNivel = 0;
                dj.eliminado = true;
                dj.pinX = sp.getX();
                dj.pinY = Math.min(expY, Math.max(this.floorY + 6.5D, sp.getY()));
                dj.pinZ = sp.getZ();
                sp.setDeltaMovement(Vec3.ZERO);
                sp.needsSync = true;
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                sp.resetFallDistance();
                sp.setNoGravity(true);
                sp.removeEffect(MobEffects.SLOWNESS);
                sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 240, 0, false, false, false));
                level.sendParticles(ParticleTypes.FIREWORK, dj.pinX, dj.pinY, dj.pinZ, 36, 0.7D, 0.7D, 0.7D, 0.24D);
                level.sendParticles(ParticleTypes.CLOUD, dj.pinX, dj.pinY, dj.pinZ, 20, 0.6D, 0.6D, 0.6D, 0.12D);
                enviarSonidoPosicional(level, dj.pinX, dj.pinY, dj.pinZ, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 4.5F, 1.0F);
                if (this.modoUnJugador) {
                    this.derrotaSoloPendiente = true;
                    MomentoLugoServerManager.finalizarSinGanadores(server);
                    return true;
                }
                sp.setNoGravity(false);
                sp.removeAllEffects();
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                MomentoLugoServerManager.eliminarParticipante(server, sp, "no bailo alrededor de la pista");
                int vivosActivos = contarActivos(server);
                if (vivosActivos <= 1) {
                    this.ganadoresPendientes.clear();
                    for (ServerPlayer vivo : MomentoLugoServerManager.getParticipantesVivos(server)) {
                        DatosJugador dv = this.datosJugadores.get(vivo.getUUID());
                        if (dv == null || !dv.eliminado) {
                            this.ganadoresPendientes.add(vivo.getUUID());
                        }
                    }
                    this.empateTotal = false;
                    iniciarCelebracion(server, level);
                    return true;
                }
                if (this.sillas.size() >= vivosActivos) {
                    int nuevas = calcularCantidadSillas(vivosActivos);
                    this.ultimaSillaJugada = (nuevas == 1);
                    generarFormacionSillas(nuevas);
                    enviarHudBaile(server);
                    enviarSyncTodos(server, level);
                }
            }
        }
        return false;
    }

    private void tickBotsBaile() {
        for (BotDisco b : this.bots) {
            if (b.eliminado || b.sentado) {
                continue;
            }
            b.orbitAngle += b.orbitSpeed * (this.modificadorRonda == SillasLocasSyncPayload.MOD_HORA_LOCA ? 1.25D : 1.0D);
            double bounceR = b.orbitRadius + Math.sin(this.beatCounter * 0.8D + b.botId) * 0.35D;
            double nx = this.centerX + Math.cos(b.orbitAngle) * bounceR;
            double nz = this.centerZ + Math.sin(b.orbitAngle) * bounceR;
            double mx = nx - b.x;
            double mz = nz - b.z;
            b.x = nx;
            b.z = nz;
            b.y = this.floorY + Math.abs(Math.sin(this.ticksEnFase * 0.28D + b.botId)) * 0.18D;
            if (Math.hypot(mx, mz) > 1.0E-4D) {
                b.yawDeg = (float) Math.toDegrees(Math.atan2(-mx, mz));
            }
        }
    }

    private void iniciarFaseAmague(MinecraftServer server, ServerLevel level) {
        int duracion = TICKS_AMAGUE_MIN + this.random.nextInt(TICKS_AMAGUE_RANGE);
        this.fase = SillasLocasSyncPayload.FASE_AMAGUE_PAUSA;
        this.tiempoFaseTotalTicks = duracion;
        this.tiempoFaseRestanteTicks = duracion;
        this.ticksEnFase = 0;
        enviarSyncTodos(server, level);
    }

    private void tickAmague(MinecraftServer server, ServerLevel level) {
        this.tiempoFaseRestanteTicks = Math.max(0, this.tiempoFaseRestanteTicks - 1);
        this.ticksRondaBaile++;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj != null && !dj.eliminado) {
                repelerDelCentro(sp);
            }
        }
        if (this.tiempoFaseRestanteTicks <= 0) {
            iniciarFaseBaile(server, level, true);
        }
    }

    private void iniciarFaseBuscarSilla(MinecraftServer server, ServerLevel level) {
        int activosActuales = contarActivos(server);
        if (activosActuales <= 1) {
            this.ganadoresPendientes.clear();
            for (ServerPlayer vivo : MomentoLugoServerManager.getParticipantesVivos(server)) {
                DatosJugador dv = this.datosJugadores.get(vivo.getUUID());
                if (dv == null || !dv.eliminado) {
                    this.ganadoresPendientes.add(vivo.getUUID());
                }
            }
            this.empateTotal = false;
            iniciarCelebracion(server, level);
            return;
        }
        if (this.sillas.size() >= activosActuales) {
            int nuevas = calcularCantidadSillas(activosActuales);
            this.ultimaSillaJugada = (nuevas == 1);
            generarFormacionSillas(nuevas);
        }

        this.fase = SillasLocasSyncPayload.FASE_BUSCAR_SILLA;
        this.tiempoFaseTotalTicks = TICKS_BUSCAR_MAX;
        this.tiempoFaseRestanteTicks = TICKS_BUSCAR_MAX;
        this.ticksEnFase = 0;
        this.ticksDesdeSync = 0;

        for (Silla s : this.sillas) {
            s.desbloqueada = true;
            s.ocupada = false;
            s.ocupantePlayer = null;
            s.ocupanteBotId = -1;
            s.seatEntity = null;
        }

        if (this.modoUnJugador) {
            boolean finalRounds = this.rondaActual >= 4 || this.ultimaSillaJugada;
            for (BotDisco b : this.bots) {
                if (!b.eliminado) {
                    b.sentado = false;
                    b.targetChairId = -1;
                    b.reactionDelay = finalRounds
                            ? (6 + this.random.nextInt(9))
                            : (8 + this.random.nextInt(14));
                    b.stunTicks = 0;
                }
            }
        }

        activarAlerta(SillasLocasSyncPayload.ALERTA_NINGUNA, 0);
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj != null && !dj.eliminado) {
                if (dj.sillaBloqueadaTicks > 0) {
                    dj.campNivel = 2;
                    dj.avisoCamp = true;
                } else {
                    if (dj.avisoCamp) {
                        sp.sendOverlayMessage(Component.empty());
                    }
                    dj.campNivel = 0;
                    dj.avisoCamp = false;
                }
                dj.enRitmo = false;
            }
        }
        enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_CHIME.value(), 4.2F, 1.498F);
        enviarSonidoGlobal(level, SoundEvents.BELL_BLOCK, 4.3F, 1.20F);
        enviarSonidoGlobal(level, SoundEvents.EXPERIENCE_ORB_PICKUP, 3.8F, 1.65F);
        enviarHudBuscar(server);
        enviarSyncTodos(server, level);
    }

    private void enviarHudBuscar(MinecraftServer server) {
        int seg = (this.tiempoFaseRestanteTicks + 19) / 20;
        MomentoLugoServerManager.enviarHudPersonalizado(
                server,
                "Ronda " + this.rondaActual + " | Sillas libres: " + contarSillasLibres(),
                seg,
                this.tiempoFaseTotalTicks / 20,
                0x00F0FF
        );
    }

    private int contarSillasLibres() {
        int c = 0;
        for (Silla s : this.sillas) {
            if (s.desbloqueada && !s.ocupada) {
                c++;
            }
        }
        return c;
    }

    private void tickBuscarSilla(MinecraftServer server, ServerLevel level) {
        this.tiempoFaseRestanteTicks = Math.max(0, this.tiempoFaseRestanteTicks - 1);

        mantenerJugadoresSentados(server);

        boolean cambio = false;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj != null && !dj.eliminado && dj.sillaBloqueadaTicks > 0) {
                dj.sillaBloqueadaTicks--;
                if (dj.sillaBloqueadaTicks == 0) {
                    dj.campNivel = 0;
                    dj.avisoCamp = false;
                    sp.sendOverlayMessage(Component.empty());
                    cambio = true;
                }
            }
        }
        actualizarActionBarCercania(server);
        if (this.modoUnJugador) {
            if (tickEmpujeJugadorABots(server, level)) {
                cambio = true;
            }
            if (tickBotsBuscarSilla(level)) {
                cambio = true;
            }
        }

        if (contarSillasLibres() <= 0 || this.tiempoFaseRestanteTicks <= 0) {
            iniciarFaseVeredicto(server, level);
            return;
        }

        if (cambio || this.tiempoFaseRestanteTicks % 10 == 0) {
            enviarHudBuscar(server);
        }

        this.ticksDesdeSync++;
        int syncInt = this.modoUnJugador ? TICKS_SYNC_SOLO : TICKS_SYNC_MULTI;
        if (cambio || this.ticksDesdeSync >= syncInt) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level);
        }
    }

    private void mantenerJugadoresSentados(MinecraftServer server) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || !dj.sentado || dj.eliminado || dj.chairId < 0 || dj.chairId >= this.sillas.size()) {
                continue;
            }
            Silla s = this.sillas.get(dj.chairId);
            if (s.seatEntity != null && !s.seatEntity.isRemoved() && sp.getVehicle() != s.seatEntity) {
                sp.startRiding(s.seatEntity, true, false);
                sp.connection.send(new ClientboundSetPassengersPacket(s.seatEntity));
            }
        }
    }

    public void procesarSentarse(MinecraftServer server, ServerLevel level, ServerPlayer sp) {
        if (server == null || level == null || sp == null || this.fase != SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
            return;
        }
        if (!MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())) {
            return;
        }
        DatosJugador dj = this.datosJugadores.get(sp.getUUID());
        if (dj == null || dj.sentado || dj.eliminado) {
            return;
        }
        if (dj.sillaBloqueadaTicks > 0) {
            String seg = String.format(java.util.Locale.ROOT, "%.1f", dj.sillaBloqueadaTicks / 20.0D);
            enviarSonidoPosicional(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), 4.2F, 0.52F);
            level.sendParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 0.9D, sp.getZ(), 10, 0.25D, 0.25D, 0.25D, 0.04D);
            level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 0.9D, sp.getZ(), 6, 0.22D, 0.22D, 0.22D, 0.08D);
            sp.sendOverlayMessage(Component.literal("§c¡Silla bloqueada por no bailar! (" + seg + "s)"));
            return;
        }

        Vec3 look = sp.getLookAngle();
        double lLen = Math.hypot(look.x, look.z);
        double lx = lLen > 1.0E-4D ? look.x / lLen : 0.0D;
        double lz = lLen > 1.0E-4D ? look.z / lLen : 0.0D;

        Silla mejor = null;
        double mejorScore = Double.MAX_VALUE;
        for (Silla s : this.sillas) {
            if (!s.desbloqueada || s.ocupada) {
                continue;
            }
            double dx = s.x - sp.getX();
            double dz = s.z - sp.getZ();
            double dist = Math.hypot(dx, dz);
            if (dist > DIST_SENTARSE) {
                continue;
            }
            double dot = dist > 0.05D ? (dx * lx + dz * lz) / dist : 1.0D;
            double score = dist - dot * 0.80D;
            if (score < mejorScore) {
                mejorScore = score;
                mejor = s;
            }
        }
        if (mejor == null) {
            return;
        }

        double yawRad = Math.toRadians(mejor.yawDeg);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        ArmorStand seat = new ArmorStand(level, mejor.x + fwdX * 0.12D, this.floorY + 0.44D, mejor.z + fwdZ * 0.12D);
        seat.setInvisible(true);
        seat.setNoBasePlate(true);
        seat.setNoGravity(true);
        seat.setSilent(true);
        seat.setPermanentlyInvulnerable(true);
        byte flags = seat.getEntityData().get(ArmorStand.DATA_CLIENT_FLAGS);
        seat.getEntityData().set(ArmorStand.DATA_CLIENT_FLAGS, (byte) (flags | ArmorStand.CLIENT_FLAG_MARKER | ArmorStand.CLIENT_FLAG_NO_BASEPLATE));
        seat.refreshDimensions();
        seat.setYRot(mejor.yawDeg);
        seat.addTag(SEAT_TAG);
        level.addFreshEntity(seat);
        this.asientosActivos.add(seat);

        mejor.ocupada = true;
        mejor.ocupantePlayer = sp.getUUID();
        mejor.seatEntity = seat;
        dj.sentado = true;
        dj.chairId = mejor.chairId;
        if (dj.promptVisible) {
            dj.promptVisible = false;
            sp.sendOverlayMessage(Component.empty());
        }

        sp.setDeltaMovement(Vec3.ZERO);
        sp.resetFallDistance();
        sp.setYRot(mejor.yawDeg);
        sp.setYHeadRot(mejor.yawDeg);
        sp.startRiding(seat, true, false);
        ClientboundSetPassengersPacket pkt = new ClientboundSetPassengersPacket(seat);
        for (ServerPlayer viewer : level.players()) {
            viewer.connection.send(pkt);
        }

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mejor.x, this.floorY + 1.0D, mejor.z, 12, 0.35D, 0.35D, 0.35D, 0.04D);
        level.sendParticles(ParticleTypes.FIREWORK, mejor.x, this.floorY + 1.15D, mejor.z, 10, 0.3D, 0.4D, 0.3D, 0.10D);
        enviarSonidoPosicional(level, mejor.x, this.floorY + 1.0D, mejor.z, SoundEvents.EXPERIENCE_ORB_PICKUP, 4.0F, 1.35F);
        enviarSonidoPosicional(level, mejor.x, this.floorY + 1.0D, mejor.z, SoundEvents.NOTE_BLOCK_CHIME.value(), 4.2F, 1.65F);

        if (contarSillasLibres() <= 0) {
            iniciarFaseVeredicto(server, level);
        } else {
            enviarHudBuscar(server);
            enviarSyncTodos(server, level);
        }
    }

    private boolean tickEmpujeJugadorABots(MinecraftServer server, ServerLevel level) {
        boolean empujo = false;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || dj.sentado || dj.eliminado) {
                continue;
            }
            boolean nowSwinging = sp.isSwinging();
            boolean trigger = nowSwinging && !dj.prevSwinging;
            dj.prevSwinging = nowSwinging;
            if (!trigger || this.pushCooldown.containsKey(sp.getUUID())) {
                continue;
            }
            Vec3 look = sp.getLookAngle();
            double lLen = Math.hypot(look.x, look.z);
            if (lLen < 1.0E-4D) {
                continue;
            }
            double lx = look.x / lLen;
            double lz = look.z / lLen;
            BotDisco mejor = null;
            double mejorDist = 3.4D;
            for (BotDisco b : this.bots) {
                if (b.eliminado || b.sentado) {
                    continue;
                }
                double dx = b.x - sp.getX();
                double dz = b.z - sp.getZ();
                double dist = Math.hypot(dx, dz);
                if (dist > mejorDist || dist < 0.05D) {
                    continue;
                }
                if ((dx * lx + dz * lz) / dist >= 0.45D) {
                    mejorDist = dist;
                    mejor = b;
                }
            }
            if (mejor != null) {
                this.pushCooldown.put(sp.getUUID(), TICKS_COOLDOWN_EMPUJE);
                double dx = mejor.x - sp.getX();
                double dz = mejor.z - sp.getZ();
                double dist = Math.max(0.05D, Math.hypot(dx, dz));
                mejor.vx = (dx / dist) * EMPUJE_HORIZ * 1.25D;
                mejor.vy = EMPUJE_VERT;
                mejor.vz = (dz / dist) * EMPUJE_HORIZ * 1.25D;
                mejor.stunTicks = 18;
                emitirEfectoEmpuje(level, mejor.x, mejor.y + 0.9D, mejor.z);
                empujo = true;
            }
        }
        return empujo;
    }

    private boolean tickBotsBuscarSilla(ServerLevel level) {
        boolean cambio = false;
        for (BotDisco b : this.bots) {
            if (b.eliminado || b.sentado) {
                continue;
            }
            if (b.stunTicks > 0) {
                b.stunTicks--;
                b.x += b.vx;
                b.z += b.vz;
                b.y += b.vy;
                b.vy -= 0.06D;
                if (b.y <= this.floorY) {
                    b.y = this.floorY;
                    b.vy = 0.0D;
                }
                b.vx *= 0.80D;
                b.vz *= 0.80D;
                double distC = Math.hypot(b.x - this.centerX, b.z - this.centerZ);
                if (distC > this.arenaRadius - 1.0D) {
                    double k = (this.arenaRadius - 1.0D) / distC;
                    b.x = this.centerX + (b.x - this.centerX) * k;
                    b.z = this.centerZ + (b.z - this.centerZ) * k;
                }
                continue;
            }
            if (b.reactionDelay > 0) {
                b.reactionDelay--;
                continue;
            }
            Silla target = (b.targetChairId >= 0 && b.targetChairId < this.sillas.size()) ? this.sillas.get(b.targetChairId) : null;
            if (target == null || !target.desbloqueada || target.ocupada) {
                double bestD = Double.MAX_VALUE;
                Silla bestS = null;
                for (Silla s : this.sillas) {
                    if (!s.desbloqueada || s.ocupada) {
                        continue;
                    }
                    double d = Math.hypot(s.x - b.x, s.z - b.z);
                    if (d < bestD) {
                        bestD = d;
                        bestS = s;
                    }
                }
                target = bestS;
                b.targetChairId = target != null ? target.chairId : -1;
            }
            if (target == null) {
                continue;
            }
            double dx = target.x - b.x;
            double dz = target.z - b.z;
            double dist = Math.hypot(dx, dz);
            if (dist < 1.05D) {
                double yawRad = Math.toRadians(target.yawDeg);
                double fwdX = -Math.sin(yawRad);
                double fwdZ = Math.cos(yawRad);
                target.ocupada = true;
                target.ocupanteBotId = b.botId;
                b.sentado = true;
                b.x = target.x + fwdX * 0.12D;
                b.y = this.floorY;
                b.z = target.z + fwdZ * 0.12D;
                b.yawDeg = target.yawDeg;
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.x, this.floorY + 1.0D, target.z, 8, 0.25D, 0.25D, 0.25D, 0.03D);
                enviarSonidoPosicional(level, target.x, this.floorY + 1.0D, target.z, SoundEvents.NOTE_BLOCK_CHIME.value(), 3.6F, 1.45F);
                cambio = true;
            } else {
                double dirX = dx / Math.max(1.0E-4D, dist);
                double dirZ = dz / Math.max(1.0E-4D, dist);
                for (Silla s : this.sillas) {
                    if (!s.ocupada || s.chairId == target.chairId) {
                        continue;
                    }
                    double rx = b.x - s.x;
                    double rz = b.z - s.z;
                    double rd = Math.hypot(rx, rz);
                    if (rd < 1.35D && rd > 1.0E-4D) {
                        double weight = (1.35D - rd) / 1.35D * 1.6D;
                        dirX += (rx / rd) * weight;
                        dirZ += (rz / rd) * weight;
                    }
                }
                double dLen = Math.hypot(dirX, dirZ);
                if (dLen > 1.0E-4D) {
                    dirX /= dLen;
                    dirZ /= dLen;
                }
                double step = Math.min(dist, b.moveSpeed);
                b.x += dirX * step;
                b.z += dirZ * step;
                b.y = this.floorY;
                b.yawDeg = (float) Math.toDegrees(Math.atan2(-dirX, dirZ));
            }
        }
        return cambio;
    }

    private void iniciarFaseVeredicto(MinecraftServer server, ServerLevel level) {
        this.fase = SillasLocasSyncPayload.FASE_VEREDICTO;
        this.tiempoFaseTotalTicks = TICKS_VEREDICTO_TOTAL;
        this.tiempoFaseRestanteTicks = TICKS_VEREDICTO_TOTAL;
        this.ticksEnFase = 0;
        this.lanzamientoDisparado = false;
        this.eliminadosEnRonda.clear();

        activarAlerta(SillasLocasSyncPayload.ALERTA_NINGUNA, 0);
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj != null && dj.promptVisible) {
                dj.promptVisible = false;
                sp.sendOverlayMessage(Component.empty());
            }
        }
        enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_BASS.value(), 4.3F, 0.62F);
        enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 4.1F, 0.50F);
        MomentoLugoServerManager.enviarHudPersonalizado(server, "Ronda " + this.rondaActual + " | Veredicto", 3, 3, 0xFF3B30);
        enviarSyncTodos(server, level);
    }

    private void tickVeredicto(MinecraftServer server, ServerLevel level) {
        this.tiempoFaseRestanteTicks = Math.max(0, this.tiempoFaseRestanteTicks - 1);
        mantenerJugadoresSentados(server);

        if (this.ticksEnFase == 6) {
            enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_BASS.value(), 4.1F, 0.52F);
        }

        if (!this.lanzamientoDisparado && this.ticksEnFase >= TICKS_VEREDICTO_FOCO) {
            this.lanzamientoDisparado = true;
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                DatosJugador dj = this.datosJugadores.get(sp.getUUID());
                if (dj == null || dj.sentado || dj.eliminado) {
                    continue;
                }
                dj.lanzando = true;
                dj.ticksLanzando = 0;
                this.eliminadosEnRonda.add(sp.getUUID());
                sp.stopRiding();
                double dx = sp.getX() - this.centerX;
                double dz = sp.getZ() - this.centerZ;
                double r = Math.hypot(dx, dz);
                double oxDir = r > 0.2D ? dx / r : 1.0D;
                double ozDir = r > 0.2D ? dz / r : 0.0D;
                sp.setDeltaMovement(oxDir * VR_COHETE, VY_COHETE, ozDir * VR_COHETE);
                sp.needsSync = true;
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                enviarSonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 4.2F, 1.05F);
            }
            if (this.modoUnJugador) {
                for (BotDisco b : this.bots) {
                    if (!b.eliminado && !b.sentado) {
                        b.lanzando = true;
                        b.ticksLanzando = 0;
                        double dx = b.x - this.centerX;
                        double dz = b.z - this.centerZ;
                        double r = Math.hypot(dx, dz);
                        double oxDir = r > 0.2D ? dx / r : 1.0D;
                        double ozDir = r > 0.2D ? dz / r : 0.0D;
                        b.vx = oxDir * VR_COHETE;
                        b.vz = ozDir * VR_COHETE;
                        b.vy = 1.08D;
                        enviarSonidoPosicional(level, b.x, b.y, b.z, SoundEvents.FIREWORK_ROCKET_LAUNCH, 3.8F, 1.10F);
                    }
                }
            }
            enviarSyncTodos(server, level);
        }

        if (this.lanzamientoDisparado) {
            double expY = this.floorY + ALTURA_EXPLOSION_REL;
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                DatosJugador dj = this.datosJugadores.get(sp.getUUID());
                if (dj == null || !dj.lanzando || dj.eliminado) {
                    continue;
                }
                dj.ticksLanzando++;
                if (!dj.exploto) {
                    level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY(), sp.getZ(), 5, 0.15D, 0.2D, 0.15D, 0.02D);
                    level.sendParticles(ParticleTypes.FIREWORK, sp.getX(), sp.getY(), sp.getZ(), 4, 0.18D, 0.2D, 0.18D, 0.05D);
                    if (sp.getY() >= expY || dj.ticksLanzando >= 12) {
                        dj.exploto = true;
                        dj.pinX = sp.getX();
                        dj.pinY = Math.min(expY, Math.max(this.floorY + 6.5D, sp.getY()));
                        dj.pinZ = sp.getZ();
                        sp.setDeltaMovement(Vec3.ZERO);
                        sp.needsSync = true;
                        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                        sp.resetFallDistance();
                        sp.setNoGravity(true);
                        sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 240, 0, false, false, false));
                        level.sendParticles(ParticleTypes.FIREWORK, dj.pinX, dj.pinY, dj.pinZ, 36, 0.7D, 0.7D, 0.7D, 0.24D);
                        level.sendParticles(ParticleTypes.CLOUD, dj.pinX, dj.pinY, dj.pinZ, 20, 0.6D, 0.6D, 0.6D, 0.12D);
                        enviarSonidoPosicional(level, dj.pinX, dj.pinY, dj.pinZ, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 4.5F, 1.0F);
                        MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " se quedo sin silla y salio volando!");
                        if (this.modoUnJugador) {
                            dj.eliminado = true;
                            this.derrotaSoloPendiente = true;
                        } else {
                            dj.eliminado = true;
                            sp.setNoGravity(false);
                            sp.removeAllEffects();
                            sp.setDeltaMovement(Vec3.ZERO);
                            sp.resetFallDistance();
                            MomentoLugoServerManager.eliminarParticipante(server, sp, "se quedo sin silla");
                        }
                    }
                }
            }

            if (this.modoUnJugador) {
                for (BotDisco b : this.bots) {
                    if (b.eliminado || !b.lanzando) {
                        continue;
                    }
                    b.ticksLanzando++;
                    b.x += b.vx;
                    b.z += b.vz;
                    b.y += b.vy;
                    level.sendParticles(ParticleTypes.FLAME, b.x, b.y, b.z, 4, 0.12D, 0.15D, 0.12D, 0.02D);
                    level.sendParticles(ParticleTypes.FIREWORK, b.x, b.y, b.z, 3, 0.15D, 0.15D, 0.15D, 0.04D);
                    if (b.y >= expY || b.ticksLanzando >= 12) {
                        b.eliminado = true;
                        b.lanzando = false;
                        level.sendParticles(ParticleTypes.FIREWORK, b.x, Math.min(expY, b.y), b.z, 30, 0.65D, 0.65D, 0.65D, 0.22D);
                        level.sendParticles(ParticleTypes.CLOUD, b.x, Math.min(expY, b.y), b.z, 16, 0.5D, 0.5D, 0.5D, 0.10D);
                        enviarSonidoPosicional(level, b.x, Math.min(expY, b.y), b.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 4.2F, 1.08F);
                        MomentoLugoServerManager.broadcast(server, "§7[Sillas Locas] Bot #" + b.botId + " salio volando en cohete.");
                    }
                }
            }
        }

        if (this.tiempoFaseRestanteTicks <= 0) {
            concluirRonda(server, level);
            return;
        }

        this.ticksDesdeSync++;
        if (this.ticksDesdeSync >= (this.modoUnJugador ? TICKS_SYNC_SOLO : TICKS_SYNC_MULTI)) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level);
        }
    }

    private void concluirRonda(MinecraftServer server, ServerLevel level) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.stopRiding();
            sp.removeEffect(MobEffects.SLOWNESS);
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj != null) {
                dj.sentado = false;
                dj.chairId = -1;
            }
        }
        limpiarAsientos(level);
        enviarSyncTodos(server, level);

        if (this.modoUnJugador) {
            if (this.derrotaSoloPendiente) {
                MomentoLugoServerManager.broadcast(server, "§e[Sillas Locas] Te quedaste sin silla en la Ronda " + this.rondaActual + ".");
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            int botsVivos = 0;
            for (BotDisco b : this.bots) {
                if (!b.eliminado) {
                    botsVivos++;
                }
            }
            if (this.ultimaSillaJugada || botsVivos == 0) {
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                this.empateTotal = false;
                MomentoLugoServerManager.broadcast(server, "§6[Sillas Locas] ¡Ganaste la Ultima Silla Dorada!");
                iniciarCelebracion(server, level);
                return;
            }
        } else {
            List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (vivos.isEmpty()) {
                this.ganadoresPendientes.clear();
                this.ganadoresPendientes.addAll(this.eliminadosEnRonda);
                this.empateTotal = !this.ganadoresPendientes.isEmpty();
                iniciarCelebracion(server, level);
                return;
            }
            if (this.ultimaSillaJugada || vivos.size() <= this.cupoGanadores || vivos.size() <= 1) {
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : vivos) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                this.empateTotal = false;
                iniciarCelebracion(server, level);
                return;
            }
        }

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int botsVivos = 0;
        if (this.modoUnJugador) {
            for (BotDisco b : this.bots) {
                if (!b.eliminado) {
                    botsVivos++;
                }
            }
        }
        int totalTodos = Math.max(1, vivos.size() + botsVivos);
        double spawnR = this.danceRingMinR + 2.2D;
        for (int i = 0; i < vivos.size(); i++) {
            ServerPlayer sp = vivos.get(i);
            double ang = (Math.PI * 2.0D * i) / totalTodos;
            double sx = this.centerX + Math.cos(ang) * spawnR;
            double sz = this.centerZ + Math.sin(ang) * spawnR;
            float yaw = (float) Math.toDegrees(Math.atan2(Math.cos(ang), -Math.sin(ang)));
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.teleportTo(level, sx, this.floorY, sz, Set.of(), yaw, 0.0F, true);
        }

        if (this.modoUnJugador) {
            int idx = vivos.size();
            for (BotDisco b : this.bots) {
                if (b.eliminado) {
                    continue;
                }
                double ang = (Math.PI * 2.0D * idx) / totalTodos;
                b.orbitAngle = ang;
                b.x = this.centerX + Math.cos(ang) * b.orbitRadius;
                b.y = this.floorY;
                b.z = this.centerZ + Math.sin(ang) * b.orbitRadius;
                b.sentado = false;
                b.targetChairId = -1;
                b.lanzando = false;
                idx++;
            }
        }

        this.rondaActual++;
        iniciarFaseBaile(server, level, false);
    }

    private void iniciarCelebracion(MinecraftServer server, ServerLevel level) {
        this.fase = SillasLocasSyncPayload.FASE_CELEBRACION;
        this.tiempoFaseTotalTicks = TICKS_CELEBRACION;
        this.tiempoFaseRestanteTicks = TICKS_CELEBRACION;
        this.ticksEnFase = 0;
        LugoJuiceHelper.efectoVictoria(level, this.centerX, this.floorY + 1.0D, this.centerZ);
        enviarSonidoGlobal(level, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 4.5F, 1.05F);
        enviarSonidoGlobal(level, SoundEvents.FIREWORK_ROCKET_TWINKLE, 4.5F, 1.15F);
        enviarSyncTodos(server, level);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        this.tiempoFaseRestanteTicks = Math.max(0, this.tiempoFaseRestanteTicks - 1);
        if (this.ticksEnFase % 10 == 0) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 3.0D + this.random.nextDouble() * (this.arenaRadius - 3.0D);
            level.sendParticles(
                    ParticleTypes.FIREWORK,
                    this.centerX + Math.cos(ang) * r,
                    this.floorY + 7.5D,
                    this.centerZ + Math.sin(ang) * r,
                    16, 0.4D, 0.4D, 0.4D, 0.16D
            );
        }
        if (this.tiempoFaseRestanteTicks <= 0) {
            if (!this.ganadoresPendientes.isEmpty()) {
                MomentoLugoServerManager.finalizarConGanadores(server, this.ganadoresPendientes, !this.empateTotal);
            } else {
                MomentoLugoServerManager.finalizarSinGanadores(server);
            }
        }
    }

    @Override
    public void alGolpearParticipante(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer atacante, ServerPlayer victima) {
        if (this.fase != SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
            return;
        }
        if (this.pushCooldown.containsKey(atacante.getUUID())) {
            return;
        }
        DatosJugador da = this.datosJugadores.get(atacante.getUUID());
        DatosJugador dv = this.datosJugadores.get(victima.getUUID());
        if ((da != null && (da.sentado || da.eliminado)) || (dv != null && (dv.sentado || dv.eliminado))) {
            return;
        }
        double dx = victima.getX() - atacante.getX();
        double dz = victima.getZ() - atacante.getZ();
        double dist = Math.hypot(dx, dz);
        if (dist < 1.0E-4D) {
            Vec3 look = atacante.getLookAngle();
            dx = look.x;
            dz = look.z;
            dist = Math.max(1.0E-4D, Math.hypot(dx, dz));
        }
        victima.setDeltaMovement((dx / dist) * EMPUJE_HORIZ, EMPUJE_VERT, (dz / dist) * EMPUJE_HORIZ);
        victima.needsSync = true;
        victima.connection.send(new ClientboundSetEntityMotionPacket(victima));
        this.pushCooldown.put(atacante.getUUID(), TICKS_COOLDOWN_EMPUJE);
        emitirEfectoEmpuje(level, victima.getX(), victima.getY() + 0.9D, victima.getZ());
    }

    @Override
    public void alInteractuarBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
        if (this.fase == SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
            procesarSentarse(server, level, player);
        }
    }

    private void actualizarActionBarCercania(MinecraftServer server) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || dj.eliminado) {
                continue;
            }
            if (dj.sentado) {
                if (dj.promptVisible) {
                    dj.promptVisible = false;
                    sp.sendOverlayMessage(Component.empty());
                }
                continue;
            }
            if (dj.sillaBloqueadaTicks > 0) {
                if (dj.sillaBloqueadaTicks % 4 == 0 || !dj.promptVisible) {
                    dj.promptVisible = true;
                    String seg = String.format(java.util.Locale.ROOT, "%.1f", dj.sillaBloqueadaTicks / 20.0D);
                    sp.sendOverlayMessage(Component.literal("§c¡Silla bloqueada por no bailar! (" + seg + "s)"));
                }
                continue;
            }
            boolean cerca = false;
            for (Silla s : this.sillas) {
                if (s.desbloqueada && !s.ocupada && Math.hypot(s.x - sp.getX(), s.z - sp.getZ()) <= DIST_SENTARSE) {
                    cerca = true;
                    break;
                }
            }
            if (cerca) {
                if (!dj.promptVisible || this.ticksEnFase % 8 == 0) {
                    dj.promptVisible = true;
                    sp.sendOverlayMessage(Component.literal("§b[CLIC DER.] §fSentarse"));
                }
            } else if (dj.promptVisible) {
                dj.promptVisible = false;
                sp.sendOverlayMessage(Component.empty());
            }
        }
    }

    private void emitirEfectoEmpuje(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.CLOUD, x, y, z, 10, 0.25D, 0.2D, 0.25D, 0.08D);
        enviarSonidoPosicional(level, x, y, z, SoundEvents.WIND_CHARGE_BURST.value(), 3.8F, 1.25F);
        enviarSonidoPosicional(level, x, y, z, SoundEvents.SLIME_JUMP, 3.6F, 1.20F);
    }

    private void decrementarCooldownEmpuje() {
        if (this.pushCooldown.isEmpty()) {
            return;
        }
        this.pushCooldown.entrySet().removeIf(entry -> {
            int next = entry.getValue() - 1;
            if (next <= 0) {
                return true;
            }
            entry.setValue(next);
            return false;
        });
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level) {
        String dimId = level.dimension().identifier().toString();
        List<SillasLocasSyncPayload.SillaEstado> sList = new ArrayList<>(this.sillas.size());
        for (Silla s : this.sillas) {
            sList.add(new SillasLocasSyncPayload.SillaEstado(
                    s.chairId, s.x, s.z, s.yawDeg, s.desbloqueada, s.ocupada, s.esUltimaDorada, s.colorRgb
            ));
        }

        List<SillasLocasSyncPayload.EliminadoEstado> eList = new ArrayList<>();
        if (this.fase == SillasLocasSyncPayload.FASE_VEREDICTO) {
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                DatosJugador dj = this.datosJugadores.get(sp.getUUID());
                if (dj != null && !dj.sentado && !dj.eliminado) {
                    eList.add(new SillasLocasSyncPayload.EliminadoEstado(sp.getUUID(), sp.getX(), sp.getY(), sp.getZ()));
                }
            }
        }

        List<SillasLocasSyncPayload.PenalizadoEstado> penList = new ArrayList<>();
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dj = this.datosJugadores.get(sp.getUUID());
            if (dj == null || dj.eliminado) {
                continue;
            }
            if (dj.lanzandoEnBaile) {
                penList.add(new SillasLocasSyncPayload.PenalizadoEstado(sp.getUUID(), 3, sp.getX(), sp.getY(), sp.getZ()));
            } else if (this.fase == SillasLocasSyncPayload.FASE_BUSCAR_SILLA && dj.sillaBloqueadaTicks > 0) {
                penList.add(new SillasLocasSyncPayload.PenalizadoEstado(sp.getUUID(), 2, sp.getX(), sp.getY(), sp.getZ()));
            } else if ((this.fase == SillasLocasSyncPayload.FASE_BAILE || this.fase == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA) && dj.campNivel > 0) {
                penList.add(new SillasLocasSyncPayload.PenalizadoEstado(sp.getUUID(), dj.campNivel, sp.getX(), sp.getY(), sp.getZ()));
            }
        }

        List<SillasLocasSyncPayload.BotDiscoEstado> bList;
        if (this.modoUnJugador) {
            bList = new ArrayList<>(this.bots.size());
            for (BotDisco b : this.bots) {
                bList.add(new SillasLocasSyncPayload.BotDiscoEstado(
                        b.botId, b.x, b.y, b.z, b.yawDeg, b.colorRgb, b.sentado, b.eliminado, b.lanzando
                ));
            }
        } else {
            bList = List.of();
        }

        int libres = contarSillasLibres();
        int totales = this.sillas.size();

        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.estaEnMomentoLugo(viewer.getUUID())) {
                continue;
            }
            DatosJugador dj = this.datosJugadores.get(viewer.getUUID());
            boolean sentado = dj != null && dj.sentado;
            boolean eliminado = dj != null && dj.eliminado;
            int alertaViewer = SillasLocasSyncPayload.ALERTA_NINGUNA;

            int estadoRitmo = SillasLocasSyncPayload.RITMO_NORMAL;
            if (dj != null) {
                if (dj.sillaBloqueadaTicks > 0) {
                    estadoRitmo = SillasLocasSyncPayload.RITMO_CANDADO;
                } else if (this.fase == SillasLocasSyncPayload.FASE_BAILE) {
                    if (dj.avisoCamp) {
                        estadoRitmo = SillasLocasSyncPayload.RITMO_AVISO_CAMP;
                    } else if (dj.enRitmo) {
                        estadoRitmo = SillasLocasSyncPayload.RITMO_ACTIVO;
                    }
                }
            }

            ServerPlayNetworking.send(viewer, new SillasLocasSyncPayload(
                    true, dimId,
                    this.centerX, this.floorY, this.centerZ,
                    this.arenaRadius, this.danceRingMinR,
                    this.rondaActual, this.fase,
                    libres, totales,
                    this.tiempoFaseRestanteTicks, Math.max(1, this.tiempoFaseTotalTicks),
                    this.beatCounter, alertaViewer, this.modificadorRonda, estadoRitmo,
                    sentado, eliminado,
                    sList, eList, penList, bList
            ));
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        player.stopRiding();
        player.setNoGravity(false);
        player.setDeltaMovement(Vec3.ZERO);
        player.clearFire();
        player.removeEffect(MobEffects.SLOWNESS);
        player.removeAllEffects();
        player.resetFallDistance();
        player.sendOverlayMessage(Component.empty());
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.stopRiding();
            sp.setNoGravity(false);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.clearFire();
            sp.removeEffect(MobEffects.SLOWNESS);
            sp.removeAllEffects();
            sp.resetFallDistance();
            sp.sendOverlayMessage(Component.empty());
            ServerPlayNetworking.send(sp, SillasLocasSyncPayload.inactivo());
        }
        limpiarAsientos(level);
        this.sillas.clear();
        this.datosJugadores.clear();
        this.pushCooldown.clear();
        this.bots.clear();
        this.eliminadosEnRonda.clear();
        this.ganadoresPendientes.clear();
        this.fase = SillasLocasSyncPayload.FASE_INACTIVO;
    }
}
