package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.LugoDiceAccionPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public class LugoDiceMinijuego implements MinijuegoLugo {

    private static final int TICKS_RESPIRO_INICIAL = 16;
    private static final int TICKS_ESPERA_RONDA = 24;
    private static final int TICKS_AMAGUE = 11;
    private static final int TICKS_PAUSA_AMAGUE = 9;
    private static final int TICKS_VEREDICTO = 46;
    private static final int TICKS_CELEBRACION = 56;
    private static final int META_UN_JUGADOR = 10;

    private record SlotBalsa(int cx, int cy, int cz) {
    }

    private static final class Sala {
        final int numero;
        final int cx;
        final int cz;
        final double hostX;
        final double hostY;
        final double hostZ;
        final List<SlotBalsa> balsas;

        Sala(int numero, int cx, int cz, double hostX, double hostY, double hostZ, List<SlotBalsa> balsas) {
            this.numero = numero;
            this.cx = cx;
            this.cz = cz;
            this.hostX = hostX;
            this.hostY = hostY;
            this.hostZ = hostZ;
            this.balsas = balsas;
        }
    }

    private static final class DatosJugador {
        int salaIndex;
        SlotBalsa balsa;
        int eleccion = LugoDiceSyncPayload.ELECCION_NINGUNA;
        int resultado = LugoDiceSyncPayload.RESULTADO_PENDIENTE;
        boolean balsaAbierta = false;
        boolean eliminadoPendiente = false;
        boolean splashEmitido = false;
        int ticksDesdeCaida = 0;
        int ticksPostSplash = 0;

        DatosJugador(int salaIndex, SlotBalsa balsa) {
            this.salaIndex = salaIndex;
            this.balsa = balsa;
        }
    }

    private enum EstadoInterno {
        RESPIRO_INICIAL,
        ESPERA,
        AMAGUE,
        PAUSA_POST_AMAGUE,
        ORDEN,
        VEREDICTO,
        CELEBRACION
    }

    private final RandomSource random = RandomSource.create();
    private final List<Sala> salas = new ArrayList<>();
    private final Map<UUID, DatosJugador> datosPorJugador = new LinkedHashMap<>();
    private final List<UUID> finalistasRonda = new ArrayList<>();
    private final List<UUID> ganadoresPendientes = new ArrayList<>();
    private final Set<UUID> yaEliminados = new HashSet<>();

    private int totalSlots = 1;
    private int baseY;
    private int ox;
    private int oz;
    private boolean coordenadasCalculadas = false;
    private boolean orientacionInicialAplicada = false;
    private boolean granFinalActiva = false;

    private boolean modoUnJugador = false;
    private int cupoGanadores = 1;
    private int ronda = 0;
    private int tierActual = 1;
    private int rondasSobrevividas = 0;
    private int ordenActual = LugoDiceAccionPayload.BANDERA_BLANCA;
    private int colorAmagueActual = LugoDiceAccionPayload.BANDERA_BLANCA;
    private int amaguesRestantes = 0;
    private int ticksOrdenBase = 52;

    private EstadoInterno estado = EstadoInterno.ESPERA;
    private int ticksEnFase = 0;
    private int duracionFaseTicks = 24;
    private int ticksBanderas = 0;
    private boolean empateTotalRonda = false;
    private boolean derrotaUnJugador = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.LUGO_DICE;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.totalSlots = Math.max(1, Math.min(20, totalParticipantes));
    }

    private void calcularCoordenadas(ServerLevel level, BlockPos origen) {
        this.ox = origen.getX();
        this.oz = origen.getZ();
        this.baseY = Math.max(level.getMinY() + 18, Math.min(origen.getY(), level.getMaxY() - 26));
        this.coordenadasCalculadas = true;
    }

    private void generarSalas() {
        this.salas.clear();
        int numSalas = this.totalSlots <= 5 ? 1 : (this.totalSlots <= 10 ? 2 : (this.totalSlots <= 15 ? 3 : 4));
        int[][] centros = switch (numSalas) {
            case 1 -> new int[][]{{this.ox, this.oz}};
            case 2 -> new int[][]{{this.ox - 24, this.oz}, {this.ox + 24, this.oz}};
            case 3 -> new int[][]{{this.ox - 24, this.oz - 24}, {this.ox + 24, this.oz - 24}, {this.ox - 24, this.oz + 24}};
            default -> new int[][]{
                    {this.ox - 24, this.oz - 24},
                    {this.ox + 24, this.oz - 24},
                    {this.ox - 24, this.oz + 24},
                    {this.ox + 24, this.oz + 24}
            };
        };

        int[] offsets = {-8, -4, 0, 4, 8};
        for (int s = 0; s < centros.length; s++) {
            int rcx = centros[s][0];
            int rcz = centros[s][1];
            double hx = rcx + 0.5D;
            double hy = this.baseY + 1.5D;
            double hz = rcz - 6.5D;
            List<SlotBalsa> balsas = new ArrayList<>(5);
            for (int d : offsets) {
                balsas.add(new SlotBalsa(rcx + d, this.baseY, rcz + 6));
            }
            this.salas.add(new Sala(s + 1, rcx, rcz, hx, hy, hz, balsas));
        }
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        limpiarArena(level, origen);
        generarSalas();
        this.orientacionInicialAplicada = false;
        this.granFinalActiva = false;

        for (Sala sala : this.salas) {
            construirSala(level, sala);
        }
    }

    private void construirSala(ServerLevel level, Sala sala) {
        int rcx = sala.cx;
        int rcz = sala.cz;

        BlockState seaFloorA = Blocks.CONCRETE.blue().defaultBlockState();
        BlockState seaFloorB = Blocks.CONCRETE.cyan().defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState glassBlue = Blocks.STAINED_GLASS.blue().defaultBlockState();
        BlockState glassCyan = Blocks.STAINED_GLASS.cyan().defaultBlockState();
        BlockState glassLightBlue = Blocks.STAINED_GLASS.lightBlue().defaultBlockState();

        for (int x = rcx - 13; x <= rcx + 13; x++) {
            for (int z = rcz - 12; z <= rcz + 12; z++) {
                boolean luz = Math.floorMod(x - rcx, 4) == 0 && Math.floorMod(z - rcz, 4) == 0;
                level.setBlock(new BlockPos(x, this.baseY - 10, z), luz ? lantern : (((x + z) & 1) == 0 ? seaFloorA : seaFloorB), 2);
                level.setBlock(new BlockPos(x, this.baseY - 9, z), glassBlue, 2);
                boolean ola = Math.floorMod(x + z, 3) == 0;
                level.setBlock(new BlockPos(x, this.baseY - 7, z), ola ? glassLightBlue : glassCyan, 2);
            }
        }

        BlockState darkOak = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState spruce = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState log = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState black = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState ironBars = Blocks.IRON_BARS.defaultBlockState();
        BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        BlockState slab = Blocks.DARK_OAK_SLAB.defaultBlockState();
        BlockState woolWhite = Blocks.WOOL.white().defaultBlockState();
        BlockState woolRed = Blocks.WOOL.red().defaultBlockState();
        BlockState whiteConc = Blocks.CONCRETE.white().defaultBlockState();
        BlockState redConc = Blocks.CONCRETE.red().defaultBlockState();
        BlockState shroom = Blocks.SHROOMLIGHT.defaultBlockState();

        for (int z = rcz - 11; z <= rcz - 3; z++) {
            int halfW = z >= rcz - 4 ? 6 : (z == rcz - 5 ? 7 : 8);
            for (int x = rcx - halfW; x <= rcx + halfW; x++) {
                int ax = Math.abs(x - rcx);
                boolean edge = ax == halfW || z == rcz - 3 || z == rcz - 11;
                level.setBlock(new BlockPos(x, this.baseY - 2, z), darkOak, 2);
                level.setBlock(new BlockPos(x, this.baseY - 1, z), edge ? gold : darkOak, 2);
                level.setBlock(new BlockPos(x, this.baseY, z), edge ? gold : (((x + z) & 1) == 0 ? spruce : darkOak), 2);
                if (z >= rcz - 10 && z <= rcz - 4 && ax == halfW && z % 2 == 0) {
                    level.setBlock(new BlockPos(x, this.baseY - 2, z), ironBars, 2);
                    int side = x < rcx ? -1 : 1;
                    level.setBlock(new BlockPos(x + side, this.baseY - 1, z), black, 2);
                }
                if (z >= rcz - 10 && z <= rcz - 4 && ax == halfW) {
                    level.setBlock(new BlockPos(x, this.baseY + 1, z), fence, 2);
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(rcx + dx, this.baseY + 1, rcz - 7 + dz), slab, 2);
            }
        }

        for (int y = this.baseY + 1; y <= this.baseY + 14; y++) {
            level.setBlock(new BlockPos(rcx, y, rcz - 10), log, 2);
        }
        BlockState sailBlack = Blocks.CONCRETE.black().defaultBlockState();
        BlockState sailBlue = Blocks.DYED_TERRACOTTA.blue().defaultBlockState();
        for (int x = rcx - 6; x <= rcx + 6; x++) {
            for (int y = this.baseY + 5; y <= this.baseY + 13; y++) {
                boolean border = x == rcx - 6 || x == rcx + 6 || y == this.baseY + 5 || y == this.baseY + 13;
                int distCenter = Math.abs(x - rcx) + Math.abs(y - (this.baseY + 9));
                boolean accent = Math.abs(x - rcx) == 3 && y > this.baseY + 5 && y < this.baseY + 13;
                BlockState s;
                if (border || distCenter == 1 || distCenter == 0) {
                    s = border ? gold : (distCenter == 0 ? gold : sailBlue);
                } else if (accent) {
                    s = black;
                } else {
                    s = (Math.floorMod(y - this.baseY, 4) == 0) ? sailBlue : sailBlack;
                }
                level.setBlock(new BlockPos(x, y, rcz - 11), s, 2);
            }
        }

        level.setBlock(new BlockPos(rcx - 7, this.baseY + 1, rcz - 4), whiteConc, 2);
        level.setBlock(new BlockPos(rcx - 7, this.baseY + 2, rcz - 4), lantern, 2);
        level.setBlock(new BlockPos(rcx - 7, this.baseY + 3, rcz - 4), Blocks.BANNER.white().defaultBlockState(), 2);

        level.setBlock(new BlockPos(rcx + 7, this.baseY + 1, rcz - 4), redConc, 2);
        level.setBlock(new BlockPos(rcx + 7, this.baseY + 2, rcz - 4), shroom, 2);
        level.setBlock(new BlockPos(rcx + 7, this.baseY + 3, rcz - 4), Blocks.BANNER.red().defaultBlockState(), 2);

        for (SlotBalsa balsa : sala.balsas) {
            construirBalsa(level, balsa);
        }

        BlockState luz = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);
        int[] ys = {this.baseY + 3, this.baseY + 8};
        for (int wy : ys) {
            for (int x = rcx - 8; x <= rcx + 8; x += 4) {
                for (int z = rcz - 10; z <= rcz - 2; z += 4) {
                    colocarSiAire(level, new BlockPos(x, wy, z), luz);
                }
            }
        }
        for (SlotBalsa balsa : sala.balsas) {
            colocarSiAire(level, new BlockPos(balsa.cx, balsa.cy + 3, balsa.cz), luz);
        }
    }

    private void construirBalsa(ServerLevel level, SlotBalsa balsa) {
        BlockState spruce = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState oak = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState barrera = Blocks.BARRIER.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean center = dx == 0 && dz == 0;
                level.setBlock(new BlockPos(balsa.cx + dx, balsa.cy, balsa.cz + dz), center ? oak : spruce, 2);
            }
        }

        for (int dy = 1; dy <= 3; dy++) {
            for (int d = -1; d <= 1; d++) {
                colocarSiAire(level, new BlockPos(balsa.cx + d, balsa.cy + dy, balsa.cz - 2), barrera);
                colocarSiAire(level, new BlockPos(balsa.cx + d, balsa.cy + dy, balsa.cz + 2), barrera);
                colocarSiAire(level, new BlockPos(balsa.cx - 2, balsa.cy + dy, balsa.cz + d), barrera);
                colocarSiAire(level, new BlockPos(balsa.cx + 2, balsa.cy + dy, balsa.cz + d), barrera);
            }
        }
    }

    private void pintarBalsa(ServerLevel level, SlotBalsa balsa, BlockState state) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(balsa.cx + dx, balsa.cy, balsa.cz + dz), state, 2);
            }
        }
    }

    private void restaurarBalsa(ServerLevel level, SlotBalsa balsa) {
        BlockState spruce = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState oak = Blocks.OAK_PLANKS.defaultBlockState();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(balsa.cx + dx, balsa.cy, balsa.cz + dz), (dx == 0 && dz == 0) ? oak : spruce, 2);
            }
        }
    }

    private void destruirBalsa(ServerLevel level, SlotBalsa balsa) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(balsa.cx + dx, balsa.cy, balsa.cz + dz), air, 2);
            }
        }
        level.sendParticles(ParticleTypes.CLOUD, balsa.cx + 0.5D, balsa.cy + 0.4D, balsa.cz + 0.5D, 14, 0.7D, 0.18D, 0.7D, 0.06D);
    }

    private void colocarSiAire(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, state, 2);
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        calcularCoordenadas(level, origen);
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = this.ox - 42; x <= this.ox + 42; x++) {
            for (int z = this.oz - 42; z <= this.oz + 42; z++) {
                for (int y = this.baseY - 12; y <= this.baseY + 20; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    private int[] asignarSalaYBalsa(int indiceJugador, int totalJugadores) {
        int numSalas = Math.max(1, this.salas.size());
        int salaIdx = indiceJugador % numSalas;
        int balsaIdx = (indiceJugador / numSalas) % 5;
        if (numSalas == 1 && totalJugadores <= 5) {
            int start = (5 - totalJugadores) / 2;
            balsaIdx = Math.max(0, Math.min(4, start + indiceJugador));
        }
        return new int[]{salaIdx, balsaIdx};
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (this.salas.isEmpty()) {
            this.totalSlots = Math.max(1, Math.min(20, totalJugadores));
            this.ox = origen.getX();
            this.oz = origen.getZ();
            this.baseY = this.coordenadasCalculadas ? this.baseY : origen.getY();
            generarSalas();
        }
        int[] asig = asignarSalaYBalsa(indiceJugador, totalJugadores);
        SlotBalsa balsa = this.salas.get(asig[0]).balsas.get(asig[1]);
        return new Vec3(balsa.cx + 0.5D, balsa.cy + 1.0D, balsa.cz + 0.5D);
    }

    @Override
    public float getSpawnYawInicial() {
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(ServerPlayer player) {
        return 180.0F;
    }

    private void entregarBanderas(ServerPlayer sp) {
        ItemStack blanca = new ItemStack(Items.BANNER.white());
        blanca.set(DataComponents.CUSTOM_NAME, Component.literal("§f§lBANDERA BLANCA §7[Clic Izq.]"));
        ItemStack roja = new ItemStack(Items.BANNER.red());
        roja.set(DataComponents.CUSTOM_NAME, Component.literal("§c§lBANDERA ROJA §7[Clic Der.]"));
        sp.setItemSlot(EquipmentSlot.OFFHAND, blanca);
        sp.getInventory().setItem(0, roja);
        sp.getInventory().setSelectedSlot(0);
        sp.connection.send(new ClientboundSetHeldSlotPacket(0));
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        this.orientacionInicialAplicada = false;
        this.datosPorJugador.clear();
        if (this.salas.isEmpty()) {
            this.totalSlots = Math.max(1, Math.min(20, participantes.size()));
            generarSalas();
        }
        for (int i = 0; i < participantes.size(); i++) {
            ServerPlayer sp = participantes.get(i);
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            entregarBanderas(sp);
            int[] asig = asignarSalaYBalsa(i, participantes.size());
            SlotBalsa balsa = this.salas.get(asig[0]).balsas.get(asig[1]);
            this.datosPorJugador.put(sp.getUUID(), new DatosJugador(asig[0], balsa));
        }
        ServerLevel level = MomentoLugoServerManager.obtenerArenaLevel(server);
        if (level != null) {
            enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_ESPERA, 5000, false);
        }
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (!this.orientacionInicialAplicada && !vivos.isEmpty()) {
            this.orientacionInicialAplicada = true;
            for (ServerPlayer sp : vivos) {
                sp.setYRot(180.0F);
                sp.setYHeadRot(180.0F);
                sp.connection.teleport(new PositionMoveRotation(sp.position(), Vec3.ZERO, 180.0F, -10.0F), Set.of());
                entregarBanderas(sp);
            }
            enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_ESPERA, 5000, false);
        }
        mantenerEnBalsas(level, vivos);
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        calcularCoordenadas(level, origen);
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.modoUnJugador = participantes.size() <= 1;
        this.ronda = 0;
        this.rondasSobrevividas = 0;
        this.yaEliminados.clear();
        this.finalistasRonda.clear();
        this.ganadoresPendientes.clear();
        this.empateTotalRonda = false;
        this.derrotaUnJugador = false;
        this.ticksBanderas = 0;

        if (this.datosPorJugador.isEmpty()) {
            if (this.salas.isEmpty()) {
                this.totalSlots = Math.max(1, Math.min(20, participantes.size()));
                generarSalas();
            }
            for (int i = 0; i < participantes.size(); i++) {
                ServerPlayer sp = participantes.get(i);
                int[] asig = asignarSalaYBalsa(i, participantes.size());
                SlotBalsa balsa = this.salas.get(asig[0]).balsas.get(asig[1]);
                this.datosPorJugador.put(sp.getUUID(), new DatosJugador(asig[0], balsa));
            }
        }

        for (ServerPlayer sp : participantes) {
            sp.getInventory().clearContent();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            entregarBanderas(sp);
        }

        MomentoLugoServerManager.enviarTituloGlobal(server, "§a§l¡A JUGAR!", "", 2, 12, 6);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.85F, 1.15F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.MASTER, 0.7F, 1.35F, 0.03F)
        );
        MomentoLugoServerManager.broadcast(server, "§6[Lugo Dice] §fClic Izq. = Bandera Blanca | Clic Der. = Bandera Roja. Cuidado con los amagues!");

        this.estado = EstadoInterno.RESPIRO_INICIAL;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_RESPIRO_INICIAL;
        enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_ESPERA, TICKS_RESPIRO_INICIAL * 50, false);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        this.ticksBanderas++;
        if (this.ticksBanderas % 10 == 0) {
            for (ServerPlayer sp : vivos) {
                DatosJugador d = this.datosPorJugador.get(sp.getUUID());
                if (d != null && !d.balsaAbierta) {
                    if (!sp.getOffhandItem().is(Items.BANNER.white())
                            || !sp.getMainHandItem().is(Items.BANNER.red())
                            || sp.getInventory().getSelectedSlot() != 0) {
                        entregarBanderas(sp);
                    }
                }
            }
        }

        mantenerEnBalsas(level, vivos);
        procesarCaidas(server, level);

        this.ticksEnFase++;
        switch (this.estado) {
            case RESPIRO_INICIAL -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    iniciarSiguienteRonda(server, level);
                }
            }
            case ESPERA -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    avanzarDesdeEspera(server, level);
                }
            }
            case AMAGUE -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    this.estado = EstadoInterno.PAUSA_POST_AMAGUE;
                    this.ticksEnFase = 0;
                    this.duracionFaseTicks = TICKS_PAUSA_AMAGUE;
                    enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_ESPERA, TICKS_PAUSA_AMAGUE * 50, false);
                }
            }
            case PAUSA_POST_AMAGUE -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    avanzarDesdeEspera(server, level);
                }
            }
            case ORDEN -> {
                if (this.ticksEnFase >= this.duracionFaseTicks) {
                    iniciarVeredicto(server, level);
                }
            }
            case VEREDICTO -> tickVeredicto(server, level, vivos);
            case CELEBRACION -> tickCelebracion(server, level);
        }
    }

    private void mantenerEnBalsas(ServerLevel level, List<ServerPlayer> vivos) {
        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datosPorJugador.get(sp.getUUID());
            if (d == null || d.balsaAbierta) {
                continue;
            }
            double minX = d.balsa.cx - 0.8D;
            double maxX = d.balsa.cx + 1.8D;
            double minZ = d.balsa.cz - 0.8D;
            double maxZ = d.balsa.cz + 1.8D;
            double x = sp.getX();
            double y = sp.getY();
            double z = sp.getZ();
            double cx = Math.max(minX, Math.min(maxX, x));
            double cz = Math.max(minZ, Math.min(maxZ, z));
            if (Math.abs(cx - x) > 0.01D || Math.abs(cz - z) > 0.01D || y < d.balsa.cy + 0.5D || y > d.balsa.cy + 4.5D) {
                double cy = (y < d.balsa.cy + 0.5D || y > d.balsa.cy + 4.5D) ? d.balsa.cy + 1.0D : y;
                sp.setDeltaMovement(Vec3.ZERO);
                sp.resetFallDistance();
                sp.teleportTo(level, cx, cy, cz, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
        }
    }

    private void procesarCaidas(MinecraftServer server, ServerLevel level) {
        List<UUID> paraEliminar = new ArrayList<>();
        for (Map.Entry<UUID, DatosJugador> entry : this.datosPorJugador.entrySet()) {
            UUID uuid = entry.getKey();
            DatosJugador d = entry.getValue();
            if (!d.eliminadoPendiente || this.yaEliminados.contains(uuid)) {
                continue;
            }
            d.ticksDesdeCaida++;
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) {
                if (!d.splashEmitido && d.ticksDesdeCaida % 4 == 0 && d.ticksDesdeCaida <= 16) {
                    float flutePitch = Math.max(0.65F, 1.4F - (d.ticksDesdeCaida / 4) * 0.22F);
                    LugoJuiceHelper.sonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.75F, flutePitch);
                }
                if (!d.splashEmitido && sp.getY() <= this.baseY - 5.8D) {
                    d.splashEmitido = true;
                    d.ticksPostSplash = 0;
                    level.sendParticles(ParticleTypes.SPLASH, sp.getX(), this.baseY - 5.9D, sp.getZ(), 36, 0.8D, 0.3D, 0.8D, 0.18D);
                    level.sendParticles(ParticleTypes.BUBBLE_POP, sp.getX(), this.baseY - 5.9D, sp.getZ(), 24, 0.7D, 0.25D, 0.7D, 0.10D);
                    level.sendParticles(ParticleTypes.CLOUD, sp.getX(), this.baseY - 5.9D, sp.getZ(), 14, 0.6D, 0.2D, 0.6D, 0.05D);
                    LugoJuiceHelper.sonidoPosicional(level, sp.getX(), this.baseY - 5.9D, sp.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.1F, 0.95F);
                }
            }
            if (d.splashEmitido) {
                d.ticksPostSplash++;
            }
            if ((d.splashEmitido && d.ticksPostSplash >= 16) || d.ticksDesdeCaida >= 34) {
                paraEliminar.add(uuid);
            }
        }

        if (paraEliminar.isEmpty()) {
            return;
        }

        for (UUID uuid : paraEliminar) {
            this.yaEliminados.add(uuid);
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (this.modoUnJugador) {
                if (sp != null) {
                    sp.setDeltaMovement(Vec3.ZERO);
                    sp.removeAllEffects();
                    sp.resetFallDistance();
                }
                MomentoLugoServerManager.broadcast(server, "§e[Lugo Dice] Sobreviviste a §6" + this.rondasSobrevividas + " §erondas!");
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            if (sp != null) {
                DatosJugador d = this.datosPorJugador.get(uuid);
                String motivo = (d != null && d.resultado == LugoDiceSyncPayload.RESULTADO_AMAGUE)
                        ? "cayo en el amague de Lugo"
                        : "fallo la orden de Lugo";
                MomentoLugoServerManager.eliminarParticipante(server, sp, motivo);
            }
        }

        if (this.estado == EstadoInterno.CELEBRACION) {
            return;
        }
        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            this.ganadoresPendientes.clear();
            this.ganadoresPendientes.addAll(this.finalistasRonda);
            this.empateTotalRonda = true;
            iniciarCelebracion(server, level);
        } else if (restantes.size() <= this.cupoGanadores) {
            this.ganadoresPendientes.clear();
            for (ServerPlayer r : restantes) {
                this.ganadoresPendientes.add(r.getUUID());
            }
            iniciarCelebracion(server, level);
        }
    }

    private void verificarGranFinal(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        if (this.granFinalActiva || this.salas.size() < 2 || vivos.size() > 5 || vivos.isEmpty()) {
            return;
        }
        Set<Integer> salasVivas = new HashSet<>();
        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datosPorJugador.get(sp.getUUID());
            if (d != null) {
                salasVivas.add(d.salaIndex);
            }
        }
        if (salasVivas.size() < 2) {
            return;
        }
        this.granFinalActiva = true;
        Sala sala1 = this.salas.get(0);
        int start = (5 - vivos.size()) / 2;
        for (int i = 0; i < vivos.size(); i++) {
            ServerPlayer sp = vivos.get(i);
            DatosJugador d = this.datosPorJugador.get(sp.getUUID());
            if (d == null) {
                continue;
            }
            SlotBalsa destino = sala1.balsas.get(Math.max(0, Math.min(4, start + i)));
            d.salaIndex = 0;
            d.balsa = destino;
            d.balsaAbierta = false;
            restaurarBalsa(level, destino);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.teleportTo(level, destino.cx + 0.5D, destino.cy + 1.0D, destino.cz + 0.5D, Set.of(), 180.0F, -10.0F, true);
            entregarBanderas(sp);
        }
        MomentoLugoServerManager.enviarTituloGlobal(server, "§6§lGRAN FINAL", "§fTodos los finalistas a la Sala 1!", 2, 26, 8);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 1.0F, 1.25F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 0.9F, 1.4F, 0.02F)
        );
    }

    private void iniciarSiguienteRonda(MinecraftServer server, ServerLevel level) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        verificarGranFinal(server, level, vivos);

        this.ronda++;
        this.empateTotalRonda = false;
        this.derrotaUnJugador = false;
        this.finalistasRonda.clear();

        this.tierActual = this.ronda <= 2 ? 1 : (this.ronda <= 5 ? 2 : (this.ronda <= 8 ? 3 : 4));

        for (ServerPlayer sp : vivos) {
            this.finalistasRonda.add(sp.getUUID());
            DatosJugador d = this.datosPorJugador.get(sp.getUUID());
            if (d != null && !d.eliminadoPendiente) {
                d.eleccion = LugoDiceSyncPayload.ELECCION_NINGUNA;
                d.resultado = LugoDiceSyncPayload.RESULTADO_PENDIENTE;
                d.balsaAbierta = false;
                restaurarBalsa(level, d.balsa);
            }
        }

        this.ordenActual = this.random.nextBoolean()
                ? LugoDiceAccionPayload.BANDERA_BLANCA
                : LugoDiceAccionPayload.BANDERA_ROJA;

        this.amaguesRestantes = switch (this.tierActual) {
            case 1 -> 0;
            case 2 -> this.random.nextFloat() < 0.50F ? 1 : 0;
            case 3 -> this.random.nextFloat() < 0.75F ? (1 + this.random.nextInt(2)) : 0;
            default -> this.random.nextFloat() < 0.90F ? (1 + this.random.nextInt(3)) : 0;
        };

        this.ticksOrdenBase = switch (this.tierActual) {
            case 1 -> this.ronda == 1 ? 52 : 46;
            case 2 -> Math.max(34, 40 - (this.ronda - 3) * 3);
            case 3 -> Math.max(25, 30 - (this.ronda - 6) * 2);
            default -> Math.max(17, 22 - (this.ronda - 9) * 2);
        };

        this.estado = EstadoInterno.ESPERA;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_ESPERA_RONDA;
        enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_ESPERA, TICKS_ESPERA_RONDA * 50, false);
        actualizarHudYActionBar(server);
    }

    private void avanzarDesdeEspera(MinecraftServer server, ServerLevel level) {
        if (this.amaguesRestantes > 0) {
            this.amaguesRestantes--;
            this.colorAmagueActual = this.random.nextBoolean()
                    ? LugoDiceAccionPayload.BANDERA_BLANCA
                    : LugoDiceAccionPayload.BANDERA_ROJA;
            this.estado = EstadoInterno.AMAGUE;
            this.ticksEnFase = 0;
            this.duracionFaseTicks = TICKS_AMAGUE;
            int fasePayload = this.colorAmagueActual == LugoDiceAccionPayload.BANDERA_BLANCA
                    ? LugoDiceSyncPayload.FASE_AMAGUE_BLANCA
                    : LugoDiceSyncPayload.FASE_AMAGUE_ROJA;
            LugoJuiceHelper.sonidoCapasGlobal(
                    level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.7F, 1.45F, 0.05F)
            );
            enviarSyncTodos(server, level, fasePayload, TICKS_AMAGUE * 50, false);
            return;
        }

        this.estado = EstadoInterno.ORDEN;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = this.ticksOrdenBase;
        int fasePayload = this.ordenActual == LugoDiceAccionPayload.BANDERA_BLANCA
                ? LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                : LugoDiceSyncPayload.FASE_ORDEN_ROJA;
        float pitch = this.ordenActual == LugoDiceAccionPayload.BANDERA_BLANCA ? 1.32F : 0.96F;
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.95F, pitch, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 0.75F, pitch * 1.05F, 0.03F)
        );
        enviarSyncTodos(server, level, fasePayload, this.duracionFaseTicks * 50, false);
        actualizarHudYActionBar(server);
    }

    public void procesarAccion(MinecraftServer server, ServerLevel level, ServerPlayer sp, int bandera) {
        if (sp == null || (bandera != LugoDiceAccionPayload.BANDERA_BLANCA && bandera != LugoDiceAccionPayload.BANDERA_ROJA)) {
            return;
        }
        if (!MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())) {
            return;
        }
        DatosJugador d = this.datosPorJugador.get(sp.getUUID());
        if (d == null || d.balsaAbierta || d.eliminadoPendiente || d.eleccion != LugoDiceSyncPayload.ELECCION_NINGUNA) {
            return;
        }

        if (this.estado == EstadoInterno.AMAGUE) {
            d.eleccion = bandera;
            d.resultado = LugoDiceSyncPayload.RESULTADO_AMAGUE;
            d.balsaAbierta = true;
            d.eliminadoPendiente = true;
            d.splashEmitido = false;
            d.ticksDesdeCaida = 0;
            destruirBalsa(level, d.balsa);
            LugoJuiceHelper.sonidoPosicionalCapas(
                    level,
                    sp.getX(),
                    sp.getY(),
                    sp.getZ(),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.VILLAGER_NO, SoundSource.MASTER, 1.0F, 0.95F, 0.03F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.MASTER, 0.95F, 0.55F, 0.03F)
            );
            MomentoLugoServerManager.broadcast(server, "§c" + sp.getScoreboardName() + " cayo en el amague de Lugo!");
            int fasePayload = this.colorAmagueActual == LugoDiceAccionPayload.BANDERA_BLANCA
                    ? LugoDiceSyncPayload.FASE_AMAGUE_BLANCA
                    : LugoDiceSyncPayload.FASE_AMAGUE_ROJA;
            int remMs = Math.max(50, (this.duracionFaseTicks - this.ticksEnFase) * 50);
            enviarSyncTodos(server, level, fasePayload, remMs, false);
            return;
        }

        if (this.estado != EstadoInterno.ORDEN) {
            return;
        }

        d.eleccion = bandera;
        boolean acerto = bandera == this.ordenActual;
        if (acerto) {
            d.resultado = LugoDiceSyncPayload.RESULTADO_ACIERTO;
            pintarBalsa(level, d.balsa, Blocks.CONCRETE.lime().defaultBlockState());
            LugoJuiceHelper.sonidoPosicional(level, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.NOTE_BLOCK_PLING.value(), 0.9F, 1.4F);
        } else {
            d.resultado = LugoDiceSyncPayload.RESULTADO_FALLO;
            pintarBalsa(level, d.balsa, Blocks.CONCRETE.red().defaultBlockState());
            LugoJuiceHelper.sonidoPosicionalCapas(
                    level,
                    sp.getX(),
                    sp.getY(),
                    sp.getZ(),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.VILLAGER_NO, SoundSource.MASTER, 0.9F, 0.85F, 0.03F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.MASTER, 0.9F, 0.58F, 0.03F)
            );
        }

        int fasePayload = this.ordenActual == LugoDiceAccionPayload.BANDERA_BLANCA
                ? LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                : LugoDiceSyncPayload.FASE_ORDEN_ROJA;
        boolean todosRespondieron = true;
        for (ServerPlayer vivo : MomentoLugoServerManager.getParticipantesVivos(server)) {
            DatosJugador dv = this.datosPorJugador.get(vivo.getUUID());
            if (dv != null && !dv.eliminadoPendiente && dv.eleccion == LugoDiceSyncPayload.ELECCION_NINGUNA) {
                todosRespondieron = false;
                break;
            }
        }
        if (todosRespondieron && (this.duracionFaseTicks - this.ticksEnFase) > 9) {
            this.duracionFaseTicks = this.ticksEnFase + 9;
        }
        int remMs = Math.max(50, (this.duracionFaseTicks - this.ticksEnFase) * 50);
        enviarSyncTodos(server, level, fasePayload, remMs, false);
    }

    private void iniciarVeredicto(MinecraftServer server, ServerLevel level) {
        this.estado = EstadoInterno.VEREDICTO;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_VEREDICTO;

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int fallidosEstaRonda = 0;
        int activosEvaluados = 0;
        for (ServerPlayer sp : vivos) {
            DatosJugador d = this.datosPorJugador.get(sp.getUUID());
            if (d == null) {
                continue;
            }
            activosEvaluados++;
            if (d.resultado == LugoDiceSyncPayload.RESULTADO_PENDIENTE) {
                d.resultado = LugoDiceSyncPayload.RESULTADO_FALLO;
            }
            if (d.resultado == LugoDiceSyncPayload.RESULTADO_FALLO || d.resultado == LugoDiceSyncPayload.RESULTADO_AMAGUE) {
                fallidosEstaRonda++;
                if (!d.balsaAbierta) {
                    d.balsaAbierta = true;
                    d.eliminadoPendiente = true;
                    d.splashEmitido = false;
                    d.ticksDesdeCaida = 0;
                    destruirBalsa(level, d.balsa);
                    LugoJuiceHelper.sonidoPosicionalCapas(
                            level,
                            d.balsa.cx + 0.5D,
                            d.balsa.cy,
                            d.balsa.cz + 0.5D,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.VILLAGER_NO, SoundSource.MASTER, 0.9F, 0.85F, 0.03F),
                            new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.MASTER, 0.9F, 0.55F, 0.03F)
                    );
                }
            } else {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 8, 0.35D, 0.35D, 0.35D, 0.05D);
            }
        }

        if (!this.modoUnJugador && activosEvaluados > 0 && fallidosEstaRonda >= activosEvaluados) {
            this.empateTotalRonda = true;
        }
        if (this.modoUnJugador && fallidosEstaRonda > 0) {
            this.derrotaUnJugador = true;
        }

        enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_VEREDICTO, TICKS_VEREDICTO * 50, false);
        actualizarHudYActionBar(server);
    }

    private void tickVeredicto(MinecraftServer server, ServerLevel level, List<ServerPlayer> vivos) {
        boolean hayCaidaActiva = false;
        for (DatosJugador d : this.datosPorJugador.values()) {
            if (d.eliminadoPendiente) {
                hayCaidaActiva = true;
                break;
            }
        }
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            if (this.empateTotalRonda) {
                this.ganadoresPendientes.clear();
                this.ganadoresPendientes.addAll(this.finalistasRonda);
                MomentoLugoServerManager.broadcast(server, "§e[Lugo Dice] Todos fallaron la misma ronda! Victoria conjunta de los finalistas.");
                iniciarCelebracion(server, level);
                return;
            }
            if (this.derrotaUnJugador) {
                return;
            }
            if (!hayCaidaActiva || this.ticksEnFase >= this.duracionFaseTicks + 12) {
                this.rondasSobrevividas++;
                if (this.modoUnJugador && this.rondasSobrevividas >= META_UN_JUGADOR) {
                    this.ganadoresPendientes.clear();
                    for (ServerPlayer sp : vivos) {
                        this.ganadoresPendientes.add(sp.getUUID());
                    }
                    iniciarCelebracion(server, level);
                    return;
                }
                iniciarSiguienteRonda(server, level);
            }
        }
    }

    private void iniciarCelebracion(MinecraftServer server, ServerLevel level) {
        this.estado = EstadoInterno.CELEBRACION;
        this.ticksEnFase = 0;
        this.duracionFaseTicks = TICKS_CELEBRACION;
        Sala s0 = this.salas.get(0);
        LugoJuiceHelper.efectoVictoria(level, s0.hostX, s0.hostY + 1.0D, s0.hostZ + 3.0D);
        enviarSyncTodos(server, level, LugoDiceSyncPayload.FASE_CELEBRACION, TICKS_CELEBRACION * 50, true);
    }

    private void tickCelebracion(MinecraftServer server, ServerLevel level) {
        if (this.ticksEnFase % 14 == 0 && !this.salas.isEmpty()) {
            Sala s0 = this.salas.get(0);
            double fx = s0.hostX + (this.random.nextDouble() - 0.5D) * 14.0D;
            double fz = s0.hostZ + 2.0D + this.random.nextDouble() * 8.0D;
            level.sendParticles(ParticleTypes.FIREWORK, fx, s0.hostY + 7.5D, fz, 12, 0.35D, 0.35D, 0.35D, 0.14D);
        }
        if (this.ticksEnFase >= this.duracionFaseTicks) {
            if (!this.ganadoresPendientes.isEmpty()) {
                MomentoLugoServerManager.finalizarConGanadores(server, this.ganadoresPendientes, !this.empateTotalRonda);
            } else {
                MomentoLugoServerManager.finalizarSinGanadores(server);
            }
        }
    }

    private void actualizarHudYActionBar(MinecraftServer server) {
        int vivos = MomentoLugoServerManager.getParticipantesVivos(server).size();
        int seg = Math.max(0, (this.duracionFaseTicks - this.ticksEnFase + 19) / 20);
        String subtitulo = this.modoUnJugador
                ? "Ronda " + this.ronda + "/" + META_UN_JUGADOR + " | Tier " + this.tierActual
                : "Ronda #" + this.ronda + " | Tier " + this.tierActual + " | Vivos: " + vivos;
        MomentoLugoServerManager.enviarHudPersonalizado(server, subtitulo, seg, Math.max(1, this.duracionFaseTicks / 20), 0xE6B422);
        MomentoLugoServerManager.enviarActionBarGlobal(server, "§f[Izq] Blanca §8| §c[Der] Roja §8| §fVivos: §a" + vivos);
    }

    private void enviarSyncTodos(MinecraftServer server, ServerLevel level, int fase, int duracionMs, boolean enfocarCamara) {
        if (this.salas.isEmpty()) {
            return;
        }
        String dimId = level.dimension().identifier().toString();
        int vivosCount = MomentoLugoServerManager.getParticipantesVivos(server).size();
        int totalSalas = this.salas.size();

        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (!MomentoLugoServerManager.estaEnMomentoLugo(viewer.getUUID())) {
                continue;
            }
            DatosJugador dViewer = this.datosPorJugador.get(viewer.getUUID());
            int salaIdx = (dViewer != null && dViewer.salaIndex >= 0 && dViewer.salaIndex < totalSalas) ? dViewer.salaIndex : 0;
            Sala sala = this.salas.get(salaIdx);

            List<LugoDiceSyncPayload.EstadoJugador> estados = new ArrayList<>(5);
            for (Map.Entry<UUID, DatosJugador> entry : this.datosPorJugador.entrySet()) {
                UUID uuid = entry.getKey();
                DatosJugador d = entry.getValue();
                if (this.yaEliminados.contains(uuid) || d.salaIndex != salaIdx) {
                    continue;
                }
                ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
                double px = sp != null ? sp.getX() : d.balsa.cx + 0.5D;
                double py = sp != null ? sp.getY() : d.balsa.cy + 1.0D;
                double pz = sp != null ? sp.getZ() : d.balsa.cz + 0.5D;
                estados.add(new LugoDiceSyncPayload.EstadoJugador(uuid, px, py, pz, d.eleccion, d.resultado));
            }

            ServerPlayNetworking.send(viewer, new LugoDiceSyncPayload(
                    true,
                    dimId,
                    sala.hostX,
                    sala.hostY,
                    sala.hostZ,
                    fase,
                    duracionMs,
                    this.ronda,
                    this.tierActual,
                    vivosCount,
                    this.totalSlots,
                    sala.numero,
                    totalSalas,
                    enfocarCamara,
                    estados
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
        this.datosPorJugador.clear();
        this.yaEliminados.clear();
        LugoDiceSyncPayload off = LugoDiceSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.setDeltaMovement(Vec3.ZERO);
            sp.removeAllEffects();
            sp.resetFallDistance();
            ServerPlayNetworking.send(sp, off);
        }
    }
}
