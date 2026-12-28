package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PescaTesorosMinijuego implements MinijuegoLugo {

    private static final int DURACION_TOTAL_TICKS = 1200;
    private static final int OLEADA_DORADA_TICKS = 300;
    private static final int TICKS_CELEBRACION = 25;
    private static final int TICKS_VUELO = 8;
    private static final int TICKS_EN_AGUA = 5;
    private static final int TICKS_RECOGER_CAPTURA = 8;
    private static final int TICKS_RECOGER_VACIO = 6;
    private static final int TICKS_ATURDIDO = 24;
    private static final int TICKS_BOT_CARGA = 11;
    private static final int SYNC_INTERVAL_TICKS = 3;
    private static final int HUD_INTERVAL_TICKS = 10;
    private static final int SEA_RADIUS = 42;

    private static final float[] MELODIA_TROPICAL = {
            1.0F, 1.122F, 1.260F, 1.498F, 1.682F, 1.498F, 1.260F, 1.122F
    };

    private static final class DatosJugador {
        int puntos;
        int racha;
        long ordenAlcanzado;
        int estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
        int aturdidoTicks;
        double spawnX;
        double spawnZ;
        boolean tieneSpawn;
    }

    private static final class BotPescador {
        final int botId;
        final String nombre;
        final int colorRgb;
        final double x;
        final double z;
        float yawDeg = 180.0F;
        int puntos;
        int racha;
        int estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
        int aturdidoTicks;
        int cooldownTicks;
        boolean cargando;
        int cargaTicksRestantes;
        double aimTargetX;
        double aimTargetZ;

        BotPescador(int botId, String nombre, int colorRgb, double x, double z, int initialCooldown) {
            this.botId = botId;
            this.nombre = nombre;
            this.colorRgb = colorRgb;
            this.x = x;
            this.z = z;
            this.cooldownTicks = initialCooldown;
        }
    }

    private static final class ObjetoLaguna {
        final int itemId;
        final int tipo;
        final int carril;
        double x;
        double z;
        double vx;
        boolean atrapado;
        int faseAnim;

        ObjetoLaguna(int itemId, int tipo, int carril, double x, double z, double vx, int faseAnim) {
            this.itemId = itemId;
            this.tipo = tipo;
            this.carril = carril;
            this.x = x;
            this.z = z;
            this.vx = vx;
            this.faseAnim = faseAnim;
        }
    }

    private static final class LanzamientoActivo {
        final int castId;
        final UUID ownerId;
        final int botId;
        double startX;
        double startY;
        double startZ;
        final double targetX;
        final double targetZ;
        int estado = PescaTesorosSyncPayload.CAST_VOLANDO;
        int ticksEstado;
        int duracionEstado = TICKS_VUELO;
        int tipoCapturado = -1;
        int capturedItemId = -1;

        LanzamientoActivo(int castId, UUID ownerId, int botId, double startX, double startY, double startZ, double targetX, double targetZ) {
            this.castId = castId;
            this.ownerId = ownerId;
            this.botId = botId;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetX = targetX;
            this.targetZ = targetZ;
        }

        float getProgress() {
            return Mth.clamp((float) this.ticksEstado / (float) Math.max(1, this.duracionEstado), 0.0F, 1.0F);
        }
    }

    private record FilaClasificacion(String nombre, int puntos, boolean esJugador) {
    }

    private final RandomSource random = RandomSource.create();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Map<UUID, DatosJugador> datosJugadores = new HashMap<>();
    private final List<BotPescador> bots = new ArrayList<>();
    private final List<ObjetoLaguna> objetos = new ArrayList<>();
    private final List<LanzamientoActivo> lanzamientos = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();

    private int ox;
    private int oz;
    private int baseY;
    private int pierZInt;
    private double centerX;
    private double pierY;
    private double waterY;
    private double pierZ;
    private int pierHalfWidth = 9;
    private int lagoonHalfW = 16;
    private boolean coordenadasCalculadas;

    private int fase = PescaTesorosSyncPayload.FASE_INACTIVO;
    private boolean modoUnJugador;
    private int tiempoRestanteTicks = DURACION_TOTAL_TICKS;
    private int celebracionTicks;
    private boolean oleadaDorada;
    private boolean orientacionPrepAplicada;
    private int nextItemId = 1;
    private int nextCastId = 1;
    private long secuenciaEmpate;
    private int ticksDesdeSync;
    private int ticksDesdeHud;
    private int musicTimer;
    private int musicStep;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.PESCA_TESOROS;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public float getSpawnYawInicial() {
        return 180.0F;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.pierHalfWidth = (totalParticipantes <= 8) ? 9 : 14;
        this.lagoonHalfW = (this.pierHalfWidth <= 9) ? 16 : 22;
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.ox = origen.getX();
        this.oz = origen.getZ();
        this.baseY = Math.max(level.getMinY() + 18, Math.min(origen.getY(), level.getMaxY() - 32));
        this.pierZInt = this.oz + 8;
        this.centerX = this.ox + 0.5D;
        this.pierY = this.baseY + 1.0D;
        this.waterY = this.baseY + 0.0D;
        this.pierZ = this.pierZInt + 0.0D;
        this.coordenadasCalculadas = true;
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    private int hash2(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        return h ^ (h >> 16);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);

        BlockState oakPlanks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState darkOakPlanks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState spruceSlabTop = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState spruceSlabBot = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState spruceStairs = Blocks.SPRUCE_STAIRS.defaultBlockState();
        BlockState strippedSpruce = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        BlockState spruceFence = Blocks.SPRUCE_FENCE.defaultBlockState();
        BlockState darkOakFence = Blocks.DARK_OAK_FENCE.defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState hay = Blocks.HAY_BLOCK.defaultBlockState();
        BlockState trapdoor = Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
        BlockState lantern = Blocks.LANTERN.defaultBlockState();
        BlockState lanternHanging = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState barrier = Blocks.BARRIER.defaultBlockState();
        BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
        BlockState smoothSandstone = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        BlockState sandstoneSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState prismarine = Blocks.PRISMARINE.defaultBlockState();
        BlockState prismarineBricks = Blocks.PRISMARINE_BRICKS.defaultBlockState();
        BlockState blueTerracotta = Blocks.DYED_TERRACOTTA.blue().defaultBlockState();
        BlockState brownTerracotta = Blocks.DYED_TERRACOTTA.brown().defaultBlockState();
        BlockState pinkTerracotta = Blocks.DYED_TERRACOTTA.pink().defaultBlockState();
        BlockState limeTerracotta = Blocks.DYED_TERRACOTTA.lime().defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState lightBlueGlass = Blocks.STAINED_GLASS.lightBlue().defaultBlockState();
        BlockState cyanGlass = Blocks.STAINED_GLASS.cyan().defaultBlockState();
        BlockState blueGlass = Blocks.STAINED_GLASS.blue().defaultBlockState();
        BlockState yellowGlass = Blocks.STAINED_GLASS.yellow().defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState jungleLog = Blocks.JUNGLE_LOG.defaultBlockState();
        BlockState jungleLeaves = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState azaleaLeaves = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState flowAzaleaLeaves = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState oakLeaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState whiteConcrete = Blocks.CONCRETE.white().defaultBlockState();
        BlockState redConcrete = Blocks.CONCRETE.red().defaultBlockState();
        BlockState magentaConcrete = Blocks.CONCRETE.magenta().defaultBlockState();
        BlockState orangeConcrete = Blocks.CONCRETE.orange().defaultBlockState();
        BlockState yellowConcrete = Blocks.CONCRETE.yellow().defaultBlockState();
        BlockState whiteWool = Blocks.WOOL.white().defaultBlockState();
        BlockState redWool = Blocks.WOOL.red().defaultBlockState();
        BlockState cyanWool = Blocks.WOOL.cyan().defaultBlockState();
        BlockState light15 = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);

        int bayCenterZ = this.pierZInt - 10;
        int zMinLagoon = this.pierZInt - 23;
        int zMaxLagoon = this.pierZInt - 1;

        for (int dx = -SEA_RADIUS; dx <= SEA_RADIUS; dx++) {
            for (int dz = -SEA_RADIUS; dz <= SEA_RADIUS; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > SEA_RADIUS + 0.3D) {
                    continue;
                }
                int x = this.ox + dx;
                int z = bayCenterZ + dz;
                int h = Math.abs(hash2(x, z));

                boolean enZonaPescable = Math.abs(dx) <= this.lagoonHalfW && z >= zMinLagoon && z <= zMaxLagoon;
                if (enZonaPescable) {
                    colocarBloque(level, new BlockPos(x, this.baseY - 5, z), sandstone);
                    boolean esCarril = (z == this.pierZInt - 9 || z == this.pierZInt - 15) && (h % 3 != 0);
                    boolean esLuzAislada = (h % 47 == 0);
                    BlockState fondo;
                    if (esLuzAislada) {
                        fondo = seaLantern;
                    } else if (esCarril) {
                        fondo = prismarineBricks;
                    } else if (h % 7 == 0) {
                        fondo = prismarine;
                    } else if (h % 4 == 0) {
                        fondo = smoothSandstone;
                    } else {
                        fondo = sand;
                    }
                    colocarBloque(level, new BlockPos(x, this.baseY - 4, z), fondo);
                    colocarBloque(level, new BlockPos(x, this.baseY - 2, z), cyanGlass);
                    colocarBloque(level, new BlockPos(x, this.baseY - 1, z), lightBlueGlass);
                } else if (dist <= 31.0D) {
                    BlockState fondo = (h % 3 == 0) ? prismarine : prismarineBricks;
                    colocarBloque(level, new BlockPos(x, this.baseY - 4, z), fondo);
                    colocarBloque(level, new BlockPos(x, this.baseY - 2, z), blueGlass);
                    colocarBloque(level, new BlockPos(x, this.baseY - 1, z), cyanGlass);
                } else {
                    BlockState fondo = (h % 2 == 0) ? blueTerracotta : prismarineBricks;
                    colocarBloque(level, new BlockPos(x, this.baseY - 4, z), fondo);
                    colocarBloque(level, new BlockPos(x, this.baseY - 2, z), blueGlass);
                    colocarBloque(level, new BlockPos(x, this.baseY - 1, z), blueGlass);
                }
            }
        }

        int xMinPier = this.ox - this.pierHalfWidth;
        int xMaxPier = this.ox + this.pierHalfWidth;
        int zMinPier = this.pierZInt;
        int zMaxPier = this.pierZInt + 4;

        for (int x = this.ox - (this.lagoonHalfW + 18); x <= this.ox + (this.lagoonHalfW + 18); x++) {
            for (int z = this.pierZInt - 16; z <= this.pierZInt + 20; z++) {
                double dx = x - this.ox;
                double dz = z - bayCenterZ;
                if (Math.hypot(dx, dz) > SEA_RADIUS - 0.5D) {
                    continue;
                }
                int absDx = Math.abs(x - this.ox);
                boolean enFrenteLago = absDx <= this.lagoonHalfW + 1 && z < this.pierZInt;
                if (enFrenteLago) {
                    continue;
                }
                double wave = Math.sin(x * 0.24D) * 1.8D + Math.cos(z * 0.21D) * 1.4D;
                boolean esPlayaTrasera = z >= this.pierZInt + 3 + (int) Math.round(wave * 0.6D);
                double flankCurve = this.lagoonHalfW + 3.2D + wave - Math.max(0.0D, (this.pierZInt + 2 - z) * 0.35D);
                boolean esFlanco = absDx >= flankCurve && z >= this.pierZInt - 15 && z <= this.pierZInt + 16;

                if (!esPlayaTrasera && !esFlanco) {
                    continue;
                }
                if (x >= xMinPier && x <= xMaxPier && z >= zMinPier && z <= zMaxPier) {
                    continue;
                }
                int h = Math.abs(hash2(x, z));
                int elev = 0;
                double shoreDist = esPlayaTrasera ? (z - (this.pierZInt + 3.0D + wave * 0.6D)) : (absDx - flankCurve);
                if (shoreDist > 8.5D) {
                    elev = 3 + (h % 3);
                } else if (shoreDist > 5.0D) {
                    elev = 2 + (h % 2);
                } else if (shoreDist > 2.0D) {
                    elev = 1;
                }
                if (esPlayaTrasera && absDx <= this.pierHalfWidth + 1 && z <= this.pierZInt + 7) {
                    elev = 0;
                }

                for (int y = this.baseY - 4; y <= this.baseY + elev; y++) {
                    BlockState b;
                    if (y == this.baseY + elev) {
                        if (elev >= 3) {
                            b = (h % 3 == 0) ? moss : (h % 2 == 0 ? andesite : mossyCobble);
                        } else if (elev == 2) {
                            b = (h % 4 == 0) ? moss : ((h % 2 == 0) ? stone : cobble);
                        } else if (elev == 1) {
                            b = (h % 3 == 0) ? smoothSandstone : sand;
                        } else {
                            b = (h % 5 == 0) ? smoothSandstone : sand;
                        }
                    } else if (elev >= 2 && y >= this.baseY + 1) {
                        b = (h % 2 == 0) ? stone : andesite;
                    } else {
                        b = sandstone;
                    }
                    colocarBloque(level, new BlockPos(x, y, z), b);
                }

                if (elev == 0 && shoreDist < 1.2D && h % 3 == 0) {
                    colocarBloque(level, new BlockPos(x, this.baseY + 1, z), sandstoneSlab);
                } else if (elev >= 2 && h % 9 == 0) {
                    BlockState arbusto = (h % 27 == 0) ? flowAzaleaLeaves : ((h % 18 == 0) ? azaleaLeaves : oakLeaves);
                    colocarBloque(level, new BlockPos(x, this.baseY + elev + 1, z), arbusto);
                } else if (elev >= 1 && elev <= 2 && h % 19 == 0) {
                    BlockState flor = switch (h % 5) {
                        case 0 -> magentaConcrete;
                        case 1 -> orangeConcrete;
                        case 2 -> yellowConcrete;
                        case 3 -> pinkTerracotta;
                        default -> limeTerracotta;
                    };
                    colocarBloque(level, new BlockPos(x, this.baseY + elev + 1, z), flor);
                }
            }
        }

        for (int x = xMinPier; x <= xMaxPier; x++) {
            for (int z = zMinPier; z <= zMaxPier; z++) {
                int h = Math.abs(hash2(x, z));
                BlockState tabla;
                if (z == zMinPier) {
                    tabla = spruceSlabTop;
                } else if ((z == zMaxPier || x == xMinPier || x == xMaxPier)) {
                    tabla = sprucePlanks;
                } else {
                    tabla = (h % 3 == 0) ? sprucePlanks : oakPlanks;
                }
                colocarBloque(level, new BlockPos(x, this.baseY, z), tabla);

                boolean esPoste = (z == zMinPier || z == zMaxPier) && (x == xMinPier || x == xMaxPier || Math.floorMod(x - this.ox, 4) == 0);
                if (esPoste) {
                    for (int y = this.baseY - 5; y <= this.baseY - 1; y++) {
                        colocarBloque(level, new BlockPos(x, y, z), strippedSpruce);
                    }
                }
                boolean esBarandal = (z == zMaxPier) || (x == xMinPier && z > zMinPier) || (x == xMaxPier && z > zMinPier);
                if (esBarandal) {
                    colocarBloque(level, new BlockPos(x, this.baseY + 1, z), spruceFence);
                }
            }
        }

        for (int x = xMinPier; x <= xMaxPier; x += 6) {
            for (int dy = 1; dy <= 4; dy++) {
                colocarBloque(level, new BlockPos(x, this.baseY + dy, zMaxPier), strippedSpruce);
            }
            colocarBloque(level, new BlockPos(x, this.baseY + 4, zMaxPier - 1), spruceFence);
            colocarBloque(level, new BlockPos(x, this.baseY + 3, zMaxPier - 1), lanternHanging);
        }

        colocarBloque(level, new BlockPos(xMinPier + 1, this.baseY + 1, zMaxPier - 1), barrel);
        colocarBloque(level, new BlockPos(xMinPier + 2, this.baseY + 1, zMaxPier - 1), hay);
        colocarBloque(level, new BlockPos(xMinPier + 1, this.baseY + 2, zMaxPier - 1), lantern);
        colocarBloque(level, new BlockPos(xMaxPier - 1, this.baseY + 1, zMaxPier - 1), barrel);
        colocarBloque(level, new BlockPos(xMaxPier - 2, this.baseY + 1, zMaxPier - 1), oakPlanks);
        colocarBloque(level, new BlockPos(xMaxPier - 2, this.baseY + 2, zMaxPier - 1), trapdoor);
        colocarBloque(level, new BlockPos(xMaxPier - 1, this.baseY + 2, zMaxPier - 1), barrel);

        construirToldoLateral(level, xMinPier - 1, zMaxPier - 1, -1, strippedSpruce, redWool, whiteWool, barrel, lanternHanging);
        construirToldoLateral(level, xMaxPier + 1, zMaxPier - 1, 1, strippedSpruce, cyanWool, whiteWool, barrel, lanternHanging);

        for (int x = xMinPier - 1; x <= xMaxPier + 1; x++) {
            for (int dy = 1; dy <= 3; dy++) {
                colocarBloque(level, new BlockPos(x, this.baseY + dy, zMinPier - 1), barrier);
                colocarBloque(level, new BlockPos(x, this.baseY + dy, zMaxPier + 1), barrier);
            }
        }
        for (int z = zMinPier; z <= zMaxPier; z++) {
            for (int dy = 1; dy <= 3; dy++) {
                colocarBloque(level, new BlockPos(xMinPier - 1, this.baseY + dy, z), barrier);
                colocarBloque(level, new BlockPos(xMaxPier + 1, this.baseY + dy, z), barrier);
            }
        }

        int lhX = this.ox + this.lagoonHalfW + 5;
        int lhZ = this.pierZInt - 24;
        construirFaroOctogonal(level, lhX, this.baseY, lhZ,
                stone, mossyCobble, stoneBricks, mossyBricks, redConcrete, whiteConcrete,
                darkOakFence, seaLantern, yellowGlass);

        int boatX = this.ox - this.lagoonHalfW - 1;
        int boatZ = this.pierZInt - 26;
        construirVeleroDecorativo(level, boatX, this.baseY, boatZ,
                darkOakPlanks, sprucePlanks, spruceStairs, spruceSlabBot, strippedSpruce,
                whiteWool, whiteConcrete, barrel, lantern);

        construirPalmera(level, this.ox - (this.pierHalfWidth + 5), this.baseY + 1, this.pierZInt + 3, 1, 0, 7,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);
        construirPalmera(level, this.ox + (this.pierHalfWidth + 5), this.baseY + 1, this.pierZInt + 3, -1, 0, 8,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);
        construirPalmera(level, this.ox - (this.lagoonHalfW + 4), this.baseY + 1, this.pierZInt - 6, 1, 1, 6,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);
        construirPalmera(level, this.ox + (this.lagoonHalfW + 4), this.baseY + 1, this.pierZInt - 6, -1, 1, 7,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);
        construirPalmera(level, this.ox - (this.pierHalfWidth - 2), this.baseY + 1, this.pierZInt + 10, 0, -1, 9,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);
        construirPalmera(level, this.ox + (this.pierHalfWidth - 2), this.baseY + 1, this.pierZInt + 10, 0, -1, 8,
                sandstone, sand, jungleLog, jungleLeaves, brownTerracotta, darkOakFence);

        for (int x = this.ox - this.lagoonHalfW; x <= this.ox + this.lagoonHalfW; x += 6) {
            for (int z = zMinLagoon; z <= zMaxPier + 4; z += 6) {
                BlockPos lPos = new BlockPos(x, this.baseY + 4, z);
                if (level.getBlockState(lPos).isAir()) {
                    colocarBloque(level, lPos, light15);
                }
            }
        }
    }

    private void construirToldoLateral(
            ServerLevel level, int edgeX, int zCenter, int outDir,
            BlockState post, BlockState stripeA, BlockState stripeB, BlockState barrel, BlockState lanternHanging
    ) {
        for (int i = 0; i <= 2; i++) {
            int x = edgeX + i * outDir;
            for (int dz = -1; dz <= 1; dz++) {
                colocarBloque(level, new BlockPos(x, this.baseY + 4, zCenter + dz), (i % 2 == 0) ? stripeA : stripeB);
            }
        }
        int farX = edgeX + 2 * outDir;
        for (int dy = 1; dy <= 3; dy++) {
            colocarBloque(level, new BlockPos(farX, this.baseY + dy, zCenter - 1), post);
            colocarBloque(level, new BlockPos(farX, this.baseY + dy, zCenter + 1), post);
        }
        colocarBloque(level, new BlockPos(farX - outDir, this.baseY + 1, zCenter), barrel);
        colocarBloque(level, new BlockPos(farX - outDir, this.baseY + 3, zCenter), lanternHanging);
    }

    private void construirFaroOctogonal(
            ServerLevel level, int cx, int by, int cz,
            BlockState stone, BlockState mossyCobble, BlockState stoneBricks, BlockState mossyBricks,
            BlockState redConc, BlockState whiteConc, BlockState fence, BlockState seaLantern, BlockState yellowGlass
    ) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 4.4D) {
                    continue;
                }
                int h = Math.abs(hash2(cx + dx, cz + dz));
                int topY = (d <= 2.9D) ? by + 1 : by;
                for (int y = by - 4; y <= topY; y++) {
                    BlockState b = (h % 3 == 0) ? mossyCobble : stone;
                    colocarBloque(level, new BlockPos(cx + dx, y, cz + dz), b);
                }
            }
        }

        for (int y = by + 2; y <= by + 12; y++) {
            int layer = y - (by + 2);
            BlockState ring;
            if (layer <= 1) {
                ring = (layer == 0) ? mossyBricks : stoneBricks;
            } else {
                ring = (((layer - 2) / 2) % 2 == 0) ? whiteConc : redConc;
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int ax = Math.abs(dx);
                    int az = Math.abs(dz);
                    if (ax == 2 && az == 2) {
                        continue;
                    }
                    if (ax == 2 || az == 2 || y <= by + 3) {
                        colocarBloque(level, new BlockPos(cx + dx, y, cz + dz), ring);
                    }
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (ax == 2 && az == 2) {
                    continue;
                }
                colocarBloque(level, new BlockPos(cx + dx, by + 13, cz + dz), stoneBricks);
                if (ax == 2 || az == 2) {
                    colocarBloque(level, new BlockPos(cx + dx, by + 14, cz + dz), fence);
                }
            }
        }

        for (int y = by + 14; y <= by + 15; y++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean center = (dx == 0 && dz == 0);
                    colocarBloque(level, new BlockPos(cx + dx, y, cz + dz), center ? seaLantern : yellowGlass);
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 2) {
                    colocarBloque(level, new BlockPos(cx + dx, by + 16, cz + dz), redConc);
                }
            }
        }
        colocarBloque(level, new BlockPos(cx, by + 17, cz), redConc);
        colocarBloque(level, new BlockPos(cx, by + 18, cz), whiteConc);
    }

    private void construirVeleroDecorativo(
            ServerLevel level, int cx, int by, int cz,
            BlockState darkOak, BlockState spruce, BlockState spruceStairs, BlockState spruceSlab,
            BlockState mast, BlockState whiteWool, BlockState whiteConcrete, BlockState barrel, BlockState lantern
    ) {
        for (int dx = -4; dx <= 4; dx++) {
            int maxDz = Math.abs(dx) >= 4 ? 0 : (Math.abs(dx) >= 3 ? 1 : 2);
            for (int dz = -maxDz; dz <= maxDz; dz++) {
                colocarBloque(level, new BlockPos(cx + dx, by - 1, cz + dz), darkOak);
                boolean rim = (Math.abs(dz) == maxDz || Math.abs(dx) == 4);
                if (rim) {
                    colocarBloque(level, new BlockPos(cx + dx, by, cz + dz), Math.abs(dx) >= 3 ? spruceStairs : spruce);
                } else {
                    colocarBloque(level, new BlockPos(cx + dx, by, cz + dz), spruceSlab);
                }
            }
        }
        colocarBloque(level, new BlockPos(cx - 2, by + 1, cz), barrel);
        colocarBloque(level, new BlockPos(cx + 3, by + 1, cz), lantern);

        for (int dy = 1; dy <= 8; dy++) {
            colocarBloque(level, new BlockPos(cx, by + dy, cz), mast);
        }
        for (int dy = 2; dy <= 7; dy++) {
            int width = (dy == 2 || dy == 7) ? 1 : 2;
            int curve = (dy >= 4 && dy <= 5) ? 1 : 0;
            for (int dx = -width; dx <= width; dx++) {
                BlockState sail = ((dx + dy) % 2 == 0) ? whiteWool : whiteConcrete;
                colocarBloque(level, new BlockPos(cx + dx, by + dy, cz + 1 + curve), sail);
            }
        }
        colocarBloque(level, new BlockPos(cx, by + 9, cz), whiteConcrete);
        colocarBloque(level, new BlockPos(cx + 1, by + 9, cz), whiteWool);
    }

    private void construirPalmera(
            ServerLevel level, int cx, int by, int cz, int leanX, int leanZ, int height,
            BlockState sandstone, BlockState sand, BlockState jungleLog,
            BlockState jungleLeaves, BlockState coconut, BlockState fence
    ) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(new BlockPos(cx + dx, by - 1, cz + dz)).isAir()) {
                    colocarBloque(level, new BlockPos(cx + dx, by - 2, cz + dz), sandstone);
                    colocarBloque(level, new BlockPos(cx + dx, by - 1, cz + dz), sand);
                }
            }
        }

        int tx = cx;
        int tz = cz;
        for (int dy = 0; dy < height; dy++) {
            if (dy == height / 2) {
                tx += leanX;
                tz += leanZ;
            } else if (dy == height - 2) {
                tx += leanX;
                tz += leanZ;
            }
            colocarBloque(level, new BlockPos(tx, by + dy, tz), jungleLog);
        }

        int topY = by + height;
        colocarBloque(level, new BlockPos(tx, topY, tz), jungleLeaves);
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        for (int[] d : dirs) {
            colocarBloque(level, new BlockPos(tx + d[0], topY, tz + d[1]), jungleLeaves);
            colocarBloque(level, new BlockPos(tx + d[0] * 2, topY, tz + d[1] * 2), jungleLeaves);
            colocarBloque(level, new BlockPos(tx + d[0] * 3, topY - 1, tz + d[1] * 3), jungleLeaves);
            colocarBloque(level, new BlockPos(tx + d[0] * 4, topY - 2, tz + d[1] * 4), jungleLeaves);
        }
        int[][] diags = { { 1, 1 }, { -1, 1 }, { 1, -1 }, { -1, -1 } };
        for (int[] d : diags) {
            colocarBloque(level, new BlockPos(tx + d[0], topY, tz + d[1]), jungleLeaves);
            colocarBloque(level, new BlockPos(tx + d[0] * 2, topY - 1, tz + d[1] * 2), jungleLeaves);
        }

        colocarBloque(level, new BlockPos(tx + 1, topY - 1, tz), coconut);
        colocarBloque(level, new BlockPos(tx - 1, topY - 1, tz + 1), coconut);
        colocarBloque(level, new BlockPos(tx, topY - 1, tz - 1), fence);
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        if (level == null || origen == null) {
            return;
        }
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, origen);
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, air, 2);
            }
        }
        this.bloquesConstruidos.clear();

        int xMin = this.ox - 46;
        int xMax = this.ox + 46;
        int zMin = this.oz - 46;
        int zMax = this.oz + 44;
        int yMin = Math.max(level.getMinY(), this.baseY - 6);
        int yMax = Math.min(level.getMaxY() - 1, this.baseY + 26);
        int levelMinY = level.getMinY();
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int cx = xMin >> 4; cx <= xMax >> 4; cx++) {
            for (int cz = zMin >> 4; cz <= zMax >> 4; cz++) {
                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                int bx = cx << 4;
                int bz = cz << 4;
                for (int s = 0; s < sections.length; s++) {
                    LevelChunkSection sec = sections[s];
                    if (sec == null || sec.hasOnlyAir()) {
                        continue;
                    }
                    int secMinY = levelMinY + (s << 4);
                    int secMaxY = secMinY + 15;
                    if (secMaxY < yMin || secMinY > yMax) {
                        continue;
                    }
                    int ly0 = Math.max(yMin, secMinY) - secMinY;
                    int ly1 = Math.min(yMax, secMaxY) - secMinY;
                    for (int ly = ly0; ly <= ly1; ly++) {
                        int wy = secMinY + ly;
                        for (int lx = 0; lx < 16; lx++) {
                            int wx = bx + lx;
                            if (wx < xMin || wx > xMax) {
                                continue;
                            }
                            for (int lz = 0; lz < 16; lz++) {
                                int wz = bz + lz;
                                if (wz < zMin || wz > zMax) {
                                    continue;
                                }
                                if (!sec.getBlockState(lx, ly, lz).isAir()) {
                                    mPos.set(wx, wy, wz);
                                    level.setBlock(mPos, air, Block.UPDATE_CLIENTS);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private ItemStack crearCanaPesca() {
        ItemStack rod = new ItemStack(Items.FISHING_ROD, 1);
        rod.set(DataComponents.CUSTOM_NAME, Component.literal("§e§lCana de Lugo"));
        rod.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        return rod;
    }

    private void asegurarCanaUnica(ServerPlayer sp) {
        if (sp == null || sp.hasDisconnected()) {
            return;
        }
        Inventory inv = sp.getInventory();
        boolean changed = false;
        if (!inv.getItem(0).is(Items.FISHING_ROD)) {
            inv.setItem(0, crearCanaPesca());
            changed = true;
        }
        for (int s = 1; s < 36; s++) {
            if (!inv.getItem(s).isEmpty()) {
                inv.setItem(s, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (!sp.getOffhandItem().isEmpty()) {
            sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            changed = true;
        }
        if (!sp.containerMenu.getCarried().isEmpty()) {
            sp.containerMenu.setCarried(ItemStack.EMPTY);
            changed = true;
        }
        if (inv.getSelectedSlot() != 0) {
            inv.setSelectedSlot(0);
            sp.connection.send(new ClientboundSetHeldSlotPacket(0));
            changed = true;
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
        }
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        ServerLevel level = MomentoLugoServerManager.obtenerArenaLevel(server);
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, MomentoLugoServerManager.obtenerArenaOrigen(server));
        }
        this.fase = PescaTesorosSyncPayload.FASE_PREPARACION;
        this.tiempoRestanteTicks = DURACION_TOTAL_TICKS;
        this.oleadaDorada = false;
        this.orientacionPrepAplicada = false;
        this.ganadoresPendientes.clear();
        this.datosJugadores.clear();
        this.bots.clear();
        this.objetos.clear();
        this.lanzamientos.clear();
        this.nextItemId = 1;
        this.nextCastId = 1;
        this.secuenciaEmpate = 0L;
        this.ticksDesdeSync = 0;
        this.ticksDesdeHud = 0;
        this.musicTimer = 0;
        this.musicStep = 0;

        this.modoUnJugador = (participantes != null && participantes.size() == 1);
        if (this.modoUnJugador) {
            crearBotsSolo();
        }
        poblarObjetosIniciales();

        if (participantes != null) {
            int total = participantes.size();
            for (int i = 0; i < total; i++) {
                ServerPlayer sp = participantes.get(i);
                DatosJugador d = new DatosJugador();
                Vec3 pos = getSpawnInicial(sp, MomentoLugoServerManager.obtenerArenaOrigen(server), i, total);
                d.spawnX = pos.x;
                d.spawnZ = pos.z;
                d.tieneSpawn = true;
                this.datosJugadores.put(sp.getUUID(), d);
                asegurarCanaUnica(sp);
                sp.setYRot(180.0F);
                sp.setXRot(12.0F);
                sp.setYHeadRot(180.0F);
            }
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        int localPierZ = origen.getZ() + 8;
        double localBaseY = this.coordenadasCalculadas ? this.pierY : (origen.getY() + 1.0D);
        double localCenterX = origen.getX() + 0.5D;
        double z = localPierZ + 1.8D;
        if (totalJugadores <= 1) {
            return new Vec3(localCenterX - 2.0D, localBaseY, z);
        }
        double usableSpan = (this.pierHalfWidth - 1.5D) * 2.0D;
        double frac = (double) indiceJugador / (double) Math.max(1, totalJugadores - 1);
        double x = localCenterX - (this.pierHalfWidth - 1.5D) + frac * usableSpan;
        return new Vec3(x, localBaseY, z);
    }

    private void crearBotsSolo() {
        this.bots.clear();
        this.bots.add(new BotPescador(0, "Bot Coral", 0xFF5A5F, this.centerX - 6.0D, this.pierZ + 1.2D, 24 + this.random.nextInt(14)));
        this.bots.add(new BotPescador(1, "Bot Turquesa", 0x18D8D8, this.centerX + 2.5D, this.pierZ + 1.2D, 32 + this.random.nextInt(16)));
        this.bots.add(new BotPescador(2, "Bot Dorado", 0xFFD12E, this.centerX + 6.5D, this.pierZ + 1.2D, 38 + this.random.nextInt(16)));
    }

    private void poblarObjetosIniciales() {
        this.objetos.clear();
        int[] carriles = { 1, 1, 1, 1, 2, 2, 2, 3, 3, 3 };
        for (int i = 0; i < carriles.length; i++) {
            int carril = carriles[i];
            int idxEnCarril = i % 4;
            double xBase = this.centerX - (this.lagoonHalfW - 3.5D) + idxEnCarril * ((this.lagoonHalfW * 2.0D - 7.0D) / 3.0D);
            double x = Mth.clamp(xBase + (this.random.nextDouble() - 0.5D) * 2.2D, this.centerX - (this.lagoonHalfW - 2.0D), this.centerX + (this.lagoonHalfW - 2.0D));
            int tipo = elegirTipoObjeto(carril, false);
            if (i == 9) {
                tipo = PescaTesorosSyncPayload.TIPO_COFRE_TESORO;
            }
            this.objetos.add(new ObjetoLaguna(
                    this.nextItemId++,
                    tipo,
                    carril,
                    x,
                    obtenerZCarril(carril),
                    obtenerVelocidadCarril(carril, false),
                    this.random.nextInt(360)
            ));
        }
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, origen);
        }
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (!this.orientacionPrepAplicada && !vivos.isEmpty()) {
            this.orientacionPrepAplicada = true;
            for (int i = 0; i < vivos.size(); i++) {
                ServerPlayer sp = vivos.get(i);
                DatosJugador d = this.datosJugadores.computeIfAbsent(sp.getUUID(), id -> new DatosJugador());
                if (!d.tieneSpawn) {
                    Vec3 pos = getSpawnInicial(sp, origen, i, vivos.size());
                    d.spawnX = pos.x;
                    d.spawnZ = pos.z;
                    d.tieneSpawn = true;
                }
                asegurarCanaUnica(sp);
                sp.setYRot(180.0F);
                sp.setXRot(12.0F);
                sp.setYHeadRot(180.0F);
                sp.connection.teleport(new PositionMoveRotation(new Vec3(d.spawnX, this.pierY, d.spawnZ), Vec3.ZERO, 180.0F, 12.0F), Set.of());
            }
            enviarSyncTodos(server, level);
        } else {
            for (ServerPlayer sp : vivos) {
                asegurarCanaUnica(sp);
                DatosJugador d = this.datosJugadores.get(sp.getUUID());
                if (d != null && d.tieneSpawn) {
                    double distSq = (sp.getX() - d.spawnX) * (sp.getX() - d.spawnX) + (sp.getZ() - d.spawnZ) * (sp.getZ() - d.spawnZ);
                    if (distSq > 0.08D || Math.abs(sp.getY() - this.pierY) > 0.6D) {
                        sp.setDeltaMovement(Vec3.ZERO);
                        sp.fallDistance = 0.0F;
                        sp.teleportTo(level, d.spawnX, this.pierY, d.spawnZ, Set.of(), 180.0F, 12.0F, true);
                    }
                }
            }
        }
        actualizarObjetosLaguna(true);
        this.ticksDesdeSync++;
        if (this.ticksDesdeSync >= 4) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level);
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, origen);
        }
        this.fase = PescaTesorosSyncPayload.FASE_JUGANDO;
        this.tiempoRestanteTicks = DURACION_TOTAL_TICKS;
        this.oleadaDorada = false;
        this.ganadoresPendientes.clear();
        this.lanzamientos.clear();
        this.ticksDesdeSync = 0;
        this.ticksDesdeHud = 0;
        this.musicTimer = 0;
        this.musicStep = 0;
        this.secuenciaEmpate = 0L;

        this.modoUnJugador = (participantes != null && participantes.size() == 1);
        if (this.modoUnJugador) {
            if (this.bots.isEmpty()) {
                crearBotsSolo();
            } else {
                for (BotPescador b : this.bots) {
                    b.puntos = 0;
                    b.racha = 0;
                    b.estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
                    b.aturdidoTicks = 0;
                    b.cargando = false;
                    b.cargaTicksRestantes = 0;
                }
            }
        } else {
            this.bots.clear();
        }

        if (this.objetos.isEmpty()) {
            poblarObjetosIniciales();
        }

        if (participantes != null) {
            for (ServerPlayer sp : participantes) {
                DatosJugador d = this.datosJugadores.computeIfAbsent(sp.getUUID(), id -> new DatosJugador());
                d.puntos = 0;
                d.racha = 0;
                d.ordenAlcanzado = 0L;
                d.estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
                d.aturdidoTicks = 0;
                asegurarCanaUnica(sp);
                sp.connection.send(new ClientboundSetHeldSlotPacket(0));
            }
        }

        MomentoLugoServerManager.enviarTituloGlobal(server, "§b§l¡A PESCAR!", "§eManten Clic Der. y suelta para lanzar", 2, 26, 6);
        enviarSonidoGlobal(level, SoundEvents.BELL_BLOCK, 2.2F, 1.15F);
        enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 2.0F, 1.33F);
        enviarSyncTodos(server, level);
        enviarHudTodos(server);
    }

    public void procesarLanzamiento(MinecraftServer server, ServerLevel level, ServerPlayer player, float power01, float aimYawDeg) {
        if (server == null || level == null || player == null || this.fase != PescaTesorosSyncPayload.FASE_JUGANDO) {
            return;
        }
        DatosJugador d = this.datosJugadores.get(player.getUUID());
        if (d == null || d.estadoCana != PescaTesorosSyncPayload.CANA_LISTA || d.aturdidoTicks > 0) {
            return;
        }
        double[] target = PescaTesorosSyncPayload.calcularObjetivoLanzamiento(
                player.getX(), player.getZ(),
                this.centerX, this.pierZ, this.pierHalfWidth,
                power01, aimYawDeg
        );
        double[] hand = obtenerPosicionMano(player.getX(), player.getY() + 1.32D, player.getZ(), aimYawDeg);
        LanzamientoActivo cast = new LanzamientoActivo(
                this.nextCastId++,
                player.getUUID(),
                -1,
                hand[0], hand[1], hand[2],
                target[0], target[1]
        );
        this.lanzamientos.add(cast);
        d.estadoCana = PescaTesorosSyncPayload.CANA_LANZADO;

        enviarSonidoLocalYAmbiente(level, player, player.getX(), player.getY() + 1.2D, player.getZ(),
                SoundEvents.FISHING_BOBBER_THROW, 3.0F, 0.42F, 1.05F);
        enviarSyncTodos(server, level);
    }

    private double[] obtenerPosicionMano(double x, double y, double z, float yawDeg) {
        double yawRad = Math.toRadians(yawDeg);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double rightX = -fwdZ;
        double rightZ = fwdX;
        return new double[] { x + rightX * 0.34D + fwdX * 0.48D, y, z + rightZ * 0.34D + fwdZ * 0.48D };
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (!this.coordenadasCalculadas) {
            calcularCoordenadas(level, origen);
        }
        if (this.fase == PescaTesorosSyncPayload.FASE_CELEBRACION) {
            tickCelebracion(server, level);
            return;
        }
        if (this.fase != PescaTesorosSyncPayload.FASE_JUGANDO) {
            return;
        }

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        for (ServerPlayer sp : vivos) {
            asegurarCanaUnica(sp);
            DatosJugador d = this.datosJugadores.get(sp.getUUID());
            if (d != null && d.aturdidoTicks > 0) {
                d.aturdidoTicks--;
                if (d.aturdidoTicks == 0 && d.estadoCana == PescaTesorosSyncPayload.CANA_ATURDIDO) {
                    d.estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
                }
            }
            double minX = this.centerX - (this.pierHalfWidth - 0.1D);
            double maxX = this.centerX + (this.pierHalfWidth - 0.1D);
            double minZ = this.pierZ + 0.35D;
            double maxZ = this.pierZ + 3.65D;
            if (sp.getX() < minX || sp.getX() > maxX || sp.getZ() < minZ || sp.getZ() > maxZ || sp.getY() < this.pierY - 1.5D) {
                double clampedX = Mth.clamp(sp.getX(), minX, maxX);
                double clampedZ = Mth.clamp(sp.getZ(), minZ, maxZ);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, clampedX, this.pierY, clampedZ, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
        }

        this.tiempoRestanteTicks--;
        if (!this.oleadaDorada && this.tiempoRestanteTicks <= OLEADA_DORADA_TICKS) {
            activarOleadaDorada(server, level);
        }

        actualizarMusicaTropical(level);
        actualizarObjetosLaguna(true);
        if (this.modoUnJugador) {
            actualizarBots(level);
        }
        boolean eventoCritico = actualizarLanzamientos(server, level);

        if (this.tiempoRestanteTicks <= 0) {
            resolverFinDePartida(server, level, vivos);
            return;
        }

        this.ticksDesdeSync++;
        if (eventoCritico || this.ticksDesdeSync >= SYNC_INTERVAL_TICKS) {
            this.ticksDesdeSync = 0;
            enviarSyncTodos(server, level);
        }

        this.ticksDesdeHud++;
        if (eventoCritico || this.ticksDesdeHud >= HUD_INTERVAL_TICKS) {
            this.ticksDesdeHud = 0;
            enviarHudTodos(server);
        }
    }

    private void activarOleadaDorada(MinecraftServer server, ServerLevel level) {
        this.oleadaDorada = true;
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§l¡OLEADA DORADA! §eCofres Reales x8", 2, 34, 8);
        enviarSonidoGlobal(level, SoundEvents.BELL_BLOCK, 2.8F, 1.18F);
        enviarSonidoGlobal(level, SoundEvents.NOTE_BLOCK_CHIME.value(), 2.4F, 1.48F);
        for (ObjetoLaguna o : this.objetos) {
            if (!o.atrapado) {
                o.vx = obtenerVelocidadCarril(o.carril, true);
            }
        }
        forzarSpawnObjeto(3, PescaTesorosSyncPayload.TIPO_COFRE_REAL);
        forzarSpawnObjeto(2, PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA);
        level.sendParticles(ParticleTypes.WAX_ON, this.centerX, this.waterY + 0.45D, this.pierZ - 12.0D, 8, 6.0D, 0.2D, 3.0D, 0.02D);
        enviarSyncTodos(server, level);
        enviarHudTodos(server);
    }

    private void actualizarMusicaTropical(ServerLevel level) {
        int intervalo = this.oleadaDorada ? 7 : 10;
        this.musicTimer++;
        if (this.musicTimer < intervalo) {
            return;
        }
        this.musicTimer = 0;
        float pitch = MELODIA_TROPICAL[this.musicStep % MELODIA_TROPICAL.length];
        SoundEvent inst = ((this.musicStep & 1) == 0)
                ? SoundEvents.NOTE_BLOCK_XYLOPHONE.value()
                : SoundEvents.NOTE_BLOCK_HARP.value();
        enviarSonidoGlobal(level, inst, 0.75F, pitch);
        this.musicStep++;
    }

    private void actualizarObjetosLaguna(boolean permitirRespawn) {
        double xMin = this.centerX - (this.lagoonHalfW + 1.5D);
        double xMax = this.centerX + (this.lagoonHalfW + 1.5D);

        Iterator<ObjetoLaguna> it = this.objetos.iterator();
        while (it.hasNext()) {
            ObjetoLaguna o = it.next();
            o.faseAnim = (o.faseAnim + 4) % 360;
            if (o.atrapado) {
                continue;
            }
            o.x += o.vx;
            if ((o.vx > 0.0D && o.x > xMax) || (o.vx < 0.0D && o.x < xMin)) {
                it.remove();
            }
        }

        if (!permitirRespawn) {
            return;
        }
        int targetActivos = (this.pierHalfWidth <= 9) ? 11 : 14;
        int activos = 0;
        for (ObjetoLaguna o : this.objetos) {
            if (!o.atrapado) {
                activos++;
            }
        }
        int intentos = 0;
        while (activos < targetActivos && intentos < 6) {
            intentos++;
            int carril = 1 + this.random.nextInt(3);
            if (intentarSpawnEnCarril(carril, elegirTipoObjeto(carril, this.oleadaDorada))) {
                activos++;
            }
        }
    }

    private boolean intentarSpawnEnCarril(int carril, int tipo) {
        double vx = obtenerVelocidadCarril(carril, this.oleadaDorada);
        double spawnX = (vx > 0.0D)
                ? (this.centerX - (this.lagoonHalfW + 0.5D))
                : (this.centerX + (this.lagoonHalfW + 0.5D));
        for (ObjetoLaguna o : this.objetos) {
            if (!o.atrapado && o.carril == carril && Math.abs(o.x - spawnX) < 3.0D) {
                return false;
            }
        }
        this.objetos.add(new ObjetoLaguna(
                this.nextItemId++,
                tipo,
                carril,
                spawnX,
                obtenerZCarril(carril),
                vx,
                this.random.nextInt(360)
        ));
        return true;
    }

    private void forzarSpawnObjeto(int carril, int tipo) {
        double vx = obtenerVelocidadCarril(carril, true);
        double spawnX = (vx > 0.0D)
                ? (this.centerX - (this.lagoonHalfW - 1.5D))
                : (this.centerX + (this.lagoonHalfW - 1.5D));
        this.objetos.add(new ObjetoLaguna(
                this.nextItemId++,
                tipo,
                carril,
                spawnX,
                obtenerZCarril(carril),
                vx,
                this.random.nextInt(360)
        ));
    }

    private double obtenerZCarril(int carril) {
        return switch (carril) {
            case 1 -> this.pierZ - PescaTesorosSyncPayload.CARRIL_1_OFFSET;
            case 2 -> this.pierZ - PescaTesorosSyncPayload.CARRIL_2_OFFSET;
            default -> this.pierZ - PescaTesorosSyncPayload.CARRIL_3_OFFSET;
        };
    }

    private double obtenerVelocidadCarril(int carril, boolean dorada) {
        double mult = dorada ? 1.20D : 1.0D;
        return switch (carril) {
            case 1 -> 0.115D * mult;
            case 2 -> -0.165D * mult;
            default -> 0.225D * mult;
        };
    }

    private int elegirTipoObjeto(int carril, boolean dorada) {
        int r = this.random.nextInt(100);
        if (dorada) {
            if (carril == 1) {
                if (r < 45) return PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA;
                if (r < 90) return PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL;
                return PescaTesorosSyncPayload.TIPO_BOTA_VIEJA;
            }
            if (carril == 2) {
                if (r < 45) return PescaTesorosSyncPayload.TIPO_COFRE_TESORO;
                if (r < 85) return PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA;
                return PescaTesorosSyncPayload.TIPO_PEZ_GLOBO;
            }
            if (r < 45) return PescaTesorosSyncPayload.TIPO_COFRE_REAL;
            if (r < 85) return PescaTesorosSyncPayload.TIPO_COFRE_TESORO;
            return PescaTesorosSyncPayload.TIPO_PEZ_GLOBO;
        }
        if (carril == 1) {
            if (r < 55) return PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL;
            if (r < 80) return PescaTesorosSyncPayload.TIPO_BOTA_VIEJA;
            return PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA;
        }
        if (carril == 2) {
            if (r < 35) return PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA;
            if (r < 60) return PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL;
            if (r < 78) return PescaTesorosSyncPayload.TIPO_COFRE_TESORO;
            if (r < 88) return PescaTesorosSyncPayload.TIPO_BOTA_VIEJA;
            return PescaTesorosSyncPayload.TIPO_PEZ_GLOBO;
        }
        if (r < 45) return PescaTesorosSyncPayload.TIPO_COFRE_TESORO;
        if (r < 75) return PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA;
        return PescaTesorosSyncPayload.TIPO_PEZ_GLOBO;
    }

    private void actualizarBots(ServerLevel level) {
        for (BotPescador bot : this.bots) {
            if (bot.aturdidoTicks > 0) {
                bot.aturdidoTicks--;
                if (bot.aturdidoTicks == 0 && bot.estadoCana == PescaTesorosSyncPayload.CANA_ATURDIDO) {
                    bot.estadoCana = PescaTesorosSyncPayload.CANA_LISTA;
                }
                continue;
            }
            if (bot.estadoCana != PescaTesorosSyncPayload.CANA_LISTA) {
                continue;
            }
            if (bot.cargando) {
                bot.cargaTicksRestantes--;
                if (bot.cargaTicksRestantes <= 0) {
                    bot.cargando = false;
                    double[] hand = obtenerPosicionMano(bot.x, this.pierY + 1.45D, bot.z, bot.yawDeg);
                    this.lanzamientos.add(new LanzamientoActivo(
                            this.nextCastId++,
                            null,
                            bot.botId,
                            hand[0], hand[1], hand[2],
                            bot.aimTargetX, bot.aimTargetZ
                    ));
                    bot.estadoCana = PescaTesorosSyncPayload.CANA_LANZADO;
                    bot.cooldownTicks = 22 + this.random.nextInt(15);
                    enviarSonidoPosicionalLimitado(level, bot.x, this.pierY + 1.2D, bot.z,
                            SoundEvents.FISHING_BOBBER_THROW, 0.42F, 0.96F + bot.botId * 0.08F);
                }
                continue;
            }
            bot.cooldownTicks--;
            if (bot.cooldownTicks <= 0) {
                prepararLanzamientoBot(bot);
            }
        }
    }

    private void prepararLanzamientoBot(BotPescador bot) {
        List<ObjetoLaguna> candidatos = new ArrayList<>();
        for (ObjetoLaguna o : this.objetos) {
            if (!o.atrapado) {
                candidatos.add(o);
            }
        }
        double tx = this.centerX + (this.random.nextDouble() - 0.5D) * 10.0D;
        double tz = obtenerZCarril(1 + this.random.nextInt(3));
        if (!candidatos.isEmpty()) {
            ObjetoLaguna elegido = candidatos.get(this.random.nextInt(candidatos.size()));
            if (this.random.nextInt(100) < 86) {
                for (ObjetoLaguna o : candidatos) {
                    if (o.tipo <= PescaTesorosSyncPayload.TIPO_COFRE_REAL && o.tipo >= elegido.tipo) {
                        elegido = o;
                    }
                }
            }
            tx = elegido.x + elegido.vx * (TICKS_BOT_CARGA + TICKS_VUELO) + (this.random.nextDouble() - 0.5D) * 1.9D;
            tz = elegido.z + (this.random.nextDouble() - 0.5D) * 0.9D;
        }
        double halfLim = (this.pierHalfWidth <= 9) ? 15.0D : 21.0D;
        tx = Mth.clamp(tx, this.centerX - halfLim, this.centerX + halfLim);
        tz = Mth.clamp(tz, this.pierZ - 21.0D, this.pierZ - 2.5D);
        double dx = tx - bot.x;
        double dz = Math.max(1.0D, bot.z - tz);
        float relYaw = Mth.clamp((float) Math.toDegrees(Math.atan2(dx, dz)),
                -PescaTesorosSyncPayload.MAX_AIM_YAW_OFFSET_DEG, PescaTesorosSyncPayload.MAX_AIM_YAW_OFFSET_DEG);
        bot.yawDeg = 180.0F + relYaw;
        bot.aimTargetX = tx;
        bot.aimTargetZ = tz;
        bot.cargando = true;
        bot.cargaTicksRestantes = TICKS_BOT_CARGA;
    }

    private boolean actualizarLanzamientos(MinecraftServer server, ServerLevel level) {
        boolean eventoCritico = false;
        Iterator<LanzamientoActivo> it = this.lanzamientos.iterator();
        while (it.hasNext()) {
            LanzamientoActivo cast = it.next();
            ServerPlayer owner = cast.ownerId != null ? server.getPlayerList().getPlayer(cast.ownerId) : null;
            if (owner != null && !owner.hasDisconnected()) {
                double[] hand = obtenerPosicionMano(owner.getX(), owner.getY() + 1.32D, owner.getZ(), owner.getYRot());
                cast.startX = hand[0];
                cast.startY = hand[1];
                cast.startZ = hand[2];
            }
            cast.ticksEstado++;
            if (cast.estado == PescaTesorosSyncPayload.CAST_VOLANDO) {
                if (cast.ticksEstado >= cast.duracionEstado) {
                    cast.estado = PescaTesorosSyncPayload.CAST_EN_AGUA;
                    cast.ticksEstado = 0;
                    cast.duracionEstado = TICKS_EN_AGUA;
                    eventoCritico = true;
                    level.sendParticles(ParticleTypes.SPLASH, cast.targetX, this.waterY + 0.16D, cast.targetZ, 8, 0.28D, 0.18D, 0.28D, 0.10D);
                    level.sendParticles(ParticleTypes.BUBBLE_POP, cast.targetX, this.waterY + 0.10D, cast.targetZ, 4, 0.20D, 0.10D, 0.20D, 0.03D);
                    if (owner != null) {
                        enviarSonidoLocalYAmbiente(level, owner, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.PLAYER_SPLASH, 2.8F, 0.40F, 1.15F);
                        enviarSonidoLocalYAmbiente(level, owner, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.FISHING_BOBBER_SPLASH, 2.8F, 0.38F, 1.10F);
                    } else {
                        enviarSonidoPosicionalLimitado(level, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.FISHING_BOBBER_SPLASH, 0.38F, 1.05F);
                    }
                }
            } else if (cast.estado == PescaTesorosSyncPayload.CAST_EN_AGUA) {
                ObjetoLaguna capturado = buscarObjetoCercano(cast.targetX, cast.targetZ, PescaTesorosSyncPayload.RADIO_CAPTURA);
                if (capturado != null) {
                    eventoCritico = true;
                    if (capturado.tipo == PescaTesorosSyncPayload.TIPO_PEZ_GLOBO) {
                        capturado.atrapado = true;
                        eliminarObjetoPorId(capturado.itemId);
                        aplicarPezGlobo(server, level, cast);
                        it.remove();
                        continue;
                    }
                    capturado.atrapado = true;
                    capturado.vx = 0.0D;
                    cast.tipoCapturado = capturado.tipo;
                    cast.capturedItemId = capturado.itemId;
                    cast.estado = PescaTesorosSyncPayload.CAST_RECOGIENDO;
                    cast.ticksEstado = 0;
                    cast.duracionEstado = TICKS_RECOGER_CAPTURA;
                    setEstadoCanaOwner(cast, PescaTesorosSyncPayload.CANA_RECOGIENDO);
                    if (capturado.tipo == PescaTesorosSyncPayload.TIPO_COFRE_TESORO
                            || capturado.tipo == PescaTesorosSyncPayload.TIPO_COFRE_REAL) {
                        level.sendParticles(ParticleTypes.WAX_ON, cast.targetX, this.waterY + 0.35D, cast.targetZ, 8, 0.35D, 0.25D, 0.35D, 0.04D);
                    }
                    if (owner != null) {
                        enviarSonidoLocalYAmbiente(level, owner, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.FISHING_BOBBER_RETRIEVE, 2.8F, 0.36F, 1.25F);
                    } else {
                        enviarSonidoPosicionalLimitado(level, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.FISHING_BOBBER_RETRIEVE, 0.35F, 1.18F);
                    }
                } else if (cast.ticksEstado >= cast.duracionEstado) {
                    eventoCritico = true;
                    romperRachaOwner(cast);
                    cast.tipoCapturado = -1;
                    cast.capturedItemId = -1;
                    cast.estado = PescaTesorosSyncPayload.CAST_RECOGIENDO;
                    cast.ticksEstado = 0;
                    cast.duracionEstado = TICKS_RECOGER_VACIO;
                    setEstadoCanaOwner(cast, PescaTesorosSyncPayload.CANA_RECOGIENDO);
                    if (owner != null) {
                        enviarSonidoLocalYAmbiente(level, owner, cast.targetX, this.waterY + 0.3D, cast.targetZ,
                                SoundEvents.FISHING_BOBBER_RETRIEVE, 2.4F, 0.35F, 1.15F);
                    }
                }
            } else if (cast.estado == PescaTesorosSyncPayload.CAST_RECOGIENDO) {
                if (cast.capturedItemId != -1) {
                    ObjetoLaguna obj = buscarObjetoPorId(cast.capturedItemId);
                    if (obj != null) {
                        float t = cast.getProgress();
                        obj.x = Mth.lerp(t, cast.targetX, cast.startX);
                        obj.z = Mth.lerp(t, cast.targetZ, cast.startZ);
                    }
                }
                if (cast.ticksEstado >= cast.duracionEstado) {
                    eventoCritico = true;
                    if (cast.capturedItemId != -1) {
                        eliminarObjetoPorId(cast.capturedItemId);
                    }
                    finalizarRecogida(server, level, cast);
                    it.remove();
                }
            }
        }
        return eventoCritico;
    }

    private void aplicarPezGlobo(MinecraftServer server, ServerLevel level, LanzamientoActivo cast) {
        level.sendParticles(ParticleTypes.CRIT, cast.targetX, this.waterY + 0.35D, cast.targetZ, 8, 0.32D, 0.20D, 0.32D, 0.10D);
        level.sendParticles(ParticleTypes.BUBBLE_POP, cast.targetX, this.waterY + 0.25D, cast.targetZ, 6, 0.28D, 0.15D, 0.28D, 0.05D);

        if (cast.ownerId != null) {
            DatosJugador d = this.datosJugadores.get(cast.ownerId);
            ServerPlayer sp = server.getPlayerList().getPlayer(cast.ownerId);
            if (d != null) {
                d.puntos = Math.max(0, d.puntos - 3);
                d.racha = 0;
                d.aturdidoTicks = TICKS_ATURDIDO;
                d.estadoCana = PescaTesorosSyncPayload.CANA_ATURDIDO;
            }
            if (sp != null && !sp.hasDisconnected()) {
                enviarSonidoLocalYAmbiente(level, sp, cast.targetX, this.waterY + 0.4D, cast.targetZ,
                        SoundEvents.PUFFER_FISH_BLOW_UP, 3.4F, 0.48F, 1.0F);
                enviarSonidoJugador(sp, level, SoundEvents.NOTE_BLOCK_BASS.value(), 3.0F, 0.70F);
                sp.sendOverlayMessage(Component.literal("§c-3 Pez Globo! §7(Aturdido)"));
            }
        } else {
            enviarSonidoPosicionalLimitado(level, cast.targetX, this.waterY + 0.4D, cast.targetZ,
                    SoundEvents.PUFFER_FISH_BLOW_UP, 0.46F, 1.0F);
            BotPescador bot = buscarBot(cast.botId);
            if (bot != null) {
                bot.puntos = Math.max(0, bot.puntos - 3);
                bot.racha = 0;
                bot.aturdidoTicks = TICKS_ATURDIDO;
                bot.estadoCana = PescaTesorosSyncPayload.CANA_ATURDIDO;
            }
        }
    }

    private void finalizarRecogida(MinecraftServer server, ServerLevel level, LanzamientoActivo cast) {
        setEstadoCanaOwner(cast, PescaTesorosSyncPayload.CANA_LISTA);
        int tipo = cast.tipoCapturado;
        if (tipo < 0) {
            return;
        }
        if (tipo == PescaTesorosSyncPayload.TIPO_BOTA_VIEJA) {
            if (cast.ownerId != null) {
                DatosJugador d = this.datosJugadores.get(cast.ownerId);
                ServerPlayer sp = server.getPlayerList().getPlayer(cast.ownerId);
                if (d != null) {
                    d.puntos = Math.max(0, d.puntos - 2);
                    d.racha = 0;
                }
                if (sp != null && !sp.hasDisconnected()) {
                    enviarSonidoJugador(sp, level, SoundEvents.SLIME_BLOCK_FALL, 3.0F, 0.85F);
                    enviarSonidoJugador(sp, level, SoundEvents.NOTE_BLOCK_BASS.value(), 3.0F, 0.68F);
                    sp.sendOverlayMessage(Component.literal("§7-2 Bota Vieja"));
                }
            } else {
                BotPescador bot = buscarBot(cast.botId);
                if (bot != null) {
                    bot.puntos = Math.max(0, bot.puntos - 2);
                    bot.racha = 0;
                }
            }
            return;
        }

        int base = puntosPorTipo(tipo);
        if (base <= 0) {
            return;
        }
        if (cast.ownerId != null) {
            DatosJugador d = this.datosJugadores.get(cast.ownerId);
            ServerPlayer sp = server.getPlayerList().getPlayer(cast.ownerId);
            if (d != null) {
                d.racha++;
                int bonus = d.racha >= 3 ? 1 : 0;
                d.puntos += base + bonus;
                d.ordenAlcanzado = ++this.secuenciaEmpate;
                if (sp != null && !sp.hasDisconnected()) {
                    String extra = bonus > 0 ? (" §e(Racha x" + d.racha + " +1)") : "";
                    sp.sendOverlayMessage(Component.literal(textoCaptura(tipo, base) + extra));
                    reproducirFanfarriaCaptura(sp, level, cast.targetX, cast.targetZ, tipo, d.racha);
                }
            }
        } else {
            BotPescador bot = buscarBot(cast.botId);
            if (bot != null) {
                bot.racha++;
                int bonus = bot.racha >= 3 ? 1 : 0;
                bot.puntos += base + bonus;
            }
        }
    }

    private void reproducirFanfarriaCaptura(ServerPlayer sp, ServerLevel level, double tx, double tz, int tipo, int racha) {
        if (tipo == PescaTesorosSyncPayload.TIPO_COFRE_REAL) {
            enviarSonidoJugador(sp, level, SoundEvents.PLAYER_LEVELUP, 3.6F, 1.35F);
            enviarSonidoJugador(sp, level, SoundEvents.NOTE_BLOCK_CHIME.value(), 3.4F, 1.75F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, tx, this.waterY + 0.4D, tz, 8, 0.35D, 0.25D, 0.35D, 0.05D);
            level.sendParticles(ParticleTypes.WAX_ON, tx, this.waterY + 0.45D, tz, 6, 0.35D, 0.25D, 0.35D, 0.04D);
        } else if (tipo == PescaTesorosSyncPayload.TIPO_COFRE_TESORO) {
            enviarSonidoJugador(sp, level, SoundEvents.PLAYER_LEVELUP, 3.4F, 1.15F);
            enviarSonidoJugador(sp, level, SoundEvents.NOTE_BLOCK_CHIME.value(), 3.2F, 1.48F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, tx, this.waterY + 0.38D, tz, 6, 0.30D, 0.22D, 0.30D, 0.04D);
        } else if (tipo == PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA) {
            enviarSonidoJugador(sp, level, SoundEvents.NOTE_BLOCK_CHIME.value(), 3.1F, 1.32F);
            enviarSonidoJugador(sp, level, SoundEvents.EXPERIENCE_ORB_PICKUP, 3.0F, 1.25F);
            level.sendParticles(ParticleTypes.WAX_ON, tx, this.waterY + 0.35D, tz, 5, 0.25D, 0.18D, 0.25D, 0.03D);
        } else {
            float pitch = Math.min(1.65F, 1.0F + racha * 0.08F);
            enviarSonidoJugador(sp, level, SoundEvents.EXPERIENCE_ORB_PICKUP, 3.0F, pitch);
            level.sendParticles(ParticleTypes.SPLASH, tx, this.waterY + 0.25D, tz, 5, 0.22D, 0.14D, 0.22D, 0.06D);
        }
    }

    private int puntosPorTipo(int tipo) {
        return switch (tipo) {
            case PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL -> 1;
            case PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA -> 3;
            case PescaTesorosSyncPayload.TIPO_COFRE_TESORO -> 5;
            case PescaTesorosSyncPayload.TIPO_COFRE_REAL -> 8;
            default -> 0;
        };
    }

    private String textoCaptura(int tipo, int base) {
        return switch (tipo) {
            case PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL -> "§b+" + base + " Pez Tropical";
            case PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA -> "§e+" + base + " Estrella Dorada!";
            case PescaTesorosSyncPayload.TIPO_COFRE_TESORO -> "§6+" + base + " COFRE DEL TESORO!";
            case PescaTesorosSyncPayload.TIPO_COFRE_REAL -> "§b§l+" + base + " COFRE REAL!";
            default -> "";
        };
    }

    private ObjetoLaguna buscarObjetoCercano(double x, double z, double radio) {
        ObjetoLaguna mejor = null;
        double mejorDistSq = radio * radio;
        for (ObjetoLaguna o : this.objetos) {
            if (o.atrapado) {
                continue;
            }
            double dx = o.x - x;
            double dz = o.z - z;
            double dSq = dx * dx + dz * dz;
            if (dSq <= mejorDistSq) {
                mejorDistSq = dSq;
                mejor = o;
            }
        }
        return mejor;
    }

    private ObjetoLaguna buscarObjetoPorId(int itemId) {
        for (ObjetoLaguna o : this.objetos) {
            if (o.itemId == itemId) {
                return o;
            }
        }
        return null;
    }

    private void eliminarObjetoPorId(int itemId) {
        this.objetos.removeIf(o -> o.itemId == itemId);
    }

    private BotPescador buscarBot(int botId) {
        for (BotPescador b : this.bots) {
            if (b.botId == botId) {
                return b;
            }
        }
        return null;
    }

    private void setEstadoCanaOwner(LanzamientoActivo cast, int estado) {
        if (cast.ownerId != null) {
            DatosJugador d = this.datosJugadores.get(cast.ownerId);
            if (d != null) {
                d.estadoCana = estado;
            }
        } else {
            BotPescador bot = buscarBot(cast.botId);
            if (bot != null) {
                bot.estadoCana = estado;
            }
        }
    }

    private void romperRachaOwner(LanzamientoActivo cast) {
        if (cast.ownerId != null) {
            DatosJugador d = this.datosJugadores.get(cast.ownerId);
            if (d != null) {
                d.racha = 0;
            }
        } else {
            BotPescador bot = buscarBot(cast.botId);
            if (bot != null) {
                bot.racha = 0;
            }
        }
    }

    private void resolverFinDePartida(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        this.lanzamientos.clear();
        this.ganadoresPendientes.clear();

        if (this.modoUnJugador && vivos.size() == 1) {
            ServerPlayer solo = vivos.get(0);
            DatosJugador d = this.datosJugadores.get(solo.getUUID());
            int playerPts = d != null ? d.puntos : 0;

            List<FilaClasificacion> tabla = new ArrayList<>();
            tabla.add(new FilaClasificacion(solo.getScoreboardName(), playerPts, true));
            int maxBotPts = -1;
            for (BotPescador b : this.bots) {
                tabla.add(new FilaClasificacion(b.nombre, b.puntos, false));
                if (b.puntos > maxBotPts) {
                    maxBotPts = b.puntos;
                }
            }
            tabla.sort((a, b) -> {
                if (b.puntos() != a.puntos()) {
                    return Integer.compare(b.puntos(), a.puntos());
                }
                return Boolean.compare(b.esJugador(), a.esJugador());
            });

            StringBuilder sb = new StringBuilder("§b[Pesca de Tesoros] ");
            for (int i = 0; i < tabla.size(); i++) {
                FilaClasificacion row = tabla.get(i);
                if (i > 0) {
                    sb.append(" §8| ");
                }
                String col = i == 0 ? "§6" : (row.esJugador() ? "§e" : "§f");
                sb.append(col).append(i + 1).append(". ").append(row.nombre()).append(" - ").append(row.puntos()).append(" pts");
            }
            MomentoLugoServerManager.broadcast(server, sb.toString());

            if (playerPts > 0 && playerPts >= maxBotPts) {
                this.ganadoresPendientes.add(solo.getUUID());
                this.fase = PescaTesorosSyncPayload.FASE_CELEBRACION;
                this.celebracionTicks = TICKS_CELEBRACION;
                solo.getInventory().clearContent();
                solo.inventoryMenu.broadcastChanges();
                enviarSonidoGlobal(level, SoundEvents.PLAYER_LEVELUP, 3.0F, 1.15F);
                enviarSyncTodos(server, level);
                return;
            }
            enviarSyncInactivoTodos(server);
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        List<UUID> ordenados = new ArrayList<>();
        for (ServerPlayer sp : vivos) {
            ordenados.add(sp.getUUID());
        }
        ordenados.sort((a, b) -> {
            DatosJugador da = this.datosJugadores.get(a);
            DatosJugador db = this.datosJugadores.get(b);
            int pa = da != null ? da.puntos : 0;
            int pb = db != null ? db.puntos : 0;
            if (pb != pa) {
                return Integer.compare(pb, pa);
            }
            long oa = da != null ? da.ordenAlcanzado : Long.MAX_VALUE;
            long ob = db != null ? db.ordenAlcanzado : Long.MAX_VALUE;
            return Long.compare(oa, ob);
        });

        int topPts = 0;
        if (!ordenados.isEmpty()) {
            DatosJugador top = this.datosJugadores.get(ordenados.get(0));
            topPts = top != null ? top.puntos : 0;
        }
        if (topPts <= 0) {
            enviarSyncInactivoTodos(server);
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        for (UUID uid : ordenados) {
            DatosJugador d = this.datosJugadores.get(uid);
            if (d != null && d.puntos > 0) {
                this.ganadoresPendientes.add(uid);
            }
        }
        this.fase = PescaTesorosSyncPayload.FASE_CELEBRACION;
        this.celebracionTicks = TICKS_CELEBRACION;
        for (ServerPlayer sp : vivos) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
        }
        enviarSonidoGlobal(level, SoundEvents.PLAYER_LEVELUP, 3.0F, 1.15F);
        enviarSyncTodos(server, level);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        if (this.celebracionTicks == 22 || this.celebracionTicks == 13 || this.celebracionTicks == 4) {
            lanzarFuegoArtificial(level);
        }
        this.celebracionTicks--;
        if (this.celebracionTicks <= 0) {
            List<UUID> podio = new ArrayList<>(this.ganadoresPendientes);
            if (podio.isEmpty()) {
                enviarSyncInactivoTodos(server);
                MomentoLugoServerManager.finalizarSinGanadores(server);
            } else {
                MomentoLugoServerManager.finalizarConGanadores(server, podio, false);
            }
        }
    }

    private void lanzarFuegoArtificial(ServerLevel level) {
        double fx = this.centerX + (this.random.nextDouble() - 0.5D) * 14.0D;
        double fy = this.waterY + 2.5D;
        double fz = this.pierZ - 6.0D - this.random.nextDouble() * 12.0D;
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET, 1);
        FireworkExplosion exp = new FireworkExplosion(
                FireworkExplosion.Shape.LARGE_BALL,
                IntList.of(0xFFD700, 0x00E8D8, 0xFF6B6B),
                IntList.of(0xFFFFFF),
                true,
                true
        );
        stack.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(exp)));
        level.addFreshEntity(new FireworkRocketEntity(level, fx, fy, fz, stack));
    }

    private int[] calcularLider(MinecraftServer server, String[] outNombre) {
        int bestPts = -1;
        String bestName = "-";
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador d = this.datosJugadores.get(sp.getUUID());
            int pts = d != null ? d.puntos : 0;
            if (pts > bestPts) {
                bestPts = pts;
                bestName = sp.getScoreboardName();
            }
        }
        for (BotPescador b : this.bots) {
            if (b.puntos > bestPts) {
                bestPts = b.puntos;
                bestName = b.nombre;
            }
        }
        outNombre[0] = bestName;
        return new int[] { Math.max(0, bestPts) };
    }

    private int calcularPuesto(MinecraftServer server, int misPuntos) {
        int puesto = 1;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador d = this.datosJugadores.get(sp.getUUID());
            if (d != null && d.puntos > misPuntos) {
                puesto++;
            }
        }
        for (BotPescador b : this.bots) {
            if (b.puntos > misPuntos) {
                puesto++;
            }
        }
        return puesto;
    }

    private void enviarHudTodos(MinecraftServer server) {
        int remSeg = Math.max(0, (this.tiempoRestanteTicks + 19) / 20);
        String[] leaderNameRef = { "-" };
        int leaderPts = calcularLider(server, leaderNameRef)[0];
        String leaderName = leaderNameRef[0];
        int acento = this.oleadaDorada ? 0xFFD700 : 0x00D8E8;
        String prefijo = this.oleadaDorada ? "§6§lOLEADA DORADA §8| " : "";

        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador d = this.datosJugadores.get(sp.getUUID());
            int misPts = d != null ? d.puntos : 0;
            String sub = prefijo + "§ePuntos: §f" + misPts + " §8| §6#1 " + leaderName + " (" + leaderPts + ")";
            ServerPlayNetworking.send(sp, new MomentoLugoHudPayload(
                    true, 3, "Pesca de Tesoros", sub, remSeg, 60,
                    MomentoLugoServerManager.getParticipantesVivos(server).size(), 20, acento
            ));
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                String sub = prefijo + "§6#1 " + leaderName + " (" + leaderPts + ")";
                ServerPlayNetworking.send(sp, new MomentoLugoHudPayload(
                        true, 3, "Pesca de Tesoros", sub, remSeg, 60,
                        MomentoLugoServerManager.getParticipantesVivos(server).size(), 20, acento
                ));
            }
        }
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level) {
        String dimId = level.dimension().identifier().toString();
        String[] leaderNameRef = { "-" };
        int leaderPts = calcularLider(server, leaderNameRef)[0];
        String leaderName = leaderNameRef[0];

        List<PescaTesorosSyncPayload.ObjetoLagunaEstado> oList = new ArrayList<>(this.objetos.size());
        for (ObjetoLaguna o : this.objetos) {
            oList.add(new PescaTesorosSyncPayload.ObjetoLagunaEstado(
                    o.itemId, o.tipo, o.carril, o.x, o.z, o.vx, o.atrapado, o.faseAnim
            ));
        }

        List<PescaTesorosSyncPayload.LanzamientoEstado> lList = new ArrayList<>(this.lanzamientos.size());
        for (LanzamientoActivo l : this.lanzamientos) {
            lList.add(new PescaTesorosSyncPayload.LanzamientoEstado(
                    l.castId, l.ownerId, l.botId,
                    l.startX, l.startY, l.startZ,
                    l.targetX, l.targetZ,
                    l.getProgress(), l.estado, l.tipoCapturado
            ));
        }

        List<PescaTesorosSyncPayload.BotPescadorEstado> bList = new ArrayList<>(this.bots.size());
        for (BotPescador b : this.bots) {
            bList.add(new PescaTesorosSyncPayload.BotPescadorEstado(
                    b.botId, b.x, b.z, b.yawDeg, b.colorRgb, b.puntos, b.cargando, b.aturdidoTicks > 0
            ));
        }

        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            boolean esVivo = MomentoLugoServerManager.esParticipanteVivo(sp.getUUID());
            boolean esSpec = ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID());
            if (!esVivo && !esSpec) {
                continue;
            }
            DatosJugador d = this.datosJugadores.get(sp.getUUID());
            int misPts = d != null ? d.puntos : 0;
            int racha = d != null ? d.racha : 0;
            int puesto = d != null ? calcularPuesto(server, misPts) : 1;
            int estadoCana = d != null ? d.estadoCana : PescaTesorosSyncPayload.CANA_LISTA;
            int aturdido = d != null ? d.aturdidoTicks : 0;
            ServerPlayNetworking.send(sp, new PescaTesorosSyncPayload(
                    true, dimId, this.centerX, this.waterY, this.pierZ, this.pierHalfWidth,
                    this.fase, Math.max(0, this.tiempoRestanteTicks), this.oleadaDorada,
                    misPts, racha, puesto, leaderPts, leaderName,
                    estadoCana, aturdido,
                    oList, lList, bList
            ));
        }
    }

    private void enviarSyncInactivoTodos(MinecraftServer server) {
        PescaTesorosSyncPayload off = PescaTesorosSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    private void enviarSonidoGlobal(ServerLevel level, SoundEvent sound, float vol, float pitch) {
        if (level == null || sound == null) {
            return;
        }
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            viewer.connection.send(new ClientboundSoundPacket(
                    holder, SoundSource.MASTER,
                    viewer.getX(), viewer.getY(), viewer.getZ(),
                    vol, effPitch, level.getRandom().nextLong()
            ));
        }
    }

    private void enviarSonidoJugador(ServerPlayer player, ServerLevel level, SoundEvent sound, float vol, float pitch) {
        if (player == null || player.hasDisconnected() || sound == null) {
            return;
        }
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.MASTER,
                player.getX(), player.getY(), player.getZ(),
                vol, effPitch, level.getRandom().nextLong()
        ));
    }

    private void enviarSonidoPosicionalLimitado(ServerLevel level, double x, double y, double z, SoundEvent sound, float vol, float pitch) {
        if (level == null || sound == null) {
            return;
        }
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        float effVol = Mth.clamp(vol, 0.1F, 0.55F);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            viewer.connection.send(new ClientboundSoundPacket(
                    holder, SoundSource.MASTER,
                    x, y, z, effVol, effPitch, level.getRandom().nextLong()
            ));
        }
    }

    private void enviarSonidoLocalYAmbiente(
            ServerLevel level, ServerPlayer actor, double x, double y, double z,
            SoundEvent sound, float volPersonal, float volOtros, float pitch
    ) {
        if (level == null || sound == null) {
            return;
        }
        float effPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        float safeOtros = Mth.clamp(volOtros, 0.1F, 0.55F);
        var holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        for (ServerPlayer viewer : level.players()) {
            if (actor != null && viewer.getUUID().equals(actor.getUUID())) {
                viewer.connection.send(new ClientboundSoundPacket(
                        holder, SoundSource.MASTER,
                        viewer.getX(), viewer.getY(), viewer.getZ(),
                        volPersonal, effPitch, level.getRandom().nextLong()
                ));
            } else {
                viewer.connection.send(new ClientboundSoundPacket(
                        holder, SoundSource.MASTER,
                        x, y, z, safeOtros, effPitch, level.getRandom().nextLong()
                ));
            }
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID uid = player.getUUID();
        this.datosJugadores.remove(uid);
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastChanges();
        Iterator<LanzamientoActivo> it = this.lanzamientos.iterator();
        while (it.hasNext()) {
            LanzamientoActivo l = it.next();
            if (uid.equals(l.ownerId)) {
                if (l.capturedItemId != -1) {
                    eliminarObjetoPorId(l.capturedItemId);
                }
                it.remove();
            }
        }
        ServerPlayNetworking.send(player, PescaTesorosSyncPayload.inactivo());
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.fase = PescaTesorosSyncPayload.FASE_INACTIVO;
        this.lanzamientos.clear();
        this.objetos.clear();
        this.bots.clear();
        this.datosJugadores.clear();
        this.ganadoresPendientes.clear();
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
        }
        enviarSyncInactivoTodos(server);
    }
}
