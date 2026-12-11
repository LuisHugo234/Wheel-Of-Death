package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.mixin.BlockDisplayInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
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

public class LluviaCieloMinijuego implements MinijuegoLugo {

    private enum TipoPeligro {
        YUNQUE,
        FLECHA,
        RAYO
    }

    private static final class PeligroActivo {
        final BlockPos centro;
        final TipoPeligro tipo;
        int ticksRestantes;
        final List<BlockPos> bloquesPintados = new ArrayList<>();
        Entity visualEntity;

        PeligroActivo(BlockPos centro, TipoPeligro tipo, int ticksTotales) {
            this.centro = centro;
            this.tipo = tipo;
            this.ticksRestantes = ticksTotales;
        }
    }

    private static final int RADIO_DISCO = 13;
    private static final int DURACION_BASE_TICKS = 1800;

    private final RandomSource random = RandomSource.create();
    private final Map<BlockPos, BlockState> sueloOriginal = new HashMap<>();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final List<PeligroActivo> peligros = new ArrayList<>();
    private final List<UUID> sobrevivientesTickAnterior = new ArrayList<>();

    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int ticksTranscurridos = 0;
    private int oleadaActual = 1;
    private int cooldownSpawn = 0;
    private boolean muerteSubita = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.LLUVIA_CIELO;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.5D, origen.getY() + 1.0D, origen.getZ() + 0.5D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = 4.0D;
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, origen.getY() + 1.0D, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    private boolean esDentroDisco(int dx, int dz) {
        return dx * dx + dz * dz <= RADIO_DISCO * RADIO_DISCO;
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
        this.sueloOriginal.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int scan = RADIO_DISCO + 2;

        for (int dx = -scan; dx <= scan; dx++) {
            for (int dz = -scan; dz <= scan; dz++) {
                int distSq = dx * dx + dz * dz;
                if (esDentroDisco(dx, dz)) {
                    Block b;
                    if (distSq <= 16) {
                        b = ((dx + dz) & 1) == 0 ? Blocks.DYED_TERRACOTTA.cyan() : Blocks.SMOOTH_STONE;
                    } else if (distSq <= 81) {
                        b = Blocks.DEEPSLATE_TILES;
                    } else {
                        b = Blocks.POLISHED_DEEPSLATE;
                    }
                    BlockPos pos = new BlockPos(ox + dx, oy, oz + dz);
                    BlockState st = b.defaultBlockState();
                    this.sueloOriginal.put(pos.immutable(), st);
                    colocarBloque(level, pos, st);
                    colocarBloque(level, new BlockPos(ox + dx, oy + 22, oz + dz), Blocks.BARRIER.defaultBlockState());
                } else if (esParedExterior(dx, dz)) {
                    boolean esColumna = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1;
                    for (int dy = 0; dy <= 10; dy++) {
                        Block b;
                        if (dy == 10 && esColumna) {
                            b = Blocks.SEA_LANTERN;
                        } else if (dy == 0 || dy == 10 || esColumna) {
                            b = Blocks.POLISHED_DEEPSLATE;
                        } else {
                            b = Blocks.STAINED_GLASS.gray();
                        }
                        colocarBloque(level, new BlockPos(ox + dx, oy + dy, oz + dz), b.defaultBlockState());
                    }
                    for (int dy = 11; dy <= 22; dy++) {
                        colocarBloque(level, new BlockPos(ox + dx, oy + dy, oz + dz), Blocks.BARRIER.defaultBlockState());
                    }
                }
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        descartarVisualesPeligros();
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        this.bloquesConstruidos.clear();
        this.sueloOriginal.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
                for (int dy = -2; dy <= 23; dy++) {
                    BlockPos pos = new BlockPos(ox + x, oy + dy, oz + z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    private void descartarVisualesPeligros() {
        for (PeligroActivo p : this.peligros) {
            if (p.visualEntity != null) {
                p.visualEntity.discard();
                p.visualEntity = null;
            }
        }
        this.peligros.clear();
    }

    private void limpiarPeligrosYRestaurarSuelo(ServerLevel level) {
        for (PeligroActivo p : this.peligros) {
            if (p.visualEntity != null) {
                p.visualEntity.discard();
                p.visualEntity = null;
            }
            for (BlockPos pos : p.bloquesPintados) {
                BlockState orig = this.sueloOriginal.get(pos);
                if (orig != null) {
                    level.setBlock(pos, orig, 2);
                }
            }
        }
        this.peligros.clear();
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.inicialJugadores = Math.max(1, participantes.size());
        this.ticksTranscurridos = 0;
        this.oleadaActual = 1;
        this.cooldownSpawn = 10;
        this.muerteSubita = false;
        this.peligros.clear();
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§e§lOLEADA 1", 2, 20, 4);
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
        if (!this.muerteSubita) {
            int nuevaOleada = Math.min(6, 1 + (this.ticksTranscurridos / 300));
            if (nuevaOleada > this.oleadaActual) {
                this.oleadaActual = nuevaOleada;
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§e§lOLEADA " + this.oleadaActual, 2, 20, 4);
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_PLING.value(), 0.85F, 1.2F);
            }
        }

        if (this.inicialJugadores >= 3 && !this.muerteSubita && this.ticksTranscurridos >= DURACION_BASE_TICKS) {
            this.muerteSubita = true;
            MomentoLugoServerManager.enviarTituloGlobal(server, "", "§c§l¡TORMENTA EXTREMA!", 2, 26, 6);
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.BELL_RESONATE, 0.9F, 0.75F);
        }

        this.cooldownSpawn--;
        if (this.cooldownSpawn <= 0) {
            int intervalo = this.muerteSubita ? 8 : Math.max(12, 24 - (this.oleadaActual - 1) * 2);
            this.cooldownSpawn = intervalo;
            int cantidad = this.muerteSubita ? 6 : Math.min(6, 1 + this.oleadaActual);
            int avisoTicks = this.muerteSubita ? 20 : Math.max(22, 30 - (this.oleadaActual - 1));
            generarRafaga(level, origen, vivos, cantidad, avisoTicks);
        }

        actualizarPeligros(server, level, vivos);

        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        if (this.inicialJugadores <= 2) {
            int remSeg = Math.max(0, (DURACION_BASE_TICKS - this.ticksTranscurridos + 19) / 20);
            String clock = String.format("%02d:%02d", remSeg / 60, remSeg % 60);
            for (ServerPlayer sp : restantes) {
                sp.sendOverlayMessage(Component.literal("§eLluvia del Cielo §8| §bSobrevive: §e" + clock + " §8| §cOleada " + this.oleadaActual + "/6"));
            }
            if (this.ticksTranscurridos >= DURACION_BASE_TICKS) {
                limpiarPeligrosYRestaurarSuelo(level);
                List<UUID> ganadores = new ArrayList<>();
                for (ServerPlayer sp : restantes) {
                    ganadores.add(sp.getUUID());
                }
                MomentoLugoServerManager.finalizarConGanadores(server, ganadores);
            }
        } else {
            if (restantes.size() <= this.cupoGanadores) {
                limpiarPeligrosYRestaurarSuelo(level);
                List<UUID> ganadores = new ArrayList<>();
                for (ServerPlayer sp : restantes) {
                    ganadores.add(sp.getUUID());
                }
                MomentoLugoServerManager.finalizarConGanadores(server, ganadores);
                return;
            }
            if (this.muerteSubita) {
                MomentoLugoServerManager.enviarActionBarGlobal(server, "§c§lMUERTE SÚBITA §8| §aVivos: §f" + restantes.size());
            } else {
                int remSeg = Math.max(0, (DURACION_BASE_TICKS - this.ticksTranscurridos + 19) / 20);
                String clock = String.format("%02d:%02d", remSeg / 60, remSeg % 60);
                MomentoLugoServerManager.enviarActionBarGlobal(server,
                        "§eLluvia del Cielo §8| §bSobrevive: §e" + clock + " §8| §cOleada " + this.oleadaActual + "/6");
            }
        }
    }

    private void generarRafaga(ServerLevel level, BlockPos origen, List<ServerPlayer> vivos, int cantidad, int avisoTicks) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (int i = 0; i < cantidad; i++) {
            BlockPos centro;
            if (i == 0 && !vivos.isEmpty()) {
                ServerPlayer target = vivos.get(this.random.nextInt(vivos.size()));
                int tx = (int) Math.floor(target.getX()) + (this.random.nextInt(3) - 1);
                int tz = (int) Math.floor(target.getZ()) + (this.random.nextInt(3) - 1);
                if (!esDentroDisco(tx - ox, tz - oz)) {
                    centro = new BlockPos(ox, oy, oz);
                } else {
                    centro = new BlockPos(tx, oy, tz);
                }
            } else {
                centro = elegirCeldaAleatoria(ox, oy, oz);
            }

            boolean yaOcupado = false;
            for (PeligroActivo p : this.peligros) {
                if (p.centro.equals(centro)) {
                    yaOcupado = true;
                    break;
                }
            }
            if (yaOcupado) {
                continue;
            }

            TipoPeligro tipo;
            if (this.oleadaActual >= 2 || this.muerteSubita) {
                int r = this.random.nextInt(3);
                tipo = r == 0 ? TipoPeligro.YUNQUE : (r == 1 ? TipoPeligro.FLECHA : TipoPeligro.RAYO);
            } else {
                tipo = this.random.nextBoolean() ? TipoPeligro.YUNQUE : TipoPeligro.FLECHA;
            }

            PeligroActivo peligro = new PeligroActivo(centro, tipo, avisoTicks);
            this.peligros.add(peligro);
            pintarTelegrafo(level, origen, peligro);
            if (tipo == TipoPeligro.RAYO) {
                level.playSound(null, centro.getX() + 0.5D, oy + 1.0D, centro.getZ() + 0.5D,
                        SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.55F, 1.7F);
            }
        }
    }

    private BlockPos elegirCeldaAleatoria(int ox, int oy, int oz) {
        for (int tries = 0; tries < 20; tries++) {
            int dx = this.random.nextInt(RADIO_DISCO * 2 + 1) - RADIO_DISCO;
            int dz = this.random.nextInt(RADIO_DISCO * 2 + 1) - RADIO_DISCO;
            if (esDentroDisco(dx, dz)) {
                return new BlockPos(ox + dx, oy, oz + dz);
            }
        }
        return new BlockPos(ox, oy, oz);
    }

    private void pintarTelegrafo(ServerLevel level, BlockPos origen, PeligroActivo peligro) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int cx = peligro.centro.getX();
        int cz = peligro.centro.getZ();

        int maxR2 = peligro.tipo == TipoPeligro.YUNQUE ? 1 : (peligro.tipo == TipoPeligro.FLECHA ? 4 : 5);
        int range = peligro.tipo == TipoPeligro.YUNQUE ? 1 : 2;
        Block centroBlock = peligro.tipo == TipoPeligro.YUNQUE ? Blocks.CONCRETE.red()
                : (peligro.tipo == TipoPeligro.FLECHA ? Blocks.CONCRETE.orange() : Blocks.CONCRETE.yellow());
        Block anilloBlock = peligro.tipo == TipoPeligro.YUNQUE ? Blocks.DYED_TERRACOTTA.red()
                : (peligro.tipo == TipoPeligro.FLECHA ? Blocks.DYED_TERRACOTTA.orange() : Blocks.DYED_TERRACOTTA.yellow());

        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > maxR2) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                if (!esDentroDisco(bx - ox, bz - oz)) {
                    continue;
                }
                BlockPos pos = new BlockPos(bx, oy, bz).immutable();
                Block b = (peligro.tipo == TipoPeligro.YUNQUE ? d2 == 0 : d2 <= 1) ? centroBlock : anilloBlock;
                level.setBlock(pos, b.defaultBlockState(), 2);
                peligro.bloquesPintados.add(pos);
            }
        }
    }

    private void restaurarTelegrafo(ServerLevel level, PeligroActivo terminado) {
        for (BlockPos pos : terminado.bloquesPintados) {
            boolean enUso = false;
            for (PeligroActivo otro : this.peligros) {
                if (otro != terminado && otro.bloquesPintados.contains(pos)) {
                    enUso = true;
                    break;
                }
            }
            if (!enUso) {
                BlockState orig = this.sueloOriginal.get(pos);
                if (orig != null) {
                    level.setBlock(pos, orig, 2);
                }
            }
        }
    }

    private void emitirAnilloParticulas(ServerLevel level, double cx, double cy, double cz, double radio, net.minecraft.core.particles.ParticleOptions particle) {
        for (int i = 0; i < 12; i++) {
            double ang = (2.0D * Math.PI * i) / 12.0D;
            level.sendParticles(particle, cx + Math.cos(ang) * radio, cy + 0.15D, cz + Math.sin(ang) * radio, 1, 0.0D, 0.02D, 0.0D, 0.0D);
        }
    }

    private void actualizarPeligros(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        Iterator<PeligroActivo> it = this.peligros.iterator();
        while (it.hasNext()) {
            PeligroActivo p = it.next();
            p.ticksRestantes--;
            double cx = p.centro.getX() + 0.5D;
            double cy = p.centro.getY() + 1.0D;
            double cz = p.centro.getZ() + 0.5D;

            if (p.tipo == TipoPeligro.YUNQUE) {
                if (p.ticksRestantes == 14 && p.visualEntity == null) {
                    Display.BlockDisplay disp = new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY, level);
                    ((BlockDisplayInvoker) disp).ruleta$setBlockState(Blocks.ANVIL.defaultBlockState());
                    disp.setGlowingTag(true);
                    disp.setPos(cx - 0.5D, cy + 16.0D, cz - 0.5D);
                    level.addFreshEntity(disp);
                    p.visualEntity = disp;
                } else if (p.visualEntity != null && p.ticksRestantes > 0) {
                    double frac = 1.0D - (p.ticksRestantes / 14.0D);
                    double curY = cy + 16.0D * (1.0D - frac);
                    p.visualEntity.setPos(cx - 0.5D, curY, cz - 0.5D);
                    if (p.ticksRestantes % 2 == 0) {
                        level.sendParticles(ParticleTypes.CRIT, cx, curY, cz, 2, 0.15D, 0.4D, 0.15D, 0.02D);
                        level.sendParticles(ParticleTypes.SMOKE, cx, curY + 0.5D, cz, 2, 0.1D, 0.3D, 0.1D, 0.01D);
                    }
                }
                if (p.ticksRestantes % 4 == 0 && p.ticksRestantes > 0) {
                    emitirAnilloParticulas(level, cx, cy, cz, 1.35D, ParticleTypes.FLAME);
                }
            } else if (p.tipo == TipoPeligro.FLECHA) {
                if (p.ticksRestantes == 12 && p.visualEntity == null) {
                    Arrow arrow = new Arrow(EntityTypes.ARROW, level);
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    arrow.setNoGravity(true);
                    arrow.setPos(cx, cy + 16.0D, cz);
                    arrow.setXRot(90.0F);
                    level.addFreshEntity(arrow);
                    p.visualEntity = arrow;
                } else if (p.visualEntity != null && p.ticksRestantes > 0) {
                    double frac = 1.0D - (p.ticksRestantes / 12.0D);
                    p.visualEntity.setPos(cx, cy + 16.0D * (1.0D - frac), cz);
                }
                if (p.ticksRestantes % 4 == 0 && p.ticksRestantes > 0) {
                    emitirAnilloParticulas(level, cx, cy, cz, 2.05D, ParticleTypes.FLAME);
                }
            } else {
                if (p.ticksRestantes % 3 == 0 && p.ticksRestantes > 0) {
                    emitirAnilloParticulas(level, cx, cy, cz, 2.25D, ParticleTypes.ELECTRIC_SPARK);
                    level.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.6D, cz, 2, 0.6D, 0.4D, 0.6D, 0.02D);
                }
            }

            if (p.ticksRestantes <= 0) {
                it.remove();
                if (p.visualEntity != null) {
                    p.visualEntity.discard();
                    p.visualEntity = null;
                }
                restaurarTelegrafo(level, p);

                double radioImpacto;
                String motivo;
                if (p.tipo == TipoPeligro.YUNQUE) {
                    radioImpacto = 1.35D;
                    motivo = "aplastado por un yunque";
                    level.playSound(null, cx, cy, cz, SoundEvents.ANVIL_LAND, SoundSource.MASTER, 0.85F, 0.95F);
                    level.sendParticles(ParticleTypes.CRIT, cx, cy + 0.4D, cz, 12, 0.5D, 0.25D, 0.5D, 0.1D);
                    level.sendParticles(ParticleTypes.CLOUD, cx, cy + 0.2D, cz, 5, 0.4D, 0.1D, 0.4D, 0.03D);
                } else if (p.tipo == TipoPeligro.FLECHA) {
                    radioImpacto = 2.05D;
                    motivo = "alcanzado por una flecha explosiva";
                    level.playSound(null, cx, cy, cz, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.65F, 1.15F);
                    level.sendParticles(ParticleTypes.EXPLOSION, cx, cy + 0.5D, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    level.sendParticles(ParticleTypes.FLAME, cx, cy + 0.3D, cz, 12, 0.9D, 0.25D, 0.9D, 0.04D);
                } else {
                    radioImpacto = 2.25D;
                    motivo = "fulminado por un rayo";
                    LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
                    bolt.setVisualOnly(true);
                    bolt.setPos(cx, cy, cz);
                    level.addFreshEntity(bolt);
                }

                double rSq = radioImpacto * radioImpacto;
                for (ServerPlayer sp : new ArrayList<>(vivos)) {
                    if (!MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())) {
                        continue;
                    }
                    double dx = sp.getX() - cx;
                    double dz = sp.getZ() - cz;
                    if (dx * dx + dz * dz <= rSq) {
                        MomentoLugoServerManager.eliminarParticipante(server, sp, motivo);
                    }
                }
            }
        }
    }

    private void manejarCeroVivos(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.inicialJugadores <= 2 || !this.muerteSubita) {
            limpiarPeligrosYRestaurarSuelo(level);
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (!this.sobrevivientesTickAnterior.isEmpty()) {
            limpiarPeligrosYRestaurarSuelo(level);
            MomentoLugoServerManager.broadcast(server, "§e§l¡EMPATE TOTAL! §7Repitiendo desempate...");
            MomentoLugoServerManager.revivirEmpateRonda(server, this.sobrevivientesTickAnterior, level, origen);
            List<ServerPlayer> revividos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (!revividos.isEmpty()) {
                this.cooldownSpawn = 30;
                return;
            }
        }
        limpiarPeligrosYRestaurarSuelo(level);
        MomentoLugoServerManager.finalizarSinGanadores(server);
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        limpiarPeligrosYRestaurarSuelo(level);
    }
}
