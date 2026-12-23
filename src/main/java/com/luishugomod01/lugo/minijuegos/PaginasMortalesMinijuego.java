package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PaginasMortalesMinijuego implements MinijuegoLugo {

    private static final int TICKS_IMPACTO = 36;
    private static final int TICKS_IMPACTO_CON_APLASTADO = 44;
    private static final int TICKS_PAUSA_ELIMINACION = 18;
    private static final int TICKS_PAUSA_APLASTADO = 30;
    private static final int TICKS_PASAR_HOJA = 15;
    private static final int TICKS_CELEBRACION = 52;
    private static final int TICKS_RESPIRO_INICIAL = 14;
    private static final int META_UN_JUGADOR = 8;
    private static final double MARGEN_HUECO = 0.20D;

    private enum EstadoInterno {
        RESPIRO_INICIAL,
        TELEGRAPH,
        CAIDA,
        IMPACTO,
        PASAR_HOJA,
        CELEBRACION
    }

    private final RandomSource random = RandomSource.create();
    private final Set<Integer> patronesRecientes = new HashSet<>();
    private final Set<UUID> aplastadosEstaRonda = new HashSet<>();
    private final Map<UUID, Vec3> posicionesAplastados = new LinkedHashMap<>();
    private final List<UUID> ultimosSobrevivientesRonda = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();
    private final List<Vec3> llamasVelas = new ArrayList<>();
    private int pausaEliminacionActual = TICKS_PAUSA_ELIMINACION;

    private int baseY;
    private int spineX;
    private int centerZ;
    private int pageSize = 11;
    private int halfSpan = 5;
    private double pageY;
    private double pageCenterZ;
    private boolean coordenadasCalculadas = false;
    private boolean orientacionInicialAplicada = false;

    private boolean modoUnJugador = false;
    private int cupoGanadores = 1;
    private int ronda = 0;
    private int tierActual = 1;
    private int paginasSobrevividas = 0;
    private int ultimoPatronId = -1;
    private PaginasMortalesPatrones.Patron patronActual = null;

    private EstadoInterno estado = EstadoInterno.TELEGRAPH;
    private int ticksEnFase = 0;
    private int ticksAmbiente = 0;
    private int duracionFaseTicks = 60;
    private boolean eliminacionesAplicadas = false;
    private boolean empateTotalRonda = false;
    private boolean derrotaUnJugador = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.PAGINAS_MORTALES;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.pageSize = totalParticipantes <= 6 ? 11 : (totalParticipantes <= 13 ? 13 : 15);
        this.halfSpan = this.pageSize / 2;
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.baseY = Math.max(level.getMinY() + 12, Math.min(origen.getY(), level.getMaxY() - (this.pageSize + 15)));
        this.spineX = origen.getX();
        this.centerZ = origen.getZ();
        this.pageY = this.baseY + 1.0D;
        this.pageCenterZ = this.centerZ + 0.5D;
        this.coordenadasCalculadas = true;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);
        this.llamasVelas.clear();
        this.orientacionInicialAplicada = false;

        construirEscritorio(level);
        construirLibroGigante(level);
        construirTinteroYPluma(level);
        construirPilasDeLibros(level);
        construirVelasGigantes(level);
        construirBarreras(level);
        construirLucesInvisibles(level);
    }

    private void construirEscritorio(ServerLevel level) {
        BlockState darkOak = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState spruce = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState rimLog = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        BlockState negro = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState oro = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState shroom = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState orangeGlass = Blocks.STAINED_GLASS.orange().defaultBlockState();

        int deskHalfX = 27 + (this.pageSize - 11);
        int deskHalfZ = 19 + (this.halfSpan - 5);
        int runnerX = deskHalfX - 8;
        int runnerZ = deskHalfZ - 7;
        int medalX = deskHalfX - 4;
        int medalZ = deskHalfZ - 4;

        for (int x = this.spineX - deskHalfX; x <= this.spineX + deskHalfX; x++) {
            for (int z = this.centerZ - deskHalfZ; z <= this.centerZ + deskHalfZ; z++) {
                int ax = Math.abs(x - this.spineX);
                int az = Math.abs(z - this.centerZ);
                boolean bordeExt = ax >= deskHalfX - 1 || az >= deskHalfZ - 1;
                boolean esquinaEsculpida = ax >= deskHalfX - 2 && az >= deskHalfZ - 2;
                boolean lineaRunner = ax == runnerX || az == runnerZ
                        || (ax == deskHalfX - 5 && az % 4 == 0)
                        || (az == medalZ && ax % 5 == 0);
                boolean medalLuz = (ax == medalX && az == medalZ)
                        || (ax == medalX && az == 0)
                        || (ax == 0 && az == medalZ);

                level.setBlock(new BlockPos(x, this.baseY - 7, z), bordeExt ? negro : darkOak, 2);
                level.setBlock(new BlockPos(x, this.baseY - 6, z), medalLuz ? shroom : darkOak, 2);

                BlockState topState;
                if (medalLuz) {
                    topState = orangeGlass;
                } else if (esquinaEsculpida) {
                    topState = ((ax + az) % 2 == 0) ? oro : negro;
                } else if (lineaRunner) {
                    topState = ((ax + az) % 2 == 0) ? negro : oro;
                } else {
                    int band = Math.floorMod(z - this.centerZ, 4);
                    topState = band < 2 ? darkOak : spruce;
                }
                level.setBlock(new BlockPos(x, this.baseY - 5, z), topState, 2);

                if (bordeExt) {
                    BlockState rimState = esquinaEsculpida ? ((ax == deskHalfX && az == deskHalfZ) ? oro : negro) : rimLog;
                    level.setBlock(new BlockPos(x, this.baseY - 4, z), rimState, 2);
                }
            }
        }
    }

    private void construirLibroGigante(ServerLevel level) {
        BlockState tapa = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState tapaInt = Blocks.CRIMSON_PLANKS.defaultBlockState();
        BlockState tapaBorde = Blocks.NETHER_BRICKS.defaultBlockState();
        BlockState oro = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState negro = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState papelA = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState papelB = Blocks.CONCRETE.white().defaultBlockState();
        BlockState papelCanto = Blocks.BONE_BLOCK.defaultBlockState();
        BlockState papelPillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
        BlockState tinta = Blocks.CONCRETE.gray().defaultBlockState();
        BlockState tintaOscura = Blocks.CONCRETE.black().defaultBlockState();
        BlockState cinta = Blocks.WOOL.red().defaultBlockState();
        BlockState luz = Blocks.SEA_LANTERN.defaultBlockState();

        int coverX = this.pageSize + 2;
        int coverZ = this.halfSpan + 2;

        for (int x = this.spineX - coverX; x <= this.spineX + coverX; x++) {
            for (int z = this.centerZ - coverZ; z <= this.centerZ + coverZ; z++) {
                boolean bordeExt = x == this.spineX - coverX || x == this.spineX + coverX
                        || z == this.centerZ - coverZ || z == this.centerZ + coverZ;
                boolean esquina = (x <= this.spineX - (this.pageSize + 1) || x >= this.spineX + (this.pageSize + 1))
                        && (z <= this.centerZ - (this.halfSpan + 1) || z >= this.centerZ + (this.halfSpan + 1));
                BlockState capa = esquina ? oro : (bordeExt ? tapaBorde : (((x + z) % 2 == 0) ? tapa : tapaInt));
                level.setBlock(new BlockPos(x, this.baseY - 4, z), capa, 2);
                if (bordeExt) {
                    level.setBlock(new BlockPos(x, this.baseY - 3, z), esquina ? oro : negro, 2);
                }
            }
        }

        for (int z = this.centerZ - coverZ; z <= this.centerZ + coverZ; z++) {
            level.setBlock(new BlockPos(this.spineX, this.baseY - 4, z), negro, 2);
            level.setBlock(new BlockPos(this.spineX, this.baseY - 3, z), (z % 2 == 0) ? oro : negro, 2);
            level.setBlock(new BlockPos(this.spineX, this.baseY - 2, z), (z % 2 == 0) ? negro : oro, 2);
            level.setBlock(new BlockPos(this.spineX, this.baseY - 1, z), (z % 2 == 0) ? oro : negro, 2);
            if (z >= this.centerZ - this.halfSpan && z <= this.centerZ + this.halfSpan) {
                level.setBlock(new BlockPos(this.spineX, this.baseY, z), (z % 3 == 0) ? oro : negro, 2);
            }
        }

        for (int side = -1; side <= 1; side += 2) {
            int startX = side < 0 ? this.spineX - this.pageSize : this.spineX + 1;
            int endX = side < 0 ? this.spineX - 1 : this.spineX + this.pageSize;
            for (int x = startX; x <= endX; x++) {
                for (int z = this.centerZ - this.halfSpan; z <= this.centerZ + this.halfSpan; z++) {
                    boolean canto = (side < 0 && x == startX) || (side > 0 && x == endX)
                            || z == this.centerZ - this.halfSpan || z == this.centerZ + this.halfSpan;
                    level.setBlock(new BlockPos(x, this.baseY - 3, z), canto ? papelCanto : papelA, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 2, z), canto ? papelB : papelCanto, 2);
                    level.setBlock(new BlockPos(x, this.baseY - 1, z), canto ? papelPillar : papelA, 2);
                }
            }
        }

        int frameHi = this.pageSize - 2;
        int crownBase = this.pageSize - 5;
        for (int gx = 0; gx < this.pageSize; gx++) {
            int wxLeft = this.spineX - this.pageSize + gx;
            int wxRight = this.spineX + 1 + gx;
            for (int gz = 0; gz < this.pageSize; gz++) {
                int wz = this.centerZ - this.halfSpan + gz;
                int dz = Math.abs(gz - this.halfSpan);

                boolean esquinaMarco = (gx == 1 || gx == frameHi) && (gz == 1 || gz == frameHi);
                boolean marcoLeft = (gx == 1 || gx == frameHi) && gz >= 1 && gz <= frameHi
                        || (gz == 1 || gz == frameHi) && gx >= 1 && gx <= frameHi;
                BlockState leftState = ((gx + gz) % 2 == 0) ? papelA : papelB;
                if (esquinaMarco) {
                    leftState = oro;
                } else if (marcoLeft) {
                    leftState = tinta;
                } else if (gx == crownBase && dz <= 2) {
                    leftState = oro;
                } else if (gx == crownBase + 1 && (dz == 0 || dz == 2)) {
                    leftState = oro;
                } else if (gx == crownBase + 1 && dz == 1) {
                    leftState = tintaOscura;
                } else if (gx == crownBase + 2 && (dz == 0 || dz == 2)) {
                    leftState = oro;
                } else if (gx == crownBase + 3 && dz == 0) {
                    leftState = oro;
                } else if (gx == crownBase + 3 && dz == 1) {
                    leftState = tinta;
                } else if ((gx == 2 || gx == 4) && gz >= 2 && gz <= this.pageSize - 3) {
                    leftState = tinta;
                } else if (gx == 3 && gz >= 2 && gz <= this.pageSize - 3 && gz % 2 == 0) {
                    leftState = tintaOscura;
                }
                level.setBlock(new BlockPos(wxLeft, this.baseY, wz), leftState, 2);

                boolean esCentro = gx == this.halfSpan && gz == this.halfSpan;
                boolean esBorde = gx == 0 || gx == this.pageSize - 1 || gz == 0 || gz == this.pageSize - 1;
                BlockState rightState;
                if (esCentro) {
                    rightState = papelCanto;
                } else if (esBorde) {
                    rightState = ((gx + gz) % 2 == 0) ? papelCanto : papelA;
                } else {
                    rightState = ((gx + gz) % 2 == 0) ? papelA : papelB;
                }
                level.setBlock(new BlockPos(wxRight, this.baseY, wz), rightState, 2);
            }
        }

        int qLo = 2;
        int qHi = this.pageSize - 3;
        int[][] luces = {
                {this.spineX + 1 + qLo, this.centerZ - this.halfSpan + qLo},
                {this.spineX + 1 + qHi, this.centerZ - this.halfSpan + qLo},
                {this.spineX + 1 + qLo, this.centerZ - this.halfSpan + qHi},
                {this.spineX + 1 + qHi, this.centerZ - this.halfSpan + qHi},
                {this.spineX + 1 + this.halfSpan, this.centerZ},
                {this.spineX - 1 - this.halfSpan, this.centerZ - Math.max(2, this.halfSpan - 2)},
                {this.spineX - 1 - this.halfSpan, this.centerZ + Math.max(2, this.halfSpan - 2)}
        };
        for (int[] l : luces) {
            level.setBlock(new BlockPos(l[0], this.baseY - 1, l[1]), luz, 2);
        }

        int ribbonBaseX = this.spineX + this.halfSpan;
        int ribbonStartZ = this.centerZ + this.halfSpan + 1;
        for (int y = this.baseY - 1; y >= this.baseY - 4; y--) {
            level.setBlock(new BlockPos(ribbonBaseX, y, ribbonStartZ), cinta, 2);
        }
        int ribbonEndZ = ribbonStartZ + 8;
        for (int z = ribbonStartZ + 1; z <= ribbonEndZ; z++) {
            int rx = z >= ribbonStartZ + 5 ? ribbonBaseX + 1 : ribbonBaseX;
            level.setBlock(new BlockPos(rx, this.baseY - 4, z), cinta, 2);
            if (z == ribbonEndZ) {
                level.setBlock(new BlockPos(rx - 1, this.baseY - 4, z), cinta, 2);
                level.setBlock(new BlockPos(rx + 1, this.baseY - 4, z), cinta, 2);
                level.setBlock(new BlockPos(rx, this.baseY - 4, z + 1), oro, 2);
                level.setBlock(new BlockPos(rx - 1, this.baseY - 4, z + 1), oro, 2);
                level.setBlock(new BlockPos(rx + 1, this.baseY - 4, z + 1), oro, 2);
            }
        }
    }

    private void construirTinteroYPluma(ServerLevel level) {
        int extra = this.pageSize - 11;
        int extraZ = this.halfSpan - 5;
        int ix = this.spineX + 20 + extra;
        int iz = this.centerZ - 13 - extraZ;
        BlockState negro = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState oro = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState glassBlue = Blocks.STAINED_GLASS.blue().defaultBlockState();
        BlockState blueInk = Blocks.CONCRETE.blue().defaultBlockState();
        BlockState blackInk = Blocks.CONCRETE.black().defaultBlockState();
        BlockState plumaA = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState plumaB = Blocks.CONCRETE.white().defaultBlockState();
        BlockState plumaC = Blocks.BONE_BLOCK.defaultBlockState();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                    continue;
                }
                level.setBlock(new BlockPos(ix + dx, this.baseY - 4, iz + dz), negro, 2);
            }
        }
        for (int y = this.baseY - 3; y <= this.baseY - 1; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    boolean outer = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    BlockState st = outer ? glassBlue : (y == this.baseY - 1 ? blackInk : blueInk);
                    level.setBlock(new BlockPos(ix + dx, y, iz + dz), st, 2);
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean center = dx == 0 && dz == 0;
                level.setBlock(new BlockPos(ix + dx, this.baseY, iz + dz), center ? blackInk : oro, 2);
                level.setBlock(new BlockPos(ix + dx, this.baseY + 1, iz + dz), center ? blackInk : negro, 2);
            }
        }

        level.setBlock(new BlockPos(ix, this.baseY + 2, iz), oro, 2);
        int qx = ix;
        int qy = this.baseY + 3;
        int qz = iz;
        for (int step = 0; step < 8; step++) {
            int sx = qx + (step / 2);
            int sy = qy + step;
            int sz = qz - (step / 3);
            BlockState shaft = (step == 0) ? oro : plumaC;
            level.setBlock(new BlockPos(sx, sy, sz), shaft, 2);
            if (step >= 2 && step <= 6) {
                level.setBlock(new BlockPos(sx + 1, sy, sz), (step % 2 == 0) ? plumaA : plumaB, 2);
                level.setBlock(new BlockPos(sx, sy, sz - 1), (step % 2 == 0) ? plumaB : plumaA, 2);
                if (step >= 3 && step <= 5) {
                    level.setBlock(new BlockPos(sx + 1, sy, sz - 1), plumaA, 2);
                }
            }
        }
    }

    private void construirPilasDeLibros(ServerLevel level) {
        int extra = this.pageSize - 11;
        int extraZ = this.halfSpan - 5;
        construirLibroCerrado(level, this.spineX - 24 - extra, this.baseY - 4, this.centerZ - 16 - extraZ, 8, 7, 3,
                Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.CONCRETE.blue().defaultBlockState());
        construirLibroCerrado(level, this.spineX - 23 - extra, this.baseY - 1, this.centerZ - 15 - extraZ, 7, 6, 3,
                Blocks.EMERALD_BLOCK.defaultBlockState(), Blocks.CONCRETE.green().defaultBlockState());
        construirLibroCerrado(level, this.spineX - 22 - extra, this.baseY + 2, this.centerZ - 14 - extraZ, 6, 5, 3,
                Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.CONCRETE.purple().defaultBlockState());

        construirLibroCerrado(level, this.spineX - 24 - extra, this.baseY - 4, this.centerZ + 10 + extraZ, 7, 6, 3,
                Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.CRIMSON_PLANKS.defaultBlockState());
        construirLibroCerrado(level, this.spineX - 23 - extra, this.baseY - 1, this.centerZ + 11 + extraZ, 6, 5, 3,
                Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.CONCRETE.blue().defaultBlockState());
    }

    private void construirLibroCerrado(
            ServerLevel level,
            int minX,
            int minY,
            int minZ,
            int sizeX,
            int sizeZ,
            int height,
            BlockState coverOuter,
            BlockState coverInner
    ) {
        BlockState oro = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState papelA = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState papelB = Blocks.BONE_BLOCK.defaultBlockState();

        for (int dx = 0; dx < sizeX; dx++) {
            for (int dz = 0; dz < sizeZ; dz++) {
                boolean border = dx == 0 || dx == sizeX - 1 || dz == 0 || dz == sizeZ - 1;
                boolean corner = (dx == 0 || dx == sizeX - 1) && (dz == 0 || dz == sizeZ - 1);
                boolean spine = dx == 0;
                BlockState cap = corner ? oro : (border ? coverOuter : coverInner);
                level.setBlock(new BlockPos(minX + dx, minY, minZ + dz), cap, 2);
                level.setBlock(new BlockPos(minX + dx, minY + height - 1, minZ + dz), cap, 2);
                for (int dy = 1; dy < height - 1; dy++) {
                    BlockState mid;
                    if (spine) {
                        mid = (dz % 2 == 0) ? oro : coverOuter;
                    } else if (dx == sizeX - 1 || dz == 0 || dz == sizeZ - 1) {
                        mid = (dy % 2 == 0) ? papelA : papelB;
                    } else {
                        mid = papelA;
                    }
                    level.setBlock(new BlockPos(minX + dx, minY + dy, minZ + dz), mid, 2);
                }
            }
        }
    }

    private void construirVelasGigantes(ServerLevel level) {
        int extra = this.pageSize - 11;
        int extraZ = this.halfSpan - 5;
        construirVela(level, this.spineX + 22 + extra, this.centerZ + 13 + extraZ, 3, 9);
        construirVela(level, this.spineX + 17 + extra, this.centerZ + 15 + extraZ, 2, 6);
        construirVela(level, this.spineX - 15 - extra, this.centerZ - 16 - extraZ, 2, 7);
        construirVela(level, this.spineX - 16 - extra, this.centerZ + 14 + extraZ, 2, 6);
    }

    private void construirVela(ServerLevel level, int cx, int cz, int width, int height) {
        BlockState oro = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState negro = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState ceraA = Blocks.BONE_BLOCK.defaultBlockState();
        BlockState ceraB = Blocks.CONCRETE.white().defaultBlockState();
        BlockState mecha = Blocks.CONCRETE.black().defaultBlockState();
        BlockState core = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState llamaN = Blocks.STAINED_GLASS.orange().defaultBlockState();
        BlockState llamaA = Blocks.STAINED_GLASS.yellow().defaultBlockState();

        int halfLo = width == 3 ? -1 : 0;
        int halfHi = 1;
        for (int dx = halfLo - 1; dx <= halfHi + 1; dx++) {
            for (int dz = halfLo - 1; dz <= halfHi + 1; dz++) {
                boolean rim = dx == halfLo - 1 || dx == halfHi + 1 || dz == halfLo - 1 || dz == halfHi + 1;
                level.setBlock(new BlockPos(cx + dx, this.baseY - 4, cz + dz), rim ? oro : negro, 2);
            }
        }

        int topY = this.baseY - 3 + height - 1;
        for (int dy = 0; dy < height; dy++) {
            int y = this.baseY - 3 + dy;
            for (int dx = halfLo; dx <= halfHi; dx++) {
                for (int dz = halfLo; dz <= halfHi; dz++) {
                    boolean drip = dy == height - 1 && (dx + dz) % 2 == 0;
                    BlockState st = drip ? ceraB : ((dy + dx + dz) % 3 == 0 ? ceraB : ceraA);
                    level.setBlock(new BlockPos(cx + dx, y, cz + dz), st, 2);
                }
            }
        }

        level.setBlock(new BlockPos(cx + halfHi + 1, topY - 1, cz), ceraB, 2);
        level.setBlock(new BlockPos(cx + halfHi + 1, topY - 2, cz), ceraA, 2);
        level.setBlock(new BlockPos(cx, topY - 1, cz + halfHi + 1), ceraB, 2);

        int wickX = width == 3 ? cx : cx;
        int wickZ = width == 3 ? cz : cz;
        level.setBlock(new BlockPos(wickX, topY + 1, wickZ), mecha, 2);
        level.setBlock(new BlockPos(wickX, topY + 2, wickZ), core, 2);
        level.setBlock(new BlockPos(wickX, topY + 3, wickZ), llamaN, 2);
        level.setBlock(new BlockPos(wickX, topY + 4, wickZ), llamaA, 2);
        this.llamasVelas.add(new Vec3(wickX + 0.5D, topY + 4.3D, wickZ + 0.5D));
    }

    private void construirBarreras(ServerLevel level) {
        BlockState barrera = Blocks.BARRIER.defaultBlockState();
        int outerX = this.spineX + this.pageSize + 1;
        int minZ = this.centerZ - this.halfSpan - 1;
        int maxZ = this.centerZ + this.halfSpan + 1;
        for (int dy = 1; dy <= 4; dy++) {
            for (int z = minZ; z <= maxZ; z++) {
                level.setBlock(new BlockPos(this.spineX, this.baseY + dy, z), barrera, 2);
                level.setBlock(new BlockPos(outerX, this.baseY + dy, z), barrera, 2);
            }
            for (int x = this.spineX + 1; x <= this.spineX + this.pageSize; x++) {
                level.setBlock(new BlockPos(x, this.baseY + dy, minZ), barrera, 2);
                level.setBlock(new BlockPos(x, this.baseY + dy, maxZ), barrera, 2);
            }
        }
    }

    private void construirLucesInvisibles(ServerLevel level) {
        BlockState luzInv = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);
        int[] ys = {this.baseY + 2, this.baseY + 5};
        for (int wy : ys) {
            for (int wz = this.centerZ - this.halfSpan + 1; wz <= this.centerZ + this.halfSpan; wz += 4) {
                for (int wx = this.spineX - this.pageSize + 1; wx <= this.spineX + this.pageSize; wx += 3) {
                    BlockPos pos = new BlockPos(wx, wy, wz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, luzInv, 2);
                    }
                }
                BlockPos spinePos = new BlockPos(this.spineX, wy, wz);
                if (level.getBlockState(spinePos).isAir()) {
                    level.setBlock(spinePos, luzInv, 2);
                }
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        this.llamasVelas.clear();
        int clearX = 27 + (this.pageSize - 11) + 2;
        int clearZ = 19 + (this.halfSpan - 5) + 2;
        int clearTopY = this.pageSize + 12;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = this.spineX - clearX; x <= this.spineX + clearX; x++) {
            for (int z = this.centerZ - clearZ; z <= this.centerZ + clearZ; z++) {
                for (int y = this.baseY - 8; y <= this.baseY + clearTopY; y++) {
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
        int baseSpY = this.coordenadasCalculadas ? this.baseY : origen.getY();
        int cols = Math.min(4, Math.max(1, totalJugadores));
        int totalFilas = Math.max(1, (totalJugadores + cols - 1) / cols);
        int fila = indiceJugador / cols;
        int col = indiceJugador % cols;
        double offsetX = this.pageSize * 0.5D + (col - (cols - 1) * 0.5D) * 1.15D;
        double offsetZ = (fila - (totalFilas - 1) * 0.5D) * 1.15D;
        offsetX = Mth.clamp(offsetX, 2.0D, this.pageSize - 1.5D);
        offsetZ = Mth.clamp(offsetZ, -(this.halfSpan - 1.0D), this.halfSpan - 1.0D);
        return new Vec3(origen.getX() + 1.0D + offsetX, baseSpY + 1.0D, origen.getZ() + 0.5D + offsetZ);
    }

    @Override
    public float getSpawnYawInicial() {
        return 90.0F;
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        return 90.0F;
    }

    @Override
    public float getSpawnYawInicial(ServerPlayer player) {
        return 90.0F;
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        this.orientacionInicialAplicada = false;
        for (ServerPlayer sp : participantes) {
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 300, 0, false, false, false));
        }
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (!this.orientacionInicialAplicada && !vivos.isEmpty()) {
            this.orientacionInicialAplicada = true;
            for (ServerPlayer sp : vivos) {
                sp.setYRot(90.0F);
                sp.setYHeadRot(90.0F);
                sp.connection.teleport(new PositionMoveRotation(sp.position(), Vec3.ZERO, 90.0F, 4.0F), Set.of());
            }
        }
        mantenerDentroDeHoja(vivos);
        this.ticksAmbiente++;
        if (this.ticksAmbiente % 6 == 0) {
            emitirParticulasVelas(level);
        }
    }

    private void emitirParticulasVelas(ServerLevel level) {
        for (Vec3 pos : this.llamasVelas) {
            level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 2, 0.14D, 0.18D, 0.14D, 0.01D);
            level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y + 0.3D, pos.z, 1, 0.08D, 0.10D, 0.08D, 0.01D);
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        calcularCoordenadas(level, origen);
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.modoUnJugador = participantes.size() <= 1;
        this.ronda = 0;
        this.paginasSobrevividas = 0;
        this.ultimoPatronId = -1;
        this.patronesRecientes.clear();
        this.aplastadosEstaRonda.clear();
        this.posicionesAplastados.clear();
        this.ultimosSobrevivientesRonda.clear();
        this.ganadoresPendientes.clear();
        this.eliminacionesAplicadas = false;
        this.empateTotalRonda = false;
        this.derrotaUnJugador = false;
        this.ticksAmbiente = 0;
        this.pausaEliminacionActual = TICKS_PAUSA_ELIMINACION;

        for (ServerPlayer sp : participantes) {
            sp.getInventory().clearContent();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 300, 0, false, false, false));
        }

        MomentoLugoServerManager.enviarTituloGlobal(server, "§a§l¡A JUGAR!", "", 2, 12, 6);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BOOK_PAGE_TURN, SoundSource.MASTER, 0.9F, 1.05F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.65F, 1.2F, 0.03F)
        );
        MomentoLugoServerManager.broadcast(server, "§6[Paginas Mortales] §fObserva los huecos de la pagina gigante y colocate a salvo!");

        this.estado = EstadoInterno.RESPIRO_INICIAL;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_RESPIRO_INICIAL;
        this.patronActual = null;
        enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_PREPARACION, TICKS_RESPIRO_INICIAL * 50, false);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        mantenerDentroDeHoja(vivos);

        this.ticksAmbiente++;
        if (this.ticksAmbiente % 6 == 0) {
            emitirParticulasVelas(level);
        }
        if (this.ticksAmbiente % 40 == 0) {
            for (ServerPlayer sp : vivos) {
                sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 300, 0, false, false, false));
            }
        }

        this.ticksEnFase++;

        switch (this.estado) {
            case RESPIRO_INICIAL -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    iniciarSiguienteRonda(server, level);
                }
            }
            case TELEGRAPH -> tickTelegraph(server, level, vivos);
            case CAIDA -> tickCaida(server, level);
            case IMPACTO -> tickImpacto(server, level, vivos);
            case PASAR_HOJA -> tickPasarHoja(server, level);
            case CELEBRACION -> tickCelebracion(server, level);
        }
    }

    private void mantenerDentroDeHoja(List<ServerPlayer> vivos) {
        double minX = this.spineX + 1.25D;
        double maxX = this.spineX + this.pageSize + 0.75D;
        double minZ = this.centerZ - this.halfSpan + 0.25D;
        double maxZ = this.centerZ + this.halfSpan + 0.75D;
        for (ServerPlayer sp : vivos) {
            double x = sp.getX();
            double z = sp.getZ();
            double y = sp.getY();
            double cx = Mth.clamp(x, minX, maxX);
            double cz = Mth.clamp(z, minZ, maxZ);
            if (Math.abs(cx - x) > 0.01D || Math.abs(cz - z) > 0.01D || y < this.baseY + 0.5D || y > this.baseY + 8.0D) {
                double cy = (y < this.baseY + 0.5D || y > this.baseY + 8.0D) ? this.baseY + 1.0D : y;
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                sp.teleportTo((ServerLevel) sp.level(), cx, cy, cz, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
        }
    }

    private void iniciarSiguienteRonda(MinecraftServer server, ServerLevel level) {
        this.ronda++;
        this.aplastadosEstaRonda.clear();
        this.posicionesAplastados.clear();
        this.ultimosSobrevivientesRonda.clear();
        this.eliminacionesAplicadas = false;
        this.empateTotalRonda = false;
        this.derrotaUnJugador = false;
        this.pausaEliminacionActual = TICKS_PAUSA_ELIMINACION;

        if (this.modoUnJugador) {
            this.tierActual = Math.min(4, ((this.ronda - 1) / 2) + 1);
        } else {
            this.tierActual = this.ronda <= 2 ? 1 : (this.ronda <= 5 ? 2 : (this.ronda <= 8 ? 3 : 4));
        }

        if (this.patronesRecientes.size() >= 5) {
            this.patronesRecientes.clear();
        }
        this.patronActual = PaginasMortalesPatrones.elegirPatron(this.tierActual, this.pageSize, this.ultimoPatronId, this.patronesRecientes, this.random);
        this.ultimoPatronId = this.patronActual.id();
        this.patronesRecientes.add(this.patronActual.id());

        int bonusTicks = this.pageSize >= 15 ? 12 : (this.pageSize >= 13 ? 6 : 0);
        this.estado = EstadoInterno.TELEGRAPH;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = (switch (this.tierActual) {
            case 1 -> 76;
            case 2 -> 64;
            case 3 -> 52;
            default -> 42;
        }) + bonusTicks;

        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BOOK_PAGE_TURN, SoundSource.MASTER, 1.0F, 0.85F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.WIND_CHARGE_THROW, SoundSource.MASTER, 0.45F, 1.15F, 0.05F)
        );

        enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_TELEGRAPH, this.duracionFaseTicks * 50, false);
        actualizarHudYActionBar(server);
    }

    private void tickTelegraph(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        int restantes = this.duracionFaseTicks - this.ticksEnFase;
        if (restantes > 0 && restantes <= 16 && restantes % 4 == 0) {
            float pitch = 1.0F + (16 - restantes) * 0.045F;
            LugoJuiceHelper.sonidoCapasGlobal(
                    level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.65F, pitch, 0.02F)
            );
        }
        if (this.ticksEnFase % 10 == 0) {
            actualizarHudYActionBar(server);
        }
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            this.estado = EstadoInterno.CAIDA;
            this.ticksEnFase = 0;
            this.duracionFaseTicks = switch (this.tierActual) {
                case 1 -> 19;
                case 2 -> 16;
                case 3 -> 14;
                default -> 11;
            };
            LugoJuiceHelper.sonidoCapasGlobal(
                    level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.WIND_CHARGE_THROW, SoundSource.MASTER, 0.8F, 0.72F, 0.04F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.BOOK_PAGE_TURN, SoundSource.MASTER, 0.85F, 0.62F, 0.04F)
            );
            enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_CAIDA, this.duracionFaseTicks * 50, false);
            actualizarHudYActionBar(server);
        }
    }

    private void tickCaida(MinecraftServer server, ServerLevel level) {
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            ejecutarImpacto(server, level);
        }
    }

    private void ejecutarImpacto(MinecraftServer server, ServerLevel level) {
        this.estado = EstadoInterno.IMPACTO;
        this.ticksEnFase = 0;
        this.aplastadosEstaRonda.clear();
        this.posicionesAplastados.clear();
        this.ultimosSobrevivientesRonda.clear();
        this.eliminacionesAplicadas = false;

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        for (ServerPlayer sp : vivos) {
            this.ultimosSobrevivientesRonda.add(sp.getUUID());
            if (!estaEnHuecoSeguro(sp)) {
                this.aplastadosEstaRonda.add(sp.getUUID());
                this.posicionesAplastados.put(sp.getUUID(), new Vec3(sp.getX(), this.pageY, sp.getZ()));
            }
        }

        if (!this.aplastadosEstaRonda.isEmpty()) {
            this.pausaEliminacionActual = TICKS_PAUSA_APLASTADO;
            this.duracionFaseTicks = TICKS_IMPACTO_CON_APLASTADO;
        } else {
            this.pausaEliminacionActual = TICKS_PAUSA_ELIMINACION;
            this.duracionFaseTicks = TICKS_IMPACTO;
        }

        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.ANVIL_LAND, SoundSource.MASTER, 0.72F, 0.58F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.45F, 0.82F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.BOOK_PAGE_TURN, SoundSource.MASTER, 1.0F, 0.52F, 0.03F)
        );
        LugoJuiceHelper.ondaSuelo(level, this.spineX + 1.0D + this.pageSize * 0.5D, this.pageY + 0.08D, this.pageCenterZ, 2.0F, this.pageSize - 0.5F, 450, 0xF5E3B3);

        for (int i = 0; i < this.pageSize; i++) {
            double rx = this.spineX + 1.5D + i;
            level.sendParticles(ParticleTypes.CLOUD, rx, this.pageY + 0.16D, this.centerZ - this.halfSpan - 0.2D, 0, 0.0D, 0.04D, -0.34D, 0.9D);
            level.sendParticles(ParticleTypes.CLOUD, rx, this.pageY + 0.16D, this.centerZ + this.halfSpan + 1.2D, 0, 0.0D, 0.04D, 0.34D, 0.9D);
            double rz = this.centerZ - this.halfSpan + 0.5D + i;
            level.sendParticles(ParticleTypes.CLOUD, this.spineX + this.pageSize + 1.2D, this.pageY + 0.16D, rz, 0, 0.34D, 0.04D, 0.0D, 0.9D);
        }

        for (ServerPlayer sp : vivos) {
            if (this.aplastadosEstaRonda.contains(sp.getUUID())) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                LugoJuiceHelper.sonidoPosicionalCapas(
                        level,
                        sp.getX(),
                        this.pageY,
                        sp.getZ(),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.SLIME_SQUISH, SoundSource.MASTER, 1.0F, 0.75F, 0.04F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.SLIME_BLOCK_FALL, SoundSource.MASTER, 0.9F, 0.65F, 0.04F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.MASTER, 0.85F, 0.55F, 0.03F)
                );
                level.sendParticles(ParticleTypes.LAVA, sp.getX(), sp.getY() + 0.4D, sp.getZ(), 10, 0.3D, 0.2D, 0.3D, 0.05D);
                level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 0.5D, sp.getZ(), 12, 0.35D, 0.25D, 0.35D, 0.12D);
                level.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 0.2D, sp.getZ(), 8, 0.35D, 0.1D, 0.35D, 0.04D);
                MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " fue aplastado por la Pagina #" + this.ronda + "!");
            } else {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 10, 0.35D, 0.35D, 0.35D, 0.05D);
                LugoJuiceHelper.sonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, 0.72F, 1.25F);
            }
        }

        if (!this.modoUnJugador && !this.ultimosSobrevivientesRonda.isEmpty()
                && this.aplastadosEstaRonda.size() >= this.ultimosSobrevivientesRonda.size()) {
            this.empateTotalRonda = true;
        }
        if (this.modoUnJugador && !this.aplastadosEstaRonda.isEmpty()) {
            this.derrotaUnJugador = true;
        }

        enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_IMPACTO, this.duracionFaseTicks * 50, false);
        actualizarHudYActionBar(server);
    }

    private void tickImpacto(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        if (!this.eliminacionesAplicadas && !this.posicionesAplastados.isEmpty()) {
            for (Map.Entry<UUID, Vec3> entry : this.posicionesAplastados.entrySet()) {
                ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
                if (sp == null) {
                    continue;
                }
                Vec3 pos = entry.getValue();
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                if (sp.position().distanceToSqr(pos.x, this.pageY, pos.z) > 0.0004D) {
                    sp.teleportTo(level, pos.x, this.pageY, pos.z, Set.of(), sp.getYRot(), sp.getXRot(), false);
                }
            }
        }

        if (!this.eliminacionesAplicadas && this.ticksEnFase >= this.pausaEliminacionActual) {
            this.eliminacionesAplicadas = true;

            if (!this.posicionesAplastados.isEmpty()) {
                for (Vec3 pos : this.posicionesAplastados.values()) {
                    level.sendParticles(ParticleTypes.POOF, pos.x, this.pageY + 0.45D, pos.z, 10, 0.28D, 0.25D, 0.28D, 0.06D);
                    level.sendParticles(ParticleTypes.CLOUD, pos.x, this.pageY + 0.45D, pos.z, 5, 0.25D, 0.15D, 0.25D, 0.03D);
                    LugoJuiceHelper.sonidoPosicionalCapas(
                            level,
                            pos.x,
                            this.pageY + 0.45D,
                            pos.z,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.CHICKEN_EGG, SoundSource.MASTER, 0.95F, 1.65F, 0.04F),
                            new LugoJuiceHelper.CapaSonido(SoundEvents.ITEM_PICKUP, SoundSource.MASTER, 0.7F, 1.8F, 0.04F)
                    );
                }
            }

            if (this.empateTotalRonda) {
                this.ganadoresPendientes.clear();
                this.ganadoresPendientes.addAll(this.ultimosSobrevivientesRonda);
                MomentoLugoServerManager.broadcast(server, "§e[Paginas Mortales] Todos cayeron en la misma pagina! Victoria conjunta de los ultimos sobrevivientes.");
                iniciarCelebracion(server, level);
                return;
            }

            if (this.derrotaUnJugador) {
                for (UUID id : this.aplastadosEstaRonda) {
                    ServerPlayer sp = server.getPlayerList().getPlayer(id);
                    if (sp != null) {
                        sp.setDeltaMovement(Vec3.ZERO);
                        sp.removeAllEffects();
                        sp.resetFallDistance();
                    }
                }
                MomentoLugoServerManager.broadcast(server, "§e[Paginas Mortales] Sobreviviste a §6" + this.paginasSobrevividas + " §epaginas!");
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }

            if (!this.aplastadosEstaRonda.isEmpty()) {
                for (UUID id : new ArrayList<>(this.aplastadosEstaRonda)) {
                    ServerPlayer sp = server.getPlayerList().getPlayer(id);
                    if (sp != null) {
                        MomentoLugoServerManager.eliminarParticipante(server, sp, "aplastado por la Pagina #" + this.ronda);
                    }
                }
            }

            List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
            if (!this.modoUnJugador && restantes.size() <= this.cupoGanadores) {
                this.paginasSobrevividas++;
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : restantes) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                iniciarCelebracion(server, level);
                return;
            }
        }

        if (this.ticksEnFase >= this.duracionFaseTicks) {
            this.paginasSobrevividas++;
            if (this.modoUnJugador && this.paginasSobrevividas >= META_UN_JUGADOR) {
                this.ganadoresPendientes.clear();
                for (ServerPlayer sp : vivos) {
                    this.ganadoresPendientes.add(sp.getUUID());
                }
                iniciarCelebracion(server, level);
                return;
            }
            this.estado = EstadoInterno.PASAR_HOJA;
            this.ticksEnFase = 0;
            this.duracionFaseTicks = TICKS_PASAR_HOJA;
            enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_PASAR_HOJA, TICKS_PASAR_HOJA * 50, false);
        }
    }

    private void tickPasarHoja(MinecraftServer server, ServerLevel level) {
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            iniciarSiguienteRonda(server, level);
        }
    }

    private void iniciarCelebracion(MinecraftServer server, ServerLevel level) {
        this.estado = EstadoInterno.CELEBRACION;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_CELEBRACION;
        LugoJuiceHelper.efectoVictoria(level, this.spineX + 1.0D + this.pageSize * 0.5D, this.pageY + 0.5D, this.pageCenterZ);
        enviarSyncTodos(server, level, PaginasMortalesSyncPayload.FASE_CELEBRACION, TICKS_CELEBRACION * 50, true);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        if (this.ticksEnFase % 14 == 0) {
            double fx = this.spineX + 2.0D + this.random.nextDouble() * (this.pageSize - 2.0D);
            double fz = this.centerZ - (this.halfSpan - 1.0D) + this.random.nextDouble() * (this.pageSize - 2.0D);
            level.sendParticles(ParticleTypes.FIREWORK, fx, this.pageY + 2.5D, fz, 10, 0.3D, 0.3D, 0.3D, 0.12D);
        }
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            if (!this.ganadoresPendientes.isEmpty()) {
                MomentoLugoServerManager.finalizarConGanadores(server, this.ganadoresPendientes, !this.empateTotalRonda);
            } else {
                MomentoLugoServerManager.finalizarSinGanadores(server);
            }
        }
    }

    private boolean estaEnHuecoSeguro(ServerPlayer sp) {
        if (this.patronActual == null) {
            return true;
        }
        double px = sp.getX();
        double pz = sp.getZ();
        int gx = (int) Math.floor(px) - (this.spineX + 1);
        int gz = (int) Math.floor(pz) - (this.centerZ - this.halfSpan);
        long m0 = this.patronActual.mask0();
        long m1 = this.patronActual.mask1();
        long m2 = this.patronActual.mask2();
        long m3 = this.patronActual.mask3();
        if (PaginasMortalesPatrones.esHueco(m0, m1, m2, m3, this.pageSize, gx, gz)) {
            return true;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int hx = gx + dx;
                int hz = gz + dz;
                if (PaginasMortalesPatrones.esHueco(m0, m1, m2, m3, this.pageSize, hx, hz)) {
                    double minX = this.spineX + 1.0D + hx;
                    double maxX = minX + 1.0D;
                    double minZ = this.centerZ - (double) this.halfSpan + hz;
                    double maxZ = minZ + 1.0D;
                    double distX = Math.max(0.0D, Math.max(minX - px, px - maxX));
                    double distZ = Math.max(0.0D, Math.max(minZ - pz, pz - maxZ));
                    if (Math.hypot(distX, distZ) <= MARGEN_HUECO) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void actualizarHudYActionBar(MinecraftServer server) {
        int vivos = MomentoLugoServerManager.getParticipantesVivos(server).size();
        int seg = Math.max(0, (this.duracionFaseTicks - this.ticksEnFase + 19) / 20);
        String subtitulo = this.modoUnJugador
                ? "Pagina " + this.ronda + "/" + META_UN_JUGADOR + " | Tier " + this.tierActual
                : "Pagina #" + this.ronda + " | Tier " + this.tierActual + " | Vivos: " + vivos;
        MomentoLugoServerManager.enviarHudPersonalizado(server, subtitulo, seg, Math.max(1, this.duracionFaseTicks / 20), 0xE6B422);

        String actionBar = this.ronda == 1
                ? "§eBusca un hueco en la pagina que se levanta!"
                : "§6Pagina #" + this.ronda + " §8| §fVivos: §a" + vivos;
        MomentoLugoServerManager.enviarActionBarGlobal(server, actionBar);
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level, int fase, int duracionMs, boolean enfocarCamara) {
        String dimId = level.dimension().identifier().toString();
        long m0 = this.patronActual != null ? this.patronActual.mask0() : 0L;
        long m1 = this.patronActual != null ? this.patronActual.mask1() : 0L;
        long m2 = this.patronActual != null ? this.patronActual.mask2() : 0L;
        long m3 = this.patronActual != null ? this.patronActual.mask3() : 0L;
        boolean guia = this.ronda == 1;
        List<PaginasMortalesSyncPayload.Aplastado> aplastadosPayload = List.of();
        if (fase == PaginasMortalesSyncPayload.FASE_IMPACTO && !this.posicionesAplastados.isEmpty()) {
            List<PaginasMortalesSyncPayload.Aplastado> tmp = new ArrayList<>(Math.min(20, this.posicionesAplastados.size()));
            for (Map.Entry<UUID, Vec3> entry : this.posicionesAplastados.entrySet()) {
                if (tmp.size() >= 20) {
                    break;
                }
                Vec3 pos = entry.getValue();
                tmp.add(new PaginasMortalesSyncPayload.Aplastado(entry.getKey(), pos.x, pos.z));
            }
            aplastadosPayload = tmp;
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.estaEnMomentoLugo(sp.getUUID())) {
                continue;
            }
            boolean aplastado = this.aplastadosEstaRonda.contains(sp.getUUID());
            ServerPlayNetworking.send(sp, new PaginasMortalesSyncPayload(
                    true,
                    dimId,
                    this.spineX,
                    this.pageY,
                    this.pageCenterZ,
                    this.pageSize,
                    fase,
                    duracionMs,
                    this.ronda,
                    this.tierActual,
                    this.paginasSobrevividas,
                    m0,
                    m1,
                    m2,
                    m3,
                    guia,
                    aplastado,
                    enfocarCamara,
                    aplastadosPayload
            ));
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        player.setDeltaMovement(Vec3.ZERO);
        player.removeAllEffects();
        player.resetFallDistance();
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.posicionesAplastados.clear();
        PaginasMortalesSyncPayload off = PaginasMortalesSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.setDeltaMovement(Vec3.ZERO);
            sp.removeAllEffects();
            sp.resetFallDistance();
            ServerPlayNetworking.send(sp, off);
        }
    }
}
