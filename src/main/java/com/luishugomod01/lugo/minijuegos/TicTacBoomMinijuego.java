package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.TicTacBoomSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class TicTacBoomMinijuego implements MinijuegoLugo {

    private static final int SEPARACION_SALAS = 32;
    private static final int[] OFFSETS_SALA_X = new int[] { 0, SEPARACION_SALAS, -SEPARACION_SALAS, SEPARACION_SALAS * 2 };
    private static final int[] DETONADOR_X = new int[] { -4, -2, 0, 2, 4 };
    private static final int[] COLORES_RGB = new int[] { 0xE53935, 0x29B6F6, 0xF5F7FA, 0x66BB6A, 0xAB47BC };
    private static final String[] NOMBRES_COLOR = new String[] { "Rojo", "Celeste", "Blanco", "Verde Lima", "Morado" };
    private static final String[] CODIGOS_COLOR = new String[] { "§c", "§b", "§f", "§a", "§5" };

    private static final int TICKS_RECONSTRUYENDO = 30;
    private static final int TICKS_ELECCION_NORMAL = 240;
    private static final int TICKS_ELECCION_RAPIDA = 240;
    private static final int TICKS_CHISPA_CABLE = 26;
    private static final int TICKS_PAUSA_MORTAL = 24;
    private static final int TICKS_FAKEOUT_SEGURO = 7;
    private static final int TICKS_SEGURO = 32;
    private static final int TICKS_SOBRECARGA = 48;
    private static final int TICKS_DETONACION = 32;
    private static final float YAW_HACIA_BOMBA = 180.0F;
    private static final float BOMB_FACING_YAW = 0.0F;

    private enum FaseSala {
        INACTIVA,
        RECONSTRUYENDO,
        ELECCION,
        CHISPA_CABLE,
        PAUSA_MORTAL,
        FAKEOUT_SEGURO,
        SEGURO,
        SOBRECARGA,
        DETONACION
    }

    private enum ModoLuz {
        ENCENDIDA,
        ATENUADA,
        ALERTA_ROJA
    }

    private static final class Sala {
        final int id;
        final BlockPos centro;
        final List<UUID> cola = new ArrayList<>();
        final List<BlockPos> bloquesLamparas = new ArrayList<>();
        final boolean[] detonadorHabilitado = new boolean[5];
        final boolean[] detonadorDisponible = new boolean[5];
        int indiceTurno = 0;
        UUID jugadorEnTurno = null;
        FaseSala fase = FaseSala.INACTIVA;
        int ticksFase = 0;
        int maxTicksFase = TICKS_ELECCION_NORMAL;
        int cantidadDetonadores = 5;
        int trampaIndex = 0;
        int elegidoIndex = -1;
        int ultimoHoverIndex = -1;
        boolean activa = false;

        Sala(int id, BlockPos centro) {
            this.id = id;
            this.centro = centro;
        }

        int getConsolasMask() {
            int mask = 0;
            for (int i = 0; i < 5; i++) {
                if (this.detonadorHabilitado[i] && this.detonadorDisponible[i]) {
                    mask |= (1 << i);
                }
            }
            return mask;
        }

        double bombX() {
            return this.centro.getX() + 0.5D;
        }

        double bombY() {
            return this.centro.getY() + 5.2D;
        }

        double bombZ() {
            return this.centro.getZ() - 6.0D;
        }

        int contarDisponibles() {
            int c = 0;
            for (int i = 0; i < 5; i++) {
                if (this.detonadorHabilitado[i] && this.detonadorDisponible[i]) {
                    c++;
                }
            }
            return c;
        }
    }

    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final List<Sala> salas = new ArrayList<>();
    private final Map<UUID, Integer> salaPorJugador = new HashMap<>();
    private final Random random = new Random();

    private BlockPos ultimoOrigen = null;
    private int totalIniciales = 1;
    private int totalSalas = 1;
    private boolean granFinal = false;
    private boolean modoPruebaUnJugador = false;
    private boolean finalizado = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.porId("tic_tac_boom").orElse(null);
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    private int calcularCantidadSalas(int cantidadJugadores) {
        if (cantidadJugadores <= 5) {
            return 1;
        }
        if (cantidadJugadores <= 10) {
            return 2;
        }
        if (cantidadJugadores <= 15) {
            return 3;
        }
        return 4;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.totalIniciales = Math.max(1, totalParticipantes);
        this.totalSalas = calcularCantidadSalas(this.totalIniciales);
        this.modoPruebaUnJugador = this.totalIniciales == 1;
    }

    private Block getBloqueConcretoColor(int idx) {
        return switch (idx) {
            case 0 -> Blocks.CONCRETE.red();
            case 1 -> Blocks.CONCRETE.lightBlue();
            case 2 -> Blocks.CONCRETE.white();
            case 3 -> Blocks.CONCRETE.lime();
            default -> Blocks.CONCRETE.purple();
        };
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos imm = pos.immutable();
        this.bloquesConstruidos.add(imm);
        level.setBlock(imm, state, 2);
    }

    private void darActivador(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        sp.getInventory().clearContent();
        sp.inventoryMenu.broadcastChanges();
        sp.inventoryMenu.sendAllDataToRemote();
    }

    private void quitarActivador(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        sp.getInventory().clearContent();
        sp.inventoryMenu.broadcastChanges();
        sp.inventoryMenu.sendAllDataToRemote();
    }

    private void enviarSyncSala(MinecraftServer server, ServerLevel level, Sala sala, int estado, int colorRgb,
                                double cableX, double cableY, double cableZ, int duracionMs, boolean enfocarCamara) {
        if (server == null || level == null || sala == null) {
            return;
        }
        String dimId = level.dimension().identifier().toString();
        TicTacBoomSyncPayload payload = new TicTacBoomSyncPayload(
                true,
                dimId,
                sala.bombX(),
                sala.bombY(),
                sala.bombZ(),
                BOMB_FACING_YAW,
                estado,
                colorRgb,
                cableX,
                cableY,
                cableZ,
                duracionMs,
                enfocarCamara,
                sala.getConsolasMask(),
                sala.ultimoHoverIndex
        );
        for (UUID uuid : sala.cola) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
        for (ServerPlayer sp : level.players()) {
            if (sp.isSpectator() && !sala.cola.contains(sp.getUUID())
                    && sp.position().distanceToSqr(sala.bombX(), sala.bombY(), sala.bombZ()) <= 36.0D * 36.0D) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }

    private void enviarSyncInactivoJugador(ServerPlayer sp) {
        if (sp != null && !sp.hasDisconnected()) {
            ServerPlayNetworking.send(sp, TicTacBoomSyncPayload.inactivo());
        }
    }

    private void enviarSyncInactivoTodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        TicTacBoomSyncPayload off = TicTacBoomSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (sp != null && !sp.hasDisconnected()) {
                ServerPlayNetworking.send(sp, off);
            }
        }
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        if (participantes != null) {
            this.totalIniciales = Math.max(1, participantes.size());
            this.totalSalas = calcularCantidadSalas(this.totalIniciales);
            this.modoPruebaUnJugador = this.totalIniciales == 1;
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (origen != null) {
            this.ultimoOrigen = origen.immutable();
        }
        int numSalas = calcularCantidadSalas(Math.max(1, totalJugadores));
        int salaId = indiceJugador % numSalas;
        int posEnSala = indiceJugador / numSalas;
        int cx = origen.getX() + OFFSETS_SALA_X[salaId];
        double dx = ((posEnSala % 5) - 2) * 1.6D;
        return new Vec3(cx + 0.5D + dx, origen.getY() + 3.0D, origen.getZ() + 6.8D);
    }

    @Override
    public Vec3 getSpawnInicial(ServerPlayer player, BlockPos origen, int indiceJugador, int totalJugadores) {
        return getSpawnInicial(origen, indiceJugador, totalJugadores);
    }

    @Override
    public float getSpawnYawInicial() {
        return YAW_HACIA_BOMBA;
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        if (this.ultimoOrigen != null) {
            Vec3 spawn = getSpawnInicial(this.ultimoOrigen, indiceJugador, totalJugadores);
            int numSalas = calcularCantidadSalas(Math.max(1, totalJugadores));
            int salaId = indiceJugador % numSalas;
            double targetX = this.ultimoOrigen.getX() + OFFSETS_SALA_X[salaId] + 0.5D;
            double targetZ = this.ultimoOrigen.getZ() - 6.0D;
            double dx = targetX - spawn.x;
            double dz = targetZ - spawn.z;
            return (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI));
        }
        return YAW_HACIA_BOMBA;
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (server.getTickCount() % 5 != 0) {
            return;
        }
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int total = Math.max(1, vivos.size());
        int numSalas = calcularCantidadSalas(total);
        for (int i = 0; i < total; i++) {
            ServerPlayer sp = vivos.get(i);
            int salaId = i % numSalas;
            int cx = origen.getX() + OFFSETS_SALA_X[salaId];
            int cy = origen.getY();
            int cz = origen.getZ();
            boolean fuera = sp.getX() < cx - 6.5D || sp.getX() > cx + 7.5D
                    || sp.getZ() < cz + 5.6D || sp.getZ() > cz + 8.6D
                    || sp.getY() < cy + 2.5D || sp.getY() > cy + 6.0D;
            if (fuera) {
                Vec3 spawn = getSpawnInicial(origen, i, total);
                float yaw = getSpawnYawInicial(i, total);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, spawn.x, spawn.y, spawn.z, Set.of(), yaw, -10.0F, true);
            }
        }
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        this.ultimoOrigen = origen.immutable();
        this.salas.clear();

        int numSalas = Math.max(1, this.totalSalas);
        for (int i = 0; i < numSalas; i++) {
            BlockPos centro = origen.offset(OFFSETS_SALA_X[i], 0, 0).immutable();
            Sala sala = new Sala(i, centro);
            construirSala(level, sala);
            this.salas.add(sala);
        }
    }

    private void construirSala(ServerLevel level, Sala sala) {
        int cx = sala.centro.getX();
        int cy = sala.centro.getY();
        int cz = sala.centro.getZ();
        sala.bloquesLamparas.clear();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                boolean esEsquinaRecortada = Math.abs(dx) == 9 && (dz == -10 || dz == 9);
                if (esEsquinaRecortada) {
                    continue;
                }
                boolean esParedX = Math.abs(dx) == 9;
                boolean esParedZ = dz == -10 || dz == 9;
                boolean esPared = esParedX || esParedZ;
                boolean esFoso = dz >= -9 && dz <= -3 && Math.abs(dx) <= 6;

                if (esFoso && !esPared) {
                    colocarBloque(level, new BlockPos(cx + dx, cy - 1, cz + dz), Blocks.LAVA.defaultBlockState());
                    colocarBloque(level, new BlockPos(cx + dx, cy, cz + dz), Blocks.STAINED_GLASS.gray().defaultBlockState());
                } else {
                    colocarBloque(level, new BlockPos(cx + dx, cy - 1, cz + dz),
                            (!esPared && ((Math.abs(dx) + Math.abs(dz)) % 3 == 0))
                                    ? Blocks.SEA_LANTERN.defaultBlockState()
                                    : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                    Block piso;
                    if (esPared) {
                        piso = Blocks.POLISHED_BLACKSTONE;
                    } else if (dz == -2 && Math.abs(dx) <= 7) {
                        piso = ((dx & 1) == 0) ? Blocks.CONCRETE.yellow() : Blocks.CONCRETE.black();
                    } else if ((Math.abs(dx) == 8 && dz >= -8 && dz <= 4) || (dz == 4 && Math.abs(dx) <= 8)) {
                        piso = (((dx + dz) & 1) == 0) ? Blocks.CONCRETE.yellow() : Blocks.CONCRETE.black();
                    } else if (Math.abs(dx) <= 5 && dz >= 1 && dz <= 3) {
                        piso = Blocks.POLISHED_DEEPSLATE;
                    } else {
                        piso = ((dx + dz) & 1) == 0 ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE;
                    }
                    colocarBloque(level, new BlockPos(cx + dx, cy, cz + dz), piso.defaultBlockState());
                }

                if (esPared) {
                    BlockState cobre = Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState();
                    for (int dy = 1; dy <= 12; dy++) {
                        boolean esColumnaLava = esParedX && (Math.abs(dz + 6) <= 1 || Math.abs(dz + 1) <= 1 || Math.abs(dz - 4) <= 1) && dy >= 2 && dy <= 9;
                        boolean esPilar = (Math.abs(dx) >= 8 && Math.abs(dz) >= 8)
                                || (esParedZ && dz == -10 && (Math.abs(dx) == 6 || Math.abs(dx) == 3));
                        if (esColumnaLava) {
                            colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + dz), Blocks.LAVA.defaultBlockState());
                        } else if (esPilar && (dy == 2 || dy == 6 || dy == 10)) {
                            colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + dz), Blocks.GOLD_BLOCK.defaultBlockState());
                        } else if (esPilar) {
                            colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                        } else if (dy == 1 || dy == 12) {
                            colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + dz), cobre);
                        } else {
                            Block mat = ((dx + dy + dz) & 1) == 0 ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE;
                            colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + dz), mat.defaultBlockState());
                        }
                    }
                }

                colocarBloque(level, new BlockPos(cx + dx, cy + 13, cz + dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            }
        }

        for (int zCol : new int[] { -7, -6, -5, -2, -1, 0, 3, 4, 5 }) {
            for (int dy = 2; dy <= 9; dy++) {
                colocarBloque(level, new BlockPos(cx - 8, cy + dy, cz + zCol), Blocks.IRON_BARS.defaultBlockState());
                colocarBloque(level, new BlockPos(cx + 8, cy + dy, cz + zCol), Blocks.IRON_BARS.defaultBlockState());
            }
        }

        for (int dx = -6; dx <= 6; dx++) {
            colocarBloque(level, new BlockPos(cx + dx, cy + 1, cz - 3), Blocks.IRON_BARS.defaultBlockState());
        }

        for (int lx : new int[] { -7, 7 }) {
            for (int lz : new int[] { -6, -1, 4 }) {
                BlockPos lampPos = new BlockPos(cx + lx, cy + 11, cz + lz).immutable();
                colocarBloque(level, lampPos, Blocks.SEA_LANTERN.defaultBlockState());
                sala.bloquesLamparas.add(lampPos);
            }
        }

        construirPedestalReactor(level, sala);

        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = 1; dy <= 12; dy++) {
                colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz - 1), Blocks.BARRIER.defaultBlockState());
            }
        }
        for (int dx = -8; dx <= 8; dx++) {
            boolean esDetonador = false;
            for (int detX : DETONADOR_X) {
                if (dx == detX) {
                    esDetonador = true;
                    break;
                }
            }
            if (!esDetonador) {
                for (int dy = 1; dy <= 12; dy++) {
                    colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz), Blocks.BARRIER.defaultBlockState());
                }
            }
        }

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = 5; dz <= 8; dz++) {
                colocarBloque(level, new BlockPos(cx + dx, cy + 1, cz + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                Block pisoGrada = ((dx + dz) & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.SMOOTH_STONE;
                colocarBloque(level, new BlockPos(cx + dx, cy + 2, cz + dz), pisoGrada.defaultBlockState());
            }
            colocarBloque(level, new BlockPos(cx + dx, cy + 3, cz + 5), Blocks.STAINED_GLASS.lightGray().defaultBlockState());
            colocarBloque(level, new BlockPos(cx + dx, cy + 4, cz + 5), Blocks.STAINED_GLASS.lightGray().defaultBlockState());
            for (int dy = 5; dy <= 12; dy++) {
                colocarBloque(level, new BlockPos(cx + dx, cy + dy, cz + 5), Blocks.BARRIER.defaultBlockState());
            }
        }
        for (int dz = 6; dz <= 8; dz++) {
            for (int sx : new int[] { -7, 7 }) {
                colocarBloque(level, new BlockPos(cx + sx, cy + 3, cz + dz), Blocks.STAINED_GLASS.lightGray().defaultBlockState());
                colocarBloque(level, new BlockPos(cx + sx, cy + 4, cz + dz), Blocks.STAINED_GLASS.lightGray().defaultBlockState());
                for (int dy = 5; dy <= 12; dy++) {
                    colocarBloque(level, new BlockPos(cx + sx, cy + dy, cz + dz), Blocks.BARRIER.defaultBlockState());
                }
            }
        }
        colocarBloque(level, new BlockPos(cx - 6, cy + 2, cz + 7), Blocks.SEA_LANTERN.defaultBlockState());
        colocarBloque(level, new BlockPos(cx + 6, cy + 2, cz + 7), Blocks.SEA_LANTERN.defaultBlockState());

        for (int i = 0; i < 5; i++) {
            sala.detonadorHabilitado[i] = true;
            sala.detonadorDisponible[i] = true;
            actualizarBloquesDetonador(level, sala, i, true, true, false);
        }
    }

    private void construirPedestalReactor(ServerLevel level, Sala sala) {
        int cx = sala.centro.getX();
        int cy = sala.centro.getY();
        int cz = sala.centro.getZ();
        BlockState cobre = Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -9; dz <= -3; dz++) {
                int rx = dx;
                int rz = dz + 6;
                int d2 = rx * rx + rz * rz;
                if (d2 <= 10) {
                    Block mat = d2 >= 8 ? Blocks.IRON_BLOCK : Blocks.POLISHED_BLACKSTONE;
                    colocarBloque(level, new BlockPos(cx + dx, cy + 1, cz + dz), mat.defaultBlockState());
                }
                if (d2 <= 5) {
                    colocarBloque(level, new BlockPos(cx + dx, cy + 2, cz + dz), d2 >= 4 ? Blocks.GOLD_BLOCK.defaultBlockState() : cobre);
                }
            }
        }
        colocarBloque(level, new BlockPos(cx, cy + 2, cz - 6), Blocks.MAGMA_BLOCK.defaultBlockState());
        colocarBloque(level, new BlockPos(cx - 2, cy + 2, cz - 6), Blocks.MAGMA_BLOCK.defaultBlockState());
        colocarBloque(level, new BlockPos(cx + 2, cy + 2, cz - 6), Blocks.MAGMA_BLOCK.defaultBlockState());
    }

    private void pintarLamparasSala(ServerLevel level, Sala sala, ModoLuz modo, boolean rojo) {
        if (level == null || sala == null) {
            return;
        }
        for (int i = 0; i < sala.bloquesLamparas.size(); i++) {
            BlockPos pos = sala.bloquesLamparas.get(i);
            BlockState state = switch (modo) {
                case ATENUADA -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
                case ALERTA_ROJA -> rojo ? Blocks.REDSTONE_BLOCK.defaultBlockState() : Blocks.CRYING_OBSIDIAN.defaultBlockState();
                default -> Blocks.SEA_LANTERN.defaultBlockState();
            };
            level.setBlock(pos, state, 2);
        }
    }

    private List<BlockPos> obtenerRutaCable(Sala sala, int idx) {
        List<BlockPos> ruta = new ArrayList<>();
        int cx = sala.centro.getX();
        int cy = sala.centro.getY();
        int cz = sala.centro.getZ();
        int dx = DETONADOR_X[idx];
        for (int z = -1; z >= -3; z--) {
            ruta.add(new BlockPos(cx + dx, cy, cz + z).immutable());
        }
        int step = dx < 0 ? 1 : (dx > 0 ? -1 : 0);
        if (step != 0) {
            for (int x = dx + step; x != 0; x += step) {
                ruta.add(new BlockPos(cx + x, cy, cz - 3).immutable());
            }
        }
        return ruta;
    }

    private void actualizarBloquesDetonador(ServerLevel level, Sala sala, int idx, boolean habilitado, boolean disponible, boolean apagadoGris) {
        int cx = sala.centro.getX();
        int cy = sala.centro.getY();
        int cz = sala.centro.getZ();
        int dx = DETONADOR_X[idx];

        Block colorBlock = getBloqueConcretoColor(idx);
        BlockPos basePos = new BlockPos(cx + dx, cy + 1, cz);
        BlockPos botonPos = new BlockPos(cx + dx, cy + 2, cz);

        if (!habilitado) {
            colocarBloque(level, basePos, Blocks.BARRIER.defaultBlockState());
            colocarBloque(level, botonPos, Blocks.BARRIER.defaultBlockState());
        } else if (disponible) {
            colocarBloque(level, basePos, colorBlock.defaultBlockState());
            level.setBlock(botonPos, Blocks.AIR.defaultBlockState(), 2);
        } else {
            colocarBloque(level, basePos, (apagadoGris ? Blocks.CONCRETE.gray() : colorBlock).defaultBlockState());
            level.setBlock(botonPos, Blocks.AIR.defaultBlockState(), 2);
        }

        Block wireBlock = (habilitado && !apagadoGris) ? colorBlock : Blocks.CONCRETE.gray();
        for (BlockPos wirePos : obtenerRutaCable(sala, idx)) {
            colocarBloque(level, wirePos, wireBlock.defaultBlockState());
        }
    }

    private void prepararRondaSala(ServerLevel level, Sala sala) {
        int vivosSala = sala.cola.size();
        if (this.modoPruebaUnJugador && this.totalIniciales == 1) {
            sala.cantidadDetonadores = 5;
        } else {
            sala.cantidadDetonadores = Math.min(5, Math.max(3, vivosSala + 1));
        }
        for (int i = 0; i < 5; i++) {
            boolean hab = i < sala.cantidadDetonadores;
            sala.detonadorHabilitado[i] = hab;
            sala.detonadorDisponible[i] = hab;
            actualizarBloquesDetonador(level, sala, i, hab, hab, !hab);
        }
        sala.trampaIndex = this.random.nextInt(sala.cantidadDetonadores);
        sala.elegidoIndex = -1;
        pintarLamparasSala(level, sala, ModoLuz.ENCENDIDA, false);
    }

    private void teletransportarAGrada(ServerLevel level, Sala sala, ServerPlayer sp, int slotIndex) {
        if (sp == null || sp.hasDisconnected()) {
            return;
        }
        quitarActivador(sp);
        double dx = ((slotIndex % 5) - 2) * 1.6D;
        double dz = 6.8D + ((slotIndex / 5) % 2) * 1.2D;
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0F;
        sp.teleportTo(level, sala.centro.getX() + 0.5D + dx, sala.centro.getY() + 3.0D, sala.centro.getZ() + dz,
                Set.of(), YAW_HACIA_BOMBA, -10.0F, true);
    }

    private void teletransportarATurno(ServerLevel level, Sala sala, ServerPlayer sp) {
        if (sp == null || sp.hasDisconnected()) {
            return;
        }
        darActivador(sp);
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0F;
        sp.teleportTo(level, sala.centro.getX() + 0.5D, sala.centro.getY() + 1.0D, sala.centro.getZ() + 3.2D,
                Set.of(), YAW_HACIA_BOMBA, -10.0F, true);
    }

    private void iniciarReconstruccion(MinecraftServer server, ServerLevel level, Sala sala, boolean reconstruirConsolas) {
        limpiarMuertosDeSala(server, sala);
        if (sala.cola.isEmpty()) {
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
            sala.jugadorEnTurno = null;
            return;
        }
        if (reconstruirConsolas) {
            prepararRondaSala(level, sala);
        }
        if (sala.indiceTurno >= sala.cola.size()) {
            sala.indiceTurno = 0;
        }
        UUID uuid = sala.cola.get(sala.indiceTurno);
        sala.jugadorEnTurno = uuid;
        sala.elegidoIndex = -1;
        sala.fase = FaseSala.RECONSTRUYENDO;
        sala.ticksFase = TICKS_RECONSTRUYENDO;
        sala.maxTicksFase = TICKS_RECONSTRUYENDO;
        pintarLamparasSala(level, sala, ModoLuz.ENCENDIDA, false);

        ServerPlayer turnoSp = server.getPlayerList().getPlayer(uuid);
        String nombre = turnoSp != null ? turnoSp.getScoreboardName() : "...";
        int waitIdx = 0;
        for (UUID id : sala.cola) {
            ServerPlayer sp = server.getPlayerList().getPlayer(id);
            if (sp == null) {
                continue;
            }
            if (id.equals(uuid)) {
                teletransportarATurno(level, sala, sp);
                enviarTituloJugador(sp, "§e§l¡TU TURNO!", "§7Prepárate para elegir una consola", 2, 24, 4);
            } else {
                teletransportarAGrada(level, sala, sp, waitIdx++);
                enviarTituloJugador(sp, "§eTurno de §f" + nombre, "§7Observa el anfiteatro", 2, 22, 4);
            }
        }

        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_RECONSTRUYENDO, 0xFFC107,
                sala.bombX(), sala.bombY(), sala.bombZ(), TICKS_RECONSTRUYENDO * 50, false);

        LugoJuiceHelper.sonidoPosicionalCapas(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                new LugoJuiceHelper.CapaSonido(SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8F, 1.15F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.75F, 1.25F, 0.02F));

        if (this.granFinal || this.totalSalas == 1) {
            int seg = (this.granFinal ? TICKS_ELECCION_RAPIDA : TICKS_ELECCION_NORMAL) / 20;
            MomentoLugoServerManager.enviarHudPersonalizado(server,
                    "§ePreparando turno de §f" + nombre + "...", seg, seg, 0xFFD54F);
        }
    }

    private void abrirFaseEleccion(MinecraftServer server, ServerLevel level, Sala sala) {
        limpiarMuertosDeSala(server, sala);
        if (sala.cola.isEmpty()) {
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
            sala.jugadorEnTurno = null;
            return;
        }
        if (sala.indiceTurno >= sala.cola.size()) {
            sala.indiceTurno = 0;
        }
        UUID uuid = sala.cola.get(sala.indiceTurno);
        sala.jugadorEnTurno = uuid;
        sala.elegidoIndex = -1;
        sala.fase = FaseSala.ELECCION;
        int vivosTotales = MomentoLugoServerManager.getParticipantesVivos(server).size();
        boolean rapida = this.granFinal || vivosTotales <= 3;
        sala.maxTicksFase = rapida ? TICKS_ELECCION_RAPIDA : TICKS_ELECCION_NORMAL;
        sala.ticksFase = sala.maxTicksFase;
        pintarLamparasSala(level, sala, ModoLuz.ENCENDIDA, false);

        int waitIdx = 0;
        ServerPlayer turnoSp = null;
        for (UUID id : sala.cola) {
            ServerPlayer sp = server.getPlayerList().getPlayer(id);
            if (sp == null) {
                continue;
            }
            if (id.equals(uuid)) {
                turnoSp = sp;
                teletransportarATurno(level, sala, sp);
                enviarTituloJugador(sp, "§e§l¡ELIGE!", "§7Clic derecho en un color", 1, 14, 3);
            } else {
                teletransportarAGrada(level, sala, sp, waitIdx++);
            }
        }

        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_IDLE, 0xFFC107,
                sala.bombX(), sala.bombY(), sala.bombZ(), sala.maxTicksFase * 50, false);

        if (this.granFinal || this.totalSalas == 1) {
            String n = turnoSp != null ? turnoSp.getScoreboardName() : "...";
            int seg = sala.maxTicksFase / 20;
            MomentoLugoServerManager.enviarHudPersonalizado(server,
                    (this.granFinal ? "§6GRAN FINAL" : "§eVivos: " + vivosTotales) + " §8| §7Turno: §f" + n,
                    seg, seg, this.granFinal ? 0xFFD54F : 0xFF5722);
        }
    }

    private void limpiarMuertosDeSala(MinecraftServer server, Sala sala) {
        sala.cola.removeIf(uuid -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            return sp == null || sp.hasDisconnected() || !MomentoLugoServerManager.getParticipantesVivos(server).contains(sp);
        });
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        if (level != null) {
            if (level.getServer() != null) {
                enviarSyncInactivoTodos(level.getServer());
            }
            for (BlockPos pos : this.bloquesConstruidos) {
                if (!level.getBlockState(pos).getFluidState().isEmpty()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
            for (BlockPos pos : this.bloquesConstruidos) {
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        this.bloquesConstruidos.clear();
        for (Sala sala : this.salas) {
            sala.bloquesLamparas.clear();
            sala.cola.clear();
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
        }
        this.salas.clear();
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.ultimoOrigen = origen != null ? origen.immutable() : this.ultimoOrigen;
        this.salaPorJugador.clear();
        this.granFinal = false;
        this.finalizado = false;

        if (this.salas.isEmpty()) {
            construirArena(level, origen);
        }

        for (Sala sala : this.salas) {
            sala.cola.clear();
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
        }

        List<ServerPlayer> ordenados = new ArrayList<>(participantes);
        Collections.shuffle(ordenados, this.random);
        int numSalas = this.salas.size();

        for (int i = 0; i < ordenados.size(); i++) {
            ServerPlayer sp = ordenados.get(i);
            int salaId = i % numSalas;
            Sala sala = this.salas.get(salaId);
            sala.cola.add(sp.getUUID());
            this.salaPorJugador.put(sp.getUUID(), salaId);
            quitarActivador(sp);
        }

        LugoJuiceHelper.sonidoCapasGlobal(level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.85F, 1.15F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.85F, 1.3F, 0.02F));

        for (Sala sala : this.salas) {
            if (!sala.cola.isEmpty()) {
                sala.activa = true;
                sala.indiceTurno = 0;
                iniciarReconstruccion(server, level, sala, true);
            }
        }
    }

    private int buscarConsolaPorRaycast(Sala sala, ServerPlayer player, double maxDist) {
        if (sala == null || player == null) {
            return -1;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().normalize().scale(maxDist));
        int cx = sala.centro.getX();
        int cy = sala.centro.getY();
        int cz = sala.centro.getZ();

        int mejorIdx = -1;
        double mejorDistSq = Double.MAX_VALUE;
        for (int i = 0; i < sala.cantidadDetonadores; i++) {
            if (!sala.detonadorHabilitado[i] || !sala.detonadorDisponible[i]) {
                continue;
            }
            AABB box = new AABB(
                    cx + DETONADOR_X[i] - 0.12D, cy + 0.95D, cz - 0.12D,
                    cx + DETONADOR_X[i] + 1.12D, cy + 2.85D, cz + 1.12D
            );
            var hit = box.clip(eye, end);
            if (hit.isPresent()) {
                double dSq = eye.distanceToSqr(hit.get());
                if (dSq < mejorDistSq) {
                    mejorDistSq = dSq;
                    mejorIdx = i;
                }
            }
        }
        return mejorIdx;
    }

    private void intentarClickConsola(MinecraftServer server, ServerLevel level, ServerPlayer player, BlockPos posDirecto) {
        if (this.finalizado || player == null) {
            return;
        }
        Integer salaId = this.salaPorJugador.get(player.getUUID());
        if (salaId == null || salaId < 0 || salaId >= this.salas.size()) {
            return;
        }
        Sala sala = this.salas.get(salaId);
        if (!sala.activa || sala.fase != FaseSala.ELECCION || !player.getUUID().equals(sala.jugadorEnTurno)) {
            return;
        }
        if (posDirecto != null) {
            int cx = sala.centro.getX();
            int cy = sala.centro.getY();
            int cz = sala.centro.getZ();
            for (int i = 0; i < sala.cantidadDetonadores; i++) {
                if (!sala.detonadorHabilitado[i] || !sala.detonadorDisponible[i]) {
                    continue;
                }
                if (posDirecto.getX() == cx + DETONADOR_X[i] && posDirecto.getZ() == cz
                        && posDirecto.getY() >= cy + 1 && posDirecto.getY() <= cy + 2) {
                    seleccionarDetonador(server, level, sala, i, false);
                    return;
                }
            }
        }
        int porRay = buscarConsolaPorRaycast(sala, player, 5.5D);
        if (porRay >= 0) {
            seleccionarDetonador(server, level, sala, porRay, false);
        }
    }

    @Override
    public void alInteractuarBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
        intentarClickConsola(server, level, player, pos);
    }

    @Override
    public void alAtacarEnArena(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos) {
        intentarClickConsola(server, level, player, pos);
    }

    @Override
    public void alUsarItem(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, InteractionHand hand, ItemStack stack) {
        intentarClickConsola(server, level, player, null);
    }

    private void seleccionarDetonador(MinecraftServer server, ServerLevel level, Sala sala, int idx, boolean automatico) {
        if (idx < 0 || idx >= 5 || !sala.detonadorHabilitado[idx] || !sala.detonadorDisponible[idx]) {
            return;
        }
        sala.elegidoIndex = idx;
        sala.detonadorDisponible[idx] = false;
        sala.ultimoHoverIndex = -1;
        sala.fase = FaseSala.CHISPA_CABLE;
        sala.ticksFase = TICKS_CHISPA_CABLE;
        sala.maxTicksFase = TICKS_CHISPA_CABLE;

        actualizarBloquesDetonador(level, sala, idx, true, false, false);

        ServerPlayer turno = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
        if (turno != null) {
            quitarActivador(turno);
        }

        double cableX = sala.centro.getX() + DETONADOR_X[idx] + 0.5D;
        double cableY = sala.centro.getY() + 1.4D;
        double cableZ = sala.centro.getZ() + 0.5D;
        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_CHISPA_CABLE, COLORES_RGB[idx],
                cableX, cableY, cableZ, TICKS_CHISPA_CABLE * 50, true);

        LugoJuiceHelper.sonidoPosicionalCapas(level, cableX, cableY, cableZ,
                new LugoJuiceHelper.CapaSonido(SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.9F, 0.78F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.95F, 0.65F, 0.03F));

        String nombre = turno != null ? turno.getScoreboardName() : "Alguien";
        if (automatico) {
            enviarMensajeSala(server, sala, "§c¡Se acabó el tiempo! Selección automática: " + CODIGOS_COLOR[idx] + "§l" + NOMBRES_COLOR[idx]);
        } else {
            enviarMensajeSala(server, sala, "§8[§6Tic-Tac Boom§8] §f" + nombre + " §7activó " + CODIGOS_COLOR[idx] + "§l" + NOMBRES_COLOR[idx]);
        }
    }

    private int elegirColorDisponibleAleatorio(Sala sala) {
        List<Integer> opciones = new ArrayList<>();
        for (int i = 0; i < sala.cantidadDetonadores; i++) {
            if (sala.detonadorHabilitado[i] && sala.detonadorDisponible[i]) {
                opciones.add(i);
            }
        }
        if (opciones.isEmpty()) {
            return -1;
        }
        return opciones.get(this.random.nextInt(opciones.size()));
    }

    private void actualizarHoverSocial(MinecraftServer server, ServerLevel level, Sala sala, ServerPlayer turno) {
        if (turno == null) {
            return;
        }
        int nuevoHover = buscarConsolaPorRaycast(sala, turno, 9.0D);
        if (nuevoHover >= 0) {
            int cx = sala.centro.getX();
            int cy = sala.centro.getY();
            int cz = sala.centro.getZ();
            LugoJuiceHelper.anilloParticulas(level, cx + DETONADOR_X[nuevoHover] + 0.5D, cy + 2.15D, cz + 0.5D, 0.72D, COLORES_RGB[nuevoHover], 8);
        }
        if (nuevoHover != sala.ultimoHoverIndex) {
            sala.ultimoHoverIndex = nuevoHover;
            int color = nuevoHover >= 0 ? COLORES_RGB[nuevoHover] : 0xFFC107;
            enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_IDLE, color,
                    sala.bombX(), sala.bombY(), sala.bombZ(), sala.maxTicksFase * 50, false);
        }
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.finalizado) {
            return;
        }

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            this.finalizado = true;
            enviarSyncInactivoTodos(server);
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        if (!this.modoPruebaUnJugador && vivos.size() == 1 && !haySalaEnDetonacion()) {
            this.finalizado = true;
            enviarSyncInactivoTodos(server);
            ServerPlayer ganador = vivos.get(0);
            quitarActivador(ganador);
            LugoJuiceHelper.efectoVictoria(ganador);
            MomentoLugoServerManager.finalizarConGanadores(server, List.of(ganador.getUUID()));
            return;
        }

        if (this.totalSalas > 1 && !this.granFinal && vivos.size() <= 5 && vivos.size() > 1 && !haySalaEnDetonacion()) {
            activarGranFinal(server, level, vivos);
        }

        for (Sala sala : this.salas) {
            if (!sala.activa) {
                continue;
            }
            tickSala(server, level, sala);
        }

        if (server.getTickCount() % 5 == 0) {
            for (Sala sala : this.salas) {
                if (!sala.activa) {
                    continue;
                }
                int cx = sala.centro.getX();
                int cy = sala.centro.getY();
                int cz = sala.centro.getZ();
                int waitIdx = 0;
                for (UUID uuid : sala.cola) {
                    ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
                    if (sp == null || sp.hasDisconnected()) {
                        continue;
                    }
                    if (!uuid.equals(sala.jugadorEnTurno)) {
                        boolean fueraGrada = sp.getX() < cx - 6.0D || sp.getX() > cx + 7.0D
                                || sp.getZ() < cz + 5.6D || sp.getZ() > cz + 8.6D
                                || sp.getY() < cy + 2.5D || sp.getY() > cy + 6.0D;
                        if (fueraGrada) {
                            teletransportarAGrada(level, sala, sp, waitIdx);
                        }
                        waitIdx++;
                    } else if (sala.fase == FaseSala.ELECCION) {
                        boolean fueraPasillo = sp.getX() < cx - 7.4D || sp.getX() > cx + 8.4D
                                || sp.getZ() < cz + 0.95D || sp.getZ() > cz + 4.45D
                                || sp.getY() < cy + 0.5D || sp.getY() > cy + 3.5D;
                        if (fueraPasillo) {
                            teletransportarATurno(level, sala, sp);
                        }
                    }
                }
            }
        }

        if (server.getTickCount() % 20 == 0) {
            actualizarHudSuperior(server, vivos);
        }

        if (server.getTickCount() % 10 == 0) {
            for (Sala sala : this.salas) {
                if (!sala.activa) {
                    continue;
                }
                int restantes = sala.contarDisponibles();
                ServerPlayer turnoSp = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
                String nombreTurno = turnoSp != null ? turnoSp.getScoreboardName() : "...";
                int seg = Math.max(0, (sala.ticksFase + 19) / 20);

                for (UUID uuid : sala.cola) {
                    ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
                    if (sp == null) {
                        continue;
                    }
                    int hover = sala.ultimoHoverIndex;
                    boolean hoverValido = hover >= 0 && hover < sala.cantidadDetonadores
                            && sala.detonadorHabilitado[hover] && sala.detonadorDisponible[hover];
                    String msg = switch (sala.fase) {
                        case RECONSTRUYENDO -> "§ePreparando turno de §f" + nombreTurno + "...";
                        case ELECCION -> uuid.equals(sala.jugadorEnTurno)
                                ? (hoverValido
                                        ? "§e§l¡TU TURNO! §fClic derecho para activar " + CODIGOS_COLOR[hover] + NOMBRES_COLOR[hover] + " §c(" + seg + "s)"
                                        : "§e§l¡TU TURNO! §fClic derecho en un color §c(" + seg + "s)")
                                : "§7Turno de §f" + nombreTurno + " §8| §7Consolas: §e" + restantes;
                        case PAUSA_MORTAL -> "§7...";
                        case SOBRECARGA -> "§c§l>> ¡SOBRECARGA INMINENTE! <<";
                        case SEGURO -> "§a§l¡SEGURO! §7- El cable "
                                + (sala.elegidoIndex >= 0 ? CODIGOS_COLOR[sala.elegidoIndex] + NOMBRES_COLOR[sala.elegidoIndex] : "")
                                + " §7era inofensivo";
                        default -> "§7Turno de §f" + nombreTurno + " §8| §7Consolas: §e" + restantes;
                    };
                    sp.sendOverlayMessage(Component.literal(msg));
                }
            }
        }
    }

    private boolean haySalaEnDetonacion() {
        for (Sala s : this.salas) {
            if (s.activa && s.fase == FaseSala.DETONACION) {
                return true;
            }
        }
        return false;
    }

    private void actualizarHudSuperior(MinecraftServer server, List<ServerPlayer> vivos) {
        String sub;
        int seg = 0;
        int totalSeg = 12;
        if (this.granFinal || this.totalSalas == 1) {
            Sala s0 = this.salas.isEmpty() ? null : this.salas.get(0);
            if (s0 != null && s0.jugadorEnTurno != null) {
                ServerPlayer sp = server.getPlayerList().getPlayer(s0.jugadorEnTurno);
                String n = sp != null ? sp.getScoreboardName() : "...";
                if (s0.fase == FaseSala.RECONSTRUYENDO) {
                    sub = "§ePreparando turno de §f" + n + "...";
                    seg = (this.granFinal ? TICKS_ELECCION_RAPIDA : TICKS_ELECCION_NORMAL) / 20;
                    totalSeg = seg;
                } else {
                    sub = (this.granFinal ? "§6GRAN FINAL" : "§eVivos: " + vivos.size()) + " §8| §7Turno: §f" + n;
                    seg = s0.fase == FaseSala.ELECCION ? Math.max(0, (s0.ticksFase + 19) / 20) : 0;
                    totalSeg = Math.max(1, s0.maxTicksFase / 20);
                }
            } else {
                sub = "§6Vivos: " + vivos.size();
            }
        } else {
            sub = "§eSalas activas: " + contarSalasActivas() + " §8| §fVivos: " + vivos.size();
            for (Sala s : this.salas) {
                if (s.activa && s.fase == FaseSala.ELECCION) {
                    seg = Math.max(seg, (s.ticksFase + 19) / 20);
                    totalSeg = Math.max(1, s.maxTicksFase / 20);
                }
            }
        }
        MomentoLugoServerManager.enviarHudPersonalizado(server, sub, seg, totalSeg, this.granFinal ? 0xFFD54F : 0xFF5722);
    }

    private void tickSala(MinecraftServer server, ServerLevel level, Sala sala) {
        limpiarMuertosDeSala(server, sala);
        if (sala.cola.isEmpty()) {
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
            sala.jugadorEnTurno = null;
            return;
        }

        if (sala.ticksFase > 0) {
            sala.ticksFase--;
        }

        switch (sala.fase) {
            case RECONSTRUYENDO -> {
                if (sala.ticksFase <= 0) {
                    abrirFaseEleccion(server, level, sala);
                }
            }
            case ELECCION -> {
                ServerPlayer turno = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
                if (turno == null) {
                    abrirFaseEleccion(server, level, sala);
                    return;
                }
                if (sala.ticksFase % 3 == 0) {
                    actualizarHoverSocial(server, level, sala, turno);
                }
                if (sala.ticksFase > 0 && sala.ticksFase <= 100 && sala.ticksFase % 20 == 0) {
                    boolean alt = ((sala.ticksFase / 20) & 1) == 0;
                    LugoJuiceHelper.sonidoPosicional(level, turno.getX(), turno.getY() + 1.0D, turno.getZ(),
                            SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.65F, alt ? 1.15F : 0.92F, 0.01F);
                }
                if (sala.ticksFase <= 0) {
                    int azar = elegirColorDisponibleAleatorio(sala);
                    if (azar >= 0) {
                        seleccionarDetonador(server, level, sala, azar, true);
                    } else {
                        iniciarReconstruccion(server, level, sala, true);
                    }
                }
            }
            case CHISPA_CABLE -> {
                if (sala.ticksFase % 4 == 0) {
                    float prog = 1.0F - ((float) sala.ticksFase / (float) Math.max(1, sala.maxTicksFase));
                    LugoJuiceHelper.sonidoPosicional(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                            SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.78F, 0.85F + prog * 0.85F, 0.02F);
                }
                if (sala.ticksFase <= 0) {
                    sala.fase = FaseSala.PAUSA_MORTAL;
                    sala.ticksFase = TICKS_PAUSA_MORTAL;
                    sala.maxTicksFase = TICKS_PAUSA_MORTAL;
                    pintarLamparasSala(level, sala, ModoLuz.ATENUADA, false);
                    enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_PAUSA_MORTAL, 0x06060A,
                            sala.bombX(), sala.bombY(), sala.bombZ(), TICKS_PAUSA_MORTAL * 50, true);
                }
            }
            case PAUSA_MORTAL -> {
                if (sala.ticksFase == 19 || sala.ticksFase == 7) {
                    LugoJuiceHelper.sonidoPosicional(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                            SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.95F, sala.ticksFase == 7 ? 1.15F : 0.92F, 0.01F);
                }
                if (sala.ticksFase <= 0) {
                    resolverDespuesDePausa(server, level, sala);
                }
            }
            case FAKEOUT_SEGURO -> {
                if (sala.ticksFase <= 0) {
                    activarSeguro(server, level, sala);
                }
            }
            case SEGURO -> {
                if (sala.ticksFase <= 0) {
                    sala.indiceTurno = (sala.indiceTurno + 1) % Math.max(1, sala.cola.size());
                    if (sala.contarDisponibles() <= 1) {
                        enviarTituloSala(server, sala, "§e§l¡BOMBA REINICIADA!", "§7Nuevas consolas activas", 2, 26, 6);
                        iniciarReconstruccion(server, level, sala, true);
                    } else {
                        abrirFaseEleccion(server, level, sala);
                    }
                }
            }
            case SOBRECARGA -> {
                int div = sala.ticksFase > 26 ? 5 : (sala.ticksFase > 12 ? 3 : 2);
                boolean rojo = ((sala.ticksFase / div) % 2) == 0;
                pintarLamparasSala(level, sala, ModoLuz.ALERTA_ROJA, rojo);
                if (sala.ticksFase > 3) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, sala.bombX(), sala.bombY(), sala.bombZ(), 6, 2.5D, 2.2D, 2.5D, 0.08D);
                    if (sala.ticksFase % div == 0) {
                        float prog = 1.0F - ((float) sala.ticksFase / (float) TICKS_SOBRECARGA);
                        LugoJuiceHelper.sonidoPosicionalCapas(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.9F, 1.0F + prog * 0.95F, 0.02F),
                                new LugoJuiceHelper.CapaSonido(SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.8F, 1.05F + prog * 0.55F, 0.03F));
                    }
                }
                if (sala.ticksFase == 22) {
                    enviarMensajeSala(server, sala, "§c§l>> ¡SOBRECARGA INMINENTE! <<");
                }
                if (sala.ticksFase <= 0) {
                    detonarSala(server, level, sala);
                }
            }
            case DETONACION -> {
                ServerPlayer vicClamp = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
                if (vicClamp != null && vicClamp.getZ() > sala.centro.getZ() + 4.1D) {
                    vicClamp.setDeltaMovement(0.0D, vicClamp.getDeltaMovement().y, 0.0D);
                    vicClamp.teleportTo(level, vicClamp.getX(), vicClamp.getY(), sala.centro.getZ() + 4.1D,
                            Set.of(), vicClamp.getYRot(), vicClamp.getXRot(), false);
                }
                if (sala.ticksFase <= 0) {
                    ServerPlayer victima = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
                    if (victima != null) {
                        enviarSyncInactivoJugador(victima);
                        MomentoLugoServerManager.eliminarParticipante(server, victima, "detonó la Mega-Bomba en ¡Tic-Tac Boom!");
                    }
                    sala.jugadorEnTurno = null;
                    limpiarMuertosDeSala(server, sala);
                    if (sala.cola.isEmpty()) {
                        sala.activa = false;
                        sala.fase = FaseSala.INACTIVA;
                        return;
                    }
                    iniciarReconstruccion(server, level, sala, true);
                }
            }
            default -> {
            }
        }
    }

    private void resolverDespuesDePausa(MinecraftServer server, ServerLevel level, Sala sala) {
        if (sala.elegidoIndex == sala.trampaIndex) {
            sala.fase = FaseSala.SOBRECARGA;
            sala.ticksFase = TICKS_SOBRECARGA;
            sala.maxTicksFase = TICKS_SOBRECARGA;
            pintarLamparasSala(level, sala, ModoLuz.ALERTA_ROJA, true);
            enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_SOBRECARGA, 0xFF2222,
                    sala.bombX(), sala.bombY(), sala.bombZ(), TICKS_SOBRECARGA * 50, true);
            LugoJuiceHelper.sonidoPosicional(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 1.0F, 0.9F, 0.02F);
            return;
        }
        sala.fase = FaseSala.FAKEOUT_SEGURO;
        sala.ticksFase = TICKS_FAKEOUT_SEGURO;
        sala.maxTicksFase = TICKS_FAKEOUT_SEGURO;
        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_FAKEOUT_SEGURO, COLORES_RGB[Math.max(0, sala.elegidoIndex)],
                sala.bombX(), sala.bombY(), sala.bombZ(), TICKS_FAKEOUT_SEGURO * 50, true);
        LugoJuiceHelper.sonidoPosicional(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.65F, 1.15F, 0.02F);
    }

    private void activarSeguro(MinecraftServer server, ServerLevel level, Sala sala) {
        int idx = Math.max(0, sala.elegidoIndex);
        sala.fase = FaseSala.SEGURO;
        sala.ticksFase = TICKS_SEGURO;
        sala.maxTicksFase = TICKS_SEGURO;
        actualizarBloquesDetonador(level, sala, idx, true, false, true);
        pintarLamparasSala(level, sala, ModoLuz.ENCENDIDA, false);

        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_SEGURO, 0x2EE66B,
                sala.bombX(), sala.bombY(), sala.bombZ(), TICKS_SEGURO * 50, true);

        level.sendParticles(ParticleTypes.CLOUD, sala.bombX(), sala.bombY(), sala.bombZ() + 1.2D, 22, 2.0D, 1.4D, 1.0D, 0.05D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sala.centro.getX() + DETONADOR_X[idx] + 0.5D, sala.centro.getY() + 2.0D, sala.centro.getZ() + 0.5D,
                14, 0.45D, 0.45D, 0.45D, 0.05D);
        LugoJuiceHelper.sonidoPosicionalCapas(level, sala.bombX(), sala.bombY(), sala.bombZ(),
                new LugoJuiceHelper.CapaSonido(SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8F, 1.15F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.9F, 1.25F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.85F, 1.5F, 0.02F));

        enviarMensajeSala(server, sala, "§a§l¡SEGURO! §7- El cable " + CODIGOS_COLOR[idx] + NOMBRES_COLOR[idx] + " §7era inofensivo");
    }

    private void detonarSala(MinecraftServer server, ServerLevel level, Sala sala) {
        double bx = sala.bombX();
        double by = sala.bombY();
        double bz = sala.bombZ();

        pintarLamparasSala(level, sala, ModoLuz.ATENUADA, false);
        enviarSyncSala(server, level, sala, TicTacBoomSyncPayload.ESTADO_DETONACION, 0xFF3B30,
                bx, by, bz, TICKS_DETONACION * 50, true);

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, bx, by, bz, 4, 1.6D, 1.2D, 1.6D, 0.0D);
        level.sendParticles(ParticleTypes.LAVA, bx, by, bz, 36, 2.8D, 2.2D, 2.2D, 0.18D);
        level.sendParticles(ParticleTypes.FLAME, bx, by, bz, 38, 2.5D, 2.0D, 2.0D, 0.14D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, bx, by, bz, 28, 2.4D, 1.8D, 2.0D, 0.06D);
        level.sendParticles(new DustParticleOptions(0xFF5722, 1.4F), bx, by, bz, 18, 2.2D, 1.6D, 1.8D, 0.04D);

        LugoJuiceHelper.ondaSuelo(level, bx, sala.centro.getY() + 1.15D, sala.centro.getZ() - 3.0D, 1.5F, 14.0F, 650, 0xFF3B30);
        LugoJuiceHelper.efectoExplosionCosmetica(level, bx, by - 1.5D, bz + 1.5D, 5.0F, 0xFF3B30);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.9F, 0.76F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.65F, 0.85F, 0.04F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 0.65F, 0.92F, 0.04F)
        );

        ServerPlayer victima = sala.jugadorEnTurno != null ? server.getPlayerList().getPlayer(sala.jugadorEnTurno) : null;
        if (victima != null) {
            quitarActivador(victima);
            victima.setDeltaMovement(0.0D, 0.72D, 0.55D);
            victima.needsSync = true;
        }

        sala.fase = FaseSala.DETONACION;
        sala.ticksFase = TICKS_DETONACION;
        sala.maxTicksFase = TICKS_DETONACION;
    }

    private void activarGranFinal(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        this.granFinal = true;
        MomentoLugoServerManager.enviarTituloGlobal(server, "§6§l✦ GRAN FINAL ✦", "§e¡Todos al Anfiteatro Central!", 4, 44, 10);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.9F, 1.1F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 0.85F, 1.0F, 0.02F)
        );

        for (Sala s : this.salas) {
            s.cola.clear();
            s.activa = false;
            s.fase = FaseSala.INACTIVA;
            s.jugadorEnTurno = null;
        }

        Sala central = this.salas.get(0);
        List<ServerPlayer> barajados = new ArrayList<>(vivos);
        Collections.shuffle(barajados, this.random);
        for (int i = 0; i < barajados.size(); i++) {
            ServerPlayer sp = barajados.get(i);
            central.cola.add(sp.getUUID());
            this.salaPorJugador.put(sp.getUUID(), 0);
            teletransportarAGrada(level, central, sp, i);
        }
        central.activa = true;
        central.indiceTurno = 0;
        iniciarReconstruccion(server, level, central, true);
    }

    private int contarSalasActivas() {
        int c = 0;
        for (Sala s : this.salas) {
            if (s.activa && !s.cola.isEmpty()) {
                c++;
            }
        }
        return c;
    }

    private void enviarTituloSala(MinecraftServer server, Sala sala, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        ClientboundSetTitlesAnimationPacket anim = new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut);
        ClientboundSetTitleTextPacket t = new ClientboundSetTitleTextPacket(Component.literal(title));
        ClientboundSetSubtitleTextPacket st = new ClientboundSetSubtitleTextPacket(Component.literal(subtitle));
        for (UUID uuid : sala.cola) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) {
                sp.connection.send(anim);
                sp.connection.send(t);
                sp.connection.send(st);
            }
        }
    }

    private void enviarTituloJugador(ServerPlayer sp, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        if (sp == null) {
            return;
        }
        sp.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
        sp.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
        sp.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle)));
    }

    private void enviarMensajeSala(MinecraftServer server, Sala sala, String msg) {
        Component comp = Component.literal(msg);
        for (UUID uuid : sala.cola) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) {
                sp.sendSystemMessage(comp);
            }
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        quitarActivador(player);
        enviarSyncInactivoJugador(player);
        UUID uuid = player.getUUID();
        Integer salaId = this.salaPorJugador.remove(uuid);
        if (salaId == null || salaId < 0 || salaId >= this.salas.size()) {
            return;
        }
        Sala sala = this.salas.get(salaId);
        int idx = sala.cola.indexOf(uuid);
        if (idx >= 0) {
            sala.cola.remove(idx);
            if (idx < sala.indiceTurno) {
                sala.indiceTurno = Math.max(0, sala.indiceTurno - 1);
            }
        }
        if (uuid.equals(sala.jugadorEnTurno)) {
            sala.jugadorEnTurno = null;
            if ((sala.fase == FaseSala.RECONSTRUYENDO || sala.fase == FaseSala.ELECCION)
                    && player.level() instanceof ServerLevel level && level.getServer() != null) {
                abrirFaseEleccion(level.getServer(), level, sala);
            }
        }
        if (sala.cola.isEmpty()) {
            sala.activa = false;
            sala.fase = FaseSala.INACTIVA;
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        enviarSyncInactivoTodos(server);
        if (server != null) {
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                quitarActivador(sp);
            }
        }
        this.salaPorJugador.clear();
        for (Sala s : this.salas) {
            s.cola.clear();
            s.activa = false;
            s.fase = FaseSala.INACTIVA;
            s.jugadorEnTurno = null;
        }
        this.finalizado = true;
    }
}
