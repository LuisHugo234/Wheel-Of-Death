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
import net.minecraft.util.Mth;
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

public class LuzRojaMinijuego implements MinijuegoLugo {

    private enum Luz {
        VERDE,
        AMARILLA,
        ROJA
    }

    private record PosRotSnapshot(double x, double y, double z, float yaw, float pitch) {
    }

    private static final int LARGO_PISTA = 115;
    private static final int Z_META = 116;
    private static final int Z_FIN_ZONA = 122;
    private static final int Z_SEMAFORO = 124;
    private static final int DURACION_TOTAL_TICKS = 1600;
    private static final int GRACIA_ROJA_TICKS = 6;

    private final RandomSource random = RandomSource.create();
    private final List<UUID> llegados = new ArrayList<>();
    private final Map<UUID, PosRotSnapshot> capturasRojo = new HashMap<>();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private Luz luz = Luz.VERDE;
    private int luzTicks = 0;
    private int luzDuracion = 0;
    private int luzTranscurrida = 0;
    private int tiempoRestante = DURACION_TOTAL_TICKS;
    private int cupoGanadores = 1;
    private boolean capturaTomada = false;
    private boolean primerVerde = true;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.LUZ_ROJA;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double x;
        if (totalJugadores <= 1) {
            x = origen.getX() + 0.5D;
        } else {
            double frac = (double) indiceJugador / (double) (totalJugadores - 1);
            x = (origen.getX() - 5.5D) + frac * 11.0D;
        }
        return new Vec3(x, origen.getY() + 1.0D, origen.getZ() - 2.0D);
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

        for (int z = -5; z <= Z_FIN_ZONA + 1; z++) {
            for (int x = -8; x <= 8; x++) {
                boolean esPared = (x == -8 || x == 8 || z == -5 || z == Z_FIN_ZONA + 1);
                if (esPared) {
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    boolean esPilar = (z >= 0 && z % 8 == 0) || z == -5 || z == Z_FIN_ZONA + 1;
                    for (int dy = 1; dy <= 5; dy++) {
                        Block b = (esPilar || dy == 5) ? Blocks.POLISHED_DEEPSLATE : Blocks.STAINED_GLASS.gray();
                        colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + z), b.defaultBlockState());
                    }
                    colocarBloque(level, new BlockPos(ox + x, oy + 6, oz + z), Blocks.BARRIER.defaultBlockState());
                } else {
                    Block piso;
                    if (z <= 0) {
                        piso = Blocks.DEEPSLATE_TILES;
                    } else if (z == Z_META) {
                        piso = ((x + z) & 1) == 0 ? Blocks.CONCRETE.white() : Blocks.CONCRETE.black();
                    } else if (z > Z_META) {
                        piso = Blocks.EMERALD_BLOCK;
                    } else {
                        boolean carril = Math.abs(x) == 4 || x == 0;
                        piso = carril ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE;
                    }
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + z), piso.defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + x, oy + 6, oz + z), Blocks.BARRIER.defaultBlockState());
                }
            }
        }

        for (int dy = 1; dy <= 5; dy++) {
            colocarBloque(level, new BlockPos(ox - 8, oy + dy, oz + Z_META), Blocks.GOLD_BLOCK.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + 8, oy + dy, oz + Z_META), Blocks.GOLD_BLOCK.defaultBlockState());
        }
        for (int x = -7; x <= 7; x++) {
            colocarBloque(level, new BlockPos(ox + x, oy + 5, oz + Z_META), Blocks.GOLD_BLOCK.defaultBlockState());
        }

        colocarObstaculos(level, origen);
        setPuertaSalida(level, origen, false);
        actualizarLucesYSemaforo(level, origen, Luz.ROJA);
    }

    private void colocarObstaculos(ServerLevel level, BlockPos origen) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        int[][] zigzag = new int[][] {
                { 8, -7, 1 },
                { 14, -1, 7 },
                { 20, -7, 1 },
                { 26, -1, 7 },
                { 31, -6, 0 }
        };
        for (int[] m : zigzag) {
            for (int x = m[1]; x <= m[2]; x++) {
                colocarBloque(level, new BlockPos(ox + x, oy + 1, oz + m[0]), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + x, oy + 2, oz + m[0]), Blocks.DEEPSLATE_TILE_WALL.defaultBlockState());
            }
        }

        int[] franjasHielo = new int[] { 35, 43, 52, 60 };
        for (int fz : franjasHielo) {
            Block hielo = (fz == 52 || fz == 60) ? Blocks.BLUE_ICE : Blocks.PACKED_ICE;
            for (int dz = 0; dz < 3; dz++) {
                for (int x = -7; x <= 7; x++) {
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + fz + dz), hielo.defaultBlockState());
                }
            }
        }
        int[] franjasSoul = new int[] { 39, 48, 57 };
        for (int sz : franjasSoul) {
            for (int dz = 0; dz < 2; dz++) {
                for (int x = -7; x <= 7; x++) {
                    if (Math.abs(x) <= 5) {
                        colocarBloque(level, new BlockPos(ox + x, oy, oz + sz + dz), Blocks.SOUL_SAND.defaultBlockState());
                    }
                }
            }
        }
        int[][] pilaresS2 = new int[][] { { 41, -4 }, { 41, 3 }, { 50, -5 }, { 50, 4 }, { 58, -1 } };
        for (int[] p : pilaresS2) {
            colocarPilar(level, ox + p[1], oy, oz + p[0], 3);
        }

        int[] fosos = new int[] { 68, 78, 88 };
        for (int fIdx = 0; fIdx < fosos.length; fIdx++) {
            int fz = fosos[fIdx];
            for (int dz = 0; dz < 2; dz++) {
                for (int x = -7; x <= 7; x++) {
                    boolean esPuente = (fIdx == 0 && (Math.abs(x + 4) <= 1 || Math.abs(x - 4) <= 1))
                            || (fIdx == 1 && Math.abs(x) <= 2)
                            || (fIdx == 2 && (Math.abs(x + 5) <= 1 || Math.abs(x - 5) <= 1 || Math.abs(x) <= 1));
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + fz + dz),
                            (esPuente ? Blocks.POLISHED_DEEPSLATE : Blocks.AIR).defaultBlockState());
                }
            }
        }

        int[][] pilaresS4 = new int[][] {
                { 96, -5 }, { 96, 0 }, { 96, 4 },
                { 104, -3 }, { 104, 2 }
        };
        for (int[] p : pilaresS4) {
            colocarPilar(level, ox + p[1], oy, oz + p[0], 3);
        }
        for (int x = -6; x <= -1; x++) {
            colocarBloque(level, new BlockPos(ox + x, oy + 1, oz + 100), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        }
        for (int x = 1; x <= 6; x++) {
            colocarBloque(level, new BlockPos(ox + x, oy + 1, oz + 108), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + x, oy + 2, oz + 108), Blocks.DEEPSLATE_TILE_WALL.defaultBlockState());
        }
        for (int dz = 0; dz < 2; dz++) {
            for (int x = -7; x <= 7; x++) {
                colocarBloque(level, new BlockPos(ox + x, oy, oz + 112 + dz), Blocks.BLUE_ICE.defaultBlockState());
            }
        }
    }

    private void colocarPilar(ServerLevel level, int bx, int oy, int bz, int altura) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = 1; dy <= altura; dy++) {
                    colocarBloque(level, new BlockPos(bx + dx, oy + dy, bz + dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                }
            }
        }
    }

    private void setPuertaSalida(ServerLevel level, BlockPos origen, boolean abrir) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -7; x <= 7; x++) {
            for (int dy = 1; dy <= 3; dy++) {
                Block b = abrir ? Blocks.AIR : (dy == 3 ? Blocks.IRON_BARS : Blocks.STAINED_GLASS.red());
                colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + 1), b.defaultBlockState());
            }
        }
    }

    private void actualizarLucesYSemaforo(ServerLevel level, BlockPos origen, Luz luzActiva) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int semZ = oz + Z_SEMAFORO;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 2; dy <= 14; dy++) {
                colocarBloque(level, new BlockPos(ox + dx, oy + dy, semZ), Blocks.CONCRETE.black().defaultBlockState());
            }
        }

        Block verdeBorde = luzActiva == Luz.VERDE ? Blocks.CONCRETE.lime() : Blocks.CONCRETE.gray();
        Block verdeCentro = luzActiva == Luz.VERDE ? Blocks.SEA_LANTERN : Blocks.CONCRETE.gray();
        Block amaBorde = luzActiva == Luz.AMARILLA ? Blocks.CONCRETE.yellow() : Blocks.CONCRETE.gray();
        Block amaCentro = luzActiva == Luz.AMARILLA ? Blocks.GLOWSTONE : Blocks.CONCRETE.gray();
        Block rojaBorde = luzActiva == Luz.ROJA ? Blocks.CONCRETE.red() : Blocks.CONCRETE.gray();
        Block rojaCentro = luzActiva == Luz.ROJA ? Blocks.REDSTONE_BLOCK : Blocks.CONCRETE.gray();

        pintarPanelSemaforoGrande(level, ox, oy + 3, semZ - 1, verdeBorde, verdeCentro);
        pintarPanelSemaforoGrande(level, ox, oy + 7, semZ - 1, amaBorde, amaCentro);
        pintarPanelSemaforoGrande(level, ox, oy + 11, semZ - 1, rojaBorde, rojaCentro);

        Block balizaExt = luzActiva == Luz.VERDE ? Blocks.CONCRETE.lime()
                : (luzActiva == Luz.AMARILLA ? Blocks.CONCRETE.yellow() : Blocks.CONCRETE.red());
        Block balizaLuz = luzActiva == Luz.VERDE ? Blocks.SEA_LANTERN
                : (luzActiva == Luz.AMARILLA ? Blocks.GLOWSTONE : Blocks.STAINED_GLASS.red());

        for (int z = 8; z <= LARGO_PISTA; z += 8) {
            for (int dy = 1; dy <= 4; dy++) {
                Block b = (dy == 2 || dy == 3) ? balizaLuz : balizaExt;
                colocarBloque(level, new BlockPos(ox - 8, oy + dy, oz + z), b.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + 8, oy + dy, oz + z), b.defaultBlockState());
                if (dy == 2 || dy == 3) {
                    Block back = luzActiva == Luz.ROJA ? Blocks.SHROOMLIGHT : Blocks.AIR;
                    colocarBloque(level, new BlockPos(ox - 9, oy + dy, oz + z), back.defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + 9, oy + dy, oz + z), back.defaultBlockState());
                }
            }
        }
    }

    private void pintarPanelSemaforoGrande(ServerLevel level, int cx, int baseY, int z, Block borde, Block centro) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                boolean esCentro = Math.abs(dx) <= 1 && dy == 1;
                colocarBloque(level, new BlockPos(cx + dx, baseY + dy, z), (esCentro ? centro : borde).defaultBlockState());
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
        for (int x = -11; x <= 11; x++) {
            for (int z = -7; z <= Z_SEMAFORO + 6; z++) {
                for (int dy = -2; dy <= 16; dy++) {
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
        this.capturasRojo.clear();
        this.primerVerde = true;
        setPuertaSalida(level, origen, true);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PISTON_CONTRACT, 0.85F, 1.0F);
        cambiarALuzVerde(server, level, origen, participantes);
    }

    private double obtenerMaxAvance(List<ServerPlayer> vivos, BlockPos origen) {
        double max = 0.0D;
        for (ServerPlayer sp : vivos) {
            double pct = (sp.getZ() - origen.getZ()) / (double) Z_META;
            if (pct > max) {
                max = pct;
            }
        }
        return max;
    }

    private void cambiarALuzVerde(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        this.luz = Luz.VERDE;
        if (this.primerVerde) {
            this.primerVerde = false;
            this.luzDuracion = 55 + this.random.nextInt(21);
        } else {
            double maxPct = obtenerMaxAvance(vivos, origen);
            if (maxPct >= 0.45D && this.random.nextFloat() < 0.25F) {
                this.luzDuracion = 28 + this.random.nextInt(9);
            } else {
                this.luzDuracion = 36 + this.random.nextInt(43);
            }
        }
        this.luzTicks = this.luzDuracion;
        this.luzTranscurrida = 0;
        this.capturasRojo.clear();
        this.capturaTomada = false;
        actualizarLucesYSemaforo(level, origen, Luz.VERDE);
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§a§l¡LUZ VERDE — CORRE!", 1, 18, 4);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.9F, 1.25F);
    }

    private void cambiarALuzAmarilla(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        this.luz = Luz.AMARILLA;
        double maxPct = obtenerMaxAvance(vivos, origen);
        this.luzDuracion = maxPct >= 0.70D
                ? (13 + this.random.nextInt(4))
                : (16 + this.random.nextInt(5));
        this.luzTicks = this.luzDuracion;
        this.luzTranscurrida = 0;
        actualizarLucesYSemaforo(level, origen, Luz.AMARILLA);
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§e§l¡FRENA!", 0, 14, 2);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_BELL.value(), 0.95F, 0.95F);
    }

    private void cambiarALuzRoja(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.luz = Luz.ROJA;
        this.luzDuracion = 36 + this.random.nextInt(33);
        this.luzTicks = this.luzDuracion;
        this.luzTranscurrida = 0;
        this.capturasRojo.clear();
        this.capturaTomada = false;
        actualizarLucesYSemaforo(level, origen, Luz.ROJA);
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§c§l¡LUZ ROJA — QUIETO!", 0, this.luzDuracion + 10, 4);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.IRON_DOOR_CLOSE, 0.95F, 0.8F);
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.WARDEN_HEARTBEAT, 0.9F, 0.9F);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            finalizarPorEstadoActual(server);
            return;
        }

        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (sp.getY() < origen.getY() - 4.0D) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó en un foso de Luz Roja");
            }
        }
        vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            finalizarPorEstadoActual(server);
            return;
        }

        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            if (!this.llegados.contains(uuid) && sp.getZ() >= origen.getZ() + Z_META) {
                this.llegados.add(uuid);
                this.capturasRojo.remove(uuid);
                MomentoLugoServerManager.broadcast(server, "§a[Momento Lugo] §e" + sp.getScoreboardName()
                        + " §acruzó la meta (#" + this.llegados.size() + ")!");
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 0.85F, 1.2F);
                MomentoLugoServerManager.enviarTitulo(sp, "§a§l¡META!", "§7Puesto #" + this.llegados.size(), 2, 24, 6);
            }
        }

        if (this.llegados.size() >= this.cupoGanadores) {
            MomentoLugoServerManager.finalizarConGanadores(server, this.llegados, false);
            return;
        }

        boolean hayCorredoresEnPista = false;
        for (ServerPlayer sp : vivos) {
            if (!this.llegados.contains(sp.getUUID())) {
                hayCorredoresEnPista = true;
                break;
            }
        }
        if (!hayCorredoresEnPista) {
            finalizarPorEstadoActual(server);
            return;
        }

        this.tiempoRestante--;
        if (this.tiempoRestante <= 0) {
            finalizarPorEstadoActual(server);
            return;
        }

        this.luzTicks--;
        this.luzTranscurrida++;

        int segGlobal = Math.max(0, (this.tiempoRestante + 19) / 20);
        if (this.luz == Luz.VERDE) {
            if (this.luzTranscurrida % 10 == 0) {
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.55F, 1.3F);
            }
            for (ServerPlayer sp : vivos) {
                int pct = Math.clamp((int) Math.round(((sp.getZ() - origen.getZ()) / (double) Z_META) * 100.0D), 0, 100);
                sp.sendOverlayMessage(Component.literal("§a§l● LUZ VERDE §8| §eTiempo: " + segGlobal + "s §8| §7Meta: " + pct + "%"));
            }
            if (this.luzTicks <= 0) {
                cambiarALuzAmarilla(server, level, origen, vivos);
            }
        } else if (this.luz == Luz.AMARILLA) {
            if (this.luzTranscurrida == this.luzDuracion / 2) {
                MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_BELL.value(), 0.95F, 1.15F);
            }
            MomentoLugoServerManager.enviarActionBarGlobal(server, "§e§l● ¡FRENA! §8| §eTiempo: " + segGlobal + "s");
            if (this.luzTicks <= 0) {
                cambiarALuzRoja(server, level, origen);
            }
        } else {
            MomentoLugoServerManager.enviarActionBarGlobal(server, "§c§l● ¡QUIETO! §8| §eTiempo: " + segGlobal + "s");
            if (this.luzTranscurrida == GRACIA_ROJA_TICKS && !this.capturaTomada) {
                this.capturaTomada = true;
                for (ServerPlayer sp : vivos) {
                    if (!this.llegados.contains(sp.getUUID())) {
                        this.capturasRojo.put(sp.getUUID(), new PosRotSnapshot(sp.getX(), sp.getY(), sp.getZ(), sp.getYRot(), sp.getXRot()));
                    }
                }
            } else if (this.luzTranscurrida > GRACIA_ROJA_TICKS && this.capturaTomada) {
                for (ServerPlayer sp : new ArrayList<>(vivos)) {
                    UUID uuid = sp.getUUID();
                    if (this.llegados.contains(uuid)) {
                        continue;
                    }
                    PosRotSnapshot snap = this.capturasRojo.get(uuid);
                    if (snap == null) {
                        continue;
                    }
                    double dx = sp.getX() - snap.x();
                    double dz = sp.getZ() - snap.z();
                    double horiz = Math.sqrt(dx * dx + dz * dz);
                    double dy = Math.abs(sp.getY() - snap.y());
                    float dYaw = Math.abs(Mth.wrapDegrees(sp.getYRot() - snap.yaw()));
                    float dPitch = Math.abs(sp.getXRot() - snap.pitch());

                    if (horiz > 0.16D || dy > 0.16D || dYaw > 20.0F || dPitch > 20.0F) {
                        level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 18, 0.35D, 0.5D, 0.35D, 0.04D);
                        level.sendParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 16, 0.35D, 0.5D, 0.35D, 0.04D);
                        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7F, 1.25F);
                        this.capturasRojo.remove(uuid);
                        MomentoLugoServerManager.eliminarParticipante(server, sp, "se movió en Luz Roja");
                    }
                }
            }
            if (this.luzTicks <= 0) {
                cambiarALuzVerde(server, level, origen, vivos);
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
        if (player != null) {
            this.capturasRojo.remove(player.getUUID());
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.capturasRojo.clear();
    }
}
