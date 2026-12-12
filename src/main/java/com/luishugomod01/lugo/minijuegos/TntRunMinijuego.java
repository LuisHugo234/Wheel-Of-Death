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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TntRunMinijuego implements MinijuegoLugo {

    private static final int[] ALTURAS_PISO = new int[] { 0, 7, 14 };
    private static final int TICKS_OBJETIVO_SOLO = 1500;
    private static final int TICKS_MUERTE_SUBITA = 1800;
    private static final int TICKS_ENCOGER_BORDE = 2400;

    private final Map<BlockPos, Integer> bloquesProgramados = new HashMap<>();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final List<UUID> sobrevivientesTickAnterior = new ArrayList<>();
    private int radioPiso = 11;
    private int radioEncogimiento = 11;
    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int ticksTranscurridos = 0;
    private boolean muerteSubitaAnunciada = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.TNT_RUN;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        if (totalParticipantes <= 3) {
            this.radioPiso = 8;
        } else if (totalParticipantes <= 10) {
            this.radioPiso = 11;
        } else {
            this.radioPiso = 14;
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double y = origen.getY() + 15.0D;
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, origen.getZ() + 0.5D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = Math.min(3.0D, Math.max(1.5D, this.radioPiso - 3.5D));
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, y, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        double safeR = Math.max(1.5D, this.radioPiso - 1.5D);
        double minY = origen.getY() + 14.5D;
        double cx = origen.getX() + 0.5D;
        double cz = origen.getZ() + 0.5D;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            double dx = sp.getX() - cx;
            double dz = sp.getZ() - cz;
            if (sp.getY() < minY || (dx * dx + dz * dz) > (safeR * safeR)) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, cx, origen.getY() + 15.0D, cz, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
        }
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    private boolean esDentroDisco(int dx, int dz) {
        return dx * dx + dz * dz <= this.radioPiso * this.radioPiso;
    }

    private boolean esParedExterior(int dx, int dz) {
        if (esDentroDisco(dx, dz)) {
            return false;
        }
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                if (esDentroDisco(dx + ox, dz + oz)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        int scan = this.radioPiso + 2;

        for (int dx = -scan; dx <= scan; dx++) {
            for (int dz = -scan; dz <= scan; dz++) {
                if (esDentroDisco(dx, dz)) {
                    for (int lvl = 0; lvl < 3; lvl++) {
                        int py = oy + ALTURAS_PISO[lvl];
                        Block top = lvl == 2 ? Blocks.SMOOTH_SANDSTONE : (lvl == 1 ? Blocks.RED_SANDSTONE : Blocks.POLISHED_ANDESITE);
                        colocarBloque(level, new BlockPos(ox + dx, py, oz + dz), top.defaultBlockState());
                        colocarBloque(level, new BlockPos(ox + dx, py - 1, oz + dz), Blocks.TNT.defaultBlockState());
                    }
                    colocarBloque(level, new BlockPos(ox + dx, oy + 21, oz + dz), Blocks.BARRIER.defaultBlockState());
                } else if (esParedExterior(dx, dz)) {
                    boolean esColumna = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1;
                    for (int dy = -2; dy <= 20; dy++) {
                        boolean esLuz = esColumna && (dy == 4 || dy == 11 || dy == 18);
                        Block b;
                        if (esLuz) {
                            b = Blocks.SEA_LANTERN;
                        } else if (esColumna || dy == 20) {
                            b = Blocks.POLISHED_DEEPSLATE;
                        } else {
                            b = Blocks.STAINED_GLASS.gray();
                        }
                        colocarBloque(level, new BlockPos(ox + dx, oy + dy, oz + dz), b.defaultBlockState());
                    }
                    colocarBloque(level, new BlockPos(ox + dx, oy + 21, oz + dz), Blocks.BARRIER.defaultBlockState());
                }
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
        int clear = 18;
        for (int x = -clear; x <= clear; x++) {
            for (int z = -clear; z <= clear; z++) {
                for (int dy = -3; dy <= 23; dy++) {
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
        this.radioEncogimiento = this.radioPiso;
        this.ticksTranscurridos = 0;
        this.muerteSubitaAnunciada = false;
        this.bloquesProgramados.clear();
        this.sobrevivientesTickAnterior.clear();
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        this.sobrevivientesTickAnterior.clear();
        for (ServerPlayer sp : vivos) {
            this.sobrevivientesTickAnterior.add(sp.getUUID());
        }

        this.ticksTranscurridos++;
        int oy = origen.getY();
        int decayTicks = (this.inicialJugadores >= 2 && this.ticksTranscurridos >= TICKS_MUERTE_SUBITA) ? 4 : 8;

        if (this.inicialJugadores >= 2 && !this.muerteSubitaAnunciada && this.ticksTranscurridos >= TICKS_MUERTE_SUBITA) {
            this.muerteSubitaAnunciada = true;
            MomentoLugoServerManager.enviarTituloGlobal(server, "", "§c§l¡SUELO INESTABLE!", 2, 26, 6);
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.BELL_RESONATE, 0.9F, 0.75F);
        }

        if (this.inicialJugadores >= 2 && this.ticksTranscurridos >= TICKS_ENCOGER_BORDE
                && this.radioEncogimiento > 0
                && (this.ticksTranscurridos - TICKS_ENCOGER_BORDE) % 15 == 0) {
            this.radioEncogimiento--;
            encogerAnilloExterior(level, origen, this.radioEncogimiento);
        }

        for (ServerPlayer sp : vivos) {
            for (int lvl = 0; lvl < 3; lvl++) {
                int pisoY = oy + ALTURAS_PISO[lvl];
                if (Math.abs(sp.getY() - (pisoY + 1.0D)) <= 0.35D) {
                    muestrearYProgramar(level, sp.getX(), sp.getZ(), pisoY, decayTicks);
                    break;
                }
            }
        }

        Iterator<Map.Entry<BlockPos, Integer>> it = this.bloquesProgramados.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Integer> entry = it.next();
            BlockPos pos = entry.getKey();
            int rem = entry.getValue() - 1;
            if (rem <= 0) {
                it.remove();
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    if (level.getBlockState(pos.below()).is(Blocks.TNT)) {
                        level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 2);
                    }
                    level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 3, 0.2D, 0.1D, 0.2D, 0.01D);
                    level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                            SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.35F, 1.25F);
                }
            } else {
                entry.setValue(rem);
                if (rem <= 4) {
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && !state.is(Blocks.CONCRETE.red())) {
                        level.setBlock(pos, Blocks.CONCRETE.red().defaultBlockState(), 2);
                    }
                }
            }
        }

        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (sp.getY() < oy - 6.0D) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío en Suelo Quebradizo");
            }
        }

        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        if (this.inicialJugadores == 1) {
            int remSeg = Math.max(0, (TICKS_OBJETIVO_SOLO - this.ticksTranscurridos + 19) / 20);
            String clock = String.format("%02d:%02d", remSeg / 60, remSeg % 60);
            for (ServerPlayer sp : restantes) {
                int nivel = calcularNivelJugador(sp, oy);
                sp.sendOverlayMessage(Component.literal("§eSuelo Quebradizo §8| §aAguanta: §e" + clock + " §8| §7Nivel " + nivel + "/3"));
            }
            if (this.ticksTranscurridos >= TICKS_OBJETIVO_SOLO) {
                MomentoLugoServerManager.finalizarConGanadores(server, List.of(restantes.getFirst().getUUID()), true);
            }
        } else {
            for (ServerPlayer sp : restantes) {
                int nivel = calcularNivelJugador(sp, oy);
                String extra = this.muerteSubitaAnunciada ? " §8| §c§lMUERTE SÚBITA" : "";
                sp.sendOverlayMessage(Component.literal("§eSuelo Quebradizo §8| §aVivos: §f" + restantes.size() + " §8| §7Nivel " + nivel + "/3" + extra));
            }
            if (restantes.size() == 1) {
                MomentoLugoServerManager.finalizarConGanadores(server, List.of(restantes.getFirst().getUUID()), true);
            }
        }
    }

    private void encogerAnilloExterior(ServerLevel level, BlockPos origen, int nuevoRadio) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int rSq = nuevoRadio * nuevoRadio;
        for (int dx = -this.radioPiso; dx <= this.radioPiso; dx++) {
            for (int dz = -this.radioPiso; dz <= this.radioPiso; dz++) {
                if (esDentroDisco(dx, dz) && (dx * dx + dz * dz) > rSq) {
                    for (int lvl = 0; lvl < 3; lvl++) {
                        int py = oy + ALTURAS_PISO[lvl];
                        BlockPos topPos = new BlockPos(ox + dx, py, oz + dz);
                        BlockPos tntPos = new BlockPos(ox + dx, py - 1, oz + dz);
                        this.bloquesProgramados.remove(topPos);
                        if (!level.getBlockState(topPos).isAir()) {
                            level.setBlock(topPos, Blocks.AIR.defaultBlockState(), 2);
                        }
                        if (!level.getBlockState(tntPos).isAir()) {
                            level.setBlock(tntPos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
        MomentoLugoServerManager.reproducirSonidoGlobal(level.getServer(), SoundEvents.STONE_BREAK, 0.55F, 1.0F);
    }

    private void manejarCeroVivos(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.inicialJugadores <= 1) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (!this.sobrevivientesTickAnterior.isEmpty()) {
            this.bloquesProgramados.clear();
            int ox = origen.getX();
            int oy = origen.getY();
            int oz = origen.getZ();
            int rEmpate = Math.max(4, this.radioEncogimiento);
            this.radioEncogimiento = rEmpate;
            int py = oy + ALTURAS_PISO[2];
            for (int dx = -rEmpate; dx <= rEmpate; dx++) {
                for (int dz = -rEmpate; dz <= rEmpate; dz++) {
                    if (dx * dx + dz * dz <= rEmpate * rEmpate) {
                        colocarBloque(level, new BlockPos(ox + dx, py, oz + dz), Blocks.SMOOTH_SANDSTONE.defaultBlockState());
                        colocarBloque(level, new BlockPos(ox + dx, py - 1, oz + dz), Blocks.TNT.defaultBlockState());
                    }
                }
            }
            MomentoLugoServerManager.broadcast(server, "§e§l¡EMPATE TOTAL! §7Repitiendo desempate en Piso 3...");
            MomentoLugoServerManager.revivirEmpateRonda(server, this.sobrevivientesTickAnterior, level, new BlockPos(ox, py, oz));
            return;
        }
        MomentoLugoServerManager.finalizarSinGanadores(server);
    }

    private boolean esLosetaRompible(BlockState state) {
        return state.is(Blocks.SMOOTH_SANDSTONE)
                || state.is(Blocks.RED_SANDSTONE)
                || state.is(Blocks.POLISHED_ANDESITE);
    }

    private void muestrearYProgramar(ServerLevel level, double px, double pz, int pisoY, int decayTicks) {
        double[] offsets = new double[] { -0.31D, 0.0D, 0.31D };
        for (double ox : offsets) {
            for (double oz : offsets) {
                int bx = (int) Math.floor(px + ox);
                int bz = (int) Math.floor(pz + oz);
                BlockPos pos = new BlockPos(bx, pisoY, bz);
                if (!this.bloquesProgramados.containsKey(pos) && esLosetaRompible(level.getBlockState(pos))) {
                    this.bloquesProgramados.put(pos, decayTicks);
                }
            }
        }
    }

    private int calcularNivelJugador(ServerPlayer sp, int oy) {
        if (sp.getY() >= oy + 12.0D) {
            return 3;
        }
        if (sp.getY() >= oy + 5.0D) {
            return 2;
        }
        return 1;
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.bloquesProgramados.clear();
    }
}
