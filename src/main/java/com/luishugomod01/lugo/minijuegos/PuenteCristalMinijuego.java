package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PuenteCristalMinijuego implements MinijuegoLugo {

    private static final int TOTAL_FILAS = 14;
    private static final int Z_META = 58;
    private static final int DURACION_TOTAL_TICKS = 1800;

    private final RandomSource random = RandomSource.create();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final boolean[] ladoDerechoSolido = new boolean[TOTAL_FILAS];
    private final boolean[] panelRevelado = new boolean[TOTAL_FILAS];
    private final boolean[] panelRoto = new boolean[TOTAL_FILAS];
    private final List<UUID> llegados = new ArrayList<>();
    private final Map<UUID, Integer> progresoJugador = new HashMap<>();

    private int cupoGanadores = 1;
    private int tiempoRestante = DURACION_TOTAL_TICKS;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.PUENTE_CRISTAL;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double x;
        if (totalJugadores <= 1) {
            x = origen.getX() + 0.5D;
        } else {
            double frac = (double) indiceJugador / (double) (totalJugadores - 1);
            x = (origen.getX() - 4.0D) + frac * 8.0D;
        }
        return new Vec3(x, origen.getY() + 1.0D, origen.getZ() - 2.5D);
    }

    @Override
    public float getSpawnYawInicial() {
        return 0.0F;
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (int z = -5; z <= 0; z++) {
            for (int x = -5; x <= 5; x++) {
                boolean borde = z == -5;
                colocarBloque(level, new BlockPos(ox + x, oy, oz + z),
                        (borde ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState());
                colocarBloque(level, new BlockPos(ox + x, oy + 7, oz + z), Blocks.BARRIER.defaultBlockState());
            }
        }
        for (int x = -6; x <= 6; x++) {
            for (int dy = -2; dy <= 6; dy++) {
                Block b = (dy == 6 || Math.abs(x) == 6) ? Blocks.POLISHED_DEEPSLATE : Blocks.STAINED_GLASS.gray();
                colocarBloque(level, new BlockPos(ox + x, oy + dy, oz - 6), b.defaultBlockState());
            }
            colocarBloque(level, new BlockPos(ox + x, oy + 7, oz - 6), Blocks.BARRIER.defaultBlockState());
        }

        for (int z = -5; z <= Z_META + 7; z++) {
            for (int dy = -6; dy <= 6; dy++) {
                Block b = (dy == 6) ? Blocks.POLISHED_DEEPSLATE : Blocks.STAINED_GLASS.gray();
                colocarBloque(level, new BlockPos(ox - 6, oy + dy, oz + z), b.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + 6, oy + dy, oz + z), b.defaultBlockState());
            }
            colocarBloque(level, new BlockPos(ox - 6, oy + 7, oz + z), Blocks.BARRIER.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + 6, oy + 7, oz + z), Blocks.BARRIER.defaultBlockState());
        }

        for (int z = 1; z <= 57; z++) {
            for (int x = -5; x <= 5; x++) {
                colocarBloque(level, new BlockPos(ox + x, oy + 7, oz + z), Blocks.BARRIER.defaultBlockState());
            }
        }

        for (int i = 0; i < TOTAL_FILAS; i++) {
            this.ladoDerechoSolido[i] = this.random.nextBoolean();
            this.panelRevelado[i] = false;
            this.panelRoto[i] = false;
            int zInicio = oz + 2 + i * 4;
            pintarPanel(level, ox, oy, zInicio, false, Blocks.STAINED_GLASS.lightBlue());
            pintarPanel(level, ox, oy, zInicio, true, Blocks.STAINED_GLASS.lightBlue());

            if (i % 2 == 0) {
                int zArco = zInicio + 1;
                for (int x = -6; x <= 6; x++) {
                    boolean luz = Math.abs(x) == 3 || x == 0;
                    colocarBloque(level, new BlockPos(ox + x, oy + 6, zArco),
                            (luz ? Blocks.SEA_LANTERN : Blocks.POLISHED_DEEPSLATE).defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + x, oy + 7, zArco), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                }
            }
        }

        for (int z = Z_META; z <= Z_META + 7; z++) {
            for (int x = -5; x <= 5; x++) {
                Block b;
                if (z == Z_META) {
                    b = ((x + z) & 1) == 0 ? Blocks.CONCRETE.white() : Blocks.CONCRETE.black();
                } else {
                    b = Blocks.EMERALD_BLOCK;
                }
                colocarBloque(level, new BlockPos(ox + x, oy, oz + z), b.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + x, oy + 7, oz + z), Blocks.BARRIER.defaultBlockState());
            }
        }
        for (int x = -6; x <= 6; x++) {
            for (int dy = -2; dy <= 6; dy++) {
                Block b = (dy == 6 || Math.abs(x) == 6) ? Blocks.POLISHED_DEEPSLATE : Blocks.STAINED_GLASS.gray();
                colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + Z_META + 8), b.defaultBlockState());
            }
            colocarBloque(level, new BlockPos(ox + x, oy + 7, oz + Z_META + 8), Blocks.BARRIER.defaultBlockState());
        }

        for (int dy = 1; dy <= 5; dy++) {
            colocarBloque(level, new BlockPos(ox - 6, oy + dy, oz + Z_META), Blocks.GOLD_BLOCK.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + 6, oy + dy, oz + Z_META), Blocks.GOLD_BLOCK.defaultBlockState());
        }
        for (int x = -5; x <= 5; x++) {
            Block b = Math.abs(x) == 2 ? Blocks.SEA_LANTERN : Blocks.GOLD_BLOCK;
            colocarBloque(level, new BlockPos(ox + x, oy + 5, oz + Z_META), b.defaultBlockState());
        }

        setPuertaSalida(level, origen, false);
    }

    private void pintarPanel(ServerLevel level, int ox, int oy, int zInicio, boolean derecho, Block glass) {
        int xStart = derecho ? (ox + 2) : (ox - 4);
        int xEnd = derecho ? (ox + 4) : (ox - 2);
        for (int x = xStart; x <= xEnd; x++) {
            for (int z = zInicio; z <= zInicio + 2; z++) {
                colocarBloque(level, new BlockPos(x, oy, z), glass.defaultBlockState());
            }
        }
    }

    private void setPuertaSalida(ServerLevel level, BlockPos origen, boolean abrir) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -5; x <= 5; x++) {
            for (int dy = 1; dy <= 3; dy++) {
                Block b = abrir ? Blocks.AIR : (dy == 3 ? Blocks.IRON_BARS : Blocks.STAINED_GLASS.red());
                colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + 1), b.defaultBlockState());
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        this.bloquesConstruidos.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -8; x <= 8; x++) {
            for (int z = -7; z <= Z_META + 10; z++) {
                for (int dy = -7; dy <= 8; dy++) {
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
        this.tiempoRestante = DURACION_TOTAL_TICKS;
        this.llegados.clear();
        this.progresoJugador.clear();
        for (ServerPlayer sp : participantes) {
            this.progresoJugador.put(sp.getUUID(), 0);
        }
        setPuertaSalida(level, origen, true);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PISTON_CONTRACT, 0.85F, 1.0F);
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§b§l¡CRUZA EL PUENTE!", 2, 16, 6);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            finalizarPorEstadoActual(server);
            return;
        }

        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            if (this.llegados.contains(uuid)) {
                continue;
            }
            if (sp.getZ() >= oz + Z_META) {
                this.llegados.add(uuid);
                this.progresoJugador.put(uuid, TOTAL_FILAS);
                MomentoLugoServerManager.broadcast(server, "§a[Momento Lugo] §e" + sp.getScoreboardName()
                        + " §acruzó el Puente de Cristal (#" + this.llegados.size() + ")!");
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 0.85F, 1.2F);
                MomentoLugoServerManager.enviarTitulo(sp, "§a§l¡META!", "§7Puesto #" + this.llegados.size(), 2, 24, 6);
                continue;
            }
            if (Math.abs(sp.getY() - (oy + 1.0D)) <= 0.35D) {
                verificarPisadaCristal(level, sp, ox, oy, oz);
            }
        }

        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (!this.llegados.contains(sp.getUUID()) && sp.getY() < oy - 6.0D) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío en Puente de Cristal");
            }
        }

        if (this.llegados.size() >= this.cupoGanadores) {
            MomentoLugoServerManager.finalizarConGanadores(server, this.llegados, false);
            return;
        }

        vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        boolean hayCorredores = false;
        for (ServerPlayer sp : vivos) {
            if (!this.llegados.contains(sp.getUUID())) {
                hayCorredores = true;
                break;
            }
        }
        if (!hayCorredores) {
            finalizarPorEstadoActual(server);
            return;
        }

        this.tiempoRestante--;
        if (this.tiempoRestante <= 0) {
            finalizarPorEstadoActual(server);
            return;
        }

        int remSeg = Math.max(0, (this.tiempoRestante + 19) / 20);
        String clock = String.format("%02d:%02d", remSeg / 60, remSeg % 60);
        for (ServerPlayer sp : vivos) {
            int fila = this.progresoJugador.getOrDefault(sp.getUUID(), 0);
            sp.sendOverlayMessage(Component.literal("§bPuente de Cristal §8| §eProgreso: §f" + fila + "/" + TOTAL_FILAS + " §8| §7Tiempo: " + clock));
        }
    }

    private void verificarPisadaCristal(ServerLevel level, ServerPlayer sp, int ox, int oy, int oz) {
        double px = sp.getX();
        double pz = sp.getZ();
        double[] offsets = new double[] { -0.28D, 0.0D, 0.28D };
        for (double dxOff : offsets) {
            for (double dzOff : offsets) {
                int bx = (int) Math.floor(px + dxOff);
                int bz = (int) Math.floor(pz + dzOff);
                int relZ = bz - (oz + 2);
                if (relZ < 0) {
                    continue;
                }
                int fila = relZ / 4;
                if (fila < 0 || fila >= TOTAL_FILAS || (relZ % 4) > 2) {
                    continue;
                }
                int relX = bx - ox;
                boolean esIzq = relX >= -4 && relX <= -2;
                boolean esDer = relX >= 2 && relX <= 4;
                if (!esIzq && !esDer) {
                    continue;
                }
                int zInicio = oz + 2 + fila * 4;
                boolean solidoDerecho = this.ladoDerechoSolido[fila];
                boolean pisoSolido = (esDer && solidoDerecho) || (esIzq && !solidoDerecho);
                if (!pisoSolido) {
                    if (!this.panelRoto[fila]) {
                        this.panelRoto[fila] = true;
                        pintarPanel(level, ox, oy, zInicio, esDer, Blocks.AIR);
                        double cx = esDer ? (ox + 3.0D) : (ox - 3.0D);
                        double cz = zInicio + 1.5D;
                        level.playSound(null, cx, oy + 0.5D, cz, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.9F);
                        level.sendParticles(
                                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STAINED_GLASS.lightBlue().defaultBlockState()),
                                cx, oy + 0.5D, cz, 22, 0.9D, 0.25D, 0.9D, 0.06D
                        );
                    }
                } else {
                    this.progresoJugador.merge(sp.getUUID(), fila + 1, Math::max);
                    if (!this.panelRevelado[fila]) {
                        this.panelRevelado[fila] = true;
                        pintarPanel(level, ox, oy, zInicio, esDer, Blocks.STAINED_GLASS.lime());
                        double cx = esDer ? (ox + 3.0D) : (ox - 3.0D);
                        level.playSound(null, cx, oy + 0.5D, zInicio + 1.5D, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.25F);
                    }
                }
            }
        }
    }

    private void finalizarPorEstadoActual(MinecraftServer server) {
        if (this.llegados.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
        } else {
            MomentoLugoServerManager.finalizarConGanadores(server, this.llegados, false);
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
    }
}
