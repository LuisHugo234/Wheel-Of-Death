package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class PisoColoresMinijuego implements MinijuegoLugo {

    private enum Fase {
        PAUSA,
        CARRERA,
        COLAPSO
    }

    private static final int RONDAS_BASE = 8;
    private static final int TICKS_PAUSA = 40;
    private static final int TICKS_COLAPSO = 55;

    private static final Block[] COLOR_BLOCKS = new Block[] {
            Blocks.CONCRETE.red(),
            Blocks.CONCRETE.blue(),
            Blocks.CONCRETE.lime(),
            Blocks.CONCRETE.yellow(),
            Blocks.CONCRETE.purple(),
            Blocks.CONCRETE.orange(),
            Blocks.CONCRETE.cyan(),
            Blocks.CONCRETE.pink()
    };

    private static final String[] COLOR_TITLES = new String[] {
            "§c§l¡ROJO!",
            "§9§l¡AZUL!",
            "§a§l¡VERDE!",
            "§e§l¡AMARILLO!",
            "§5§l¡MORADO!",
            "§6§l¡NARANJA!",
            "§3§l¡CIAN!",
            "§d§l¡ROSA!"
    };

    private static final String[] COLOR_NAMES = new String[] {
            "§c§lROJO",
            "§9§lAZUL",
            "§a§lVERDE",
            "§e§lAMARILLO",
            "§5§lMORADO",
            "§6§lNARANJA",
            "§3§lCIAN",
            "§d§lROSA"
    };

    private final RandomSource random = RandomSource.create();
    private final int[] tablero = new int[36];
    private final List<UUID> sobrevivientesInicioRonda = new ArrayList<>();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private Fase fase = Fase.CARRERA;
    private int faseTicks = 0;
    private int ronda = 1;
    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int colorObjetivo = 0;
    private int colorAnterior = -1;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.PISO_COLORES;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.0D, origen.getY() + 1.0D, origen.getZ() + 0.0D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = 3.5D;
        return new Vec3(origen.getX() + Math.cos(ang) * r, origen.getY() + 1.0D, origen.getZ() + Math.sin(ang) * r);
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

        int minX = ox - 12;
        int maxX = ox + 11;
        int minZ = oz - 12;
        int maxZ = oz + 11;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                colocarBloque(level, new BlockPos(x, oy + 6, z), Blocks.BARRIER.defaultBlockState());
            }
        }

        for (int lx = 0; lx < 24; lx++) {
            boolean col = (lx == 7 || lx == 8 || lx == 15 || lx == 16);
            colocarBloqueMuro(level, minX + lx, oy, minZ - 1, col);
            colocarBloqueMuro(level, minX + lx, oy, maxZ + 1, col);
        }
        for (int lz = 0; lz < 24; lz++) {
            boolean col = (lz == 7 || lz == 8 || lz == 15 || lz == 16);
            colocarBloqueMuro(level, minX - 1, oy, minZ + lz, col);
            colocarBloqueMuro(level, maxX + 1, oy, minZ + lz, col);
        }

        colocarBloqueMuro(level, minX - 1, oy, minZ - 1, true);
        colocarBloqueMuro(level, maxX + 1, oy, minZ - 1, true);
        colocarBloqueMuro(level, minX - 1, oy, maxZ + 1, true);
        colocarBloqueMuro(level, maxX + 1, oy, maxZ + 1, true);

        this.colorAnterior = -1;
        generarNuevoPatron(level, origen, 1, false);
    }

    private void colocarBloqueMuro(ServerLevel level, int x, int oy, int z, boolean esColumna) {
        colocarBloque(level, new BlockPos(x, oy, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        for (int dy = 1; dy <= 4; dy++) {
            Block b = esColumna ? Blocks.POLISHED_DEEPSLATE : Blocks.STAINED_GLASS.gray();
            colocarBloque(level, new BlockPos(x, oy + dy, z), b.defaultBlockState());
        }
        colocarBloque(level, new BlockPos(x, oy + 5, z), (esColumna ? Blocks.SEA_LANTERN : Blocks.DEEPSLATE_BRICKS).defaultBlockState());
        colocarBloque(level, new BlockPos(x, oy + 6, z), Blocks.BARRIER.defaultBlockState());
    }

    private void generarNuevoPatron(ServerLevel level, BlockPos origen, int rondaActual, boolean registrarComoColorRonda) {
        int siguiente = this.random.nextInt(COLOR_BLOCKS.length);
        if (siguiente == this.colorAnterior) {
            siguiente = (siguiente + 1 + this.random.nextInt(COLOR_BLOCKS.length - 1)) % COLOR_BLOCKS.length;
        }
        this.colorObjetivo = siguiente;
        if (registrarComoColorRonda) {
            this.colorAnterior = siguiente;
        }

        int minimoGarantizado = rondaActual <= 3 ? 5 : (rondaActual <= 6 ? 4 : (rondaActual <= 8 ? 3 : (rondaActual <= 11 ? 2 : 1)));

        List<Integer> indices = new ArrayList<>(36);
        for (int i = 0; i < 36; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices);

        for (int i = 0; i < 36; i++) {
            int tileIdx = indices.get(i);
            if (i < minimoGarantizado) {
                this.tablero[tileIdx] = this.colorObjetivo;
            } else {
                this.tablero[tileIdx] = this.random.nextInt(COLOR_BLOCKS.length);
            }
        }
        pintarTableroCompleto(level, origen);
    }

    private void pintarTableroCompleto(ServerLevel level, BlockPos origen) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int tx = 0; tx < 6; tx++) {
            for (int tz = 0; tz < 6; tz++) {
                int cIdx = this.tablero[tx * 6 + tz];
                Block b = COLOR_BLOCKS[cIdx];
                int baseX = ox - 12 + tx * 4;
                int baseZ = oz - 12 + tz * 4;
                for (int dx = 0; dx < 4; dx++) {
                    for (int dz = 0; dz < 4; dz++) {
                        colocarBloque(level, new BlockPos(baseX + dx, oy, baseZ + dz), b.defaultBlockState());
                    }
                }
            }
        }
    }

    private void colapsarNoSeguros(ServerLevel level, BlockPos origen) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int tx = 0; tx < 6; tx++) {
            for (int tz = 0; tz < 6; tz++) {
                int cIdx = this.tablero[tx * 6 + tz];
                if (cIdx == this.colorObjetivo) {
                    continue;
                }
                int baseX = ox - 12 + tx * 4;
                int baseZ = oz - 12 + tz * 4;
                for (int dx = 0; dx < 4; dx++) {
                    for (int dz = 0; dz < 4; dz++) {
                        level.setBlock(new BlockPos(baseX + dx, oy, baseZ + dz), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
                level.sendParticles(ParticleTypes.SMOKE, baseX + 2.0D, oy + 0.5D, baseZ + 2.0D, 1, 0.6D, 0.1D, 0.6D, 0.01D);
            }
        }
    }

    private void asignarHotbarColor(List<ServerPlayer> vivos, int colorIdx) {
        ItemStack stack = new ItemStack(COLOR_BLOCKS[colorIdx].asItem(), 1);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(COLOR_NAMES[colorIdx]));
        for (ServerPlayer sp : vivos) {
            for (int slot = 0; slot < 9; slot++) {
                sp.getInventory().setItem(slot, stack.copy());
            }
            sp.inventoryMenu.broadcastChanges();
        }
    }

    private void limpiarHotbar(List<ServerPlayer> vivos) {
        for (ServerPlayer sp : vivos) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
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
        for (int x = -15; x <= 14; x++) {
            for (int z = -15; z <= 14; z++) {
                for (int dy = -2; dy <= 8; dy++) {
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
        this.ronda = 1;
        this.colorAnterior = -1;
        iniciarCarrera(server, level, origen, participantes);
    }

    private void iniciarCarrera(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        this.sobrevivientesInicioRonda.clear();
        for (ServerPlayer sp : vivos) {
            this.sobrevivientesInicioRonda.add(sp.getUUID());
        }
        generarNuevoPatron(level, origen, this.ronda, true);
        asignarHotbarColor(vivos, this.colorObjetivo);
        this.fase = Fase.CARRERA;
        this.faseTicks = this.ronda <= RONDAS_BASE
                ? Math.max(32, 80 - (this.ronda - 1) * 6)
                : 26;
        MomentoLugoServerManager.enviarTituloGlobal(server, "", COLOR_TITLES[this.colorObjetivo], 1, 24, 5);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_BELL.value(), 0.9F, 1.1F);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        if (this.fase == Fase.COLAPSO) {
            for (ServerPlayer sp : new ArrayList<>(vivos)) {
                if (sp.getY() < origen.getY() - 5.0D) {
                    sp.getInventory().clearContent();
                    sp.inventoryMenu.broadcastChanges();
                    MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío en Piso de Colores");
                }
            }
            vivos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (vivos.isEmpty()) {
                manejarCeroVivos(server, level, origen);
                return;
            }
        }

        this.faseTicks--;
        if (this.fase == Fase.PAUSA) {
            MomentoLugoServerManager.enviarActionBarGlobal(server, "§eRonda " + textoRonda() + " §8| §7Preparando siguiente patrón...");
            if (this.faseTicks <= 0) {
                iniciarCarrera(server, level, origen, vivos);
            }
        } else if (this.fase == Fase.CARRERA) {
            int seg = Math.max(1, (this.faseTicks + 19) / 20);
            MomentoLugoServerManager.enviarActionBarGlobal(server,
                    "§eRonda " + textoRonda() + " §8| §fColor: " + COLOR_NAMES[this.colorObjetivo] + " §8| §e" + seg + "s");
            if (this.faseTicks == 60 || this.faseTicks == 40 || this.faseTicks == 20) {
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_PLING.value(), 0.75F, 1.3F);
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.COLAPSO;
                this.faseTicks = TICKS_COLAPSO;
                colapsarNoSeguros(level, origen);
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.STONE_BREAK, 1.0F, 0.75F);
                MomentoLugoServerManager.enviarActionBarGlobal(server, "§c§l¡PISO COLAPSADO!");
            }
        } else if (this.fase == Fase.COLAPSO) {
            if (this.faseTicks <= 0) {
                List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
                if (restantes.isEmpty()) {
                    manejarCeroVivos(server, level, origen);
                    return;
                }
                boolean finPorSuperviviente = this.inicialJugadores >= 2 && restantes.size() == 1;
                boolean finPorRondas = this.inicialJugadores == 1 && this.ronda >= RONDAS_BASE;
                if (finPorSuperviviente || finPorRondas) {
                    limpiarHotbar(restantes);
                    List<UUID> ganadores = List.of(restantes.getFirst().getUUID());
                    MomentoLugoServerManager.finalizarConGanadores(server, ganadores, true);
                    return;
                }
                this.ronda++;
                this.fase = Fase.PAUSA;
                this.faseTicks = TICKS_PAUSA;
                limpiarHotbar(restantes);
                generarNuevoPatron(level, origen, this.ronda, false);
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.85F, 1.15F);
            }
        }
    }

    private void manejarCeroVivos(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.inicialJugadores <= 1) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (!this.sobrevivientesInicioRonda.isEmpty()) {
            generarNuevoPatron(level, origen, this.ronda, false);
            MomentoLugoServerManager.broadcast(server, "§e§l¡EMPATE TOTAL! §7Repitiendo ronda...");
            MomentoLugoServerManager.revivirEmpateRonda(server, this.sobrevivientesInicioRonda, level, origen);
            List<ServerPlayer> revividos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (!revividos.isEmpty()) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "§e§l¡EMPATE TOTAL!", "§7Repitiendo ronda " + this.ronda, 2, 24, 6);
                iniciarCarrera(server, level, origen, revividos);
                return;
            }
        }
        MomentoLugoServerManager.finalizarSinGanadores(server);
    }

    private String textoRonda() {
        return this.ronda <= RONDAS_BASE ? (this.ronda + "/" + RONDAS_BASE) : String.valueOf(this.ronda);
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player != null) {
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastChanges();
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
        }
    }
}
