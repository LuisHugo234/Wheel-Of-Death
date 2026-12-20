package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class ConstruirMemoriaMinijuego implements MinijuegoLugo {

    private static final int DIR_NORTH = 0;
    private static final int DIR_SOUTH = 1;
    private static final int DIR_WEST = 2;
    private static final int DIR_EAST = 3;

    private static final int ALTURA_PAD = 6;
    private static final int TOTAL_CELDAS = 5 * 5 * ALTURA_PAD;

    private static final int TICKS_DESINTEGRAR = 24;
    private static final int TICKS_ESCANEO = 60;
    private static final int TICKS_RESULTADO = 60;
    private static final int TICKS_CELEBRACION = 56;
    private static final int TICKS_ATRASO_TODOS_PERFECTOS = 36;

    private enum FaseRonda {
        INACTIVA,
        MEMORIZAR,
        DESINTEGRAR,
        CONSTRUIR,
        ESCANEO,
        RESULTADO_RONDA,
        CELEBRACION_FINAL
    }

    private static final class Isla {
        final int indice;
        final int cx;
        final int baseY;
        final int cz;
        final int padMinX;
        final int padMinY;
        final int padMinZ;
        final int inwardDir;
        final float spawnYaw;
        final float facingYaw;
        UUID duenoUuid = null;
        boolean activa = false;
        boolean destruida = false;
        boolean completado = false;
        boolean pendienteVerificar = false;
        int tickCompletado = Integer.MAX_VALUE;
        int correctos = 0;
        int incorrectos = 0;
        int faltantes = 0;
        int porcentaje = 0;
        int estadoResultado = ConstruirMemoriaSyncPayload.RESULTADO_NORMAL;
        int[] celdasEval = new int[TOTAL_CELDAS];
        long ultimoAvisoLimite = -100L;

        Isla(int indice, int cx, int baseY, int cz, int inwardDir) {
            this.indice = indice;
            this.cx = cx;
            this.baseY = baseY;
            this.cz = cz;
            this.padMinX = cx - 2;
            this.padMinY = baseY + 1;
            this.padMinZ = cz - 2;
            this.inwardDir = inwardDir;
            switch (inwardDir) {
                case DIR_SOUTH -> {
                    this.spawnYaw = 0.0F;
                    this.facingYaw = 180.0F;
                }
                case DIR_WEST -> {
                    this.spawnYaw = 90.0F;
                    this.facingYaw = 90.0F;
                }
                case DIR_EAST -> {
                    this.spawnYaw = -90.0F;
                    this.facingYaw = -90.0F;
                }
                default -> {
                    this.spawnYaw = 180.0F;
                    this.facingYaw = 0.0F;
                }
            }
        }

        boolean esDentroPad(BlockPos pos) {
            return pos.getX() >= this.padMinX && pos.getX() <= this.padMinX + 4
                    && pos.getY() >= this.padMinY && pos.getY() <= this.padMinY + ALTURA_PAD - 1
                    && pos.getZ() >= this.padMinZ && pos.getZ() <= this.padMinZ + 4;
        }

        double spawnX() {
            return switch (this.inwardDir) {
                case DIR_WEST -> this.cx + 4.3D;
                case DIR_EAST -> this.cx - 3.3D;
                default -> this.cx + 0.5D;
            };
        }

        double spawnY() {
            return this.baseY + 1.0D;
        }

        double spawnZ() {
            return switch (this.inwardDir) {
                case DIR_SOUTH -> this.cz - 3.3D;
                case DIR_NORTH -> this.cz + 4.3D;
                default -> this.cz + 0.5D;
            };
        }

        double escaneoX() {
            return switch (this.inwardDir) {
                case DIR_SOUTH, DIR_EAST -> this.cx - 3.5D;
                default -> this.cx + 4.5D;
            };
        }

        double escaneoZ() {
            return switch (this.inwardDir) {
                case DIR_SOUTH, DIR_WEST -> this.cz - 3.5D;
                default -> this.cz + 4.5D;
            };
        }

        float escaneoYaw() {
            double dx = (this.cx + 0.5D) - escaneoX();
            double dz = (this.cz + 0.5D) - escaneoZ();
            return (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
        }
    }

    private final List<Isla> islas = new ArrayList<>();
    private final Map<UUID, Isla> islaPorJugador = new HashMap<>();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Set<String> figurasUsadas = new HashSet<>();
    private final List<UUID> eliminadosPendientes = new ArrayList<>();
    private final Map<Block, Integer> conteoExactoFigura = new LinkedHashMap<>();
    private final Random random = new Random();

    private int participantesPlaneados = 1;
    private int baseY = 100;
    private int judgeBlockX = 0;
    private int judgeBlockZ = 0;
    private double judgeX = 0.5D;
    private double judgeY = 106.5D;
    private double judgeZ = 0.5D;

    private int inicialJugadores = 1;
    private int ronda = 0;
    private boolean esDesempate = false;
    private FaseRonda fase = FaseRonda.INACTIVA;
    private int ticksFase = 0;
    private int maxTicksFase = 1;
    private int ticksEnConstruir = 0;
    private int ultimoSegundoHud = -1;
    private ConstruirMemoriaFiguras.Figura figuraActual = null;
    private UUID ganadorFinalUuid = null;
    private int[] elimTargetsActual = new int[0];

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.CONSTRUIR_MEMORIA;
    }

    @Override
    public boolean usaSonidoInicioDefault() {
        return false;
    }

    @Override
    public boolean usaModoSurvivalEnJuego() {
        return this.fase == FaseRonda.CONSTRUIR;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        this.participantesPlaneados = Mth.clamp(totalParticipantes, 1, 20);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        this.baseY = Math.max(level.getMinY() + 8, Math.min(origen.getY(), level.getMaxY() - 24));
        int ox = origen.getX();
        int oz = origen.getZ();

        this.judgeBlockX = ox;
        this.judgeBlockZ = oz;
        this.judgeX = ox + 0.5D;
        this.judgeY = this.baseY + 6.5D;
        this.judgeZ = oz + 0.5D;

        construirAltarJuez(level, ox, this.baseY + 2, oz);

        int totalIslas = this.participantesPlaneados <= 1 ? 5 : Math.max(this.participantesPlaneados, 4);
        double minR = 15.5D / (2.0D * Math.sin(Math.PI / totalIslas));
        double radio = Math.max(15.0D, Math.ceil(minR));

        for (int i = 0; i < totalIslas; i++) {
            double ang = (2.0D * Math.PI * i) / totalIslas;
            int cx = ox + (int) Math.round(Math.cos(ang) * radio);
            int cz = oz + (int) Math.round(Math.sin(ang) * radio);
            int vx = ox - cx;
            int vz = oz - cz;
            int dir;
            if (Math.abs(vz) >= Math.abs(vx)) {
                dir = vz < 0 ? DIR_NORTH : DIR_SOUTH;
            } else {
                dir = vx < 0 ? DIR_WEST : DIR_EAST;
            }
            Isla isla = new Isla(i, cx, this.baseY, cz, dir);
            this.islas.add(isla);
            construirIsla(level, isla);
        }
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos imm = pos.immutable();
        this.bloquesConstruidos.add(imm);
        level.setBlock(imm, state, 2);
    }

    private void construirAltarJuez(ServerLevel level, int ox, int ay, int oz) {
        BlockState polishedDeep = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState cyanGlass = Blocks.STAINED_GLASS.cyan().defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState blackstoneBrick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (ax == 2 && az == 2) {
                    continue;
                }
                BlockState st;
                if (dx == 0 && dz == 0) {
                    st = cyanGlass;
                    colocarBloque(level, new BlockPos(ox, ay - 1, oz), seaLantern);
                } else if (ax + az == 3) {
                    st = gold;
                } else {
                    st = polishedDeep;
                }
                colocarBloque(level, new BlockPos(ox + dx, ay, oz + dz), st);
                if (ax <= 1 && az <= 1 && !(dx == 0 && dz == 0)) {
                    colocarBloque(level, new BlockPos(ox + dx, ay - 1, oz + dz), blackstoneBrick);
                }
            }
        }
        colocarBloque(level, new BlockPos(ox, ay - 2, oz), blackstoneBrick);
        colocarBloque(level, new BlockPos(ox, ay + 1, oz), seaLantern);
    }

    private void construirIsla(ServerLevel level, Isla isla) {
        int cx = isla.cx;
        int by = isla.baseY;
        int cz = isla.cz;

        BlockState smoothStone = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState chiseledStone = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState polishedDeep = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState deepTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState blackstoneBrick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState cyanGlass = Blocks.STAINED_GLASS.cyan().defaultBlockState();
        BlockState lightBlueGlass = Blocks.STAINED_GLASS.lightBlue().defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int maxA = Math.max(ax, az);

                boolean esFranjaFrente = switch (isla.inwardDir) {
                    case DIR_NORTH -> dz == 3 && ax <= 1;
                    case DIR_SOUTH -> dz == -3 && ax <= 1;
                    case DIR_WEST -> dx == 3 && az <= 1;
                    case DIR_EAST -> dx == -3 && az <= 1;
                    default -> false;
                };
                boolean esPuntaFlecha = switch (isla.inwardDir) {
                    case DIR_NORTH -> dz == 4 && dx == 0;
                    case DIR_SOUTH -> dz == -4 && dx == 0;
                    case DIR_WEST -> dx == 4 && dz == 0;
                    case DIR_EAST -> dx == -4 && dz == 0;
                    default -> false;
                };

                BlockState piso;
                if (maxA <= 2) {
                    if (dx == 0 && dz == 0) {
                        piso = chiseledStone;
                    } else {
                        piso = ((dx + dz) & 1) == 0 ? smoothStone : polishedAndesite;
                    }
                } else if (maxA == 3) {
                    piso = esFranjaFrente ? gold : cyanGlass;
                    if (!esFranjaFrente) {
                        colocarBloque(level, new BlockPos(cx + dx, by - 1, cz + dz), seaLantern);
                    }
                } else if (maxA == 4) {
                    if (esPuntaFlecha) {
                        piso = gold;
                    } else if (ax == 4 && az == 4) {
                        piso = lightBlueGlass;
                        colocarBloque(level, new BlockPos(cx + dx, by - 1, cz + dz), seaLantern);
                    } else {
                        piso = ((dx + dz) & 1) == 0 ? smoothQuartz : polishedDeep;
                    }
                } else {
                    piso = (ax == 5 && az == 5) ? gold : polishedDeep;
                }
                colocarBloque(level, new BlockPos(cx + dx, by, cz + dz), piso);

                if (maxA <= 4 && !(maxA == 3 && !esFranjaFrente) && !(ax == 4 && az == 4)) {
                    colocarBloque(level, new BlockPos(cx + dx, by - 1, cz + dz), deepTiles);
                }
                if (maxA <= 2) {
                    colocarBloque(level, new BlockPos(cx + dx, by - 2, cz + dz), blackstoneBrick);
                }
            }
        }
    }

    private void destruirIslaFisica(ServerLevel level, Isla isla) {
        isla.destruida = true;
        isla.activa = false;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int y = isla.baseY - 2; y <= isla.baseY + ALTURA_PAD; y++) {
                    BlockPos pos = new BlockPos(isla.cx + dx, y, isla.cz + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, air, 2);
            }
        }
        this.bloquesConstruidos.clear();

        for (Isla isla : this.islas) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    for (int y = isla.baseY - 3; y <= isla.baseY + ALTURA_PAD + 2; y++) {
                        BlockPos pos = new BlockPos(isla.cx + dx, y, isla.cz + dz);
                        if (!level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, air, 2);
                        }
                    }
                }
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int y = this.baseY - 1; y <= this.baseY + 6; y++) {
                    BlockPos pos = new BlockPos(this.judgeBlockX + dx, y, this.judgeBlockZ + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }

        for (ServerPlayer sp : level.players()) {
            sp.resetFallDistance();
            sp.setDeltaMovement(Vec3.ZERO);
        }

        this.islas.clear();
        this.islaPorJugador.clear();
        this.conteoExactoFigura.clear();
        this.elimTargetsActual = new int[0];
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        this.islaPorJugador.clear();
        for (Isla isla : this.islas) {
            isla.duenoUuid = null;
            isla.activa = false;
        }
        if (participantes == null) {
            return;
        }
        for (int i = 0; i < participantes.size() && i < this.islas.size(); i++) {
            ServerPlayer sp = participantes.get(i);
            Isla isla = this.islas.get(i);
            isla.duenoUuid = sp.getUUID();
            isla.activa = true;
            this.islaPorJugador.put(sp.getUUID(), isla);
        }
    }

    @Override
    public Vec3 getSpawnInicial(ServerPlayer player, BlockPos origen, int indiceJugador, int totalJugadores) {
        Isla isla = player != null ? this.islaPorJugador.get(player.getUUID()) : null;
        if (isla == null && indiceJugador >= 0 && indiceJugador < this.islas.size()) {
            isla = this.islas.get(indiceJugador);
        }
        if (isla == null && !this.islas.isEmpty()) {
            isla = this.islas.get(0);
        }
        if (isla != null) {
            return new Vec3(isla.spawnX(), isla.spawnY(), isla.spawnZ());
        }
        return new Vec3(origen.getX() + 0.5D, this.baseY + 1.0D, origen.getZ() + 4.5D);
    }

    @Override
    public float getSpawnYawInicial() {
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        if (indiceJugador >= 0 && indiceJugador < this.islas.size()) {
            return this.islas.get(indiceJugador).spawnYaw;
        }
        return 180.0F;
    }

    @Override
    public float getSpawnYawInicial(ServerPlayer player) {
        Isla isla = player != null ? this.islaPorJugador.get(player.getUUID()) : null;
        return isla != null ? isla.spawnYaw : 180.0F;
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null) {
                mantenerDentroDeIsla(level, sp, isla, false);
            }
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.inicialJugadores = Math.max(1, participantes.size());
        this.ronda = 0;
        this.esDesempate = false;
        this.figurasUsadas.clear();
        this.eliminadosPendientes.clear();
        this.ganadorFinalUuid = null;
        this.ultimoSegundoHud = -1;
        this.elimTargetsActual = new int[0];

        for (ServerPlayer sp : participantes) {
            if (!this.islaPorJugador.containsKey(sp.getUUID())) {
                for (Isla isla : this.islas) {
                    if (isla.duenoUuid == null && !isla.destruida) {
                        isla.duenoUuid = sp.getUUID();
                        isla.activa = true;
                        this.islaPorJugador.put(sp.getUUID(), isla);
                        break;
                    }
                }
            }
        }

        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.75F, 1.1F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.7F, 1.25F, 0.02F)
        );
        iniciarNuevaRonda(server, level);
    }

    private int getTierRonda() {
        if (this.ronda <= 1) {
            return 1;
        }
        if (this.ronda == 2) {
            return 2;
        }
        return 3;
    }

    private int getTicksMemorizar() {
        if (this.esDesempate) {
            return 180;
        }
        int tier = getTierRonda();
        return tier == 1 ? 200 : (tier == 2 ? 220 : 240);
    }

    private int getTicksConstruir() {
        if (this.esDesempate) {
            return 480;
        }
        int tier = getTierRonda();
        return tier == 1 ? 440 : (tier == 2 ? 520 : 600);
    }

    private void iniciarNuevaRonda(MinecraftServer server, ServerLevel level) {
        this.ronda++;
        int tier = getTierRonda();
        this.figuraActual = ConstruirMemoriaFiguras.elegirAleatoria(tier, this.figurasUsadas, this.random);
        this.conteoExactoFigura.clear();
        for (ConstruirMemoriaFiguras.BloqueFigura bf : this.figuraActual.bloques()) {
            this.conteoExactoFigura.merge(bf.block(), 1, Integer::sum);
        }

        this.fase = FaseRonda.MEMORIZAR;
        this.maxTicksFase = getTicksMemorizar();
        this.ticksFase = this.maxTicksFase;
        this.ticksEnConstruir = 0;
        this.ultimoSegundoHud = -1;
        this.eliminadosPendientes.clear();
        this.elimTargetsActual = new int[0];

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        for (Isla isla : this.islas) {
            if (!isla.activa || isla.destruida) {
                continue;
            }
            isla.completado = false;
            isla.pendienteVerificar = false;
            isla.tickCompletado = Integer.MAX_VALUE;
            isla.correctos = 0;
            isla.incorrectos = 0;
            isla.faltantes = 0;
            isla.porcentaje = 0;
            isla.estadoResultado = ConstruirMemoriaSyncPayload.RESULTADO_NORMAL;
            isla.celdasEval = new int[TOTAL_CELDAS];
            limpiarPad(level, isla);
            construirFiguraEnPad(level, isla, this.figuraActual);
        }

        for (ServerPlayer sp : vivos) {
            sp.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, this.maxTicksFase + TICKS_DESINTEGRAR + 40, 1, false, false, false));
            limpiarInventarioJugador(sp);
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null && !isla.destruida) {
                teletransportarAEsquinaEscaneo(level, sp, isla);
            }
        }

        String etiqueta = this.esDesempate ? "DESEMPATE" : ("RONDA " + this.ronda);
        MomentoLugoServerManager.enviarTituloGlobal(
                server,
                "§b§l" + etiqueta,
                "§eMemoriza: §f" + this.figuraActual.nombre(),
                4, 34, 6
        );
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.MASTER, 0.75F, 1.05F, 0.03F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.MASTER, 0.6F, 1.2F, 0.02F)
        );
        sincronizarPayloadTodos(server, level, ConstruirMemoriaSyncPayload.FASE_MEMORIZAR, this.maxTicksFase * 50, false);
        actualizarHud(server);
    }

    private void iniciarDesintegrar(MinecraftServer server, ServerLevel level) {
        this.fase = FaseRonda.DESINTEGRAR;
        this.maxTicksFase = TICKS_DESINTEGRAR;
        this.ticksFase = this.maxTicksFase;
        this.ultimoSegundoHud = -1;
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BEACON_DEACTIVATE, SoundSource.MASTER, 0.65F, 1.15F, 0.02F)
        );
        sincronizarPayloadTodos(server, level, ConstruirMemoriaSyncPayload.FASE_DESINTEGRAR, TICKS_DESINTEGRAR * 50, false);
    }

    private void iniciarConstruir(MinecraftServer server, ServerLevel level) {
        this.fase = FaseRonda.CONSTRUIR;
        this.maxTicksFase = getTicksConstruir();
        this.ticksFase = this.maxTicksFase;
        this.ticksEnConstruir = 0;
        this.ultimoSegundoHud = -1;

        for (Isla isla : this.islas) {
            if (isla.activa && !isla.destruida) {
                limpiarPad(level, isla);
            }
        }

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        for (ServerPlayer sp : vivos) {
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null && !isla.destruida
                    && Math.abs(sp.getX() - (isla.cx + 0.5D)) <= 2.8D
                    && Math.abs(sp.getZ() - (isla.cz + 0.5D)) <= 2.8D) {
                teletransportarAFrenteIsla(level, sp, isla);
            }
            sp.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, this.maxTicksFase + 20, 1, false, false, false));
            entregarKitExacto(sp);
        }

        MomentoLugoServerManager.enviarTituloGlobal(
                server,
                "§a§l¡A CONSTRUIR!",
                "§7" + this.figuraActual.nombre(),
                2, 12, 6
        );
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.MASTER, 0.85F, 1.35F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 0.6F, 1.1F, 0.02F)
        );
        sincronizarPayloadTodos(server, level, ConstruirMemoriaSyncPayload.FASE_CONSTRUIR, this.maxTicksFase * 50, false);
        actualizarActionBarConstruir(vivos);
        actualizarHud(server);
    }

    private void iniciarEscaneo(MinecraftServer server, ServerLevel level) {
        this.fase = FaseRonda.ESCANEO;
        this.maxTicksFase = TICKS_ESCANEO;
        this.ticksFase = this.maxTicksFase;
        this.ultimoSegundoHud = -1;

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        for (ServerPlayer sp : vivos) {
            sp.removeEffect(MobEffects.JUMP_BOOST);
            limpiarInventarioJugador(sp);
            sp.sendOverlayMessage(Component.empty());
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null && !isla.destruida) {
                teletransportarAEsquinaEscaneo(level, sp, isla);
            }
        }

        for (Isla isla : this.islas) {
            if (isla.activa && !isla.destruida) {
                evaluarIsla(level, isla);
            }
        }

        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 0.7F, 1.0F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.MASTER, 0.45F, 1.3F, 0.02F)
        );
        sincronizarPayloadTodos(server, level, ConstruirMemoriaSyncPayload.FASE_ESCANEO, TICKS_ESCANEO * 50, true);
        actualizarHud(server);
    }

    private void iniciarResultadoRonda(MinecraftServer server, ServerLevel level) {
        this.fase = FaseRonda.RESULTADO_RONDA;
        this.maxTicksFase = TICKS_RESULTADO;
        this.ticksFase = this.maxTicksFase;
        this.ultimoSegundoHud = -1;
        this.eliminadosPendientes.clear();

        List<Isla> ranking = new ArrayList<>();
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null && !isla.destruida) {
                isla.activa = true;
                ranking.add(isla);
            }
        }
        ranking.sort(Comparator
                .comparingInt((Isla isla) -> isla.porcentaje).reversed()
                .thenComparingInt((Isla isla) -> isla.correctos).reversed()
                .thenComparingInt(isla -> isla.incorrectos)
                .thenComparingInt(isla -> isla.tickCompletado));

        boolean empatePerfecto = ranking.size() >= 2 && ranking.stream().allMatch(isla -> isla.porcentaje == 100);
        int cantidadEliminar = 0;
        if (this.inicialJugadores > 1 && ranking.size() > 1 && !empatePerfecto) {
            if (ranking.size() <= 5) {
                cantidadEliminar = 1;
            } else {
                cantidadEliminar = Math.max(1, Math.round(ranking.size() * 0.27F));
                if (ranking.size() - cantidadEliminar < 2) {
                    cantidadEliminar = ranking.size() - 2;
                }
            }
        }

        Set<UUID> eliminadosSet = new HashSet<>();
        List<Integer> targets = new ArrayList<>();
        for (int i = 0; i < ranking.size(); i++) {
            Isla isla = ranking.get(i);
            boolean eliminado = i >= ranking.size() - cantidadEliminar;
            if (eliminado) {
                isla.estadoResultado = ConstruirMemoriaSyncPayload.RESULTADO_ELIMINADO;
                eliminadosSet.add(isla.duenoUuid);
                this.eliminadosPendientes.add(isla.duenoUuid);
                targets.add(isla.cx);
                targets.add(isla.baseY + 1);
                targets.add(isla.cz);
            } else if (isla.porcentaje == 100) {
                isla.estadoResultado = ConstruirMemoriaSyncPayload.RESULTADO_PERFECTO;
            } else {
                isla.estadoResultado = ConstruirMemoriaSyncPayload.RESULTADO_APROBADO;
            }
        }

        this.elimTargetsActual = new int[targets.size()];
        for (int i = 0; i < targets.size(); i++) {
            this.elimTargetsActual[i] = targets.get(i);
        }

        MomentoLugoServerManager.broadcast(server, "§b[Construir de Memoria] §fResultados Ronda " + this.ronda + " (§e" + this.figuraActual.nombre() + "§f):");
        int topMostrar = Math.min(3, ranking.size());
        for (int i = 0; i < topMostrar; i++) {
            Isla isla = ranking.get(i);
            String nombre = obtenerNombreJugador(server, isla.duenoUuid);
            String color = isla.porcentaje == 100 ? "§6" : "§a";
            MomentoLugoServerManager.broadcast(server, "  §7#" + (i + 1) + " §f" + nombre + " §8- " + color + isla.porcentaje + "%");
        }
        if (empatePerfecto) {
            MomentoLugoServerManager.broadcast(server, "  §eEmpate perfecto al 100%. Preparando ronda de desempate.");
        } else if (!this.eliminadosPendientes.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < this.eliminadosPendientes.size(); i++) {
                UUID id = this.eliminadosPendientes.get(i);
                Isla isla = this.islaPorJugador.get(id);
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(obtenerNombreJugador(server, id)).append(" (").append(isla != null ? isla.porcentaje : 0).append("%)");
            }
            MomentoLugoServerManager.broadcast(server, "  §cEliminados: §f" + sb);
        } else if (this.inicialJugadores == 1) {
            String nota = this.ronda < 3 ? "Modo prueba: avanzando al siguiente nivel." : "Modo prueba completado.";
            MomentoLugoServerManager.broadcast(server, "  §7" + nota);
        }

        for (Isla isla : ranking) {
            ServerPlayer sp = server.getPlayerList().getPlayer(isla.duenoUuid);
            if (sp == null || sp.hasDisconnected()) {
                continue;
            }
            if (isla.estadoResultado == ConstruirMemoriaSyncPayload.RESULTADO_PERFECTO) {
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, isla.cx + 0.5D, isla.baseY + 3.0D, isla.cz + 0.5D, 14, 1.4D, 1.1D, 1.4D, 0.14D);
                LugoJuiceHelper.sonidoPosicionalCapas(level, isla.cx + 0.5D, isla.baseY + 2.0D, isla.cz + 0.5D,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 0.65F, 1.15F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.MASTER, 0.6F, 1.25F, 0.03F));
            } else if (isla.estadoResultado == ConstruirMemoriaSyncPayload.RESULTADO_APROBADO) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, isla.cx + 0.5D, isla.baseY + 2.2D, isla.cz + 0.5D, 8, 1.2D, 0.8D, 1.2D, 0.04D);
                LugoJuiceHelper.sonidoPosicional(level, isla.cx + 0.5D, isla.baseY + 2.0D, isla.cz + 0.5D,
                        SoundEvents.EXPERIENCE_ORB_PICKUP, 0.6F, 1.2F);
            } else if (eliminadosSet.contains(isla.duenoUuid)) {
                LugoJuiceHelper.sonidoPosicionalCapas(level, isla.cx + 0.5D, isla.baseY + 2.0D, isla.cz + 0.5D,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.MASTER, 0.85F, 0.6F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.BEACON_AMBIENT, SoundSource.MASTER, 0.6F, 0.55F, 0.02F));
            }
        }

        sincronizarPayloadTodos(server, level, ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA, TICKS_RESULTADO * 50, true);
        actualizarHud(server);
    }

    private void iniciarCelebracionFinal(MinecraftServer server, ServerLevel level, UUID ganador) {
        this.fase = FaseRonda.CELEBRACION_FINAL;
        this.maxTicksFase = TICKS_CELEBRACION;
        this.ticksFase = this.maxTicksFase;
        this.ganadorFinalUuid = ganador;
        this.ultimoSegundoHud = -1;
        this.elimTargetsActual = new int[0];

        Isla isla = ganador != null ? this.islaPorJugador.get(ganador) : null;
        if (isla == null && !this.islas.isEmpty()) {
            isla = this.islas.get(0);
        }
        if (isla != null) {
            LugoJuiceHelper.efectoVictoria(level, isla.cx + 0.5D, isla.baseY + 1.0D, isla.cz + 0.5D);
            enviarPayloadAIslaTodos(server, level, isla, ConstruirMemoriaSyncPayload.FASE_CELEBRACION_FINAL, TICKS_CELEBRACION * 50, true);
        }
        actualizarHud(server);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            enviarInactivoATodos(server);
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (this.inicialJugadores > 1 && vivos.size() == 1
                && this.fase != FaseRonda.RESULTADO_RONDA
                && this.fase != FaseRonda.CELEBRACION_FINAL) {
            iniciarCelebracionFinal(server, level, vivos.get(0).getUUID());
            return;
        }

        boolean fijarAlFrente = this.fase == FaseRonda.ESCANEO
                || this.fase == FaseRonda.RESULTADO_RONDA
                || this.fase == FaseRonda.CELEBRACION_FINAL;
        for (ServerPlayer sp : vivos) {
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla != null && !isla.destruida) {
                mantenerDentroDeIsla(level, sp, isla, fijarAlFrente);
            }
        }

        this.ticksFase--;

        switch (this.fase) {
            case MEMORIZAR -> {
                if (this.ticksFase == 60 || this.ticksFase == 40 || this.ticksFase == 20) {
                    float pitch = this.ticksFase == 60 ? 0.95F : (this.ticksFase == 40 ? 1.15F : 1.38F);
                    LugoJuiceHelper.sonidoCapasGlobal(level,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.7F, pitch, 0.02F));
                }
                if (this.ticksFase % 20 == 0 || this.ticksFase <= 0) {
                    actualizarHud(server);
                }
                if (this.ticksFase <= 0) {
                    iniciarDesintegrar(server, level);
                }
            }
            case DESINTEGRAR -> {
                int elapsed = this.maxTicksFase - this.ticksFase;
                if (elapsed == 3 || elapsed == 7 || elapsed == 11 || elapsed == 15 || elapsed == 19 || elapsed == 23) {
                    int capaY = (ALTURA_PAD - 1) - ((elapsed - 3) / 4);
                    for (Isla isla : this.islas) {
                        if (isla.activa && !isla.destruida) {
                            desintegrarCapa(level, isla, capaY);
                        }
                    }
                    LugoJuiceHelper.sonidoCapasGlobal(level,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.MASTER, 0.45F, 1.3F - ((ALTURA_PAD - 1) - capaY) * 0.12F, 0.03F));
                }
                if (this.ticksFase <= 0) {
                    iniciarConstruir(server, level);
                }
            }
            case CONSTRUIR -> {
                this.ticksEnConstruir++;
                boolean itemsDescartados = false;
                if (this.ticksEnConstruir % 2 == 0) {
                    itemsDescartados = limpiarItemsTirados(level);
                }
                int completados = 0;
                for (ServerPlayer sp : vivos) {
                    Isla isla = this.islaPorJugador.get(sp.getUUID());
                    if (isla == null || isla.destruida) {
                        continue;
                    }
                    if (isla.completado) {
                        completados++;
                        continue;
                    }
                    if (isla.pendienteVerificar) {
                        isla.pendienteVerificar = false;
                        reconciliarInventario(level, sp, isla);
                        if (esCopiaPerfecta(level, isla)) {
                            marcarCopiaPerfecta(server, level, sp, isla);
                            completados++;
                            continue;
                        }
                        actualizarActionBarJugadorConstruir(sp, isla);
                    } else if (itemsDescartados || this.ticksEnConstruir % 10 == 0) {
                        reconciliarInventario(level, sp, isla);
                    }
                }
                if (completados >= vivos.size() && this.ticksFase > TICKS_ATRASO_TODOS_PERFECTOS) {
                    this.ticksFase = TICKS_ATRASO_TODOS_PERFECTOS;
                }
                if (this.ticksFase == 100 || this.ticksFase == 80 || this.ticksFase == 60 || this.ticksFase == 40 || this.ticksFase == 20) {
                    float pitch = this.ticksFase <= 20 ? 1.45F : (this.ticksFase <= 40 ? 1.25F : 1.0F);
                    LugoJuiceHelper.sonidoCapasGlobal(level,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.55F, pitch, 0.02F));
                }
                if (this.ticksFase % 10 == 0 || this.ticksFase <= 0) {
                    actualizarActionBarConstruir(vivos);
                }
                if (this.ticksFase % 20 == 0 || this.ticksFase <= 0) {
                    actualizarHud(server);
                }
                if (this.ticksFase <= 0) {
                    iniciarEscaneo(server, level);
                }
            }
            case ESCANEO -> {
                int elapsed = this.maxTicksFase - this.ticksFase;
                if (elapsed == 8 || elapsed == 16 || elapsed == 24 || elapsed == 32 || elapsed == 40) {
                    float pitch = 0.85F + (elapsed / 40.0F) * 0.75F;
                    LugoJuiceHelper.sonidoCapasGlobal(level,
                            new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.MASTER, 0.45F, pitch, 0.02F));
                }
                if (this.ticksFase <= 0) {
                    iniciarResultadoRonda(server, level);
                }
            }
            case RESULTADO_RONDA -> {
                int elapsed = this.maxTicksFase - this.ticksFase;
                if (elapsed == 25 && !this.eliminadosPendientes.isEmpty()) {
                    for (UUID id : this.eliminadosPendientes) {
                        Isla isla = this.islaPorJugador.get(id);
                        ServerPlayer sp = server.getPlayerList().getPlayer(id);
                        if (isla != null && !isla.destruida) {
                            LugoJuiceHelper.efectoExplosionCosmetica(level, isla.cx + 0.5D, isla.baseY + 2.0D, isla.cz + 0.5D, 5.5F, 0xFF3B30);
                            destruirIslaFisica(level, isla);
                        }
                        if (sp != null && !sp.hasDisconnected()) {
                            sp.setDeltaMovement(new Vec3(0.0D, 0.72D, 0.0D));
                            sp.needsSync = true;
                        }
                    }
                }
                if (elapsed == 55 && !this.eliminadosPendientes.isEmpty()) {
                    for (UUID id : new ArrayList<>(this.eliminadosPendientes)) {
                        ServerPlayer sp = server.getPlayerList().getPlayer(id);
                        if (sp != null && !sp.hasDisconnected()) {
                            ServerPlayNetworking.send(sp, ConstruirMemoriaSyncPayload.inactivo());
                            MomentoLugoServerManager.eliminarParticipante(server, sp, "precisión insuficiente");
                        }
                    }
                    this.eliminadosPendientes.clear();
                }
                if (this.ticksFase <= 0) {
                    List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
                    if (this.inicialJugadores == 1) {
                        if (this.ronda >= 3) {
                            iniciarCelebracionFinal(server, level, restantes.isEmpty() ? null : restantes.get(0).getUUID());
                        } else {
                            iniciarNuevaRonda(server, level);
                        }
                    } else if (restantes.size() <= 1) {
                        if (restantes.isEmpty()) {
                            enviarInactivoATodos(server);
                            MomentoLugoServerManager.finalizarSinGanadores(server);
                        } else {
                            iniciarCelebracionFinal(server, level, restantes.get(0).getUUID());
                        }
                    } else {
                        boolean todosPerfectos = restantes.stream()
                                .map(sp -> this.islaPorJugador.get(sp.getUUID()))
                                .allMatch(isla -> isla != null && isla.porcentaje == 100);
                        if (todosPerfectos && this.ronda >= 3) {
                            this.esDesempate = true;
                        }
                        iniciarNuevaRonda(server, level);
                    }
                }
            }
            case CELEBRACION_FINAL -> {
                if (this.ticksFase % 14 == 0 && this.ganadorFinalUuid != null) {
                    Isla isla = this.islaPorJugador.get(this.ganadorFinalUuid);
                    if (isla != null) {
                        level.sendParticles(ParticleTypes.FIREWORK, isla.cx + 0.5D, isla.baseY + 4.5D, isla.cz + 0.5D, 8, 1.5D, 0.8D, 1.5D, 0.12D);
                    }
                }
                if (this.ticksFase <= 0) {
                    enviarInactivoATodos(server);
                    if (this.ganadorFinalUuid != null) {
                        MomentoLugoServerManager.finalizarConGanadores(server, List.of(this.ganadorFinalUuid));
                    } else {
                        MomentoLugoServerManager.finalizarSinGanadores(server);
                    }
                }
            }
            default -> {
            }
        }
    }

    private int[] transformarFigura(int fx, int fz, int dir) {
        return switch (dir) {
            case DIR_SOUTH -> new int[] { 4 - fx, 4 - fz };
            case DIR_WEST -> new int[] { fz, 4 - fx };
            case DIR_EAST -> new int[] { 4 - fz, fx };
            default -> new int[] { fx, fz };
        };
    }

    private Map<Integer, Block> mapaEsperadoParaIsla(Isla isla) {
        Map<Integer, Block> esperado = new HashMap<>();
        if (this.figuraActual == null) {
            return esperado;
        }
        for (ConstruirMemoriaFiguras.BloqueFigura bf : this.figuraActual.bloques()) {
            int[] tr = transformarFigura(bf.x(), bf.z(), isla.inwardDir);
            int idx = bf.y() * 25 + tr[1] * 5 + tr[0];
            esperado.put(idx, bf.block());
        }
        return esperado;
    }

    private boolean esCopiaPerfecta(ServerLevel level, Isla isla) {
        Map<Integer, Block> esperado = mapaEsperadoParaIsla(isla);
        if (esperado.isEmpty()) {
            return false;
        }
        for (int y = 0; y < ALTURA_PAD; y++) {
            for (int z = 0; z < 5; z++) {
                for (int x = 0; x < 5; x++) {
                    int idx = y * 25 + z * 5 + x;
                    BlockPos pos = new BlockPos(isla.padMinX + x, isla.padMinY + y, isla.padMinZ + z);
                    BlockState st = level.getBlockState(pos);
                    Block actual = st.isAir() ? null : st.getBlock();
                    Block exp = esperado.get(idx);
                    if (actual != exp) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void marcarCopiaPerfecta(MinecraftServer server, ServerLevel level, ServerPlayer sp, Isla isla) {
        isla.completado = true;
        isla.tickCompletado = this.ticksEnConstruir;
        isla.porcentaje = 100;
        sp.removeEffect(MobEffects.JUMP_BOOST);
        limpiarInventarioJugador(sp);

        double segs = Math.max(0.1D, this.ticksEnConstruir / 20.0D);
        String tiempoFmt = String.format(Locale.ROOT, "%.1fs", segs);

        LugoJuiceHelper.sonidoPosicionalCapas(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(),
                new LugoJuiceHelper.CapaSonido(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 0.75F, 1.2F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 0.8F, 1.4F, 0.02F));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, isla.cx + 0.5D, isla.baseY + 2.5D, isla.cz + 0.5D, 16, 1.5D, 1.1D, 1.5D, 0.08D);
        MomentoLugoServerManager.enviarTitulo(sp, "§a§l¡COPIA PERFECTA!", "§7Tiempo: §e" + tiempoFmt, 2, 18, 6);
        sp.sendOverlayMessage(Component.literal("§a§l¡COPIA PERFECTA! §7Observa a los demás desde tu isla"));
        MomentoLugoServerManager.broadcast(server, "§a[Construir de Memoria] §f" + sp.getScoreboardName() + " §acompletó la obra en §e" + tiempoFmt + "§a!");
    }

    private void evaluarIsla(ServerLevel level, Isla isla) {
        Map<Integer, Block> esperado = mapaEsperadoParaIsla(isla);
        int total = Math.max(1, esperado.size());
        int correctos = 0;
        int incorrectos = 0;
        int faltantes = 0;
        int[] celdas = new int[TOTAL_CELDAS];

        for (int y = 0; y < ALTURA_PAD; y++) {
            for (int z = 0; z < 5; z++) {
                for (int x = 0; x < 5; x++) {
                    int idx = y * 25 + z * 5 + x;
                    BlockPos pos = new BlockPos(isla.padMinX + x, isla.padMinY + y, isla.padMinZ + z);
                    BlockState actualState = level.getBlockState(pos);
                    Block actual = actualState.isAir() ? null : actualState.getBlock();
                    Block exp = esperado.get(idx);

                    if (exp == null && actual == null) {
                        celdas[idx] = (ConstruirMemoriaSyncPayload.CELDA_VACIO_OK << 24);
                    } else if (exp != null && actual == exp) {
                        correctos++;
                        celdas[idx] = (ConstruirMemoriaSyncPayload.CELDA_CORRECTO << 24) | 0x2EE66B;
                    } else if (exp != null && actual == null) {
                        faltantes++;
                        int rgb = ConstruirMemoriaFiguras.colorRgb(exp) & 0xFFFFFF;
                        celdas[idx] = (ConstruirMemoriaSyncPayload.CELDA_FALTANTE << 24) | rgb;
                    } else {
                        incorrectos++;
                        celdas[idx] = (ConstruirMemoriaSyncPayload.CELDA_INCORRECTO << 24) | 0xFF3B30;
                    }
                }
            }
        }

        double rawScore = Math.max(0.0D, correctos - 0.65D * incorrectos);
        int pct = Mth.clamp((int) Math.round(100.0D * rawScore / total), 0, 100);
        if (incorrectos > 0 || faltantes > 0) {
            pct = Math.min(99, pct);
        } else if (correctos == total) {
            pct = 100;
        }

        isla.correctos = correctos;
        isla.incorrectos = incorrectos;
        isla.faltantes = faltantes;
        isla.porcentaje = pct;
        isla.celdasEval = celdas;
    }

    private void construirFiguraEnPad(ServerLevel level, Isla isla, ConstruirMemoriaFiguras.Figura figura) {
        if (figura == null) {
            return;
        }
        for (ConstruirMemoriaFiguras.BloqueFigura bf : figura.bloques()) {
            int[] tr = transformarFigura(bf.x(), bf.z(), isla.inwardDir);
            BlockPos pos = new BlockPos(isla.padMinX + tr[0], isla.padMinY + bf.y(), isla.padMinZ + tr[1]);
            BlockState state = bf.block().defaultBlockState();
            if (bf.block() instanceof LeavesBlock) {
                state = state.setValue(LeavesBlock.PERSISTENT, true);
            }
            BlockPos imm = pos.immutable();
            this.bloquesConstruidos.add(imm);
            level.setBlock(imm, state, 3);
        }
    }

    private void desintegrarCapa(ServerLevel level, Isla isla, int capaY) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int z = 0; z < 5; z++) {
            for (int x = 0; x < 5; x++) {
                BlockPos pos = new BlockPos(isla.padMinX + x, isla.padMinY + capaY, isla.padMinZ + z);
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, air, 2);
                    level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.02D);
                }
            }
        }
    }

    private void limpiarPad(ServerLevel level, Isla isla) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int y = 0; y < ALTURA_PAD; y++) {
            for (int z = 0; z < 5; z++) {
                for (int x = 0; x < 5; x++) {
                    BlockPos pos = new BlockPos(isla.padMinX + x, isla.padMinY + y, isla.padMinZ + z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    private boolean limpiarItemsTirados(ServerLevel level) {
        if (this.islas.isEmpty()) {
            return false;
        }
        boolean removed = false;
        for (Isla isla : this.islas) {
            if (!isla.activa || isla.destruida) {
                continue;
            }
            AABB box = new AABB(
                    isla.cx - 7.0D, isla.baseY - 4.0D, isla.cz - 7.0D,
                    isla.cx + 7.0D, isla.baseY + ALTURA_PAD + 5.0D, isla.cz + 7.0D
            );
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                item.discard();
                removed = true;
            }
        }
        return removed;
    }

    private void entregarKitExacto(ServerPlayer sp) {
        limpiarInventarioJugador(sp);
        Inventory inv = sp.getInventory();
        int slot = 0;
        for (Map.Entry<Block, Integer> entry : this.conteoExactoFigura.entrySet()) {
            if (slot > 8) {
                break;
            }
            int qty = Math.max(0, entry.getValue());
            if (qty > 0) {
                inv.setItem(slot++, new ItemStack(entry.getKey().asItem(), qty));
            }
        }
        sp.inventoryMenu.broadcastChanges();
        sp.inventoryMenu.sendAllDataToRemote();
    }

    private void reconciliarInventario(ServerLevel level, ServerPlayer sp, Isla isla) {
        if (this.conteoExactoFigura.isEmpty() || isla.completado) {
            return;
        }
        Map<Block, Integer> colocados = new HashMap<>();
        for (int y = 0; y < ALTURA_PAD; y++) {
            for (int z = 0; z < 5; z++) {
                for (int x = 0; x < 5; x++) {
                    BlockState st = level.getBlockState(new BlockPos(isla.padMinX + x, isla.padMinY + y, isla.padMinZ + z));
                    if (!st.isAir()) {
                        colocados.merge(st.getBlock(), 1, Integer::sum);
                    }
                }
            }
        }

        Inventory inv = sp.getInventory();
        Map<Block, Integer> enInv = new HashMap<>();
        boolean changed = false;

        for (int s = 0; s < inv.getContainerSize(); s++) {
            ItemStack st = inv.getItem(s);
            if (st.isEmpty()) {
                continue;
            }
            if (st.getItem() instanceof BlockItem bi && this.conteoExactoFigura.containsKey(bi.getBlock())) {
                enInv.merge(bi.getBlock(), st.getCount(), Integer::sum);
            } else {
                inv.setItem(s, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu != null && !sp.containerMenu.getCarried().isEmpty()) {
            ItemStack carried = sp.containerMenu.getCarried();
            if (carried.getItem() instanceof BlockItem bi && this.conteoExactoFigura.containsKey(bi.getBlock())) {
                enInv.merge(bi.getBlock(), carried.getCount(), Integer::sum);
            } else {
                sp.containerMenu.setCarried(ItemStack.EMPTY);
                changed = true;
            }
        }

        for (Map.Entry<Block, Integer> entry : this.conteoExactoFigura.entrySet()) {
            Block b = entry.getKey();
            int esperado = entry.getValue();
            int actualTotal = colocados.getOrDefault(b, 0) + enInv.getOrDefault(b, 0);
            int diff = esperado - actualTotal;
            if (diff > 0) {
                agregarBloqueAInventario(sp, b.asItem(), diff);
                changed = true;
            } else if (diff < 0) {
                quitarBloqueDeInventario(sp, b.asItem(), -diff);
                changed = true;
            }
        }

        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
        }
    }

    private void agregarBloqueAInventario(ServerPlayer sp, Item item, int cantidad) {
        int restante = cantidad;
        Inventory inv = sp.getInventory();
        for (int s = 0; s < 9 && restante > 0; s++) {
            ItemStack st = inv.getItem(s);
            if (!st.isEmpty() && st.is(item) && st.getCount() < st.getMaxStackSize()) {
                int add = Math.min(restante, st.getMaxStackSize() - st.getCount());
                st.grow(add);
                restante -= add;
            }
        }
        for (int s = 9; s < 36 && restante > 0; s++) {
            ItemStack st = inv.getItem(s);
            if (!st.isEmpty() && st.is(item) && st.getCount() < st.getMaxStackSize()) {
                int add = Math.min(restante, st.getMaxStackSize() - st.getCount());
                st.grow(add);
                restante -= add;
            }
        }
        for (int s = 0; s < 36 && restante > 0; s++) {
            if (inv.getItem(s).isEmpty()) {
                int put = Math.min(restante, 64);
                inv.setItem(s, new ItemStack(item, put));
                restante -= put;
            }
        }
    }

    private void quitarBloqueDeInventario(ServerPlayer sp, Item item, int cantidad) {
        int quitar = cantidad;
        Inventory inv = sp.getInventory();
        for (int s = 35; s >= 0 && quitar > 0; s--) {
            ItemStack st = inv.getItem(s);
            if (!st.isEmpty() && st.is(item)) {
                int take = Math.min(quitar, st.getCount());
                st.shrink(take);
                if (st.isEmpty()) {
                    inv.setItem(s, ItemStack.EMPTY);
                }
                quitar -= take;
            }
        }
        if (quitar > 0 && sp.containerMenu != null) {
            ItemStack carried = sp.containerMenu.getCarried();
            if (!carried.isEmpty() && carried.is(item)) {
                int take = Math.min(quitar, carried.getCount());
                carried.shrink(take);
                if (carried.isEmpty()) {
                    sp.containerMenu.setCarried(ItemStack.EMPTY);
                }
            }
        }
    }

    private int contarBloquesEnMano(ServerPlayer sp) {
        int total = 0;
        Inventory inv = sp.getInventory();
        for (int s = 0; s < 36; s++) {
            ItemStack st = inv.getItem(s);
            if (!st.isEmpty() && st.getItem() instanceof BlockItem bi && this.conteoExactoFigura.containsKey(bi.getBlock())) {
                total += st.getCount();
            }
        }
        return total;
    }

    private void limpiarInventarioJugador(ServerPlayer sp) {
        sp.getInventory().clearContent();
        sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        if (sp.containerMenu != null && !sp.containerMenu.getCarried().isEmpty()) {
            sp.containerMenu.setCarried(ItemStack.EMPTY);
        }
        sp.inventoryMenu.broadcastChanges();
        sp.inventoryMenu.sendAllDataToRemote();
    }

    private void teletransportarAFrenteIsla(ServerLevel level, ServerPlayer sp, Isla isla) {
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0F;
        sp.teleportTo(level, isla.spawnX(), isla.spawnY(), isla.spawnZ(), Set.of(), isla.spawnYaw, 8.0F, true);
    }

    private void teletransportarAEsquinaEscaneo(ServerLevel level, ServerPlayer sp, Isla isla) {
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0F;
        sp.teleportTo(level, isla.escaneoX(), isla.spawnY(), isla.escaneoZ(), Set.of(), isla.escaneoYaw(), 8.0F, true);
    }

    private void mantenerDentroDeIsla(ServerLevel level, ServerPlayer sp, Isla isla, boolean fijarAlFrente) {
        double dx = sp.getX() - (isla.cx + 0.5D);
        double dz = sp.getZ() - (isla.cz + 0.5D);
        boolean fueraXZ = Math.abs(dx) > 6.1D || Math.abs(dz) > 6.1D;
        boolean fueraY = sp.getY() < isla.baseY - 1.5D || sp.getY() > isla.baseY + 9.0D;
        if (fijarAlFrente) {
            if (Math.abs(sp.getX() - isla.escaneoX()) > 0.35D || Math.abs(sp.getZ() - isla.escaneoZ()) > 0.35D || fueraY) {
                teletransportarAEsquinaEscaneo(level, sp, isla);
            }
        } else if (fueraXZ || fueraY) {
            teletransportarAFrenteIsla(level, sp, isla);
            long now = level.getGameTime();
            if (now - isla.ultimoAvisoLimite >= 20L) {
                isla.ultimoAvisoLimite = now;
                sp.sendOverlayMessage(Component.literal("§cNo puedes salir de tu isla"));
            }
        }
    }

    private void actualizarActionBarJugadorConstruir(ServerPlayer sp, Isla isla) {
        int seg = Math.max(0, (this.ticksFase + 19) / 20);
        String colorSeg = seg <= 5 ? "§c" : "§e";
        if (isla.completado) {
            sp.sendOverlayMessage(Component.literal("§a§l¡COPIA PERFECTA! §7Observa a los demás §8(" + colorSeg + seg + "s§8)"));
        } else {
            int restantes = contarBloquesEnMano(sp);
            if (restantes <= 0) {
                sp.sendOverlayMessage(Component.literal("§eTodos colocados, pero hay algún error! §7Usa clic izq. para corregir"));
            } else {
                sp.sendOverlayMessage(Component.literal("§eConstruye la figura §8| §fBloques en mano: §a" + restantes + " §8| §7Clic izq. recupera bloque"));
            }
        }
    }

    private void actualizarActionBarConstruir(List<ServerPlayer> vivos) {
        for (ServerPlayer sp : vivos) {
            Isla isla = this.islaPorJugador.get(sp.getUUID());
            if (isla == null || isla.destruida) {
                continue;
            }
            actualizarActionBarJugadorConstruir(sp, isla);
        }
    }

    private void actualizarHud(MinecraftServer server) {
        int seg = Math.max(0, (this.ticksFase + 19) / 20);
        int tot = Math.max(1, (this.maxTicksFase + 19) / 20);
        if (seg == this.ultimoSegundoHud && this.fase != FaseRonda.ESCANEO && this.fase != FaseRonda.RESULTADO_RONDA && this.fase != FaseRonda.CELEBRACION_FINAL) {
            return;
        }
        this.ultimoSegundoHud = seg;
        String nombreFig = this.figuraActual != null ? this.figuraActual.nombre() : "";
        String sub;
        int rgb;
        switch (this.fase) {
            case MEMORIZAR -> {
                sub = "§bRonda " + this.ronda + " §8| §eMemoriza: §f" + nombreFig;
                rgb = 0x29B6F6;
            }
            case DESINTEGRAR -> {
                sub = "§bRonda " + this.ronda + " §8| §7Preparando isla...";
                rgb = 0x00E5FF;
            }
            case CONSTRUIR -> {
                sub = "§bRonda " + this.ronda + " §8| §aConstruye: §f" + nombreFig;
                rgb = 0x2EE66B;
            }
            case ESCANEO -> {
                sub = "§bRonda " + this.ronda + " §8| §bEscaneando obras...";
                rgb = 0x00E5FF;
            }
            case RESULTADO_RONDA -> {
                sub = "§bRonda " + this.ronda + " §8| §6Resultados de la ronda";
                rgb = 0xFFD700;
            }
            case CELEBRACION_FINAL -> {
                String g = this.ganadorFinalUuid != null ? obtenerNombreJugador(server, this.ganadorFinalUuid) : "Ganador";
                sub = "§6§lGANADOR: §f" + g;
                rgb = 0xFFD700;
            }
            default -> {
                return;
            }
        }
        MomentoLugoServerManager.enviarHudPersonalizado(server, sub, seg, tot, rgb);
    }

    private void sincronizarPayloadTodos(MinecraftServer server, ServerLevel level, int faseId, int duracionMs, boolean enfocarCamara) {
        String dimId = level.dimension().identifier().toString();
        boolean incluirCeldas = faseId == ConstruirMemoriaSyncPayload.FASE_ESCANEO
                || faseId == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA;
        int[] elims = faseId == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA
                ? this.elimTargetsActual
                : new int[0];

        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            UUID id = sp.getUUID();
            Isla isla = this.islaPorJugador.get(id);
            if (isla != null && MomentoLugoServerManager.esParticipanteVivo(id)) {
                int[] celdas = incluirCeldas ? isla.celdasEval : new int[0];
                ServerPlayNetworking.send(sp, new ConstruirMemoriaSyncPayload(
                        true,
                        dimId,
                        isla.padMinX,
                        isla.padMinY,
                        isla.padMinZ,
                        isla.facingYaw,
                        faseId,
                        duracionMs,
                        this.ronda,
                        incluirCeldas ? isla.porcentaje : 0,
                        incluirCeldas ? isla.estadoResultado : ConstruirMemoriaSyncPayload.RESULTADO_NORMAL,
                        enfocarCamara,
                        this.judgeX,
                        this.judgeY,
                        this.judgeZ,
                        celdas,
                        elims
                ));
            } else if (ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(id) && !this.islas.isEmpty()) {
                Isla ref = this.islas.get(0);
                for (Isla cand : this.islas) {
                    if (cand.activa && !cand.destruida && MomentoLugoServerManager.esParticipanteVivo(cand.duenoUuid)) {
                        ref = cand;
                        break;
                    }
                }
                int[] celdas = incluirCeldas ? ref.celdasEval : new int[0];
                ServerPlayNetworking.send(sp, new ConstruirMemoriaSyncPayload(
                        true,
                        dimId,
                        ref.padMinX,
                        ref.padMinY,
                        ref.padMinZ,
                        ref.facingYaw,
                        faseId,
                        duracionMs,
                        this.ronda,
                        incluirCeldas ? ref.porcentaje : 0,
                        incluirCeldas ? ref.estadoResultado : ConstruirMemoriaSyncPayload.RESULTADO_NORMAL,
                        false,
                        this.judgeX,
                        this.judgeY,
                        this.judgeZ,
                        celdas,
                        elims
                ));
            }
        }
    }

    private void enviarPayloadAIslaTodos(MinecraftServer server, ServerLevel level, Isla isla, int faseId, int duracionMs, boolean enfocarCamara) {
        String dimId = level.dimension().identifier().toString();
        ConstruirMemoriaSyncPayload payload = new ConstruirMemoriaSyncPayload(
                true,
                dimId,
                isla.padMinX,
                isla.padMinY,
                isla.padMinZ,
                isla.facingYaw,
                faseId,
                duracionMs,
                this.ronda,
                isla.porcentaje,
                ConstruirMemoriaSyncPayload.RESULTADO_PERFECTO,
                enfocarCamara,
                this.judgeX,
                this.judgeY,
                this.judgeZ,
                new int[0],
                new int[0]
        );
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (MomentoLugoServerManager.estaEnMomentoLugo(sp.getUUID())) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }

    private void enviarInactivoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        ConstruirMemoriaSyncPayload off = ConstruirMemoriaSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    private String obtenerNombreJugador(MinecraftServer server, UUID uuid) {
        if (uuid == null || server == null) {
            return "Jugador";
        }
        ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
        return sp != null ? sp.getScoreboardName() : uuid.toString().substring(0, 8);
    }

    @Override
    public boolean permiteConstruirEnArena(ServerPlayer player, BlockPos pos) {
        if (this.fase != FaseRonda.CONSTRUIR || player == null || pos == null) {
            return false;
        }
        Isla isla = this.islaPorJugador.get(player.getUUID());
        return isla != null && !isla.destruida && !isla.completado && isla.esDentroPad(pos);
    }

    @Override
    public boolean permiteRomperEnArena(ServerPlayer player, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public void alColocarBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
        if (this.fase != FaseRonda.CONSTRUIR || player == null || pos == null) {
            return;
        }
        Isla isla = this.islaPorJugador.get(player.getUUID());
        if (isla == null || isla.destruida || isla.completado || !isla.esDentroPad(pos)) {
            return;
        }
        this.bloquesConstruidos.add(pos.immutable());
        isla.pendienteVerificar = true;
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2, 0.2D, 0.2D, 0.2D, 0.01D);
    }

    @Override
    public void alAtacarEnArena(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos) {
        if (this.fase != FaseRonda.CONSTRUIR || player == null || pos == null) {
            return;
        }
        Isla isla = this.islaPorJugador.get(player.getUUID());
        if (isla == null || isla.destruida || isla.completado || !isla.esDentroPad(pos)) {
            return;
        }
        BlockState oldState = level.getBlockState(pos);
        if (oldState.isAir()) {
            return;
        }
        Block brokenBlock = oldState.getBlock();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        LugoJuiceHelper.sonidoPosicional(level, pos, oldState.getSoundType().getBreakSound(), 0.78F, 1.08F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, oldState),
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 6, 0.22D, 0.22D, 0.22D, 0.05D);

        if (this.conteoExactoFigura.containsKey(brokenBlock)) {
            agregarBloqueAInventario(player, brokenBlock.asItem(), 1);
            player.inventoryMenu.broadcastChanges();
            player.inventoryMenu.sendAllDataToRemote();
        }
        isla.pendienteVerificar = true;
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID id = player.getUUID();
        Isla isla = this.islaPorJugador.get(id);
        if (isla != null) {
            isla.activa = false;
        }
        this.eliminadosPendientes.remove(id);
        player.removeEffect(MobEffects.JUMP_BOOST);
        player.resetFallDistance();
        player.setDeltaMovement(Vec3.ZERO);
        limpiarInventarioJugador(player);
        ServerPlayNetworking.send(player, ConstruirMemoriaSyncPayload.inactivo());
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.fase = FaseRonda.INACTIVA;
        this.eliminadosPendientes.clear();
        enviarInactivoATodos(server);
        Set<UUID> limpiar = new HashSet<>(this.islaPorJugador.keySet());
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            limpiar.add(sp.getUUID());
        }
        for (UUID id : limpiar) {
            ServerPlayer sp = server.getPlayerList().getPlayer(id);
            if (sp != null && !sp.hasDisconnected()) {
                sp.removeEffect(MobEffects.JUMP_BOOST);
                sp.resetFallDistance();
                sp.setDeltaMovement(Vec3.ZERO);
                limpiarInventarioJugador(sp);
            }
        }
    }
}
