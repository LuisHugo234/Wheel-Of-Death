package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AscensoLavaMinijuego implements MinijuegoLugo {

    private static final int ALTURA_CIMA = 45;
    private static final int TICKS_ESPERA_LAVA = 80;
    private static final int DURACION_TOTAL_TICKS = 1900;

    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Set<BlockPos> bloquesPisables = new HashSet<>();
    private final Set<BlockPos> bloquesCima = new HashSet<>();
    private final List<UUID> llegados = new ArrayList<>();
    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int ticksTranscurridos = 0;
    private int lavaRelativaY = -2;
    private int lavaCooldown = TICKS_ESPERA_LAVA;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.ASCENSO_LAVA;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double y = origen.getY() + 1.0D;
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, origen.getZ() + 0.5D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = 3.2D;
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, y, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    private void colocarPisable(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos imm = pos.immutable();
        this.bloquesPisables.add(imm);
        colocarBloque(level, imm, state);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        this.bloquesPisables.clear();
        this.bloquesCima.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 11; z++) {
                boolean esMuro = Math.abs(x) == 11 || Math.abs(z) == 11;
                if (esMuro) {
                    boolean esColumna = (Math.abs(x) == 11 && Math.abs(z) == 11) || (x == 0 || z == 0);
                    for (int dy = -2; dy <= 52; dy++) {
                        boolean esAnillo = (dy >= 0 && dy % 6 == 0);
                        boolean esLuz = esColumna && esAnillo;
                        Block b;
                        if (dy == 52) {
                            b = Blocks.BARRIER;
                        } else if (esLuz) {
                            b = Blocks.SEA_LANTERN;
                        } else if (esColumna) {
                            b = Blocks.POLISHED_DEEPSLATE;
                        } else if (esAnillo) {
                            b = Blocks.DEEPSLATE_BRICKS;
                        } else {
                            b = Blocks.STAINED_GLASS.gray();
                        }
                        colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + z), b.defaultBlockState());
                    }
                } else {
                    colocarBloque(level, new BlockPos(ox + x, oy + 52, oz + z), Blocks.BARRIER.defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + x, oy - 3, oz + z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + x, oy - 2, oz + z), Blocks.LAVA.defaultBlockState());
                }
            }
        }

        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                boolean centro = Math.abs(x) <= 1 && Math.abs(z) <= 1;
                colocarBloque(level, new BlockPos(ox + x, oy, oz + z),
                        (centro ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState());
            }
        }

        setBarreraSalida(level, origen, false);
        construirDosEspirales(level, ox, oy, oz);
        construirPlataformaCima(level, ox, oy, oz);
        despejarCabezaPlataformas(level, oy);
    }

    private void setBarreraSalida(ServerLevel level, BlockPos origen, boolean abrir) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                if (Math.abs(x) != 6 && Math.abs(z) != 6) {
                    continue;
                }
                for (int dy = 1; dy <= 3; dy++) {
                    Block b = abrir ? Blocks.AIR : (dy == 3 ? Blocks.IRON_BARS : Blocks.STAINED_GLASS.red());
                    colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + z), b.defaultBlockState());
                }
            }
        }
    }

    private void construirDosEspirales(ServerLevel level, int ox, int oy, int oz) {
        int[][] rutaBase = new int[][] {
                { -1, -9 }, { 2, -9 }, { 5, -9 }, { 7, -7 }, { 8, -4 },
                { 8, -1 }, { 8, 2 }, { 7, 5 }, { 5, 7 }, { 2, 8 },
                { -1, 8 }, { -4, 8 }, { -7, 7 }, { -9, 5 }, { -9, 2 },
                { -9, -1 }, { -9, -4 }, { -8, -7 }, { -6, -9 }, { -3, -9 }
        };

        for (int z = -7; z <= -7; z++) {
            colocarPisable(level, new BlockPos(ox - 1, oy + 1, oz + z), Blocks.SMOOTH_QUARTZ.defaultBlockState());
            colocarPisable(level, new BlockPos(ox, oy + 1, oz + z), Blocks.CONCRETE.cyan().defaultBlockState());
        }
        colocarPisable(level, new BlockPos(ox - 1, oy + 1, oz + 7), Blocks.POLISHED_ANDESITE.defaultBlockState());
        colocarPisable(level, new BlockPos(ox, oy + 1, oz + 7), Blocks.CONCRETE.orange().defaultBlockState());

        for (int y = 1; y <= 44; y++) {
            int paso = (y - 1) % rutaBase.length;
            boolean descanso = (y % 9 == 0);

            for (int r = 0; r < 2; r++) {
                int idx = (paso + r * 10) % rutaBase.length;
                int nextIdx = (idx + 1) % rutaBase.length;
                int rx = rutaBase[idx][0];
                int rz = rutaBase[idx][1];
                int nx = rutaBase[nextIdx][0];
                int nz = rutaBase[nextIdx][1];

                Block baseMat = (r == 0) ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_ANDESITE;
                Block bordeDescanso = (r == 0) ? Blocks.CONCRETE.lightBlue() : Blocks.GOLD_BLOCK;
                Block indicador = (r == 0)
                        ? (descanso ? Blocks.SEA_LANTERN : Blocks.CONCRETE.cyan())
                        : (descanso ? Blocks.SHROOMLIGHT : Blocks.CONCRETE.orange());

                if (descanso) {
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            int px = Math.clamp(rx + dx, -10, 10);
                            int pz = Math.clamp(rz + dz, -10, 10);
                            boolean esCentro = (dx == 0 && dz == 0);
                            Block b = esCentro ? indicador : bordeDescanso;
                            colocarPisable(level, new BlockPos(ox + px, oy + y, oz + pz), b.defaultBlockState());
                        }
                    }
                } else {
                    int indDx = nx > rx ? 1 : 0;
                    int indDz = nz > rz ? 1 : 0;
                    for (int dx = 0; dx <= 1; dx++) {
                        for (int dz = 0; dz <= 1; dz++) {
                            int px = Math.clamp(rx + dx, -10, 10);
                            int pz = Math.clamp(rz + dz, -10, 10);
                            boolean esInd = (dx == indDx && dz == indDz);
                            colocarPisable(level, new BlockPos(ox + px, oy + y, oz + pz), (esInd ? indicador : baseMat).defaultBlockState());
                        }
                    }
                }
            }

            if (y == 12 || y == 24 || y == 36) {
                for (int i = -7; i <= 7; i++) {
                    for (int w = -1; w <= 0; w++) {
                        colocarPisable(level, new BlockPos(ox + i, oy + y, oz + w), Blocks.DEEPSLATE_TILES.defaultBlockState());
                        colocarPisable(level, new BlockPos(ox + w, oy + y, oz + i), Blocks.DEEPSLATE_TILES.defaultBlockState());
                    }
                }
            }
        }

        int idx1 = (43) % rutaBase.length;
        int idx2 = (43 + 10) % rutaBase.length;
        conectarHaciaCima(level, ox, oy + 44, oz, rutaBase[idx1][0], rutaBase[idx1][1], Blocks.SMOOTH_QUARTZ);
        conectarHaciaCima(level, ox, oy + 44, oz, rutaBase[idx2][0], rutaBase[idx2][1], Blocks.POLISHED_ANDESITE);
    }

    private void conectarHaciaCima(ServerLevel level, int ox, int wy, int oz, int sx, int sz, Block mat) {
        int cx = sx;
        int cz = sz;
        for (int step = 0; step < 8; step++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    colocarPisable(level, new BlockPos(ox + cx + dx, wy, oz + cz + dz), mat.defaultBlockState());
                }
            }
            if (Math.abs(cx) <= 3 && Math.abs(cz) <= 3) {
                break;
            }
            if (Math.abs(cx) > 3) {
                cx += cx > 0 ? -1 : 1;
            }
            if (Math.abs(cz) > 3) {
                cz += cz > 0 ? -1 : 1;
            }
        }
    }

    private void construirPlataformaCima(ServerLevel level, int ox, int oy, int oz) {
        int cy = oy + ALTURA_CIMA;
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                boolean borde = Math.abs(x) == 3 || Math.abs(z) == 3;
                boolean luz = Math.abs(x) == 2 && Math.abs(z) == 2;
                Block b = luz ? Blocks.SEA_LANTERN : (borde ? Blocks.GOLD_BLOCK : Blocks.EMERALD_BLOCK);
                BlockPos pos = new BlockPos(ox + x, cy, oz + z).immutable();
                this.bloquesCima.add(pos);
                colocarBloque(level, pos, b.defaultBlockState());
            }
        }
    }

    private void despejarCabezaPlataformas(ServerLevel level, int oy) {
        for (BlockPos pos : this.bloquesPisables) {
            for (int dy = 1; dy <= 3; dy++) {
                BlockPos above = pos.above(dy);
                if (above.getY() >= oy + 52) {
                    continue;
                }
                if (this.bloquesCima.contains(above)) {
                    continue;
                }
                if (!level.getBlockState(above).isAir()) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                    this.bloquesPisables.remove(above);
                }
            }
        }
    }

    private void subirCapaLava(ServerLevel level, BlockPos origen, int relY) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int wy = oy + relY;
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                BlockPos pos = new BlockPos(ox + x, wy, oz + z);
                colocarBloque(level, pos, Blocks.LAVA.defaultBlockState());
            }
        }
        level.sendParticles(ParticleTypes.LAVA, ox + 0.5D, wy + 1.0D, oz + 0.5D, 18, 5.5D, 0.2D, 5.5D, 0.02D);
        MomentoLugoServerManager.reproducirSonidoGlobal(level.getServer(), SoundEvents.LAVA_POP, 0.75F, 0.9F);
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        this.bloquesConstruidos.clear();
        this.bloquesPisables.clear();
        this.bloquesCima.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -13; x <= 13; x++) {
            for (int z = -13; z <= 13; z++) {
                for (int dy = -4; dy <= 54; dy++) {
                    BlockPos pos = new BlockPos(ox + x, oy + dy, oz + z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.inicialJugadores = Math.max(1, participantes.size());
        this.ticksTranscurridos = 0;
        this.lavaRelativaY = -2;
        this.lavaCooldown = TICKS_ESPERA_LAVA;
        this.llegados.clear();
        setBarreraSalida(level, origen, true);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PISTON_CONTRACT, 0.85F, 1.0F);
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§l¡SUBE ANTES QUE LA LAVA!", 2, 24, 6);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            finalizarPorTiempoOEstado(server, vivos);
            return;
        }

        this.ticksTranscurridos++;
        int oy = origen.getY();

        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            if (!this.llegados.contains(uuid)
                    && sp.getY() >= oy + ALTURA_CIMA
                    && Math.abs(sp.getX() - (origen.getX() + 0.5D)) <= 3.8D
                    && Math.abs(sp.getZ() - (origen.getZ() + 0.5D)) <= 3.8D) {
                this.llegados.add(uuid);
                MomentoLugoServerManager.broadcast(server, "§a[Momento Lugo] §e" + sp.getScoreboardName()
                        + " §aalcanzó la cima (#" + this.llegados.size() + ")!");
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 0.85F, 1.2F);
                MomentoLugoServerManager.enviarTitulo(sp, "§6§l¡CIMA!", "§7Puesto #" + this.llegados.size(), 2, 24, 6);
            }
        }

        if (this.llegados.size() >= this.cupoGanadores) {
            MomentoLugoServerManager.finalizarConGanadores(server, this.llegados);
            return;
        }

        boolean hayEscaladores = false;
        for (ServerPlayer sp : vivos) {
            if (!this.llegados.contains(sp.getUUID())) {
                hayEscaladores = true;
                break;
            }
        }
        if (!hayEscaladores) {
            finalizarPorTiempoOEstado(server, vivos);
            return;
        }

        this.lavaCooldown--;
        if (this.lavaCooldown <= 0 && this.lavaRelativaY < ALTURA_CIMA - 1) {
            this.lavaRelativaY++;
            subirCapaLava(level, origen, this.lavaRelativaY);
            this.lavaCooldown = this.lavaRelativaY >= 22 ? 20 : 32;
        }

        double lavaSurface = oy + this.lavaRelativaY + 0.85D;
        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (this.llegados.contains(sp.getUUID())) {
                continue;
            }
            if (sp.getY() <= lavaSurface || sp.isInLava()) {
                sp.clearFire();
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó en la lava en Ascenso de Lava");
            }
        }

        vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            finalizarPorTiempoOEstado(server, vivos);
            return;
        }

        if (this.ticksTranscurridos >= DURACION_TOTAL_TICKS) {
            finalizarPorTiempoOEstado(server, vivos);
            return;
        }

        int remSeg = Math.max(0, (DURACION_TOTAL_TICKS - this.ticksTranscurridos + 19) / 20);
        String clock = String.format("%02d:%02d", remSeg / 60, remSeg % 60);
        int lavaM = Math.max(0, this.lavaRelativaY);
        for (ServerPlayer sp : vivos) {
            int altM = Math.clamp((int) Math.floor(sp.getY() - (oy + 1.0D)), 0, ALTURA_CIMA);
            sp.sendOverlayMessage(Component.literal("§6Ascenso de Lava §8| §eAltura: §f" + altM + "/" + ALTURA_CIMA
                    + "m §8| §cLava: §f" + lavaM + "m §8| §7Tiempo: " + clock));
        }
    }

    private void finalizarPorTiempoOEstado(MinecraftServer server, List<ServerPlayer> vivos) {
        if (this.inicialJugadores <= 2) {
            if (this.llegados.isEmpty()) {
                MomentoLugoServerManager.finalizarSinGanadores(server);
            } else {
                MomentoLugoServerManager.finalizarConGanadores(server, this.llegados);
            }
            return;
        }
        List<UUID> ordenFinal = new ArrayList<>(this.llegados);
        List<ServerPlayer> restantes = new ArrayList<>();
        for (ServerPlayer sp : vivos) {
            if (!this.llegados.contains(sp.getUUID())) {
                restantes.add(sp);
            }
        }
        restantes.sort(Comparator.comparingDouble((ServerPlayer sp) -> sp.getY()).reversed());
        for (ServerPlayer sp : restantes) {
            ordenFinal.add(sp.getUUID());
        }
        if (ordenFinal.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
        } else {
            MomentoLugoServerManager.finalizarConGanadores(server, ordenFinal);
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
    }
}
