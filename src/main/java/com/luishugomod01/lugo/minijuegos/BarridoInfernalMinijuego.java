package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class BarridoInfernalMinijuego implements MinijuegoLugo {

    private static final int TICKS_RESPIRO_INICIAL = 14;
    private static final int TICKS_CAMPANA_UN_JUGADOR = 1200;
    private static final int TICKS_CELEBRACION = 56;
    private static final int TICKS_AVISO_SECTOR = 64;
    private static final int TICKS_DESPLIEGUE_BARRA_ALTA = 16;
    private static final int TICKS_FRENO_SOSTENIDO = 14;
    private static final int TICKS_IMPULSO_POST_FRENO = 24;
    private static final int TICKS_DESACELERACION_CAMBIO = 15;
    private static final int TICKS_COOLDOWN_GOLPE = 15;
    private static final int TICKS_COOLDOWN_SALTO = 8;
    private static final int TICKS_PAUSA_ELIMINACION = 24;
    private static final int TICKS_RESYNC_PERIODICO = 20;
    private static final double BAR_HALF_WIDTH_DEG = 4.8D;

    private static final class SectorBloque {
        final BlockPos pos;
        final BlockState original;

        SectorBloque(BlockPos pos, BlockState original) {
            this.pos = pos;
            this.original = original;
        }
    }

    private static final class DatosJugador {
        int hitCooldown;
        int lastHitTick = -1000;
        int jumpCooldown;
        int sparkTrailTicks;
        int saltos;
        int racha;
        int mejorRacha;
        boolean cayendo;
        boolean splashEmitido;
        int ticksPostSplash;
        double splashX;
        double splashY;
        double splashZ;
        double pinY;
    }

    private final RandomSource random = RandomSource.create();
    private final List<List<SectorBloque>> sectoresBloques = new ArrayList<>(8);
    private final int[] sectorStates = new int[8];
    private final Map<UUID, DatosJugador> datos = new HashMap<>();
    private final Set<UUID> yaEliminados = new HashSet<>();
    private final List<UUID> caidosEsteTick = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();

    private int totalSlots = 1;
    private int ringRadius = 12;
    private int ox;
    private int oz;
    private int baseY;
    private double hubX;
    private double floorY;
    private double hubZ;
    private boolean coordenadasCalculadas;

    private boolean modoUnJugador;
    private int cupoGanadores = 1;
    private boolean enRespiroInicial;
    private int ticksRespiro;
    private boolean enCelebracion;
    private int ticksCelebracion;
    private boolean empateTotal;
    private int ticksJuego;
    private int tierActual = 1;

    private double lowAngleDeg;
    private double lowSpeedDegPerSec = 52.0D;
    private double lowSign = 1.0D;

    private boolean highBarActive;
    private int highBarDeployTicks;
    private double highAngleDeg = 180.0D;
    private double highSpeedDegPerSec = -38.0D;

    private int sectorTemblando = -1;
    private int ticksSectorTemblando;
    private int proximoColapsoTick = -1;
    private int sectoresCaidos;

    private int estadoFreno;
    private int ticksFreno;
    private int proximoFrenoTick = 380;

    private boolean enCambioSentido;
    private int ticksCambioSentido;
    private double velAntesCambio;
    private int proximoCambioTick = 640;

    private int alertaEvento;
    private int ticksAlertaRestantes;
    private int golpeRecienteId;
    private double ultimoImpactoX;
    private double ultimoImpactoY;
    private double ultimoImpactoZ;

    private int ticksDesdeSync;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.BARRIDO_INFERNAL;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.totalSlots = Math.max(1, Math.min(20, totalParticipantes));
        this.ringRadius = this.totalSlots <= 8 ? 12 : 15;
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.ox = origen.getX();
        this.oz = origen.getZ();
        this.baseY = Math.max(level.getMinY() + 18, Math.min(origen.getY(), level.getMaxY() - 26));
        this.hubX = this.ox + 0.5D;
        this.floorY = this.baseY + 1.0D;
        this.hubZ = this.oz + 0.5D;
        this.coordenadasCalculadas = true;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);
        this.sectoresBloques.clear();
        for (int s = 0; s < 8; s++) {
            this.sectoresBloques.add(new ArrayList<>());
            this.sectorStates[s] = BarridoInfernalSyncPayload.SECTOR_SOLIDO;
        }

        BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        BlockState shroom = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState concRed = Blocks.CONCRETE.red().defaultBlockState();
        BlockState concOrange = Blocks.CONCRETE.orange().defaultBlockState();
        BlockState glassRed = Blocks.STAINED_GLASS.red().defaultBlockState();
        BlockState glassOrange = Blocks.STAINED_GLASS.orange().defaultBlockState();
        BlockState polishedBasalt = Blocks.POLISHED_BASALT.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState polishedDeepslate = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState smoothStone = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState andesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState blackstone = Blocks.BLACKSTONE.defaultBlockState();
        BlockState polishedBlack = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState blackstoneSlab = Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState();
        BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState barrier = Blocks.BARRIER.defaultBlockState();
        BlockState luz = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);

        int seaRad = this.ringRadius + 15;
        for (int x = this.ox - seaRad; x <= this.ox + seaRad; x++) {
            for (int z = this.oz - seaRad; z <= this.oz + seaRad; z++) {
                double dx = (x + 0.5D) - this.hubX;
                double dz = (z + 0.5D) - this.hubZ;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > seaRad + 0.2D) {
                    continue;
                }
                int hash = Math.floorMod(x * 7 + z * 13, 11);
                BlockState floorMagma = hash == 0 ? shroom : (hash <= 3 ? concOrange : (hash <= 6 ? magma : concRed));
                level.setBlock(new BlockPos(x, this.baseY - 11, z), floorMagma, 2);
                if (r <= this.ringRadius + 14.5D) {
                    level.setBlock(new BlockPos(x, this.baseY - 10, z), glassRed, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 8, z), glassOrange, 2);
                }
            }
        }

        double maxRing = this.ringRadius + 0.25D;
        int bound = this.ringRadius + 1;
        for (int x = this.ox - bound; x <= this.ox + bound; x++) {
            for (int z = this.oz - bound; z <= this.oz + bound; z++) {
                double dx = (x + 0.5D) - this.hubX;
                double dz = (z + 0.5D) - this.hubZ;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r < 2.6D || r > maxRing) {
                    continue;
                }
                double deg = normDeg(Math.toDegrees(Math.atan2(dz, dx)));
                int sector = ((int) Math.floor(deg / 45.0D)) & 7;
                double inSector = deg - sector * 45.0D;
                boolean radialEdge = inSector < 2.5D || inSector > 42.5D;
                boolean vertexAccent = inSector < 5.0D || inSector > 40.0D;
                boolean outerEdge = r >= this.ringRadius - 0.85D;
                boolean innerEdge = r <= 3.35D;

                BlockState top;
                BlockState under = polishedBlack;
                if (outerEdge) {
                    top = vertexAccent ? gilded : polishedBlack;
                    under = blackstone;
                } else if (radialEdge || innerEdge) {
                    top = polishedBlack;
                } else if ((sector & 1) == 0) {
                    top = Math.floorMod(x + z, 3) == 0 ? polishedDeepslate : deepslateTiles;
                } else {
                    top = Math.floorMod(x + z, 3) == 0 ? stoneBricks : (((x + z) & 1) == 0 ? smoothStone : andesite);
                }

                BlockPos topPos = new BlockPos(x, this.baseY, z);
                BlockPos underPos = new BlockPos(x, this.baseY - 1, z);
                level.setBlock(topPos, top, 2);
                level.setBlock(underPos, under, 2);
                this.sectoresBloques.get(sector).add(new SectorBloque(topPos, top));
                this.sectoresBloques.get(sector).add(new SectorBloque(underPos, under));
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int manh = Math.abs(dx) + Math.abs(dz);
                if (manh > 2) {
                    continue;
                }
                int x = this.ox + dx;
                int z = this.oz + dz;
                for (int y = this.baseY - 10; y <= this.baseY + 4; y++) {
                    BlockState bs;
                    if (y <= this.baseY) {
                        bs = manh == 2 ? polishedBlack : obsidian;
                    } else if (y <= this.baseY + 3) {
                        bs = manh == 2 ? polishedBasalt : polishedDeepslate;
                    } else {
                        bs = manh == 2 ? gold : obsidian;
                    }
                    level.setBlock(new BlockPos(x, y, z), bs, 2);
                }
                if (manh <= 1) {
                    level.setBlock(new BlockPos(x, this.baseY + 5, z), manh == 0 ? obsidian : blackstoneSlab, 2);
                }
            }
        }

        for (int x = this.ox - 3; x <= this.ox + 3; x++) {
            for (int z = this.oz - 3; z <= this.oz + 3; z++) {
                double dx = (x + 0.5D) - this.hubX;
                double dz = (z + 0.5D) - this.hubZ;
                if (Math.sqrt(dx * dx + dz * dz) <= 2.55D) {
                    for (int y = this.baseY + 1; y <= this.baseY + 5; y++) {
                        colocarSiAire(level, new BlockPos(x, y, z), barrier);
                    }
                }
            }
        }

        int craterInner = this.ringRadius + 14;
        int craterOuter = this.ringRadius + 18;
        for (int x = this.ox - craterOuter; x <= this.ox + craterOuter; x++) {
            for (int z = this.oz - craterOuter; z <= this.oz + craterOuter; z++) {
                double dx = (x + 0.5D) - this.hubX;
                double dz = (z + 0.5D) - this.hubZ;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r < craterInner - 0.5D || r > craterOuter + 0.3D) {
                    continue;
                }
                double frac = (r - (craterInner - 0.5D)) / ((craterOuter + 0.3D) - (craterInner - 0.5D));
                int topY = this.baseY - 6 + (int) Math.round(frac * 5.0D);
                int vein = Math.floorMod(x * 11 + z * 5, 13);
                for (int y = this.baseY - 11; y <= topY; y++) {
                    BlockState wall;
                    if (y == topY && vein == 0 && frac < 0.72D) {
                        wall = magma;
                    } else if (y == topY) {
                        wall = frac > 0.75D ? polishedBlack : (Math.floorMod(x + z, 2) == 0 ? basalt : blackstone);
                    } else {
                        wall = ((x + y + z) & 1) == 0 ? deepslate : blackstone;
                    }
                    level.setBlock(new BlockPos(x, y, z), wall, 2);
                }
            }
        }

        int brazierR = this.ringRadius + 17;
        int[] brazierDegs = {45, 135, 225, 315};
        for (int deg : brazierDegs) {
            double rad = Math.toRadians(deg);
            int bx = this.ox + (int) Math.round(Math.cos(rad) * brazierR);
            int bz = this.oz + (int) Math.round(Math.sin(rad) * brazierR);
            for (int ddx = -1; ddx <= 1; ddx++) {
                for (int ddz = -1; ddz <= 1; ddz++) {
                    boolean esquina = Math.abs(ddx) == 1 && Math.abs(ddz) == 1;
                    for (int y = this.baseY - 4; y <= this.baseY + 1; y++) {
                        level.setBlock(new BlockPos(bx + ddx, y, bz + ddz), esquina ? polishedBlack : blackstone, 2);
                    }
                    if (ddx == 0 && ddz == 0) {
                        level.setBlock(new BlockPos(bx, this.baseY + 2, bz), shroom, 2);
                        level.setBlock(new BlockPos(bx, this.baseY + 3, bz), glassOrange, 2);
                    } else if (!esquina) {
                        level.setBlock(new BlockPos(bx + ddx, this.baseY + 2, bz + ddz), magma, 2);
                    } else {
                        level.setBlock(new BlockPos(bx + ddx, this.baseY + 2, bz + ddz), polishedBlack, 2);
                    }
                }
            }
        }

        for (int x = this.ox - this.ringRadius; x <= this.ox + this.ringRadius; x += 4) {
            for (int z = this.oz - this.ringRadius; z <= this.oz + this.ringRadius; z += 4) {
                double dx = (x + 0.5D) - this.hubX;
                double dz = (z + 0.5D) - this.hubZ;
                if (Math.sqrt(dx * dx + dz * dz) <= this.ringRadius + 1.5D) {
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
        int clearRad = this.ringRadius + 20;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = this.ox - clearRad; x <= this.ox + clearRad; x++) {
            for (int z = this.oz - clearRad; z <= this.oz + clearRad; z++) {
                for (int y = this.baseY - 13; y <= this.baseY + 18; y++) {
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
        double spawnR = this.ringRadius - 3.2D;
        return new Vec3(
                origen.getX() + 0.5D + Math.cos(ang) * spawnR,
                this.coordenadasCalculadas ? this.floorY : origen.getY() + 1.0D,
                origen.getZ() + 0.5D + Math.sin(ang) * spawnR
        );
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        int total = Math.max(1, totalJugadores);
        double ang = (Math.PI * 2.0D * indiceJugador) / total;
        double dx = -Math.cos(ang);
        double dz = -Math.sin(ang);
        return (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        ServerLevel level = server.getLevel(MomentoLugoServerManager.DIM_MOMENTO_LUGO);
        if (level == null) {
            return;
        }
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, MomentoLugoServerManager.obtenerArenaOrigen(server));
        }
        this.lowAngleDeg = 0.0D;
        this.lowSpeedDegPerSec = 52.0D;
        this.lowSign = 1.0D;
        this.highBarActive = false;
        this.highBarDeployTicks = 0;
        this.highAngleDeg = 180.0D;
        this.highSpeedDegPerSec = -38.0D;
        this.sectorTemblando = -1;
        this.ticksSectorTemblando = 0;
        this.sectoresCaidos = 0;
        for (int s = 0; s < 8; s++) {
            this.sectorStates[s] = BarridoInfernalSyncPayload.SECTOR_SOLIDO;
        }
        enviarSyncTodos(server, level, BarridoInfernalSyncPayload.FASE_PREPARACION, false);
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        calcularCoordenadas(level, origen);
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.modoUnJugador = participantes.size() == 1;
        this.datos.clear();
        this.yaEliminados.clear();
        this.caidosEsteTick.clear();
        this.ganadoresPendientes.clear();

        for (ServerPlayer sp : participantes) {
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            this.datos.put(sp.getUUID(), new DatosJugador());
        }

        this.enRespiroInicial = true;
        this.ticksRespiro = 0;
        this.enCelebracion = false;
        this.ticksCelebracion = 0;
        this.empateTotal = false;
        this.ticksJuego = 0;
        this.tierActual = 1;
        this.lowAngleDeg = 0.0D;
        this.lowSign = this.random.nextBoolean() ? 1.0D : -1.0D;
        this.lowSpeedDegPerSec = 52.0D * this.lowSign;
        this.highBarActive = false;
        this.highBarDeployTicks = 0;
        this.highAngleDeg = 180.0D;
        this.highSpeedDegPerSec = -38.0D * this.lowSign;
        this.sectorTemblando = -1;
        this.ticksSectorTemblando = 0;
        this.proximoColapsoTick = 320;
        this.sectoresCaidos = 0;
        this.estadoFreno = 0;
        this.ticksFreno = 0;
        this.proximoFrenoTick = 390;
        this.enCambioSentido = false;
        this.ticksCambioSentido = 0;
        this.proximoCambioTick = 640;
        this.alertaEvento = BarridoInfernalSyncPayload.ALERTA_NINGUNA;
        this.ticksAlertaRestantes = 0;
        this.golpeRecienteId = 0;
        this.ticksDesdeSync = 0;

        MomentoLugoServerManager.enviarTituloGlobal(server, "§6§l¡A JUGAR!", "", 2, 10, 4);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.9F, 1.15F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.BLAZE_SHOOT, SoundSource.MASTER, 0.45F, 1.25F, 0.04F)
        );
        MomentoLugoServerManager.broadcast(server, "§6[Barrido Infernal] §fSalta la barra de fuego y NO saltes bajo la barra alta!");
        enviarSyncTodos(server, level, BarridoInfernalSyncPayload.FASE_PREPARACION, false);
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
                enviarSyncTodos(server, level, BarridoInfernalSyncPayload.FASE_JUGANDO, false);
            }
            return;
        }

        this.ticksJuego++;
        if (this.ticksAlertaRestantes > 0) {
            this.ticksAlertaRestantes--;
            if (this.ticksAlertaRestantes == 0) {
                this.alertaEvento = BarridoInfernalSyncPayload.ALERTA_NINGUNA;
            }
        }

        boolean needsSync = false;
        int prevTier = this.tierActual;
        int newTier = calcularTierActual();
        if (newTier != prevTier) {
            this.tierActual = newTier;
            needsSync = true;
            if (newTier == 2 && !this.highBarActive) {
                this.highBarActive = true;
                this.highBarDeployTicks = 0;
                this.highAngleDeg = normDeg(this.lowAngleDeg + 180.0D);
                this.highSpeedDegPerSec = -38.0D * this.lowSign;
                activarAlerta(BarridoInfernalSyncPayload.ALERTA_BARRA_ALTA, 38);
                LugoJuiceHelper.sonidoCapasGlobal(
                        level,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.PISTON_EXTEND, SoundSource.MASTER, 0.95F, 0.72F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.ANVIL_PLACE, SoundSource.MASTER, 0.7F, 0.85F, 0.02F)
                );
            } else if (newTier == 4) {
                LugoJuiceHelper.sonidoCapasGlobal(
                        level,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.BEACON_POWER_SELECT, SoundSource.MASTER, 0.9F, 0.7F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.BLAZE_SHOOT, SoundSource.MASTER, 0.75F, 0.8F, 0.03F)
                );
                MomentoLugoServerManager.broadcast(server, "§c§l[MUERTE SUBITA] §fLa caldera arde al maximo!");
            }
        }

        if (this.highBarActive && this.highBarDeployTicks < TICKS_DESPLIEGUE_BARRA_ALTA) {
            this.highBarDeployTicks++;
        }

        if (this.tierActual >= 2 && this.ticksJuego >= this.proximoFrenoTick && this.estadoFreno == 0 && !this.enCambioSentido) {
            this.estadoFreno = 1;
            this.ticksFreno = 0;
            this.proximoFrenoTick = this.ticksJuego + (this.tierActual >= 4 ? 210 : 300) + this.random.nextInt(100);
            activarAlerta(BarridoInfernalSyncPayload.ALERTA_FRENO_SORPRESA, 36);
            LugoJuiceHelper.sonidoCapasGlobal(
                    level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.GRINDSTONE_USE, SoundSource.MASTER, 0.85F, 1.35F, 0.03F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.IRON_DOOR_CLOSE, SoundSource.MASTER, 0.75F, 1.55F, 0.03F)
            );
            level.sendParticles(ParticleTypes.CRIT, this.hubX, this.floorY + 1.5D, this.hubZ, 22, 1.4D, 0.8D, 1.4D, 0.14D);
            needsSync = true;
        }

        if (this.tierActual >= 3 && this.ticksJuego >= this.proximoCambioTick && !this.enCambioSentido && this.estadoFreno == 0) {
            this.enCambioSentido = true;
            this.ticksCambioSentido = 0;
            this.velAntesCambio = this.lowSpeedDegPerSec;
            this.proximoCambioTick = this.ticksJuego + (this.tierActual >= 4 ? 250 : 340) + this.random.nextInt(100);
            activarAlerta(BarridoInfernalSyncPayload.ALERTA_CAMBIO_SENTIDO, 38);
            LugoJuiceHelper.sonidoCapasGlobal(
                    level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.BEACON_POWER_SELECT, SoundSource.MASTER, 0.9F, 1.3F, 0.02F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.MASTER, 0.9F, 1.25F, 0.02F)
            );
            needsSync = true;
        }

        double baseLowMag = calcularVelocidadBajaBase();
        if (this.enCambioSentido) {
            this.ticksCambioSentido++;
            double t = Math.min(1.0D, (double) this.ticksCambioSentido / (double) TICKS_DESACELERACION_CAMBIO);
            this.lowSpeedDegPerSec = this.velAntesCambio * (1.0D - t);
            if (this.ticksCambioSentido >= TICKS_DESACELERACION_CAMBIO) {
                this.enCambioSentido = false;
                this.lowSign = -this.lowSign;
                this.lowSpeedDegPerSec = baseLowMag * this.lowSign;
                needsSync = true;
            }
        } else if (this.estadoFreno == 1) {
            this.ticksFreno++;
            this.lowSpeedDegPerSec = 8.0D * this.lowSign;
            if (this.ticksFreno >= TICKS_FRENO_SOSTENIDO) {
                this.estadoFreno = 2;
                this.ticksFreno = 0;
                this.lowSpeedDegPerSec = baseLowMag * 1.22D * this.lowSign;
                LugoJuiceHelper.sonidoPosicional(level, this.hubX, this.floorY + 1.0D, this.hubZ, SoundEvents.BLAZE_SHOOT, 0.9F, 1.35F);
                needsSync = true;
            }
        } else if (this.estadoFreno == 2) {
            this.ticksFreno++;
            double t = (double) this.ticksFreno / (double) TICKS_IMPULSO_POST_FRENO;
            double mult = Mth.lerp((float) t, 1.22F, 1.0F);
            this.lowSpeedDegPerSec = baseLowMag * mult * this.lowSign;
            if (this.ticksFreno >= TICKS_IMPULSO_POST_FRENO) {
                this.estadoFreno = 0;
                this.lowSpeedDegPerSec = baseLowMag * this.lowSign;
                needsSync = true;
            }
        } else {
            this.lowSpeedDegPerSec = baseLowMag * this.lowSign;
        }

        double prevLow = this.lowAngleDeg;
        double deltaLow = this.lowSpeedDegPerSec / 20.0D;
        this.lowAngleDeg = normDeg(this.lowAngleDeg + deltaLow);

        double prevHigh = this.highAngleDeg;
        double deltaHigh = 0.0D;
        if (this.highBarActive) {
            double highMag = calcularVelocidadAltaBase();
            this.highSpeedDegPerSec = -highMag * this.lowSign;
            deltaHigh = this.highSpeedDegPerSec / 20.0D;
            this.highAngleDeg = normDeg(this.highAngleDeg + deltaHigh);
        }

        if (tickSectores(level)) {
            needsSync = true;
        }

        if (this.ticksJuego % 3 == 0) {
            double rad = Math.toRadians(this.lowAngleDeg);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double tipR = this.ringRadius + 0.35D;
            level.sendParticles(ParticleTypes.CRIT, this.hubX + cos * tipR, this.floorY + 0.38D, this.hubZ + sin * tipR, 2, 0.10D, 0.10D, 0.10D, 0.08D);
            if (this.ticksJuego % 6 == 0) {
                level.sendParticles(ParticleTypes.SMALL_FLAME, this.hubX + cos * tipR, this.floorY + 0.38D, this.hubZ + sin * tipR, 1, 0.08D, 0.08D, 0.08D, 0.02D);
            }
        }

        if (this.tierActual >= 4 && this.ticksJuego % 4 == 0) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 3.0D + this.random.nextDouble() * (this.ringRadius + 3.0D);
            double ex = this.hubX + Math.cos(ang) * r;
            double ez = this.hubZ + Math.sin(ang) * r;
            level.sendParticles(this.random.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.LAVA, ex, this.baseY - 7.0D, ez, 2, 0.25D, 0.4D, 0.25D, 0.12D);
        }

        if (evaluarJugadores(server, level, prevLow, deltaLow, prevHigh, deltaHigh)) {
            needsSync = true;
        }

        procesarEliminaciones(server, level);
        if (this.enCelebracion) {
            return;
        }

        if (this.modoUnJugador && this.ticksJuego >= TICKS_CAMPANA_UN_JUGADOR) {
            List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
            this.ganadoresPendientes.clear();
            for (ServerPlayer sp : vivos) {
                this.ganadoresPendientes.add(sp.getUUID());
            }
            MomentoLugoServerManager.broadcast(server, "§a[Barrido Infernal] ¡Superaste los 60s en la Caldera de Fuego!");
            iniciarCelebracion(server, level);
            return;
        }

        if (this.ticksJuego % 10 == 0) {
            actualizarHud(server);
        }

        this.ticksDesdeSync++;
        if (needsSync || this.ticksDesdeSync >= TICKS_RESYNC_PERIODICO) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level, BarridoInfernalSyncPayload.FASE_JUGANDO, false);
        }
    }

    private int calcularTierActual() {
        int seg = this.ticksJuego / 20;
        if (seg < 14) {
            return 1;
        }
        if (seg < 28) {
            return 2;
        }
        if (seg < 44) {
            return 3;
        }
        return 4;
    }

    private double calcularVelocidadBajaBase() {
        double seg = this.ticksJuego / 20.0D;
        if (seg < 14.0D) {
            return Mth.lerp((float) (seg / 14.0D), 52.0F, 66.0F);
        }
        if (seg < 28.0D) {
            return Mth.lerp((float) ((seg - 14.0D) / 14.0D), 68.0F, 80.0F);
        }
        if (seg < 44.0D) {
            return Mth.lerp((float) ((seg - 28.0D) / 16.0D), 82.0F, 98.0F);
        }
        if (seg < 60.0D) {
            return Mth.lerp((float) ((seg - 44.0D) / 16.0D), 100.0F, 118.0F);
        }
        if (!this.modoUnJugador && seg > 75.0D) {
            return Math.min(146.0D, 118.0D + (seg - 75.0D) * 1.2D);
        }
        return 118.0D;
    }

    private double calcularVelocidadAltaBase() {
        double seg = this.ticksJuego / 20.0D;
        if (seg < 28.0D) {
            return Mth.lerp((float) ((seg - 14.0D) / 14.0D), 38.0F, 48.0F);
        }
        if (seg < 44.0D) {
            return Mth.lerp((float) ((seg - 28.0D) / 16.0D), 48.0F, 56.0F);
        }
        if (!this.modoUnJugador && seg > 75.0D) {
            return Math.min(72.0D, 56.0F + (seg - 75.0F) * 0.5D);
        }
        return 56.0D;
    }

    private int objetivoCaidosPorTier() {
        return switch (this.tierActual) {
            case 1 -> 0;
            case 2 -> 2;
            case 3 -> 4;
            default -> 6;
        };
    }

    private boolean tickSectores(ServerLevel level) {
        if (this.sectorTemblando >= 0) {
            this.ticksSectorTemblando++;
            if (this.ticksSectorTemblando <= 30) {
                boolean parpadeo = (this.ticksSectorTemblando / 5) % 2 == 0;
                pintarSector(level, this.sectorTemblando, parpadeo ? Blocks.DYED_TERRACOTTA.red().defaultBlockState() : null);
                if (this.ticksSectorTemblando % 10 == 0) {
                    LugoJuiceHelper.sonidoPosicional(level, this.hubX, this.floorY, this.hubZ, SoundEvents.STONE_BREAK, 0.55F, 0.72F);
                }
            } else if (this.ticksSectorTemblando <= 50) {
                boolean rojo = (this.ticksSectorTemblando / 3) % 2 == 0;
                pintarSector(level, this.sectorTemblando, rojo ? Blocks.CONCRETE.red().defaultBlockState() : Blocks.CONCRETE.black().defaultBlockState());
                if (this.ticksSectorTemblando % 6 == 0) {
                    double rad = Math.toRadians(this.sectorTemblando * 45.0D + 22.5D);
                    double sx = this.hubX + Math.cos(rad) * (this.ringRadius * 0.65D);
                    double sz = this.hubZ + Math.sin(rad) * (this.ringRadius * 0.65D);
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, sx, this.floorY + 0.15D, sz, 6, 0.9D, 0.2D, 0.9D, 0.03D);
                }
            } else if (this.ticksSectorTemblando < TICKS_AVISO_SECTOR) {
                boolean rojo = this.ticksSectorTemblando % 2 == 0;
                pintarSector(level, this.sectorTemblando, rojo ? Blocks.CONCRETE.red().defaultBlockState() : Blocks.CONCRETE.white().defaultBlockState());
                if (this.ticksSectorTemblando % 3 == 0) {
                    float pitch = 1.0F + ((this.ticksSectorTemblando - 50) / 14.0F) * 0.75F;
                    LugoJuiceHelper.sonidoCapasGlobal(level, new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.75F, pitch, 0.02F));
                }
            } else {
                colapsarSector(level, this.sectorTemblando);
                this.sectorStates[this.sectorTemblando] = BarridoInfernalSyncPayload.SECTOR_CAIDO;
                this.sectorTemblando = -1;
                this.ticksSectorTemblando = 0;
                this.sectoresCaidos++;
                this.proximoColapsoTick = this.ticksJuego + (this.tierActual >= 4 ? 105 : 130);
                return true;
            }
            return false;
        }

        if (this.sectoresCaidos < objetivoCaidosPorTier() && this.ticksJuego >= this.proximoColapsoTick) {
            int elegido = elegirSectorAColapsar();
            if (elegido >= 0) {
                this.sectorTemblando = elegido;
                this.ticksSectorTemblando = 0;
                this.sectorStates[elegido] = BarridoInfernalSyncPayload.SECTOR_TEMBLANDO;
                activarAlerta(BarridoInfernalSyncPayload.ALERTA_SECTOR_CAYENDO, 38);
                LugoJuiceHelper.sonidoCapasGlobal(level, new LugoJuiceHelper.CapaSonido(SoundEvents.STONE_BREAK, SoundSource.MASTER, 0.85F, 0.65F, 0.03F));
                return true;
            }
        }
        return false;
    }

    private int elegirSectorAColapsar() {
        List<Integer> candidatos = new ArrayList<>();
        for (int s = 0; s < 8; s++) {
            if (this.sectorStates[s] != BarridoInfernalSyncPayload.SECTOR_SOLIDO) {
                continue;
            }
            boolean[] simulado = new boolean[8];
            int vivos = 0;
            for (int i = 0; i < 8; i++) {
                simulado[i] = (i != s) && this.sectorStates[i] == BarridoInfernalSyncPayload.SECTOR_SOLIDO;
                if (simulado[i]) {
                    vivos++;
                }
            }
            if (vivos >= 2 && esArcoContiguo(simulado)) {
                candidatos.add(s);
            }
        }
        if (candidatos.isEmpty()) {
            return -1;
        }
        return candidatos.get(this.random.nextInt(candidatos.size()));
    }

    private boolean esArcoContiguo(boolean[] solid) {
        int count = 0;
        int transitions = 0;
        for (int i = 0; i < 8; i++) {
            if (solid[i]) {
                count++;
            }
            if (solid[i] != solid[(i + 1) & 7]) {
                transitions++;
            }
        }
        return count > 0 && (transitions == 0 || transitions == 2);
    }

    private void pintarSector(ServerLevel level, int sector, BlockState override) {
        for (SectorBloque sb : this.sectoresBloques.get(sector)) {
            if (sb.pos.getY() == this.baseY) {
                level.setBlock(sb.pos, override != null ? override : sb.original, 2);
            }
        }
    }

    private void colapsarSector(ServerLevel level, int sector) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (SectorBloque sb : this.sectoresBloques.get(sector)) {
            level.setBlock(sb.pos, air, 2);
        }
        double rad = Math.toRadians(sector * 45.0D + 22.5D);
        double sx = this.hubX + Math.cos(rad) * (this.ringRadius * 0.65D);
        double sz = this.hubZ + Math.sin(rad) * (this.ringRadius * 0.65D);
        level.sendParticles(ParticleTypes.CLOUD, sx, this.floorY, sz, 22, 1.5D, 0.35D, 1.5D, 0.08D);
        level.sendParticles(ParticleTypes.CRIT, sx, this.floorY + 0.1D, sz, 16, 1.4D, 0.4D, 1.4D, 0.14D);
        LugoJuiceHelper.sonidoPosicional(level, sx, this.floorY, sz, SoundEvents.GENERIC_EXPLODE.value(), 0.85F, 0.85F);
        LugoJuiceHelper.ondaSuelo(level, sx, this.floorY + 0.05D, sz, 0.6F, 4.8F, 360, 0xFF5722);
    }

    private boolean evaluarJugadores(
            MinecraftServer server, ServerLevel level,
            double prevLow, double deltaLow,
            double prevHigh, double deltaHigh
    ) {
        boolean hitOcurrio = false;
        boolean highActivaParaHit = this.highBarActive && getHighDeployProgress() >= 0.95F;
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);

        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datos.get(sp.getUUID());
            if (d == null || d.cayendo) {
                continue;
            }
            if (d.hitCooldown > 0) {
                d.hitCooldown--;
            }
            if (d.jumpCooldown > 0) {
                d.jumpCooldown--;
            }
            if (d.sparkTrailTicks > 0) {
                d.sparkTrailTicks--;
                level.sendParticles(ParticleTypes.SMALL_FLAME, sp.getX(), sp.getY() + 0.6D, sp.getZ(), 2, 0.2D, 0.3D, 0.2D, 0.03D);
            }

            double dx = sp.getX() - this.hubX;
            double dz = sp.getZ() - this.hubZ;
            double r = Math.sqrt(dx * dx + dz * dz);
            double py = sp.getY();

            if (r >= 2.35D && r <= this.ringRadius + 0.55D && py >= this.floorY - 0.8D && py <= this.floorY + 3.2D) {
                double pDeg = normDeg(Math.toDegrees(Math.atan2(dz, dx)));
                if (hitSweptAngle(pDeg, prevLow, deltaLow, BAR_HALF_WIDTH_DEG)) {
                    if (py < this.floorY + 0.58D && d.hitCooldown == 0) {
                        aplicarGolpeBarra(level, sp, d, this.lowAngleDeg, this.lowSpeedDegPerSec, false);
                        hitOcurrio = true;
                    } else if (py >= this.floorY + 0.58D && d.jumpCooldown == 0) {
                        d.jumpCooldown = TICKS_COOLDOWN_SALTO;
                        d.saltos++;
                        d.racha++;
                        if (d.racha > d.mejorRacha) {
                            d.mejorRacha = d.racha;
                        }
                        float pitch = Math.min(1.85F, 1.05F + d.racha * 0.06F);
                        LugoJuiceHelper.sonidoPosicional(level, sp.getX(), py, sp.getZ(), SoundEvents.NOTE_BLOCK_PLING.value(), 0.45F, pitch);
                        level.sendParticles(ParticleTypes.END_ROD, sp.getX(), py - 0.1D, sp.getZ(), 4, 0.22D, 0.08D, 0.22D, 0.03D);
                    }
                }

                if (highActivaParaHit && d.hitCooldown == 0 && hitSweptAngle(pDeg, prevHigh, deltaHigh, BAR_HALF_WIDTH_DEG)) {
                    if (py > this.floorY + 0.22D && py < this.floorY + 2.55D) {
                        aplicarGolpeBarra(level, sp, d, this.highAngleDeg, this.highSpeedDegPerSec, true);
                        hitOcurrio = true;
                    }
                }
            }

            boolean tocoLava = py <= this.baseY - 6.0D;
            boolean fueraDeAnillo = r > this.ringRadius + 1.8D
                    && (sp.onGround()
                    || !level.getBlockState(BlockPos.containing(sp.getX(), py - 0.15D, sp.getZ())).isAir()
                    || r >= this.ringRadius + 12.5D);
            if (tocoLava || fueraDeAnillo) {
                double impactY = tocoLava ? this.baseY - 7.0D : py;
                eliminarEnCaldera(server, level, sp, d, impactY);
                hitOcurrio = true;
            }
        }
        return hitOcurrio;
    }

    private void eliminarEnCaldera(MinecraftServer server, ServerLevel level, ServerPlayer sp, DatosJugador d, double impactY) {
        d.cayendo = true;
        d.splashEmitido = true;
        d.ticksPostSplash = 0;
        d.splashX = sp.getX();
        d.splashY = impactY;
        d.splashZ = sp.getZ();
        d.pinY = Math.max(this.baseY - 3.0D, impactY + 2.5D);

        sp.setDeltaMovement(Vec3.ZERO);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp.getId(), Vec3.ZERO));
        sp.resetFallDistance();
        sp.setNoGravity(true);
        sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 140, 0, false, false, false));
        sp.teleportTo(level, d.splashX, d.pinY, d.splashZ, Set.of(), sp.getYRot(), sp.getXRot(), true);

        level.sendParticles(ParticleTypes.LAVA, d.splashX, d.splashY, d.splashZ, 32, 0.85D, 0.35D, 0.85D, 0.20D);
        level.sendParticles(ParticleTypes.FLAME, d.splashX, d.splashY, d.splashZ, 44, 0.95D, 0.45D, 0.95D, 0.18D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, d.splashX, d.splashY + 0.2D, d.splashZ, 12, 0.65D, 0.3D, 0.65D, 0.06D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, d.splashX, d.splashY + 0.2D, d.splashZ, 12, 0.7D, 0.35D, 0.7D, 0.08D);
        LugoJuiceHelper.sonidoPosicionalCapas(
                level, d.splashX, d.splashY, d.splashZ,
                new LugoJuiceHelper.CapaSonido(SoundEvents.LAVA_EXTINGUISH, SoundSource.MASTER, 1.0F, 0.90F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.GENERIC_BURN, SoundSource.MASTER, 0.95F, 0.85F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.BLAZE_HURT, SoundSource.MASTER, 0.90F, 0.75F, 0.04F)
        );
        MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " cayo a la Caldera de Fuego!");
        this.caidosEsteTick.add(sp.getUUID());
    }

    private void aplicarGolpeBarra(ServerLevel level, ServerPlayer sp, DatosJugador d, double angleDeg, double speedDegPerSec, boolean esBarraAlta) {
        d.hitCooldown = TICKS_COOLDOWN_GOLPE;
        d.racha = 0;
        d.sparkTrailTicks = 12;

        double comboMult = (this.ticksJuego - d.lastHitTick <= 50) ? 1.20D : 1.0D;
        d.lastHitTick = this.ticksJuego;

        double rad = Math.toRadians(angleDeg);
        double sign = speedDegPerSec >= 0.0D ? 1.0D : -1.0D;
        double tanX = -Math.sin(rad) * sign;
        double tanZ = Math.cos(rad) * sign;
        double radX = sp.getX() - this.hubX;
        double radZ = sp.getZ() - this.hubZ;
        double rLen = Math.max(0.01D, Math.sqrt(radX * radX + radZ * radZ));
        radX /= rLen;
        radZ /= rLen;

        double tanForce;
        double radForce;
        double vy;
        if (esBarraAlta) {
            tanForce = 0.85D + (this.tierActual - 1) * 0.065D;
            radForce = 0.40D + (this.tierActual - 1) * 0.04D;
            vy = 0.15D;
        } else {
            tanForce = switch (this.tierActual) {
                case 1 -> 0.88D;
                case 2 -> 1.05D;
                case 3 -> 1.20D;
                default -> 1.36D;
            };
            radForce = switch (this.tierActual) {
                case 1 -> 0.32D;
                case 2 -> 0.42D;
                case 3 -> 0.54D;
                default -> 0.64D;
            };
            vy = 0.42D + (this.tierActual - 1) * 0.027D;
        }

        double vx = (tanX * tanForce + radX * radForce) * comboMult;
        double vz = (tanZ * tanForce + radZ * radForce) * comboMult;
        Vec3 impulse = new Vec3(vx, vy, vz);

        sp.setDeltaMovement(impulse);
        sp.needsSync = true;
        sp.connection.send(new ClientboundSetEntityMotionPacket(sp.getId(), impulse));
        sp.clearFire();

        this.golpeRecienteId++;
        this.ultimoImpactoX = sp.getX();
        this.ultimoImpactoY = sp.getY();
        this.ultimoImpactoZ = sp.getZ();

        level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 0.5D, sp.getZ(), 18, 0.45D, 0.4D, 0.45D, 0.14D);
        level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 0.6D, sp.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.18D);
        LugoJuiceHelper.sonidoPosicionalCapas(
                level, sp.getX(), sp.getY(), sp.getZ(),
                new LugoJuiceHelper.CapaSonido(SoundEvents.BLAZE_SHOOT, SoundSource.MASTER, 0.9F, 1.1F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.ANVIL_LAND, SoundSource.MASTER, 0.55F, 1.35F, 0.04F)
        );
    }

    private void procesarEliminaciones(MinecraftServer server, ServerLevel level) {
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
                pinned.connection.send(new ClientboundSetEntityMotionPacket(pinned.getId(), Vec3.ZERO));
                pinned.resetFallDistance();
                if (pinned.distanceToSqr(d.splashX, d.pinY, d.splashZ) > 0.04D) {
                    pinned.teleportTo(level, d.splashX, d.pinY, d.splashZ, Set.of(), pinned.getYRot(), pinned.getXRot(), true);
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
            if (this.modoUnJugador) {
                int seg = this.ticksJuego / 20;
                MomentoLugoServerManager.broadcast(server, "§e[Barrido Infernal] Sobreviviste §6" + seg + "s §een la Caldera de Fuego!");
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            if (sp != null) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayo a la Caldera de Fuego");
            }
        }

        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            this.ganadoresPendientes.clear();
            if (!ultimosCaidos.isEmpty()) {
                this.ganadoresPendientes.addAll(ultimosCaidos);
            } else {
                this.ganadoresPendientes.addAll(listos);
            }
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
        LugoJuiceHelper.efectoVictoria(level, this.hubX, this.floorY + 1.0D, this.hubZ);
        enviarSyncTodos(server, level, BarridoInfernalSyncPayload.FASE_CELEBRACION, true);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        this.ticksCelebracion++;
        if (this.ticksCelebracion % 12 == 0) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 3.0D + this.random.nextDouble() * this.ringRadius;
            double fx = this.hubX + Math.cos(ang) * r;
            double fz = this.hubZ + Math.sin(ang) * r;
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

    private void activarAlerta(int tipo, int durTicks) {
        this.alertaEvento = tipo;
        this.ticksAlertaRestantes = durTicks;
    }

    private float getHighDeployProgress() {
        if (!this.highBarActive) {
            return 0.0F;
        }
        return Mth.clamp((float) this.highBarDeployTicks / (float) TICKS_DESPLIEGUE_BARRA_ALTA, 0.0F, 1.0F);
    }

    private int construirSectorMask() {
        int mask = 0;
        for (int s = 0; s < 8; s++) {
            mask |= (this.sectorStates[s] & 3) << (s * 2);
        }
        return mask;
    }

    private void actualizarHud(MinecraftServer server) {
        int vivos = MomentoLugoServerManager.getParticipantesVivos(server).size();
        int seg = this.modoUnJugador
                ? Math.max(0, (TICKS_CAMPANA_UN_JUGADOR - this.ticksJuego + 19) / 20)
                : this.ticksJuego / 20;
        int totalSeg = this.modoUnJugador ? 60 : Math.max(60, seg + 1);
        String sub = "Tier " + this.tierActual + " | Vivos: " + vivos + " | Sectores: " + (8 - this.sectoresCaidos);
        MomentoLugoServerManager.enviarHudPersonalizado(server, sub, seg, totalSeg, 0xFF6B1A);
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level, int fase, boolean enfocarCamara) {
        String dimId = level.dimension().identifier().toString();
        int seg = this.modoUnJugador
                ? Math.max(0, (TICKS_CAMPANA_UN_JUGADOR - this.ticksJuego + 19) / 20)
                : this.ticksJuego / 20;
        int mask = construirSectorMask();
        int warnMs = this.sectorTemblando >= 0 ? this.ticksSectorTemblando * 50 : 0;
        float deploy = getHighDeployProgress();

        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.estaEnMomentoLugo(viewer.getUUID())) {
                continue;
            }
            DatosJugador dj = this.datos.get(viewer.getUUID());
            int saltos = dj != null ? dj.saltos : 0;
            int racha = dj != null ? dj.racha : 0;
            boolean viewerCaido = dj != null && dj.cayendo;
            int faseViewer = viewerCaido ? BarridoInfernalSyncPayload.FASE_CAIDO : fase;
            boolean focusViewer = viewerCaido || enfocarCamara;
            double impX = viewerCaido ? dj.splashX : this.ultimoImpactoX;
            double impY = viewerCaido ? dj.splashY : this.ultimoImpactoY;
            double impZ = viewerCaido ? dj.splashZ : this.ultimoImpactoZ;
            ServerPlayNetworking.send(viewer, new BarridoInfernalSyncPayload(
                    true, dimId, this.hubX, this.floorY, this.hubZ, this.ringRadius,
                    faseViewer, this.tierActual, seg, saltos, racha,
                    (float) this.lowAngleDeg, (float) this.lowSpeedDegPerSec,
                    this.highBarActive, deploy, (float) this.highAngleDeg, (float) this.highSpeedDegPerSec,
                    mask, warnMs, viewerCaido ? BarridoInfernalSyncPayload.ALERTA_NINGUNA : this.alertaEvento,
                    this.golpeRecienteId, impX, impY, impZ,
                    focusViewer
            ));
        }
    }

    private static double normDeg(double deg) {
        double r = deg % 360.0D;
        return r < 0.0D ? r + 360.0D : r;
    }

    private static double wrapDiff(double a, double b) {
        double d = (a - b) % 360.0D;
        if (d >= 180.0D) {
            d -= 360.0D;
        } else if (d < -180.0D) {
            d += 360.0D;
        }
        return d;
    }

    private static boolean hitSweptAngle(double pDeg, double prevDeg, double deltaDeg, double halfWidthDeg) {
        double rel = wrapDiff(pDeg, prevDeg);
        if (deltaDeg >= 0.0D) {
            return rel >= -halfWidthDeg && rel <= deltaDeg + halfWidthDeg;
        }
        return rel <= halfWidthDeg && rel >= deltaDeg - halfWidthDeg;
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        player.setNoGravity(false);
        player.setDeltaMovement(Vec3.ZERO);
        player.clearFire();
        player.removeAllEffects();
        player.resetFallDistance();
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.datos.clear();
        this.yaEliminados.clear();
        this.caidosEsteTick.clear();
        this.ganadoresPendientes.clear();
        BarridoInfernalSyncPayload off = BarridoInfernalSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.setNoGravity(false);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.clearFire();
            sp.removeAllEffects();
            sp.resetFallDistance();
            ServerPlayNetworking.send(sp, off);
        }
    }
}
