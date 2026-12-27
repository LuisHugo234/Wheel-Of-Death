package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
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
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ChoqueEsferasMinijuego implements MinijuegoLugo {

    private static final int TICKS_RESPIRO_INICIAL = 14;
    private static final int TICKS_CELEBRACION = 56;
    private static final int TICKS_TURBO_COOLDOWN_NORMAL = 70;
    private static final int TICKS_TURBO_COOLDOWN_SUBITA = 44;
    private static final int TICKS_EMBISTE_DURACION = 12;
    private static final int TICKS_SQUASH_CHOQUE = 8;
    private static final int TICKS_COOLDOWN_PAR = 6;
    private static final int TICKS_AVISO_ENCOGIMIENTO = 70;
    private static final int TICKS_PAUSA_ELIMINACION = 20;
    private static final int TICKS_BOT_ARRANQUE_SUAVE = 28;
    private static final int TICKS_VICTORIA_SOLO = 1300;
    private static final int TICKS_SYNC_SOLO = 4;
    private static final int TICKS_SYNC_MULTI = 10;
    private static final int[] TICKS_DISPARO_ENCOGIMIENTO = {360, 720, 1080};
    private static final double[] STAGE_IMPULSE_MULT = {0.84D, 0.96D, 1.10D, 1.28D};

    private static final double DIST_CHOQUE_XZ = 1.55D;
    private static final double DIST_CHOQUE_Y = 1.60D;
    private static final double VEL_TURBO = 0.98D;
    private static final double VY_TURBO = 0.12D;
    private static final Identifier SPEED_MODIFIER_ID = Ruleta_Hardcore.id("choque_esferas_speed");
    private static final AttributeModifier SPEED_MODIFIER = new AttributeModifier(SPEED_MODIFIER_ID, 0.025D, AttributeModifier.Operation.ADD_VALUE);

    public static void aplicarModificadorVelocidad(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        AttributeInstance attr = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) {
            attr.addOrUpdateTransientModifier(SPEED_MODIFIER);
        }
    }

    public static void quitarModificadorVelocidad(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        AttributeInstance attr = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) {
            attr.removeModifier(SPEED_MODIFIER_ID);
        }
    }

    private void enviarSonidoConVolumen(
            ServerLevel level, double x, double y, double z,
            SoundEvent sound, float volume, float pitch,
            UUID omitirA, UUID omitirB
    ) {
        if (level == null || sound == null) {
            return;
        }
        float effVol = Math.max(4.0F, volume);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            UUID id = viewer.getUUID();
            if ((omitirA != null && omitirA.equals(id)) || (omitirB != null && omitirB.equals(id))) {
                continue;
            }
            viewer.connection.send(new ClientboundSoundPacket(
                    holder,
                    SoundSource.MASTER,
                    x, y, z,
                    effVol,
                    Mth.clamp(pitch, 0.5F, 2.0F),
                    level.getRandom().nextLong()
            ));
        }
    }

    private static final int[] PALETA_COLORES = {
            0x00E5FF, 0xFF3344, 0xFFE01B, 0x33FF66, 0xFF33CC,
            0xFF8800, 0x3388FF, 0xAA44FF, 0xFF5588, 0x00FFCC,
            0xCCFF00, 0xFF6644, 0x66AAFF, 0xFFCC33, 0xEE44FF,
            0x22DD88, 0xFF4466, 0x44EEFF, 0xFF9933, 0x99FF55
    };

    private static final int[] COLORES_BOTS = {0xFF3344, 0xFFE01B, 0xFF33CC};

    private record BloqueAnillo(BlockPos pos, BlockState original, boolean superficie) {
    }

    private static final class DatosJugador {
        final int slotIndex;
        final int colorRgb;
        double prevX;
        double prevZ;
        double vx;
        double vz;
        boolean tienePrev;
        int turboCooldown;
        int embisteTicks;
        double embisteVx;
        double embisteVz;
        int squashTicks;
        int golpeRecienteId;
        boolean cayendo;
        int ticksPostSplash;
        double splashX;
        double splashY;
        double splashZ;
        double pinY;
        boolean eliminado;
        double spawnX;
        double spawnZ;
        boolean tieneSpawn;

        DatosJugador(int slotIndex, int colorRgb) {
            this.slotIndex = slotIndex;
            this.colorRgb = colorRgb;
        }
    }

    private static final class BotEsfera {
        final int botId;
        final int colorRgb;
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        boolean onGround = true;
        int embisteTicks;
        int telegraphTicks;
        int turboCooldown;
        int squashTicks;
        double dirDashX;
        double dirDashZ;
        double flankSign;
        boolean cayendo;
        boolean eliminado;

        BotEsfera(int botId, int colorRgb, double x, double y, double z, double flankSign, int initialCooldown) {
            this.botId = botId;
            this.colorRgb = colorRgb;
            this.x = x;
            this.y = y;
            this.z = z;
            this.flankSign = flankSign;
            this.turboCooldown = initialCooldown;
        }
    }

    private final RandomSource random = RandomSource.create();
    private final List<List<BloqueAnillo>> anillosBloques = new ArrayList<>(3);
    private final Map<UUID, DatosJugador> datos = new LinkedHashMap<>();
    private final List<BotEsfera> bots = new ArrayList<>();
    private final Map<Long, Integer> cooldownPares = new HashMap<>();
    private final Set<UUID> yaEliminados = new HashSet<>();
    private final List<UUID> caidosEsteTick = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();

    private int totalSlots = 1;
    private int[] radiosEtapa = {12, 9, 7, 5};
    private int radioInicial = 12;
    private int radioFinal = 5;
    private int radioActual = 12;

    private int ox;
    private int oz;
    private int baseY;
    private double centerX;
    private double floorY;
    private double centerZ;
    private boolean coordenadasCalculadas;
    private boolean orientacionInicialAplicada;

    private boolean modoUnJugador;
    private int botsVivos;
    private int botsSacados;
    private int cupoGanadores = 1;
    private boolean enRespiroInicial;
    private int ticksRespiro;
    private boolean enCelebracion;
    private int ticksCelebracion;
    private boolean empateTotal;
    private int ticksJuego;

    private int etapaEncogimiento;
    private boolean bordeTemblando;
    private int ticksAvisoEncogimiento;
    private boolean muerteSubita;

    private int alertaEvento;
    private int ticksAlertaRestantes;
    private double ultimoChoqueX;
    private double ultimoChoqueY;
    private double ultimoChoqueZ;
    private int ticksDesdeSync;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.CHOQUE_ESFERAS;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.totalSlots = Math.max(1, Math.min(20, totalParticipantes));
        if (this.totalSlots <= 6) {
            this.radiosEtapa = new int[]{12, 9, 7, 5};
        } else if (this.totalSlots <= 13) {
            this.radiosEtapa = new int[]{15, 12, 9, 6};
        } else {
            this.radiosEtapa = new int[]{18, 14, 10, 7};
        }
        this.radioInicial = this.radiosEtapa[0];
        this.radioFinal = this.radiosEtapa[3];
        this.radioActual = this.radioInicial;
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.ox = origen.getX();
        this.oz = origen.getZ();
        this.baseY = Math.max(level.getMinY() + 24, Math.min(origen.getY(), level.getMaxY() - 28));
        this.centerX = this.ox + 0.5D;
        this.floorY = this.baseY + 1.0D;
        this.centerZ = this.oz + 0.5D;
        this.coordenadasCalculadas = true;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);
        this.anillosBloques.clear();
        for (int i = 0; i < 3; i++) {
            this.anillosBloques.add(new ArrayList<>());
        }

        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState polishedDiorite = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState concLightBlue = Blocks.CONCRETE.lightBlue().defaultBlockState();
        BlockState concBlue = Blocks.CONCRETE.blue().defaultBlockState();
        BlockState concYellow = Blocks.CONCRETE.yellow().defaultBlockState();
        BlockState concWhite = Blocks.CONCRETE.white().defaultBlockState();
        BlockState smoothStone = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState polishedDeepslate = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState glassBlue = Blocks.STAINED_GLASS.blue().defaultBlockState();
        BlockState glassLightBlue = Blocks.STAINED_GLASS.lightBlue().defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState luz = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);

        int skyRad = this.radioInicial + 18;
        for (int x = this.ox - skyRad; x <= this.ox + skyRad; x++) {
            for (int z = this.oz - skyRad; z <= this.oz + skyRad; z++) {
                double dx = (x + 0.5D) - this.centerX;
                double dz = (z + 0.5D) - this.centerZ;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > skyRad + 0.25D) {
                    continue;
                }
                int cloudHash = Math.floorMod(x * 7 + z * 11, 29);
                int cloudPatch = Math.floorMod((x / 3) * 5 + (z / 3) * 13, 11);
                BlockState floorSky;
                if (cloudHash == 0) {
                    floorSky = seaLantern;
                } else if (cloudPatch <= 2 || r > skyRad - 4.0D) {
                    floorSky = concWhite;
                } else if (((x + z) & 1) == 0) {
                    floorSky = concLightBlue;
                } else {
                    floorSky = concBlue;
                }
                level.setBlock(new BlockPos(x, this.baseY - 18, z), floorSky, 2);
                level.setBlock(new BlockPos(x, this.baseY - 16, z), glassBlue, 2);
                if (r <= skyRad - 0.5D) {
                    int wisp = Math.floorMod(((x + 1) / 3) * 7 + ((z - 2) / 3) * 5, 13);
                    BlockState topCloud = (wisp <= 1 && r > this.radioInicial + 4.0D) ? concWhite : glassLightBlue;
                    level.setBlock(new BlockPos(x, this.baseY - 14, z), topCloud, 2);
                }
            }
        }

        int bound = this.radioInicial + 1;
        for (int x = this.ox - bound; x <= this.ox + bound; x++) {
            for (int z = this.oz - bound; z <= this.oz + bound; z++) {
                double dx = (x + 0.5D) - this.centerX;
                double dz = (z + 0.5D) - this.centerZ;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > this.radiosEtapa[0] + 0.25D) {
                    continue;
                }
                BlockPos topPos = new BlockPos(x, this.baseY, z);
                BlockPos underPos = new BlockPos(x, this.baseY - 1, z);

                if (r <= this.radiosEtapa[3] + 0.25D) {
                    BlockState top;
                    if (r <= 1.0D) {
                        top = gold;
                    } else if (r <= 2.2D) {
                        top = concLightBlue;
                    } else {
                        top = smoothQuartz;
                    }
                    level.setBlock(topPos, top, 2);
                    level.setBlock(underPos, polishedDiorite, 2);
                } else if (r <= this.radiosEtapa[2] + 0.25D) {
                    BlockState top = (((x + z) & 1) == 0) ? concLightBlue : concWhite;
                    level.setBlock(topPos, top, 2);
                    level.setBlock(underPos, concLightBlue, 2);
                    this.anillosBloques.get(2).add(new BloqueAnillo(topPos, top, true));
                    this.anillosBloques.get(2).add(new BloqueAnillo(underPos, concLightBlue, false));
                } else if (r <= this.radiosEtapa[1] + 0.25D) {
                    BlockState top = (((x + z) & 1) == 0) ? smoothStone : polishedAndesite;
                    level.setBlock(topPos, top, 2);
                    level.setBlock(underPos, polishedAndesite, 2);
                    this.anillosBloques.get(1).add(new BloqueAnillo(topPos, top, true));
                    this.anillosBloques.get(1).add(new BloqueAnillo(underPos, polishedAndesite, false));
                } else {
                    boolean borde = r >= this.radiosEtapa[0] - 0.85D;
                    BlockState top = borde ? ((((x + z) & 1) == 0) ? concBlue : concYellow) : deepslateTiles;
                    level.setBlock(topPos, top, 2);
                    level.setBlock(underPos, polishedDeepslate, 2);
                    this.anillosBloques.get(0).add(new BloqueAnillo(topPos, top, true));
                    this.anillosBloques.get(0).add(new BloqueAnillo(underPos, polishedDeepslate, false));
                }
            }
        }

        int lightBound = this.radioInicial + 2;
        for (int x = this.ox - lightBound; x <= this.ox + lightBound; x += 4) {
            for (int z = this.oz - lightBound; z <= this.oz + lightBound; z += 4) {
                double dx = (x + 0.5D) - this.centerX;
                double dz = (z + 0.5D) - this.centerZ;
                if (Math.sqrt(dx * dx + dz * dz) <= this.radioInicial + 2.0D) {
                    colocarSiAire(level, new BlockPos(x, this.baseY + 3, z), luz);
                    colocarSiAire(level, new BlockPos(x, this.baseY + 6, z), luz);
                }
            }
        }
    }

    private void colocarSiAire(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, state, 2);
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        int clearRad = this.radioInicial + 20;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = this.ox - clearRad; x <= this.ox + clearRad; x++) {
            for (int z = this.oz - clearRad; z <= this.oz + clearRad; z++) {
                for (int y = this.baseY - 20; y <= this.baseY + 20; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        int total = Math.max(1, totalJugadores);
        double ang = (Math.PI * 2.0D * indiceJugador) / total;
        double spawnR = Math.max(3.0D, this.radioInicial - 3.0D);
        return new Vec3(
                origen.getX() + 0.5D + Math.cos(ang) * spawnR,
                this.coordenadasCalculadas ? this.floorY : origen.getY() + 1.0D,
                origen.getZ() + 0.5D + Math.sin(ang) * spawnR
        );
    }

    @Override
    public float getSpawnYawInicial() {
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(ServerPlayer player) {
        return 180.0F;
    }

    private void prepararBotsSolo() {
        this.bots.clear();
        double spawnR = Math.max(4.0D, this.radioInicial - 3.5D);
        double[] angs = {Math.PI * 0.5D, Math.PI, Math.PI * 1.5D};
        double[] flanks = {1.0D, -1.0D, 0.5D};
        int[] initCd = {50, 75, 100};
        for (int i = 0; i < 3; i++) {
            double bx = this.centerX + Math.cos(angs[i]) * spawnR;
            double bz = this.centerZ + Math.sin(angs[i]) * spawnR;
            this.bots.add(new BotEsfera(i + 1, COLORES_BOTS[i], bx, this.floorY, bz, flanks[i], initCd[i]));
        }
        this.botsVivos = 3;
        this.botsSacados = 0;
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
        this.orientacionInicialAplicada = false;
        this.radioActual = this.radioInicial;
        this.etapaEncogimiento = 0;
        this.bordeTemblando = false;
        this.ticksAvisoEncogimiento = 0;
        this.muerteSubita = false;
        this.alertaEvento = ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
        this.ticksAlertaRestantes = 0;
        this.modoUnJugador = participantes.size() == 1;
        this.datos.clear();
        this.cooldownPares.clear();
        this.yaEliminados.clear();
        this.caidosEsteTick.clear();
        this.ganadoresPendientes.clear();

        for (int i = 0; i < participantes.size(); i++) {
            ServerPlayer sp = participantes.get(i);
            int color = PALETA_COLORES[i % PALETA_COLORES.length];
            this.datos.put(sp.getUUID(), new DatosJugador(i, color));
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.setYRot(180.0F);
            sp.setXRot(0.0F);
            sp.setYHeadRot(180.0F);
            sp.setSprinting(false);
            aplicarModificadorVelocidad(sp);
        }

        if (this.modoUnJugador) {
            prepararBotsSolo();
        } else {
            this.bots.clear();
            this.botsVivos = 0;
            this.botsSacados = 0;
        }
        enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_PREPARACION);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (!this.orientacionInicialAplicada && !vivos.isEmpty()) {
            this.orientacionInicialAplicada = true;
            for (ServerPlayer sp : vivos) {
                sp.setYRot(180.0F);
                sp.setXRot(0.0F);
                sp.setYHeadRot(180.0F);
                sp.connection.teleport(new PositionMoveRotation(sp.position(), Vec3.ZERO, 180.0F, 0.0F), Set.of());
                DatosJugador d = this.datos.get(sp.getUUID());
                if (d != null) {
                    d.spawnX = sp.getX();
                    d.spawnZ = sp.getZ();
                    d.tieneSpawn = true;
                }
            }
            enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_PREPARACION);
        }
        for (ServerPlayer sp : vivos) {
            sp.setSprinting(false);
            DatosJugador d = this.datos.get(sp.getUUID());
            if (d == null) {
                continue;
            }
            if (!d.tieneSpawn) {
                d.spawnX = sp.getX();
                d.spawnZ = sp.getZ();
                d.tieneSpawn = true;
            }
            double dx = sp.getX() - d.spawnX;
            double dz = sp.getZ() - d.spawnZ;
            if (dx * dx + dz * dz > 0.15D * 0.15D || sp.getY() < this.floorY - 0.1D) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.needsSync = true;
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                sp.resetFallDistance();
                sp.teleportTo(level, d.spawnX, this.floorY, d.spawnZ, Set.of(), 180.0F, 0.0F, true);
            }
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        calcularCoordenadas(level, origen);
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.modoUnJugador = participantes.size() == 1;

        if (this.datos.isEmpty()) {
            for (int i = 0; i < participantes.size(); i++) {
                ServerPlayer sp = participantes.get(i);
                this.datos.put(sp.getUUID(), new DatosJugador(i, PALETA_COLORES[i % PALETA_COLORES.length]));
            }
        }
        if (this.modoUnJugador && this.bots.isEmpty()) {
            prepararBotsSolo();
        }
        for (ServerPlayer sp : participantes) {
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.setYRot(180.0F);
            sp.setXRot(0.0F);
            sp.setYHeadRot(180.0F);
            sp.setSprinting(false);
            aplicarModificadorVelocidad(sp);
            DatosJugador d = this.datos.get(sp.getUUID());
            if (d != null) {
                d.prevX = sp.getX();
                d.prevZ = sp.getZ();
                d.tienePrev = true;
            }
        }

        this.radioActual = this.radioInicial;
        this.etapaEncogimiento = 0;
        this.bordeTemblando = false;
        this.ticksAvisoEncogimiento = 0;
        this.muerteSubita = false;
        this.enRespiroInicial = true;
        this.ticksRespiro = 0;
        this.enCelebracion = false;
        this.ticksCelebracion = 0;
        this.empateTotal = false;
        this.ticksJuego = 0;
        this.alertaEvento = ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
        this.ticksAlertaRestantes = 0;
        this.ticksDesdeSync = 0;

        MomentoLugoServerManager.enviarTituloGlobal(server, "§b§l¡A JUGAR!", "", 2, 10, 4);
        enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.NOTE_BLOCK_CHIME.value(), 4.5F, 1.2F, null, null);
        enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.BREEZE_SHOOT, 4.0F, 1.2F, null, null);
        MomentoLugoServerManager.broadcast(server, "§b[Choque de Esferas] §fMuevete con WASD y usa Clic Derecho para el Embiste Turbo!");
        enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_JUGANDO);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.enCelebracion) {
            tickCelebracion(server, level);
            return;
        }
        if (this.enRespiroInicial) {
            this.ticksRespiro++;
            if (this.ticksRespiro >= TICKS_RESPIRO_INICIAL) {
                this.enRespiroInicial = false;
                for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                    DatosJugador d = this.datos.get(sp.getUUID());
                    if (d != null) {
                        d.prevX = sp.getX();
                        d.prevZ = sp.getZ();
                        d.tienePrev = true;
                    }
                }
                enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_JUGANDO);
            }
            return;
        }

        this.ticksJuego++;
        boolean needsSync = false;

        if (this.ticksAlertaRestantes > 0) {
            this.ticksAlertaRestantes--;
            if (this.ticksAlertaRestantes == 0) {
                this.alertaEvento = this.muerteSubita
                        ? ChoqueEsferasSyncPayload.ALERTA_MUERTE_SUBITA
                        : ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
            }
        }

        decrementarCooldownPares();

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datos.get(sp.getUUID());
            if (d == null || d.cayendo) {
                continue;
            }
            actualizarMovimientoYTimersJugador(level, sp, d);
        }

        if (this.modoUnJugador) {
            if (tickBotsSolo(server, level, vivos.isEmpty() ? null : vivos.get(0))) {
                needsSync = true;
            }
        }

        if (resolverChoquesJugadorJugador(level, vivos)) {
            needsSync = true;
        }
        if (this.modoUnJugador) {
            if (resolverChoquesJugadorBot(level, vivos)) {
                needsSync = true;
            }
            if (resolverChoquesBotBot(level)) {
                needsSync = true;
            }
        }

        if (tickEncogimiento(server, level)) {
            needsSync = true;
        }

        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datos.get(sp.getUUID());
            if (d == null || d.cayendo) {
                continue;
            }
            if (sp.getY() <= this.baseY - 4.8D) {
                iniciarCaidaJugador(server, level, sp, d);
                needsSync = true;
            }
        }

        procesarEliminacionesJugadores(server, level);
        if (this.enCelebracion) {
            return;
        }

        if (this.modoUnJugador) {
            if (this.botsVivos <= 0) {
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                MomentoLugoServerManager.broadcast(server, "§a[Choque de Esferas] Sacaste a las 3 Esferas Rivales de la isla!");
                iniciarCelebracion(server, level);
                return;
            }
            if (this.ticksJuego >= TICKS_VICTORIA_SOLO) {
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                MomentoLugoServerManager.broadcast(server, "§a[Choque de Esferas] Sobreviviste los 65s contra las Esferas Rivales!");
                iniciarCelebracion(server, level);
                return;
            }
        }

        if (this.ticksJuego % 10 == 0) {
            actualizarHud(server);
        }

        this.ticksDesdeSync++;
        int intervalo = this.modoUnJugador ? TICKS_SYNC_SOLO : TICKS_SYNC_MULTI;
        if (needsSync || this.ticksDesdeSync >= intervalo) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_JUGANDO);
        }
    }

    private void actualizarMovimientoYTimersJugador(ServerLevel level, ServerPlayer sp, DatosJugador d) {
        sp.setSprinting(false);
        double x = sp.getX();
        double z = sp.getZ();
        if (d.tienePrev) {
            double dvx = x - d.prevX;
            double dvz = z - d.prevZ;
            if (Math.hypot(dvx, dvz) <= 3.0D) {
                d.vx = dvx;
                d.vz = dvz;
            } else {
                d.vx = 0.0D;
                d.vz = 0.0D;
            }
        } else {
            d.tienePrev = true;
            d.vx = 0.0D;
            d.vz = 0.0D;
        }
        d.prevX = x;
        d.prevZ = z;

        if (d.squashTicks > 0) {
            d.squashTicks--;
        }
        if (d.embisteTicks > 0) {
            d.embisteTicks--;
            level.sendParticles(ParticleTypes.CLOUD, x, sp.getY() + 0.65D, z, 2, 0.22D, 0.18D, 0.22D, 0.03D);
            if ((d.embisteTicks & 1) == 0) {
                level.sendParticles(ParticleTypes.CRIT, x, sp.getY() + 0.75D, z, 2, 0.24D, 0.2D, 0.24D, 0.06D);
            }
        }
        if (d.turboCooldown > 0) {
            d.turboCooldown--;
            if (d.turboCooldown == 0) {
                sp.connection.send(new ClientboundSoundPacket(
                        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EXPERIENCE_ORB_PICKUP),
                        SoundSource.MASTER,
                        sp.getX(),
                        sp.getY(),
                        sp.getZ(),
                        4.2F,
                        1.45F,
                        sp.level().getRandom().nextLong()
                ));
            }
        }
    }

    public void procesarTurbo(MinecraftServer server, ServerLevel level, ServerPlayer sp, float rawDirX, float rawDirZ) {
        if (sp == null || level == null || this.enRespiroInicial || this.enCelebracion) {
            return;
        }
        if (!MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())) {
            return;
        }
        DatosJugador d = this.datos.get(sp.getUUID());
        if (d == null || d.cayendo || d.eliminado || d.turboCooldown > 0) {
            return;
        }
        double lx = Float.isFinite(rawDirX) ? rawDirX : 0.0D;
        double lz = Float.isFinite(rawDirZ) ? rawDirZ : -1.0D;
        double len = Math.hypot(lx, lz);
        if (len < 1.0E-4D) {
            lx = 0.0D;
            lz = -1.0D;
        } else {
            lx /= len;
            lz /= len;
        }

        Vec3 impulse = new Vec3(lx * VEL_TURBO, VY_TURBO, lz * VEL_TURBO);
        sp.setDeltaMovement(impulse);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));

        d.embisteTicks = TICKS_EMBISTE_DURACION;
        d.embisteVx = lx * VEL_TURBO;
        d.embisteVz = lz * VEL_TURBO;
        d.turboCooldown = getMaxTurboCooldown();
        d.squashTicks = 6;

        level.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 0.65D, sp.getZ(), 10, 0.3D, 0.25D, 0.3D, 0.08D);
        level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 0.75D, sp.getZ(), 8, 0.28D, 0.25D, 0.28D, 0.14D);
        enviarSonidoConVolumen(level, sp.getX(), sp.getY() + 0.6D, sp.getZ(), SoundEvents.BREEZE_SHOOT, 4.2F, 1.3F, sp.getUUID(), null);
        enviarSonidoConVolumen(level, sp.getX(), sp.getY() + 0.6D, sp.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 4.0F, 1.35F, sp.getUUID(), null);
        enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_JUGANDO);
    }

    private int getMaxTurboCooldown() {
        return this.muerteSubita ? TICKS_TURBO_COOLDOWN_SUBITA : TICKS_TURBO_COOLDOWN_NORMAL;
    }

    private boolean tickBotsSolo(MinecraftServer server, ServerLevel level, ServerPlayer target) {
        boolean evento = false;
        boolean arranqueSuave = this.ticksJuego < TICKS_BOT_ARRANQUE_SUAVE;
        double distMaxR = this.radioActual + 0.4D;
        double safeR = Math.max(2.0D, this.radioActual - 2.0D);

        for (BotEsfera bot : this.bots) {
            if (bot.eliminado) {
                continue;
            }
            if (bot.squashTicks > 0) {
                bot.squashTicks--;
            }
            if (bot.embisteTicks > 0) {
                bot.embisteTicks--;
                level.sendParticles(ParticleTypes.CLOUD, bot.x, bot.y + 0.65D, bot.z, 2, 0.22D, 0.18D, 0.22D, 0.03D);
            }
            if (bot.turboCooldown > 0) {
                bot.turboCooldown--;
            }

            if (!bot.cayendo) {
                double dxC = bot.x - this.centerX;
                double dzC = bot.z - this.centerZ;
                double distC = Math.hypot(dxC, dzC);
                if (distC > distMaxR) {
                    bot.cayendo = true;
                    bot.onGround = false;
                } else {
                    if (bot.telegraphTicks > 0) {
                        bot.telegraphTicks--;
                        bot.vx *= 0.80D;
                        bot.vz *= 0.80D;
                        if (bot.telegraphTicks % 3 == 0) {
                            level.sendParticles(ParticleTypes.END_ROD, bot.x, bot.y + 1.0D, bot.z, 2, 0.25D, 0.2D, 0.25D, 0.02D);
                        }
                        if (bot.telegraphTicks == 0) {
                            double dashX = bot.dirDashX;
                            double dashZ = bot.dirDashZ;
                            if (target != null && !target.hasDisconnected()) {
                                double tx = target.getX() - bot.x;
                                double tz = target.getZ() - bot.z;
                                double tl = Math.hypot(tx, tz);
                                if (tl > 1.0E-4D) {
                                    dashX = tx / tl;
                                    dashZ = tz / tl;
                                }
                            }
                            bot.vx = dashX * 0.76D;
                            bot.vz = dashZ * 0.76D;
                            bot.vy = 0.12D;
                            bot.onGround = false;
                            bot.embisteTicks = TICKS_EMBISTE_DURACION;
                            bot.turboCooldown = this.muerteSubita ? 68 : 95 + this.random.nextInt(35);
                            bot.squashTicks = 6;
                            enviarSonidoConVolumen(level, bot.x, bot.y + 0.6D, bot.z, SoundEvents.BREEZE_SHOOT, 4.0F, 1.15F, null, null);
                            evento = true;
                        }
                    } else {
                        double ax = 0.0D;
                        double az = 0.0D;
                        if (target != null && !target.hasDisconnected() && this.datos.containsKey(target.getUUID()) && !this.datos.get(target.getUUID()).cayendo) {
                            double tx = target.getX() - bot.x;
                            double tz = target.getZ() - bot.z;
                            double tl = Math.hypot(tx, tz);
                            if (tl > 1.0E-4D) {
                                double nx = tx / tl;
                                double nz = tz / tl;
                                double flankAmt = tl > 4.0D ? 0.30D * bot.flankSign : 0.08D * bot.flankSign;
                                ax += nx - nz * flankAmt;
                                az += nz + nx * flankAmt;
                                if (!arranqueSuave && bot.turboCooldown == 0 && tl < 6.5D && tl > 2.0D && distC < safeR - 0.5D) {
                                    bot.telegraphTicks = 12;
                                    bot.dirDashX = nx;
                                    bot.dirDashZ = nz;
                                    enviarSonidoConVolumen(level, bot.x, bot.y + 0.8D, bot.z, SoundEvents.NOTE_BLOCK_HAT.value(), 4.0F, 1.35F, null, null);
                                }
                            }
                        }
                        if (distC > safeR) {
                            double pull = (distC - safeR) * 1.45D;
                            ax -= (dxC / Math.max(0.01D, distC)) * pull;
                            az -= (dzC / Math.max(0.01D, distC)) * pull;
                        }
                        double aLen = Math.hypot(ax, az);
                        if (aLen > 1.0E-4D) {
                            double accel = (this.muerteSubita ? 0.048D : 0.036D) * (arranqueSuave ? 0.65D : 1.0D);
                            bot.vx += (ax / aLen) * accel;
                            bot.vz += (az / aLen) * accel;
                        }
                    }
                }
            }

            if (bot.onGround && !bot.cayendo) {
                double fric = bot.embisteTicks > 0 ? 0.94D : 0.86D;
                bot.vx *= fric;
                bot.vz *= fric;
            } else {
                bot.vx *= 0.96D;
                bot.vz *= 0.96D;
                bot.vy -= 0.08D;
            }

            double maxSpeed = bot.embisteTicks > 0 ? 1.85D : 1.45D;
            double speed = Math.hypot(bot.vx, bot.vz);
            if (speed > maxSpeed) {
                bot.vx = (bot.vx / speed) * maxSpeed;
                bot.vz = (bot.vz / speed) * maxSpeed;
            }

            bot.x += bot.vx;
            bot.y += bot.vy;
            bot.z += bot.vz;

            if (!bot.cayendo) {
                double distDespues = Math.hypot(bot.x - this.centerX, bot.z - this.centerZ);
                if (distDespues <= distMaxR && bot.y <= this.floorY) {
                    bot.y = this.floorY;
                    bot.vy = 0.0D;
                    bot.onGround = true;
                } else if (distDespues > distMaxR) {
                    bot.cayendo = true;
                    bot.onGround = false;
                }
            } else if (bot.y <= this.baseY - 4.8D) {
                bot.eliminado = true;
                this.botsVivos = Math.max(0, this.botsVivos - 1);
                this.botsSacados++;
                emitirChapuzon(level, bot.x, this.baseY - 4.8D, bot.z);
                actualizarHud(server);
                MomentoLugoServerManager.broadcast(server, "§aSacaste a una Esfera Rival! Quedan §e" + this.botsVivos);
                evento = true;
            }
        }
        return evento;
    }

    private boolean resolverChoquesJugadorJugador(ServerLevel level, List<ServerPlayer> vivos) {
        boolean hubo = false;
        int n = vivos.size();
        for (int i = 0; i < n; i++) {
            ServerPlayer a = vivos.get(i);
            DatosJugador da = this.datos.get(a.getUUID());
            if (da == null || da.cayendo) {
                continue;
            }
            for (int j = i + 1; j < n; j++) {
                ServerPlayer b = vivos.get(j);
                DatosJugador db = this.datos.get(b.getUUID());
                if (db == null || db.cayendo) {
                    continue;
                }
                long key = pairKey(da.slotIndex, db.slotIndex);
                if (this.cooldownPares.containsKey(key)) {
                    continue;
                }
                double dx = b.getX() - a.getX();
                double dz = b.getZ() - a.getZ();
                double dy = Math.abs(b.getY() - a.getY());
                double distSq = dx * dx + dz * dz;
                if (distSq <= DIST_CHOQUE_XZ * DIST_CHOQUE_XZ && dy <= DIST_CHOQUE_Y) {
                    double vxA = da.embisteTicks > 0 ? da.embisteVx : da.vx;
                    double vzA = da.embisteTicks > 0 ? da.embisteVz : da.vz;
                    double vxB = db.embisteTicks > 0 ? db.embisteVx : db.vx;
                    double vzB = db.embisteTicks > 0 ? db.embisteVz : db.vz;
                    double[] res = calcularRebote(dx, dz, vxA, vzA, da.embisteTicks > 0, vxB, vzB, db.embisteTicks > 0, this.etapaEncogimiento);
                    Vec3 velA = new Vec3(res[0], res[1], res[2]);
                    Vec3 velB = new Vec3(res[3], res[4], res[5]);
                    aplicarImpulsoJugador(a, velA);
                    aplicarImpulsoJugador(b, velB);
                    da.squashTicks = TICKS_SQUASH_CHOQUE;
                    db.squashTicks = TICKS_SQUASH_CHOQUE;
                    da.embisteTicks = 0;
                    db.embisteTicks = 0;
                    da.golpeRecienteId++;
                    db.golpeRecienteId++;
                    this.cooldownPares.put(key, TICKS_COOLDOWN_PAR);
                    double mx = (a.getX() + b.getX()) * 0.5D;
                    double my = (a.getY() + b.getY()) * 0.5D + 0.85D;
                    double mz = (a.getZ() + b.getZ()) * 0.5D;
                    registrarEfectoChoque(level, mx, my, mz, a.getUUID(), b.getUUID());
                    hubo = true;
                }
            }
        }
        return hubo;
    }

    private boolean resolverChoquesJugadorBot(ServerLevel level, List<ServerPlayer> vivos) {
        boolean hubo = false;
        for (ServerPlayer a : vivos) {
            DatosJugador da = this.datos.get(a.getUUID());
            if (da == null || da.cayendo) {
                continue;
            }
            for (BotEsfera bot : this.bots) {
                if (bot.eliminado || bot.cayendo) {
                    continue;
                }
                long key = pairKey(da.slotIndex, 100 + bot.botId);
                if (this.cooldownPares.containsKey(key)) {
                    continue;
                }
                double dx = bot.x - a.getX();
                double dz = bot.z - a.getZ();
                double dy = Math.abs(bot.y - a.getY());
                double distSq = dx * dx + dz * dz;
                if (distSq <= DIST_CHOQUE_XZ * DIST_CHOQUE_XZ && dy <= DIST_CHOQUE_Y) {
                    double vxA = da.embisteTicks > 0 ? da.embisteVx : da.vx;
                    double vzA = da.embisteTicks > 0 ? da.embisteVz : da.vz;
                    double[] res = calcularRebote(dx, dz, vxA, vzA, da.embisteTicks > 0, bot.vx, bot.vz, bot.embisteTicks > 0, this.etapaEncogimiento);
                    aplicarImpulsoJugador(a, new Vec3(res[0], res[1], res[2]));
                    bot.vx = res[3];
                    bot.vy = res[4];
                    bot.vz = res[5];
                    bot.onGround = false;
                    separarBotDePunto(bot, a.getX(), a.getZ(), dx, dz, distSq);
                    da.squashTicks = TICKS_SQUASH_CHOQUE;
                    bot.squashTicks = TICKS_SQUASH_CHOQUE;
                    da.embisteTicks = 0;
                    bot.embisteTicks = 0;
                    bot.telegraphTicks = 0;
                    da.golpeRecienteId++;
                    this.cooldownPares.put(key, TICKS_COOLDOWN_PAR);
                    double mx = (a.getX() + bot.x) * 0.5D;
                    double my = (a.getY() + bot.y) * 0.5D + 0.85D;
                    double mz = (a.getZ() + bot.z) * 0.5D;
                    registrarEfectoChoque(level, mx, my, mz, a.getUUID(), null);
                    hubo = true;
                }
            }
        }
        return hubo;
    }

    private boolean resolverChoquesBotBot(ServerLevel level) {
        boolean hubo = false;
        int n = this.bots.size();
        for (int i = 0; i < n; i++) {
            BotEsfera a = this.bots.get(i);
            if (a.eliminado || a.cayendo) {
                continue;
            }
            for (int j = i + 1; j < n; j++) {
                BotEsfera b = this.bots.get(j);
                if (b.eliminado || b.cayendo) {
                    continue;
                }
                long key = pairKey(100 + a.botId, 100 + b.botId);
                if (this.cooldownPares.containsKey(key)) {
                    continue;
                }
                double dx = b.x - a.x;
                double dz = b.z - a.z;
                double dy = Math.abs(b.y - a.y);
                double distSq = dx * dx + dz * dz;
                if (distSq <= DIST_CHOQUE_XZ * DIST_CHOQUE_XZ && dy <= DIST_CHOQUE_Y) {
                    double[] res = calcularRebote(dx, dz, a.vx, a.vz, a.embisteTicks > 0, b.vx, b.vz, b.embisteTicks > 0, this.etapaEncogimiento);
                    a.vx = res[0];
                    a.vy = res[1];
                    a.vz = res[2];
                    a.onGround = false;
                    b.vx = res[3];
                    b.vy = res[4];
                    b.vz = res[5];
                    b.onGround = false;
                    if (distSq < DIST_CHOQUE_XZ * DIST_CHOQUE_XZ) {
                        double dist = Math.sqrt(Math.max(1.0E-8D, distSq));
                        double nx = distSq < 1.0E-8D ? 1.0D : dx / dist;
                        double nz = distSq < 1.0E-8D ? 0.0D : dz / dist;
                        double overlap = (DIST_CHOQUE_XZ - dist) * 0.52D;
                        a.x -= nx * overlap;
                        a.z -= nz * overlap;
                        b.x += nx * overlap;
                        b.z += nz * overlap;
                    }
                    a.squashTicks = TICKS_SQUASH_CHOQUE;
                    b.squashTicks = TICKS_SQUASH_CHOQUE;
                    a.embisteTicks = 0;
                    b.embisteTicks = 0;
                    this.cooldownPares.put(key, TICKS_COOLDOWN_PAR);
                    double mx = (a.x + b.x) * 0.5D;
                    double my = (a.y + b.y) * 0.5D + 0.85D;
                    double mz = (a.z + b.z) * 0.5D;
                    registrarEfectoChoque(level, mx, my, mz, null, null);
                    hubo = true;
                }
            }
        }
        return hubo;
    }

    public static double[] calcularRebote(
            double dx, double dz,
            double vxA, double vzA, boolean embA,
            double vxB, double vzB, boolean embB,
            int etapaEncogimiento
    ) {
        double distSq = dx * dx + dz * dz;
        double nx;
        double nz;
        if (distSq < 1.0E-8D) {
            double rvx = vxA - vxB;
            double rvz = vzA - vzB;
            double rvLen = Math.hypot(rvx, rvz);
            if (rvLen > 1.0E-6D) {
                nx = rvx / rvLen;
                nz = rvz / rvLen;
            } else {
                nx = 1.0D;
                nz = 0.0D;
            }
        } else {
            double dist = Math.sqrt(distSq);
            nx = dx / dist;
            nz = dz / dist;
        }
        int stageIdx = Math.max(0, Math.min(3, etapaEncogimiento));
        double stageMult = STAGE_IMPULSE_MULT[stageIdx];
        double approach = (vxA - vxB) * nx + (vzA - vzB) * nz;
        double vRel = Math.max(0.28D, approach);
        double powA = 0.45D + Math.hypot(vxA, vzA) * 1.15D + (embA ? 0.55D : 0.0D);
        double powB = 0.45D + Math.hypot(vxB, vzB) * 1.15D + (embB ? 0.55D : 0.0D);
        double advA = Mth.clamp(powA / (powA + powB), 0.25D, 0.75D);
        double advB = 1.0D - advA;
        double baseImpulse = (0.80D + vRel * 0.32D) * stageMult;
        double factorB = 0.62D + advA * 0.76D;
        double factorA = 0.62D + advB * 0.76D;
        double forceB = Mth.clamp(baseImpulse * factorB * (embA ? 1.15D : 1.0D), 0.40D, 1.95D);
        double forceA = Mth.clamp(baseImpulse * factorA * (embB ? 1.15D : 1.0D), 0.40D, 1.95D);
        double vyA = Mth.clamp(0.26D + (forceA - 0.5D) * 0.08D, 0.26D, 0.38D);
        double vyB = Mth.clamp(0.26D + (forceB - 0.5D) * 0.08D, 0.26D, 0.38D);
        return new double[]{
                -nx * forceA + vxA * 0.16D,
                vyA,
                -nz * forceA + vzA * 0.16D,
                nx * forceB + vxB * 0.16D,
                vyB,
                nz * forceB + vzB * 0.16D
        };
    }

    private void separarBotDePunto(BotEsfera bot, double px, double pz, double dx, double dz, double distSq) {
        double dist = Math.sqrt(Math.max(1.0E-8D, distSq));
        double nx = distSq < 1.0E-8D ? 1.0D : dx / dist;
        double nz = distSq < 1.0E-8D ? 0.0D : dz / dist;
        double overlap = Math.max(0.08D, DIST_CHOQUE_XZ - dist);
        bot.x = px + nx * (dist + overlap);
        bot.z = pz + nz * (dist + overlap);
    }

    private void aplicarImpulsoJugador(ServerPlayer sp, Vec3 vel) {
        sp.setDeltaMovement(vel);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
    }

    private void registrarEfectoChoque(ServerLevel level, double mx, double my, double mz, UUID omitirA, UUID omitirB) {
        this.ultimoChoqueX = mx;
        this.ultimoChoqueY = my;
        this.ultimoChoqueZ = mz;
        level.sendParticles(ParticleTypes.CRIT, mx, my, mz, 14, 0.32D, 0.28D, 0.32D, 0.18D);
        level.sendParticles(ParticleTypes.CLOUD, mx, my, mz, 10, 0.28D, 0.24D, 0.28D, 0.08D);
        enviarSonidoConVolumen(level, mx, my, mz, SoundEvents.SLIME_BLOCK_FALL, 4.5F, 0.92F, omitirA, omitirB);
        enviarSonidoConVolumen(level, mx, my, mz, SoundEvents.NOTE_BLOCK_BASS.value(), 4.2F, 0.78F, omitirA, omitirB);
        enviarSonidoConVolumen(level, mx, my, mz, SoundEvents.SLIME_SQUISH, 4.0F, 1.45F, omitirA, omitirB);
    }

    private boolean tickEncogimiento(MinecraftServer server, ServerLevel level) {
        if (this.etapaEncogimiento >= 3) {
            return false;
        }
        if (!this.bordeTemblando) {
            if (this.ticksJuego >= TICKS_DISPARO_ENCOGIMIENTO[this.etapaEncogimiento]) {
                this.bordeTemblando = true;
                this.ticksAvisoEncogimiento = 0;
                this.alertaEvento = ChoqueEsferasSyncPayload.ALERTA_BORDE_CAYENDO;
                this.ticksAlertaRestantes = TICKS_AVISO_ENCOGIMIENTO;
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.STONE_BREAK, 4.4F, 0.7F, null, null);
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.NOTE_BLOCK_HAT.value(), 4.2F, 1.1F, null, null);
                return true;
            }
            return false;
        }

        this.ticksAvisoEncogimiento++;
        List<BloqueAnillo> anillo = this.anillosBloques.get(this.etapaEncogimiento);
        if (this.ticksAvisoEncogimiento <= 40) {
            boolean alt = (this.ticksAvisoEncogimiento / 5) % 2 == 0;
            pintarAnillo(level, anillo, alt ? Blocks.DYED_TERRACOTTA.red().defaultBlockState() : null);
            if (this.ticksAvisoEncogimiento % 10 == 0) {
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.STONE_BREAK, 4.2F, 0.75F, null, null);
            }
        } else if (this.ticksAvisoEncogimiento < TICKS_AVISO_ENCOGIMIENTO) {
            boolean rojo = (this.ticksAvisoEncogimiento / 3) % 2 == 0;
            pintarAnillo(level, anillo, rojo ? Blocks.CONCRETE.red().defaultBlockState() : Blocks.CONCRETE.black().defaultBlockState());
            if (this.ticksAvisoEncogimiento % 4 == 0) {
                float pitch = 1.0F + ((this.ticksAvisoEncogimiento - 40) / 30.0F) * 0.7F;
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.NOTE_BLOCK_HAT.value(), 4.2F, pitch, null, null);
            }
            if (this.ticksAvisoEncogimiento % 8 == 0) {
                double ang = this.random.nextDouble() * Math.PI * 2.0D;
                double r = (this.radiosEtapa[this.etapaEncogimiento] + this.radiosEtapa[this.etapaEncogimiento + 1]) * 0.5D;
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.centerX + Math.cos(ang) * r, this.floorY + 0.15D, this.centerZ + Math.sin(ang) * r, 5, 0.8D, 0.2D, 0.8D, 0.03D);
            }
        } else {
            BlockState air = Blocks.AIR.defaultBlockState();
            for (BloqueAnillo ba : anillo) {
                level.setBlock(ba.pos, air, 2);
            }
            double rMid = (this.radiosEtapa[this.etapaEncogimiento] + this.radiosEtapa[this.etapaEncogimiento + 1]) * 0.5D;
            for (int k = 0; k < 8; k++) {
                double ang = (Math.PI * 2.0D * k) / 8.0D;
                level.sendParticles(ParticleTypes.CLOUD, this.centerX + Math.cos(ang) * rMid, this.floorY, this.centerZ + Math.sin(ang) * rMid, 6, 0.9D, 0.25D, 0.9D, 0.07D);
            }
            enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.GENERIC_EXPLODE.value(), 4.8F, 0.9F, null, null);
            this.etapaEncogimiento++;
            this.radioActual = this.radiosEtapa[this.etapaEncogimiento];
            this.bordeTemblando = false;
            this.ticksAvisoEncogimiento = 0;
            if (this.etapaEncogimiento >= 3) {
                this.muerteSubita = true;
                this.alertaEvento = ChoqueEsferasSyncPayload.ALERTA_MUERTE_SUBITA;
                this.ticksAlertaRestantes = 80;
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.BEACON_POWER_SELECT, 4.5F, 0.78F, null, null);
                enviarSonidoConVolumen(level, this.centerX, this.floorY, this.centerZ, SoundEvents.NOTE_BLOCK_BELL.value(), 4.5F, 1.15F, null, null);
                MomentoLugoServerManager.broadcast(server, "§c§l[MUERTE SUBITA] §fTurbo mas rapido y rebotes potenciados!");
            }
            return true;
        }
        return false;
    }

    private void pintarAnillo(ServerLevel level, List<BloqueAnillo> anillo, BlockState override) {
        for (BloqueAnillo ba : anillo) {
            if (ba.superficie) {
                level.setBlock(ba.pos, override != null ? override : ba.original, 2);
            }
        }
    }

    private void iniciarCaidaJugador(MinecraftServer server, ServerLevel level, ServerPlayer sp, DatosJugador d) {
        d.cayendo = true;
        d.ticksPostSplash = 0;
        d.splashX = sp.getX();
        d.splashY = this.baseY - 4.8D;
        d.splashZ = sp.getZ();
        d.pinY = this.baseY - 4.5D;

        sp.setDeltaMovement(Vec3.ZERO);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        sp.resetFallDistance();
        sp.setNoGravity(true);
        sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 240, 0, false, false, false));
        sp.teleportTo(level, d.splashX, d.pinY, d.splashZ, Set.of(), 180.0F, 0.0F, true);

        emitirChapuzon(level, d.splashX, d.splashY, d.splashZ);
        MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " salio volando de la isla!");
        this.caidosEsteTick.add(sp.getUUID());
    }

    private void emitirChapuzon(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.CLOUD, x, y, z, 40, 0.95D, 0.38D, 0.95D, 0.14D);
        level.sendParticles(ParticleTypes.SPLASH, x, y, z, 32, 0.85D, 0.42D, 0.85D, 0.18D);
        level.sendParticles(ParticleTypes.FIREWORK, x, y + 0.3D, z, 22, 0.70D, 0.52D, 0.70D, 0.16D);
        enviarSonidoConVolumen(level, x, y, z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 4.5F, 0.98F, null, null);
        enviarSonidoConVolumen(level, x, y, z, SoundEvents.FIREWORK_ROCKET_BLAST, 4.2F, 1.05F, null, null);
    }

    private void procesarEliminacionesJugadores(MinecraftServer server, ServerLevel level) {
        List<UUID> listos = new ArrayList<>();
        for (Map.Entry<UUID, DatosJugador> entry : this.datos.entrySet()) {
            UUID uuid = entry.getKey();
            DatosJugador d = entry.getValue();
            if (!d.cayendo || this.yaEliminados.contains(uuid)) {
                continue;
            }
            ServerPlayer pinned = server.getPlayerList().getPlayer(uuid);
            if (pinned != null) {
                pinned.setDeltaMovement(Vec3.ZERO);
                pinned.needsSync = true;
                pinned.connection.send(new ClientboundSetEntityMotionPacket(pinned));
                pinned.resetFallDistance();
                if (pinned.distanceToSqr(d.splashX, d.pinY, d.splashZ) > 0.04D) {
                    pinned.teleportTo(level, d.splashX, d.pinY, d.splashZ, Set.of(), 180.0F, 0.0F, true);
                }
            }
            d.ticksPostSplash++;
            if (d.ticksPostSplash >= TICKS_PAUSA_ELIMINACION) {
                listos.add(uuid);
            }
        }
        if (listos.isEmpty()) {
            this.caidosEsteTick.clear();
            return;
        }

        List<UUID> ultimosCaidos = new ArrayList<>(this.caidosEsteTick);
        this.caidosEsteTick.clear();

        for (UUID uuid : listos) {
            this.yaEliminados.add(uuid);
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            DatosJugador d = this.datos.get(uuid);
            if (d != null) {
                d.eliminado = true;
            }
            if (this.modoUnJugador) {
                if (sp != null) {
                    sp.setNoGravity(true);
                    sp.setDeltaMovement(Vec3.ZERO);
                    sp.needsSync = true;
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                    sp.resetFallDistance();
                    sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 240, 0, false, false, false));
                }
                MomentoLugoServerManager.broadcast(server, "§e[Choque de Esferas] Sacaste §6" + this.botsSacados + "/3 §eEsferas Rivales!");
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            if (sp != null) {
                sp.setNoGravity(false);
                sp.removeAllEffects();
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                MomentoLugoServerManager.eliminarParticipante(server, sp, "salio volando de la isla");
            }
        }

        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            this.ganadoresPendientes.clear();
            this.ganadoresPendientes.addAll(!ultimosCaidos.isEmpty() ? ultimosCaidos : listos);
            this.empateTotal = true;
            iniciarCelebracion(server, level);
        } else if (restantes.size() <= this.cupoGanadores) {
            this.ganadoresPendientes.clear();
            for (ServerPlayer r : restantes) {
                this.ganadoresPendientes.add(r.getUUID());
            }
            iniciarCelebracion(server, level);
        }
    }

    private void iniciarCelebracion(MinecraftServer server, ServerLevel level) {
        this.enCelebracion = true;
        this.ticksCelebracion = 0;
        actualizarHud(server);
        LugoJuiceHelper.efectoVictoria(level, this.centerX, this.floorY + 1.0D, this.centerZ);
        enviarSonidoConVolumen(level, this.centerX, this.floorY + 1.0D, this.centerZ, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 4.5F, 1.05F, null, null);
        enviarSonidoConVolumen(level, this.centerX, this.floorY + 1.0D, this.centerZ, SoundEvents.FIREWORK_ROCKET_TWINKLE, 4.5F, 1.15F, null, null);
        enviarSyncTodos(server, level, ChoqueEsferasSyncPayload.FASE_CELEBRACION);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        this.ticksCelebracion++;
        if (this.ticksCelebracion % 12 == 0) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 2.0D + this.random.nextDouble() * this.radioInicial;
            double fx = this.centerX + Math.cos(ang) * r;
            double fz = this.centerZ + Math.sin(ang) * r;
            level.sendParticles(ParticleTypes.FIREWORK, fx, this.floorY + 7.5D, fz, 14, 0.4D, 0.4D, 0.4D, 0.16D);
        }
        if (this.ticksCelebracion >= TICKS_CELEBRACION) {
            if (!this.ganadoresPendientes.isEmpty()) {
                MomentoLugoServerManager.finalizarConGanadores(server, this.ganadoresPendientes, !this.empateTotal);
            } else {
                MomentoLugoServerManager.finalizarSinGanadores(server);
            }
        }
    }

    private void decrementarCooldownPares() {
        if (this.cooldownPares.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Long, Integer>> it = this.cooldownPares.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Integer> e = it.next();
            int next = e.getValue() - 1;
            if (next <= 0) {
                it.remove();
            } else {
                e.setValue(next);
            }
        }
    }

    private static long pairKey(int a, int b) {
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        return ((long) lo << 32) | (hi & 0xFFFFFFFFL);
    }

    private void actualizarHud(MinecraftServer server) {
        if (this.modoUnJugador) {
            int seg = Math.max(0, (TICKS_VICTORIA_SOLO - this.ticksJuego + 19) / 20);
            String sub = "Rivales: " + this.botsVivos + "/3 | Radio: " + this.radioActual + (this.muerteSubita ? " | Muerte Subita" : "");
            MomentoLugoServerManager.enviarHudPersonalizado(server, sub, seg, 65, this.muerteSubita ? 0xFF4757 : 0x00D8FF);
        } else {
            int vivos = MomentoLugoServerManager.getParticipantesVivos(server).size();
            int seg = this.ticksJuego / 20;
            String sub = "Vivos: " + vivos + " | Radio: " + this.radioActual + (this.muerteSubita ? " | Muerte Subita" : "");
            MomentoLugoServerManager.enviarHudPersonalizado(server, sub, seg, Math.max(60, seg + 1), this.muerteSubita ? 0xFF4757 : 0x00D8FF);
        }
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level, int fase) {
        String dimId = level.dimension().identifier().toString();
        List<ChoqueEsferasSyncPayload.EsferaJugador> jPayload = new ArrayList<>(this.datos.size());
        for (Map.Entry<UUID, DatosJugador> e : this.datos.entrySet()) {
            DatosJugador d = e.getValue();
            jPayload.add(new ChoqueEsferasSyncPayload.EsferaJugador(
                    e.getKey(),
                    d.colorRgb,
                    d.embisteTicks > 0,
                    d.eliminado || d.cayendo,
                    d.squashTicks
            ));
        }

        List<ChoqueEsferasSyncPayload.EsferaBot> bPayload;
        if (this.modoUnJugador) {
            bPayload = new ArrayList<>(this.bots.size());
            for (BotEsfera b : this.bots) {
                if (b.eliminado) {
                    continue;
                }
                bPayload.add(new ChoqueEsferasSyncPayload.EsferaBot(
                        b.botId, b.x, b.y, b.z, b.vx, b.vz, b.colorRgb, b.embisteTicks > 0, b.squashTicks
                ));
            }
        } else {
            bPayload = List.of();
        }

        int maxCd = getMaxTurboCooldown();
        boolean esCelebracion = fase == ChoqueEsferasSyncPayload.FASE_CELEBRACION;

        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.estaEnMomentoLugo(viewer.getUUID())) {
                continue;
            }
            DatosJugador dj = this.datos.get(viewer.getUUID());
            int cd = dj != null ? dj.turboCooldown : 0;
            int hitId = dj != null ? dj.golpeRecienteId : 0;
            boolean viewerCayendo = dj != null && dj.cayendo && !dj.eliminado;
            boolean enfocar = esCelebracion || viewerCayendo;
            double choqueX = viewerCayendo ? dj.splashX : this.ultimoChoqueX;
            double choqueY = viewerCayendo ? dj.splashY : this.ultimoChoqueY;
            double choqueZ = viewerCayendo ? dj.splashZ : this.ultimoChoqueZ;
            int alertaViewer = (viewerCayendo || esCelebracion) ? ChoqueEsferasSyncPayload.ALERTA_NINGUNA : this.alertaEvento;

            ServerPlayNetworking.send(viewer, new ChoqueEsferasSyncPayload(
                    true, dimId,
                    this.centerX, this.floorY, this.centerZ,
                    this.radioInicial, this.radioActual, this.bordeTemblando,
                    fase, this.etapaEncogimiento, alertaViewer,
                    hitId, choqueX, choqueY, choqueZ,
                    cd, maxCd, enfocar,
                    jPayload, bPayload
            ));
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        quitarModificadorVelocidad(player);
        player.setSprinting(false);
        player.setNoGravity(false);
        player.setDeltaMovement(Vec3.ZERO);
        player.clearFire();
        player.removeAllEffects();
        player.resetFallDistance();
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.datos.clear();
        this.bots.clear();
        this.cooldownPares.clear();
        this.yaEliminados.clear();
        this.caidosEsteTick.clear();
        this.ganadoresPendientes.clear();
        ChoqueEsferasSyncPayload off = ChoqueEsferasSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            quitarModificadorVelocidad(sp);
            sp.setSprinting(false);
            sp.setNoGravity(false);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.clearFire();
            sp.removeAllEffects();
            sp.resetFallDistance();
            ServerPlayNetworking.send(sp, off);
        }
    }
}
