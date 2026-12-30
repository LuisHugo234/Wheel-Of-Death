package com.luishugomod01.oguh.bunker;

import com.luishugomod01.entity.FrogzillaEntity;
import com.luishugomod01.entity.HombreRocaEntity;
import com.luishugomod01.entity.MimicEntity;
import com.luishugomod01.oguh.OguhCompletadoFeedback;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class BunkerOguhManager {

    public static final long DURACION_BUNKER_TICKS = 24000L;
    private static final int RADIO_DETECCION_CONSTRUCCIONES = 24;
    private static final int DISTANCIA_MIN_SPAWN_O_CAMA = 60;
    private static final int INTENTOS_CANDIDATOS = 32;
    private static final int TOTAL_FILAS_COMPUERTA = 4;

    private static final ConcurrentHashMap<UUID, Integer> TELEPORT_BYPASS_DEPTH = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> ULTIMO_AVISO_TP_BLOQUEADO = new ConcurrentHashMap<>();
    private static final Set<UUID> ANUNCIADOS_LLEGADA_BUNKER = ConcurrentHashMap.newKeySet();

    private static volatile boolean eventoRefugioActivo = false;
    private static int filasAbiertasActuales = TOTAL_FILAS_COMPUERTA;

    private record CandidateSite(int x, int y, int z, int humanScore, int totalPenalty, boolean dry, boolean clearFromSpawns) {
    }

    private BunkerOguhManager() {
    }

    public static void limpiarEstadoEnMemoria() {
        TELEPORT_BYPASS_DEPTH.clear();
        ULTIMO_AVISO_TP_BLOQUEADO.clear();
        ANUNCIADOS_LLEGADA_BUNKER.clear();
        eventoRefugioActivo = false;
        filasAbiertasActuales = TOTAL_FILAS_COMPUERTA;
    }

    public static boolean isEventoRefugioActivo() {
        return eventoRefugioActivo;
    }

    public static void setEventoRefugioActivo(boolean activo) {
        eventoRefugioActivo = activo;
        if (!activo) {
            ANUNCIADOS_LLEGADA_BUNKER.clear();
        }
    }

    public static boolean registrarLlegadaBunkerEvento(MinecraftServer srv, ServerPlayer sp) {
        if (srv == null || sp == null || !eventoRefugioActivo) {
            return false;
        }
        if (!sp.isAlive() || sp.isSpectator() || sp.isCreative() || sp.hasDisconnected()) {
            return false;
        }
        if (!estaProtegidoEnBunker(sp)) {
            return false;
        }
        if (ANUNCIADOS_LLEGADA_BUNKER.add(sp.getUUID())) {
            OguhCompletadoFeedback.notificarCompletado(sp);
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e" + sp.getScoreboardName() + " §fha llegado al bunker y esta §aa salvo."),
                    false
            );
            return true;
        }
        return false;
    }

    public static boolean isBunkerActivo(MinecraftServer srv) {
        if (srv == null) {
            return false;
        }
        return BunkerOguhSavedData.get(srv.overworld()).isActive();
    }

    public static BlockPos getBunkerOrigin(MinecraftServer srv) {
        if (srv == null) {
            return BlockPos.ZERO;
        }
        return BunkerOguhSavedData.get(srv.overworld()).getOrigin();
    }

    public static Vec3 getBunkerBeaconPos(MinecraftServer srv) {
        if (srv == null) {
            return Vec3.ZERO;
        }
        BunkerOguhSavedData data = BunkerOguhSavedData.get(srv.overworld());
        BlockPos origin = data.getOrigin();
        return new Vec3(origin.getX() + 0.5, origin.getY() + 15.0, origin.getZ() + 0.5);
    }

    public static boolean esPuertaCerrada(ServerLevel level) {
        if (level == null || !level.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        BunkerOguhSavedData data = BunkerOguhSavedData.get(level);
        return data.isActive() && data.isPuertaCerrada();
    }

    public static boolean estaProtegidoEnBunker(ServerPlayer player) {
        if (player == null || !(player.level() instanceof ServerLevel sLvl)) {
            return false;
        }
        if (!sLvl.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        return BunkerOguhSavedData.get(sLvl).containsInterior(player.getX(), player.getY(), player.getZ());
    }

    public static boolean esPosicionProtegidaBunker(Level level, double x, double y, double z) {
        if (!(level instanceof ServerLevel sLvl) || !sLvl.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        return BunkerOguhSavedData.get(sLvl).containsInterior(x, y, z);
    }

    public static boolean esPosicionDentroVolumenBunker(Level level, double x, double y, double z, double margin) {
        if (!(level instanceof ServerLevel sLvl) || !sLvl.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        return BunkerOguhSavedData.get(sLvl).containsOuter(x, y, z, margin);
    }

    public static boolean esBloqueProtegidoBunker(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel sLvl) || !sLvl.dimension().equals(Level.OVERWORLD) || pos == null) {
            return false;
        }
        return BunkerOguhSavedData.get(sLvl).containsOuter(pos.getX(), pos.getY(), pos.getZ());
    }

    public static void ejecutarConBypassTeletransporte(UUID playerId, Runnable action) {
        if (action == null) {
            return;
        }
        if (playerId == null) {
            action.run();
            return;
        }
        TELEPORT_BYPASS_DEPTH.merge(playerId, 1, Integer::sum);
        try {
            action.run();
        } finally {
            TELEPORT_BYPASS_DEPTH.compute(playerId, (id, depth) -> (depth == null || depth <= 1) ? null : (depth - 1));
        }
    }

    public static boolean tieneBypassTeletransporte(UUID playerId) {
        if (playerId == null) {
            return false;
        }
        Integer depth = TELEPORT_BYPASS_DEPTH.get(playerId);
        return depth != null && depth > 0;
    }

    public static void notificarTeletransporteBloqueado(ServerPlayer player) {
        notificarConThrottle(player, "§cTeletransporte bloqueado dentro del bunker.");
    }

    public static void notificarCompuertaSellada(ServerPlayer player) {
        notificarConThrottle(player, "§cLa compuerta del bunker esta sellada.");
    }

    private static void notificarConThrottle(ServerPlayer player, String mensaje) {
        if (player == null || !(player.level() instanceof ServerLevel sLvl)) {
            return;
        }
        long now = sLvl.getGameTime();
        Long prev = ULTIMO_AVISO_TP_BLOQUEADO.get(player.getUUID());
        if (prev == null || now - prev >= 20L) {
            ULTIMO_AVISO_TP_BLOQUEADO.put(player.getUUID(), now);
            player.sendOverlayMessage(Component.literal(mensaje));
        }
    }

    public static boolean debeBloquearTeletransporte(
            ServerPlayer player,
            ServerLevel targetLevel,
            double destX,
            double destY,
            double destZ
    ) {
        if (player == null || !player.isAlive() || player.isDeadOrDying() || player.isSpectator()) {
            return false;
        }
        if (tieneBypassTeletransporte(player.getUUID())) {
            return false;
        }
        boolean origenEnBunker = estaProtegidoEnBunker(player);
        if (origenEnBunker) {
            notificarTeletransporteBloqueado(player);
            return true;
        }
        if (targetLevel != null && targetLevel.dimension().equals(Level.OVERWORLD)) {
            BunkerOguhSavedData data = BunkerOguhSavedData.get(targetLevel);
            if (data.isActive() && data.isPuertaCerrada() && data.containsOuter(destX, destY, destZ, 0.5)) {
                notificarCompuertaSellada(player);
                return true;
            }
        }
        return false;
    }

    public static boolean debeBloquearRomperBloque(Level world, Player player, BlockPos pos) {
        if (world == null || pos == null || (player != null && player.isCreative())) {
            return false;
        }
        if (esBloqueProtegidoBunker(world, pos)) {
            if (player instanceof ServerPlayer sp) {
                notificarConThrottle(sp, "§cNo puedes destruir bloques del bunker.");
            }
            return true;
        }
        return false;
    }

    public static boolean debeBloquearUsoBloque(Level world, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (world == null || player == null || hitResult == null || player.isCreative()) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }
        boolean colocaOAltera = stack.getItem() instanceof BlockItem
                || stack.is(Items.WATER_BUCKET)
                || stack.is(Items.LAVA_BUCKET)
                || stack.is(Items.POWDER_SNOW_BUCKET)
                || stack.is(Items.FLINT_AND_STEEL)
                || stack.is(Items.FIRE_CHARGE)
                || stack.is(Items.TNT)
                || stack.is(Items.END_CRYSTAL);
        if (!colocaOAltera) {
            return false;
        }
        BlockPos hitPos = hitResult.getBlockPos();
        BlockPos placePos = hitPos.relative(hitResult.getDirection());
        if (esBloqueProtegidoBunker(world, hitPos) || esBloqueProtegidoBunker(world, placePos)) {
            if (player instanceof ServerPlayer sp) {
                notificarConThrottle(sp, "§cNo puedes modificar bloques dentro del bunker.");
            }
            return true;
        }
        return false;
    }

    public static boolean debeBloquearItemTeletransporte(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return false;
        }
        if (!stack.is(Items.ENDER_PEARL) && !stack.is(Items.CHORUS_FRUIT)) {
            return false;
        }
        if (estaProtegidoEnBunker(player)) {
            notificarTeletransporteBloqueado(player);
            return true;
        }
        return false;
    }

    public static double calcularMediana(List<Double> valores) {
        if (valores == null || valores.isEmpty()) {
            return 0.0;
        }
        List<Double> ordenados = new ArrayList<>(valores);
        ordenados.sort(Double::compareTo);
        int n = ordenados.size();
        if ((n & 1) == 1) {
            return ordenados.get(n / 2);
        }
        return (ordenados.get(n / 2 - 1) + ordenados.get(n / 2)) * 0.5;
    }

    public static BlockPos generarBunkerNuevo(MinecraftServer srv, List<ServerPlayer> jugadores, boolean activarProteccionEvento) {
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (data.isActive()) {
            desmaterializarYRestaurar(srv, true);
        }

        List<Double> xs = new ArrayList<>();
        List<Double> zs = new ArrayList<>();
        List<ServerPlayer> ovPlayers = new ArrayList<>();
        if (jugadores != null) {
            for (ServerPlayer sp : jugadores) {
                if (sp != null && sp.isAlive() && !sp.isSpectator() && !sp.isCreative()
                        && sp.level().dimension().equals(Level.OVERWORLD)) {
                    xs.add(sp.getX());
                    zs.add(sp.getZ());
                    ovPlayers.add(sp);
                }
            }
        }

        double centerX;
        double centerZ;
        double minDist;
        double maxDist;
        if (ovPlayers.isEmpty()) {
            BlockPos spawnPos = overworld.getRespawnData().pos();
            centerX = spawnPos.getX();
            centerZ = spawnPos.getZ();
            minDist = 120.0;
            maxDist = 220.0;
        } else {
            centerX = calcularMediana(xs);
            centerZ = calcularMediana(zs);
            int n = ovPlayers.size();
            double dispersion = 0.0;
            if (n >= 2) {
                List<Double> dists = new ArrayList<>(n);
                for (ServerPlayer sp : ovPlayers) {
                    dists.add(Math.hypot(sp.getX() - centerX, sp.getZ() - centerZ));
                }
                dists.sort(Double::compareTo);
                dispersion = dists.get((int) Math.floor((n - 1) * 0.75));
            }
            if (n == 1 || dispersion <= 400.0) {
                minDist = 255.0;
                maxDist = 370.0;
            } else {
                minDist = 100.0;
                maxDist = 200.0;
            }
        }

        List<BlockPos> protectedPoints = recolectarPuntosProtegidos(overworld, srv);
        CandidateSite chosen = buscarMejorSitio(overworld, centerX, centerZ, minDist, maxDist, protectedPoints);
        Direction facing = calcularFacingHaciaCentro(chosen.x(), chosen.z(), centerX, centerZ);

        BlockPos origin = new BlockPos(chosen.x(), chosen.y(), chosen.z());
        construirBunkerYGuardarSnapshot(overworld, data, origin, facing);

        eventoRefugioActivo = activarProteccionEvento;
        ANUNCIADOS_LLEGADA_BUNKER.clear();
        filasAbiertasActuales = TOTAL_FILAS_COMPUERTA;
        return origin;
    }

    private static List<BlockPos> recolectarPuntosProtegidos(ServerLevel overworld, MinecraftServer srv) {
        List<BlockPos> puntos = new ArrayList<>();
        puntos.add(overworld.getRespawnData().pos());
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            ServerPlayer.RespawnConfig cfg = sp.getRespawnConfig();
            if (cfg != null && cfg.respawnData().dimension().equals(Level.OVERWORLD)) {
                puntos.add(cfg.respawnData().pos());
            }
        }
        return puntos;
    }

    private static CandidateSite buscarMejorSitio(
            ServerLevel overworld,
            double centerX,
            double centerZ,
            double minDist,
            double maxDist,
            List<BlockPos> protectedPoints
    ) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        CandidateSite best = null;
        int seaLevel = overworld.getSeaLevel();
        double minSpawnDistSq = (double) DISTANCIA_MIN_SPAWN_O_CAMA * DISTANCIA_MIN_SPAWN_O_CAMA;
        double distSpan = Math.max(1.0, maxDist - minDist);

        for (int intento = 0; intento < INTENTOS_CANDIDATOS; intento++) {
            double ang = (intento * 2.399963229728653) + rng.nextDouble(-0.45, 0.45);
            double dist = minDist + rng.nextDouble() * distSpan;
            int cx = (int) Math.round(centerX + Math.cos(ang) * dist);
            int cz = (int) Math.round(centerZ + Math.sin(ang) * dist);

            overworld.getChunk(cx >> 4, cz >> 4);
            int topY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
            if (topY <= overworld.getMinY() + 6 || topY >= overworld.getMaxY() - 20) {
                continue;
            }

            boolean clearFromSpawns = true;
            for (BlockPos pp : protectedPoints) {
                double dx = cx - pp.getX();
                double dz = cz - pp.getZ();
                if ((dx * dx + dz * dz) < minSpawnDistSq) {
                    clearFromSpawns = false;
                    break;
                }
            }

            BlockState ground = overworld.getBlockState(new BlockPos(cx, topY - 1, cz));
            boolean centerWaterOrIce = esBloqueAguaOHielo(ground) || topY < seaLevel;
            boolean dry = !centerWaterOrIce;

            int[] offsets = { -11, -6, 0, 6, 11 };
            int minSampleY = Integer.MAX_VALUE;
            int maxSampleY = Integer.MIN_VALUE;
            int wetSamples = 0;
            List<Integer> dryHeights = new ArrayList<>(25);
            for (int ox : offsets) {
                for (int oz : offsets) {
                    overworld.getChunk((cx + ox) >> 4, (cz + oz) >> 4);
                    int cy = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx + ox, cz + oz);
                    minSampleY = Math.min(minSampleY, cy);
                    maxSampleY = Math.max(maxSampleY, cy);
                    BlockState cs = overworld.getBlockState(new BlockPos(cx + ox, cy - 1, cz + oz));
                    if (esBloqueAguaOHielo(cs)) {
                        wetSamples++;
                    } else if (cy >= seaLevel - 1) {
                        dryHeights.add(cy);
                    }
                }
            }
            int heightSpread = Math.max(0, maxSampleY - minSampleY);
            int leveledY;
            if (!dryHeights.isEmpty()) {
                dryHeights.sort(Integer::compareTo);
                leveledY = Math.max(seaLevel, dryHeights.get(dryHeights.size() / 2));
            } else {
                leveledY = Math.max(seaLevel, topY);
            }

            int slopePenalty = heightSpread > 6 ? (heightSpread - 6) * 80 : heightSpread * 4;
            int waterPenalty = (centerWaterOrIce ? 2500 : 0) + wetSamples * 600;
            int spawnPenalty = clearFromSpawns ? 0 : 3000;

            int humanScore = evaluarIntervencionHumana(overworld, cx, leveledY, cz);
            if (dry && clearFromSpawns && humanScore == 0 && wetSamples == 0 && heightSpread <= 6) {
                return new CandidateSite(cx, leveledY, cz, 0, 0, true, true);
            }

            int totalPenalty = humanScore * 120 + slopePenalty + waterPenalty + spawnPenalty;
            CandidateSite cand = new CandidateSite(cx, leveledY, cz, humanScore, totalPenalty, dry && wetSamples == 0, clearFromSpawns);
            if (best == null || cand.totalPenalty() < best.totalPenalty()) {
                best = cand;
            }
        }

        if (best != null) {
            return best;
        }
        int fallbackX = (int) Math.round(centerX + (minDist + maxDist) * 0.5);
        int fallbackZ = (int) Math.round(centerZ);
        overworld.getChunk(fallbackX >> 4, fallbackZ >> 4);
        int fallbackY = Math.max(seaLevel, overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fallbackX, fallbackZ));
        return new CandidateSite(fallbackX, fallbackY, fallbackZ, 0, 0, true, true);
    }

    private static boolean esBloqueAguaOHielo(BlockState state) {
        return !state.getFluidState().isEmpty()
                || state.is(Blocks.WATER)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.LAVA)
                || state.is(Blocks.MAGMA_BLOCK);
    }

    private static int evaluarIntervencionHumana(ServerLevel overworld, int cx, int topY, int cz) {
        int score = 0;
        int minY = Math.max(overworld.getMinY() + 1, topY - 4);
        int maxY = Math.min(overworld.getMaxY() - 2, topY + 10);
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (int x = cx - RADIO_DETECCION_CONSTRUCCIONES; x <= cx + RADIO_DETECCION_CONSTRUCCIONES; x++) {
            for (int z = cz - RADIO_DETECCION_CONSTRUCCIONES; z <= cz + RADIO_DETECCION_CONSTRUCCIONES; z++) {
                int dx = x - cx;
                int dz = z - cz;
                if ((dx * dx + dz * dz) > (RADIO_DETECCION_CONSTRUCCIONES * RADIO_DETECCION_CONSTRUCCIONES)) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    mpos.set(x, y, z);
                    BlockState state = overworld.getBlockState(mpos);
                    if (state.isAir()) {
                        continue;
                    }
                    if (overworld.getBlockEntity(mpos) != null || esBloqueConstruccionJugador(state)) {
                        score++;
                        if (score >= 40) {
                            return score;
                        }
                    }
                }
            }
        }
        return score;
    }

    private static boolean esBloqueConstruccionJugador(BlockState state) {
        if (state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.ENDER_CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.FURNACE)
                || state.is(Blocks.BLAST_FURNACE)
                || state.is(Blocks.SMOKER)
                || state.is(Blocks.CRAFTING_TABLE)
                || state.is(Blocks.ANVIL)
                || state.is(Blocks.CHIPPED_ANVIL)
                || state.is(Blocks.DAMAGED_ANVIL)
                || state.is(Blocks.ENCHANTING_TABLE)
                || state.is(Blocks.BRICKS)
                || state.is(Blocks.TORCH)
                || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH)
                || state.is(Blocks.SOUL_WALL_TORCH)
                || state.is(Blocks.REDSTONE_TORCH)
                || state.is(Blocks.REDSTONE_WALL_TORCH)
                || state.is(Blocks.LANTERN)
                || state.is(Blocks.SOUL_LANTERN)
                || state.is(Blocks.GLASS)
                || state.is(Blocks.TINTED_GLASS)
                || state.is(BlockTags.BEDS)
                || state.is(BlockTags.PLANKS)
                || state.is(BlockTags.STONE_BRICKS)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.SHULKER_BOXES)) {
            return true;
        }
        Block block = state.getBlock();
        Identifier key = BuiltInRegistries.BLOCK.getKey(block);
        if (key != null) {
            String path = key.getPath();
            return path.contains("concrete") || path.contains("glass");
        }
        return false;
    }

    private static Direction calcularFacingHaciaCentro(int bx, int bz, double centerX, double centerZ) {
        double dx = centerX - bx;
        double dz = centerZ - bz;
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx >= 0.0 ? Direction.EAST : Direction.WEST;
        }
        return dz >= 0.0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static BlockPos localToWorld(BlockPos origin, Direction facing, int lx, int ly, int lz) {
        return switch (facing) {
            case NORTH -> origin.offset(-lx, ly, -lz);
            case EAST -> origin.offset(lz, ly, -lx);
            case WEST -> origin.offset(-lz, ly, lx);
            default -> origin.offset(lx, ly, lz);
        };
    }

    private static void construirBunkerYGuardarSnapshot(
            ServerLevel overworld,
            BunkerOguhSavedData data,
            BlockPos origin,
            Direction facing
    ) {
        Map<BlockPos, BlockState> snapshotMap = new LinkedHashMap<>();

        int minX = origin.getX();
        int minY = origin.getY();
        int minZ = origin.getZ();
        int maxX = origin.getX();
        int maxY = origin.getY();
        int maxZ = origin.getZ();

        int intMinX = Integer.MAX_VALUE;
        int intMinY = Integer.MAX_VALUE;
        int intMinZ = Integer.MAX_VALUE;
        int intMaxX = Integer.MIN_VALUE;
        int intMaxY = Integer.MIN_VALUE;
        int intMaxZ = Integer.MIN_VALUE;

        for (int lx = -11; lx <= 11; lx++) {
            for (int lz = -11; lz <= 11; lz++) {
                for (int ly = -6; ly <= -1; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    BlockState existing = overworld.getBlockState(pos);
                    if (existing.isAir() || !existing.getFluidState().isEmpty() || existing.canBeReplaced()) {
                        BlockState foundation = (Math.abs(lx) == 11 || Math.abs(lz) == 11)
                                ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                                : Blocks.COBBLESTONE.defaultBlockState();
                        colocarConSnapshot(overworld, snapshotMap, pos, foundation);
                    }
                }
            }
        }

        for (int lx = -11; lx <= 11; lx++) {
            for (int ly = 0; ly <= 10; ly++) {
                for (int lz = -11; lz <= 11; lz++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    minX = Math.min(minX, pos.getX());
                    minY = Math.min(minY, pos.getY());
                    minZ = Math.min(minZ, pos.getZ());
                    maxX = Math.max(maxX, pos.getX());
                    maxY = Math.max(maxY, pos.getY());
                    maxZ = Math.max(maxZ, pos.getZ());

                    boolean enInterior = lx >= -8 && lx <= 8 && ly >= 1 && ly <= 6 && lz >= -8 && lz <= 8;
                    if (enInterior) {
                        intMinX = Math.min(intMinX, pos.getX());
                        intMinY = Math.min(intMinY, pos.getY());
                        intMinZ = Math.min(intMinZ, pos.getZ());
                        intMaxX = Math.max(intMaxX, pos.getX());
                        intMaxY = Math.max(intMaxY, pos.getY());
                        intMaxZ = Math.max(intMaxZ, pos.getZ());
                    }

                    BlockState desired = elegirBloqueBunker(lx, ly, lz);
                    colocarConSnapshot(overworld, snapshotMap, pos, desired);
                }
            }
        }

        for (int lx = -1; lx <= 1; lx++) {
            for (int lz = -1; lz <= 1; lz++) {
                BlockPos base = localToWorld(origin, facing, lx, 11, lz);
                BlockState bs = (lx == 0 && lz == 0)
                        ? Blocks.IRON_BLOCK.defaultBlockState()
                        : Blocks.POLISHED_BASALT.defaultBlockState();
                colocarConSnapshot(overworld, snapshotMap, base, bs);
                if (Math.abs(lx) + Math.abs(lz) == 1) {
                    colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, 12, lz), Blocks.IRON_BARS.defaultBlockState());
                }
            }
        }
        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, 0, 12, 0), Blocks.IRON_BLOCK.defaultBlockState());
        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, 0, 13, 0), Blocks.SEA_LANTERN.defaultBlockState());
        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, 0, 14, 0), Blocks.IRON_BARS.defaultBlockState());

        for (int lx = -3; lx <= 3; lx++) {
            for (int lz = 13; lz <= 14; lz++) {
                for (int ly = -6; ly <= -1; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    BlockState existing = overworld.getBlockState(pos);
                    if (existing.isAir() || !existing.getFluidState().isEmpty() || existing.canBeReplaced()) {
                        BlockState foundation = (Math.abs(lx) == 3)
                                ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                                : Blocks.COBBLESTONE.defaultBlockState();
                        colocarConSnapshot(overworld, snapshotMap, pos, foundation);
                    }
                }
                if (Math.abs(lx) == 3) {
                    colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, 0, lz), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, 1, lz), Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState());
                    for (int ly = 2; ly <= 6; ly++) {
                        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ly, lz), Blocks.AIR.defaultBlockState());
                    }
                } else {
                    BlockState landing = (lz == 13)
                            ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                            : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                    colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, 0, lz), landing);
                    for (int ly = 1; ly <= 6; ly++) {
                        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ly, lz), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        construirEscalinataEntrada(overworld, snapshotMap, origin, facing);
        despejarArbolesYFollaje(overworld, snapshotMap, origin, facing);

        for (int lx = -3; lx <= 3; lx++) {
            for (int ly = 0; ly <= 6; ly++) {
                BlockPos pos = localToWorld(origin, facing, lx, ly, 12);
                if (ly == 0) {
                    colocarConSnapshot(overworld, snapshotMap, pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                } else if (ly == 6) {
                    BlockState topState = (Math.abs(lx) == 2)
                            ? Blocks.REDSTONE_BLOCK.defaultBlockState()
                            : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                    colocarConSnapshot(overworld, snapshotMap, pos, topState);
                } else if (Math.abs(lx) <= 2 && ly <= 4) {
                    colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                } else if (ly == 5 && Math.abs(lx) == 2) {
                    colocarConSnapshot(overworld, snapshotMap, pos, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true));
                } else {
                    boolean amarillo = ((lx + ly) & 1) == 0;
                    BlockState hazard = amarillo
                            ? Blocks.CONCRETE.yellow().defaultBlockState()
                            : Blocks.CONCRETE.black().defaultBlockState();
                    colocarConSnapshot(overworld, snapshotMap, pos, hazard);
                }
            }
        }

        int maxAllowedY = origin.getY() + 14;
        List<BunkerOguhSavedData.BlockSnapshot> snapshotList = new ArrayList<>(snapshotMap.size());
        for (Map.Entry<BlockPos, BlockState> entry : snapshotMap.entrySet()) {
            BlockPos bp = entry.getKey();
            minX = Math.min(minX, bp.getX());
            minY = Math.min(minY, bp.getY());
            minZ = Math.min(minZ, bp.getZ());
            maxX = Math.max(maxX, bp.getX());
            maxY = Math.min(maxAllowedY, Math.max(maxY, bp.getY()));
            maxZ = Math.max(maxZ, bp.getZ());
            snapshotList.add(new BunkerOguhSavedData.BlockSnapshot(bp, entry.getValue()));
        }

        long expireTick = overworld.getGameTime() + DURACION_BUNKER_TICKS;
        data.setBunker(
                origin,
                facing,
                minX, minY, minZ,
                maxX, maxY, maxZ,
                intMinX, intMinY, intMinZ,
                intMaxX, intMaxY, intMaxZ,
                expireTick,
                false,
                snapshotList
        );
    }

    private static BlockState elegirBloqueBunker(int lx, int ly, int lz) {
        int ax = Math.abs(lx);
        int az = Math.abs(lz);
        boolean outerWall = ax == 11 || az == 11;
        boolean midWall = ax == 10 || az == 10;
        boolean innerWall = ax == 9 || az == 9;
        boolean cornerButtress = (ax >= 9 && az >= 9);

        if (ly == 0) {
            if (outerWall || midWall || innerWall) {
                return cornerButtress ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
            }
            if (lx == 0 && lz == 0) {
                return Blocks.REDSTONE_BLOCK.defaultBlockState();
            }
            if (lz == 8 && ax <= 3) {
                boolean amarillo = (lx & 1) == 0;
                return amarillo ? Blocks.CONCRETE.yellow().defaultBlockState() : Blocks.CONCRETE.black().defaultBlockState();
            }
            if (ax <= 1 || (lz >= 0 && ax <= 2 && lz <= 8)) {
                return (lx == 0 && (lz % 2 == 0))
                        ? Blocks.IRON_BLOCK.defaultBlockState()
                        : Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
            if ((ax + az) % 4 == 0) {
                return Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
            return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }

        if (ly == 10) {
            if (ax <= 8 && az <= 8) {
                if (ax == 8 || az == 8) {
                    return Blocks.IRON_BLOCK.defaultBlockState();
                }
                return ((ax + az) % 3 == 0)
                        ? Blocks.DEEPSLATE_TILES.defaultBlockState()
                        : Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            }
            return Blocks.AIR.defaultBlockState();
        }

        if (ly == 9) {
            if (outerWall) {
                return (ax == 11 && az == 11) || (ax % 4 == 0) || (az % 4 == 0)
                        ? Blocks.IRON_BLOCK.defaultBlockState()
                        : Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
            return ((ax + az) % 2 == 0)
                    ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
                    : Blocks.DEEPSLATE_TILES.defaultBlockState();
        }

        if (ly == 8) {
            if (lx == 0 && lz == 0) {
                return Blocks.REDSTONE_BLOCK.defaultBlockState();
            }
            return Blocks.OBSIDIAN.defaultBlockState();
        }

        if (ly == 7) {
            if (outerWall || midWall || innerWall) {
                return cornerButtress ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
            }
            if ((ax == 5 && az == 5) || (ax == 5 && lz == 0) || (lx == 0 && az == 5) || (ax == 2 && az == 2)) {
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            if (lx == 0 && lz == 0) {
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }

        if (lz == 11 && ax <= 2 && ly >= 1 && ly <= 4) {
            return Blocks.AIR.defaultBlockState();
        }
        if (lz == 10 && ax <= 2 && ly >= 1 && ly <= 4) {
            return Blocks.AIR.defaultBlockState();
        }
        if (lz == 9 && ax <= 3 && ly >= 1 && ly <= 5) {
            if (ax <= 2 && ly <= 4) {
                return Blocks.AIR.defaultBlockState();
            }
            return Blocks.CONCRETE.red().defaultBlockState();
        }
        if (lz == 10 && ax == 3 && ly >= 1 && ly <= 4) {
            return Blocks.CONCRETE.red().defaultBlockState();
        }
        if (lz == 9 && lx == 0 && ly == 2) {
            return Blocks.AIR.defaultBlockState();
        }

        if (outerWall) {
            if (ax == 11 && az == 11) {
                return Blocks.IRON_BLOCK.defaultBlockState();
            }
            if ((ax == 11 && (az == 10 || az == 4 || az == 0)) || (az == 11 && (ax == 10 || ax == 4 || ax == 0))) {
                return Blocks.POLISHED_BASALT.defaultBlockState();
            }
            if (ly == 5 || ly == 1) {
                return Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
            if (ly == 4 && ((ax == 11 && az % 3 == 0) || (az == 11 && ax % 3 == 0))) {
                return Blocks.IRON_BLOCK.defaultBlockState();
            }
            return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        }

        if (midWall) {
            return Blocks.OBSIDIAN.defaultBlockState();
        }

        if (innerWall) {
            if (cornerButtress) {
                return Blocks.IRON_BLOCK.defaultBlockState();
            }
            if (lz == -9 && ax <= 2 && ly == 2) {
                return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            }
            if (lz == -9 && ly == 4 && (ax == 1 || ax == 3 || ax == 5)) {
                return Blocks.OCHRE_FROGLIGHT.defaultBlockState();
            }
            if (((ax == 9 && az == 7) || (az == 9 && ax == 7)) && ly >= 2 && ly <= 4) {
                return Blocks.OCHRE_FROGLIGHT.defaultBlockState();
            }
            if (ly == 1 || ly == 6) {
                return Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
            if (ax == 9 && az % 4 == 0) {
                return Blocks.POLISHED_BASALT.defaultBlockState();
            }
            return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }

        if (ly == 6 && (ax == 4 || az == 4)) {
            return Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState();
        }

        if (ly == 1 && ax <= 2 && Math.abs(lz) <= 1) {
            if (lx == 0 && lz == 0) {
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            if (ax == 1 && lz == 0) {
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            if (ax == 2 || Math.abs(lz) == 1) {
                return Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState();
            }
            return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }

        if (ly == 1 && ax == 8 && Math.abs(lz) <= 5) {
            return (Math.abs(lz) == 5)
                    ? Blocks.POLISHED_BASALT.defaultBlockState()
                    : Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState();
        }

        if (lz == -8 && ax <= 4 && (ly == 1 || ly == 2)) {
            if (ly == 2 && ax <= 2 && (lx % 2 == 0)) {
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            if (ly == 2 && ax == 4) {
                return Blocks.POLISHED_BASALT.defaultBlockState();
            }
            return (ax == 0 || ax == 4)
                    ? Blocks.IRON_BLOCK.defaultBlockState()
                    : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        }

        return Blocks.AIR.defaultBlockState();
    }

    private static void construirEscalinataEntrada(
            ServerLevel overworld,
            Map<BlockPos, BlockState> snapshotMap,
            BlockPos origin,
            Direction facing
    ) {
        BlockState downStair = Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing.getOpposite());
        BlockState upStair = Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing);

        int firstSurfaceY = medirSuperficieSolidaMedianaEntrada(overworld, origin, facing, 15, origin.getY() + 16);
        boolean subir = firstSurfaceY > origin.getY() + 1;
        int[] usedSteps = new int[5];

        if (subir) {
            for (int lx = -2; lx <= 2; lx++) {
                int maxStep = 0;
                for (int step = 1; step <= 14; step++) {
                    int lz = 14 + step;
                    int stairLy = step;
                    int stairWorldY = origin.getY() + stairLy;
                    BlockPos colBase = localToWorld(origin, facing, lx, 0, lz);
                    int colSurfaceY = encontrarSuperficieSolidaRealY(overworld, colBase.getX(), colBase.getZ(), origin.getY() + 20);
                    if (stairWorldY >= colSurfaceY) {
                        break;
                    }
                    colocarSoporteHastaSuelo(overworld, snapshotMap, origin, facing, lx, stairLy - 1, lz, 8, false);
                    colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, stairLy, lz), upStair);
                    for (int ay = stairLy + 1; ay <= stairLy + 4; ay++) {
                        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ay, lz), Blocks.AIR.defaultBlockState());
                    }
                    maxStep = step;
                }
                usedSteps[lx + 2] = maxStep;
            }
            construirBarandalLateral(overworld, snapshotMap, origin, facing, -3, usedSteps[0], true);
            construirBarandalLateral(overworld, snapshotMap, origin, facing, 3, usedSteps[4], true);
        } else {
            for (int lx = -2; lx <= 2; lx++) {
                int maxStep = 0;
                for (int step = 1; step <= 14; step++) {
                    int lz = 14 + step;
                    int stairLy = 1 - step;
                    int stairWorldY = origin.getY() + stairLy;
                    BlockPos colBase = localToWorld(origin, facing, lx, 0, lz);
                    int colSurfaceY = encontrarSuperficieSolidaRealY(overworld, colBase.getX(), colBase.getZ(), origin.getY() + 10);
                    if (stairWorldY > colSurfaceY) {
                        colocarSoporteHastaSuelo(overworld, snapshotMap, origin, facing, lx, stairLy - 1, lz, 8, false);
                        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, stairLy, lz), downStair);
                        for (int ay = stairLy + 1; ay <= stairLy + 4; ay++) {
                            colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ay, lz), Blocks.AIR.defaultBlockState());
                        }
                        maxStep = step;
                    } else if (stairWorldY == colSurfaceY) {
                        colocarSoporteHastaSuelo(overworld, snapshotMap, origin, facing, lx, stairLy - 1, lz, 8, false);
                        colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, stairLy, lz), downStair);
                        for (int ay = stairLy + 1; ay <= stairLy + 4; ay++) {
                            colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ay, lz), Blocks.AIR.defaultBlockState());
                        }
                        maxStep = step;
                        break;
                    } else {
                        int transLy = colSurfaceY - 1 - origin.getY();
                        BlockPos transPos = localToWorld(origin, facing, lx, transLy, lz);
                        if (!esTerrenoSolidoReal(overworld.getBlockState(transPos))) {
                            colocarConSnapshot(overworld, snapshotMap, transPos, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                        }
                        for (int ay = transLy + 1; ay <= transLy + 4; ay++) {
                            colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ay, lz), Blocks.AIR.defaultBlockState());
                        }
                        maxStep = step;
                        break;
                    }
                }
                usedSteps[lx + 2] = maxStep;
            }
            construirBarandalLateral(overworld, snapshotMap, origin, facing, -3, usedSteps[0], false);
            construirBarandalLateral(overworld, snapshotMap, origin, facing, 3, usedSteps[4], false);
        }
    }

    private static void construirBarandalLateral(
            ServerLevel overworld,
            Map<BlockPos, BlockState> snapshotMap,
            BlockPos origin,
            Direction facing,
            int lx,
            int maxStep,
            boolean subir
    ) {
        for (int step = 1; step <= maxStep; step++) {
            int lz = 14 + step;
            int railLy = subir ? step : (1 - step);
            colocarSoporteHastaSuelo(overworld, snapshotMap, origin, facing, lx, railLy - 1, lz, 8, true);
            colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, railLy, lz), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, railLy + 1, lz), Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState());
            for (int ay = railLy + 2; ay <= railLy + 4; ay++) {
                colocarConSnapshot(overworld, snapshotMap, localToWorld(origin, facing, lx, ay, lz), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void colocarSoporteHastaSuelo(
            ServerLevel overworld,
            Map<BlockPos, BlockState> snapshotMap,
            BlockPos origin,
            Direction facing,
            int lx,
            int startLy,
            int lz,
            int maxDepth,
            boolean lateral
    ) {
        BlockState fill = lateral
                ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                : Blocks.COBBLESTONE.defaultBlockState();
        for (int d = 0; d < maxDepth; d++) {
            int fy = startLy - d;
            BlockPos fpos = localToWorld(origin, facing, lx, fy, lz);
            if (fpos.getY() <= overworld.getMinY() + 1) {
                break;
            }
            if (esTerrenoSolidoReal(overworld.getBlockState(fpos))) {
                break;
            }
            colocarConSnapshot(overworld, snapshotMap, fpos, fill);
        }
    }

    private static boolean esTerrenoSolidoReal(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        return !state.is(Blocks.SNOW)
                && !state.is(BlockTags.LEAVES)
                && !state.is(BlockTags.LOGS)
                && !state.is(BlockTags.FLOWERS)
                && !state.is(BlockTags.SAPLINGS)
                && !state.is(BlockTags.REPLACEABLE)
                && !state.is(Blocks.SHORT_GRASS)
                && !state.is(Blocks.TALL_GRASS)
                && !state.is(Blocks.FERN)
                && !state.is(Blocks.LARGE_FERN)
                && !state.is(Blocks.VINE)
                && !state.canBeReplaced();
    }

    private static int encontrarSuperficieSolidaRealY(ServerLevel overworld, int x, int z, int startY) {
        overworld.getChunk(x >> 4, z >> 4);
        int top = Math.min(overworld.getMaxY() - 2, startY);
        int bottom = overworld.getMinY() + 1;
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int y = top; y >= bottom; y--) {
            mpos.set(x, y, z);
            if (esTerrenoSolidoReal(overworld.getBlockState(mpos))) {
                return y + 1;
            }
        }
        return bottom;
    }

    private static int medirSuperficieSolidaMedianaEntrada(
            ServerLevel overworld,
            BlockPos origin,
            Direction facing,
            int lz,
            int scanTopY
    ) {
        List<Integer> heights = new ArrayList<>(5);
        for (int lx = -2; lx <= 2; lx++) {
            BlockPos sample = localToWorld(origin, facing, lx, 0, lz);
            heights.add(encontrarSuperficieSolidaRealY(overworld, sample.getX(), sample.getZ(), scanTopY));
        }
        heights.sort(Integer::compareTo);
        return heights.get(heights.size() / 2);
    }

    private static void despejarArbolesYFollaje(
            ServerLevel overworld,
            Map<BlockPos, BlockState> snapshotMap,
            BlockPos origin,
            Direction facing
    ) {
        for (int lx = -4; lx <= 4; lx++) {
            for (int lz = 12; lz <= 19; lz++) {
                for (int ly = 0; ly <= 10; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    if (esFollajeOArbol(overworld.getBlockState(pos))) {
                        colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                for (int ly = 11; ly <= 22; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    if (esTroncoOHoja(overworld.getBlockState(pos))) {
                        colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        for (int lx = -13; lx <= 13; lx++) {
            for (int lz = -13; lz <= 13; lz++) {
                if (Math.abs(lx) <= 11 && Math.abs(lz) <= 11) {
                    for (int ly = 11; ly <= 22; ly++) {
                        if (Math.abs(lx) <= 1 && Math.abs(lz) <= 1 && ly <= 14) {
                            continue;
                        }
                        BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                        if (esTroncoOHoja(overworld.getBlockState(pos))) {
                            colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                    continue;
                }
                for (int ly = 0; ly <= 11; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    if (esFollajeOArbol(overworld.getBlockState(pos))) {
                        colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                for (int ly = 12; ly <= 22; ly++) {
                    BlockPos pos = localToWorld(origin, facing, lx, ly, lz);
                    if (esTroncoOHoja(overworld.getBlockState(pos))) {
                        colocarConSnapshot(overworld, snapshotMap, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    private static boolean esTroncoOHoja(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.is(Blocks.VINE);
    }

    private static boolean esFollajeOArbol(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.REPLACEABLE)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.VINE);
    }

    private static void colocarConSnapshot(
            ServerLevel overworld,
            Map<BlockPos, BlockState> snapshotMap,
            BlockPos pos,
            BlockState desired
    ) {
        BlockPos immutable = pos.immutable();
        BlockState prev = overworld.getBlockState(immutable);
        if (prev.is(Blocks.BEDROCK) || overworld.getBlockEntity(immutable) != null) {
            return;
        }
        snapshotMap.putIfAbsent(immutable, prev);
        overworld.setBlock(immutable, desired, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static void actualizarCompuertaPorFilas(ServerLevel overworld, int filasAbiertas) {
        if (overworld == null) {
            return;
        }
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            return;
        }
        int clamped = Math.clamp(filasAbiertas, 0, TOTAL_FILAS_COMPUERTA);
        BlockPos origin = data.getOrigin();
        Direction facing = data.getFacing();

        for (int ly = 1; ly <= TOTAL_FILAS_COMPUERTA; ly++) {
            boolean abierta = ly <= clamped;
            for (int lx = -2; lx <= 2; lx++) {
                BlockPos outerPos = localToWorld(origin, facing, lx, ly, 11);
                BlockPos innerPos = localToWorld(origin, facing, lx, ly, 10);
                BlockState outerState = abierta
                        ? Blocks.AIR.defaultBlockState()
                        : (((lx + ly) & 1) == 0
                                ? Blocks.IRON_BLOCK.defaultBlockState()
                                : Blocks.DEEPSLATE_TILES.defaultBlockState());
                BlockState innerState = abierta ? Blocks.AIR.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
                if (!overworld.getBlockState(outerPos).equals(outerState)) {
                    overworld.setBlock(outerPos, outerState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                if (!overworld.getBlockState(innerPos).equals(innerState)) {
                    overworld.setBlock(innerPos, innerState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }

        BlockPos doorCenter = localToWorld(origin, facing, 0, 2, 11);
        if (clamped < filasAbiertasActuales) {
            overworld.playSound(null, doorCenter, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 1.8F, 0.72F);
            overworld.playSound(null, doorCenter, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.8F, 0.65F);
            overworld.sendParticles(ParticleTypes.SMOKE,
                    doorCenter.getX() + 0.5, doorCenter.getY(), doorCenter.getZ() + 0.5,
                    14, 1.1, 0.8, 0.6, 0.03);
        }
        filasAbiertasActuales = clamped;
        data.setPuertaCerrada(clamped <= 0);
    }

    public static void abrirCompuerta(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            return;
        }
        actualizarCompuertaPorFilas(overworld, TOTAL_FILAS_COMPUERTA);
        BlockPos doorCenter = localToWorld(data.getOrigin(), data.getFacing(), 0, 2, 11);
        overworld.playSound(null, doorCenter, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.8F, 0.82F);
        overworld.playSound(null, doorCenter, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.8F, 0.78F);
        overworld.sendParticles(ParticleTypes.CLOUD,
                doorCenter.getX() + 0.5, doorCenter.getY(), doorCenter.getZ() + 0.5,
                16, 1.2, 0.9, 0.7, 0.04);
    }

    public static void programarExpiracionUnDia(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            return;
        }
        data.setExpireGameTime(overworld.getGameTime() + DURACION_BUNKER_TICKS);
    }

    public static void desmaterializarYRestaurar(MinecraftServer srv, boolean silencioso) {
        if (srv == null) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            eventoRefugioActivo = false;
            ANUNCIADOS_LLEGADA_BUNKER.clear();
            return;
        }

        List<ServerPlayer> evacuados = new ArrayList<>();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.level() == overworld && data.containsOuter(sp.getX(), sp.getY(), sp.getZ(), 0.8)) {
                evacuados.add(sp);
            }
        }

        BlockPos origin = data.getOrigin();
        List<BunkerOguhSavedData.BlockSnapshot> snapshots = new ArrayList<>(data.getSnapshots());
        data.clear();
        eventoRefugioActivo = false;
        ANUNCIADOS_LLEGADA_BUNKER.clear();
        filasAbiertasActuales = TOTAL_FILAS_COMPUERTA;

        for (BunkerOguhSavedData.BlockSnapshot snap : snapshots) {
            BlockPos bp = snap.pos();
            overworld.getChunk(bp.getX() >> 4, bp.getZ() >> 4);
            if (overworld.getBlockEntity(bp) == null) {
                overworld.setBlock(bp, snap.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }

        overworld.sendParticles(ParticleTypes.PORTAL,
                origin.getX() + 0.5, origin.getY() + 3.0, origin.getZ() + 0.5,
                60, 4.5, 2.5, 4.5, 0.25);
        overworld.sendParticles(ParticleTypes.SMOKE,
                origin.getX() + 0.5, origin.getY() + 2.5, origin.getZ() + 0.5,
                40, 4.0, 2.0, 4.0, 0.06);

        for (ServerPlayer sp : evacuados) {
            int px = sp.getBlockX();
            int pz = sp.getBlockZ();
            overworld.getChunk(px >> 4, pz >> 4);
            int topY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
            double destX = px + 0.5;
            double destY = topY + 0.1;
            double destZ = pz + 0.5;
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false, false));
            ejecutarConBypassTeletransporte(sp.getUUID(), () ->
                    sp.teleportTo(overworld, destX, destY, destZ, Set.of(), sp.getYRot(), sp.getXRot(), true));
            if (!silencioso) {
                sp.sendOverlayMessage(Component.literal("§eEl bunker efimero se ha desvanecido y el terreno fue restaurado."));
            }
        }

        if (!silencioso) {
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e[Momento Oguh] El bunker efimero ha desaparecido y el terreno original ha sido restaurado."),
                    false
            );
        }
    }

    public static void tick(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            return;
        }

        long gameTime = overworld.getGameTime();
        if (gameTime >= data.getExpireGameTime()) {
            desmaterializarYRestaurar(srv, false);
            return;
        }

        if (srv.getTickCount() % 5 == 0) {
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                if (sp.level() == overworld && data.containsInterior(sp.getX(), sp.getY(), sp.getZ()) && sp.getTicksFrozen() > 0) {
                    sp.setTicksFrozen(0);
                }
            }
        }

        if (eventoRefugioActivo && (srv.getTickCount() % 2 == 0)) {
            repelerAmenazasDelBunker(overworld, data);
        }
    }

    private static void repelerAmenazasDelBunker(ServerLevel overworld, BunkerOguhSavedData data) {
        double centerX = data.getOrigin().getX() + 0.5;
        double centerZ = data.getOrigin().getZ() + 0.5;
        AABB zone = new AABB(
                data.getMinX() - 2.0, data.getMinY() - 1.0, data.getMinZ() - 2.0,
                data.getMaxX() + 3.0, data.getMaxY() + 2.0, data.getMaxZ() + 3.0
        );
        for (Entity ent : overworld.getEntities((Entity) null, zone, Entity::isAlive)) {
            if (ent instanceof Mob mob && esMobHostil(mob)) {
                if (mob.getTarget() instanceof ServerPlayer targetSp && data.containsInterior(targetSp.getX(), targetSp.getY(), targetSp.getZ())) {
                    mob.setTarget(null);
                }
                if (data.containsOuter(mob.getX(), mob.getY(), mob.getZ(), 1.2)) {
                    double dx = mob.getX() - centerX;
                    double dz = mob.getZ() - centerZ;
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    double nx = dist > 0.001 ? dx / dist : 1.0;
                    double nz = dist > 0.001 ? dz / dist : 0.0;
                    double tx = centerX + nx * 15.5;
                    double tz = centerZ + nz * 15.5;
                    mob.setPos(tx, mob.getY(), tz);
                    mob.setDeltaMovement(nx * 0.45, 0.14, nz * 0.45);
                    mob.getNavigation().stop();
                    overworld.sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + 1.0, mob.getZ(), 4, 0.2, 0.3, 0.2, 0.02);
                }
            } else if (ent instanceof Projectile proj && !(proj instanceof ThrownEnderpearl)) {
                Entity owner = proj.getOwner();
                boolean ownerDentro = owner instanceof ServerPlayer ownerSp
                        && data.containsInterior(ownerSp.getX(), ownerSp.getY(), ownerSp.getZ());
                if (!ownerDentro && data.containsOuter(proj.getX(), proj.getY(), proj.getZ(), 0.4)) {
                    overworld.sendParticles(ParticleTypes.SMOKE, proj.getX(), proj.getY(), proj.getZ(), 6, 0.12, 0.12, 0.12, 0.02);
                    overworld.playSound(null, proj.getX(), proj.getY(), proj.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.55F, 1.45F);
                    proj.discard();
                }
            }
        }
    }

    private static boolean esMobHostil(Mob mob) {
        if (mob instanceof Enemy || mob instanceof HombreRocaEntity || mob instanceof FrogzillaEntity || mob instanceof MimicEntity) {
            return true;
        }
        if (mob instanceof NeutralMob neutral && neutral.isAngry()) {
            return true;
        }
        return mob.getTarget() instanceof Player;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> construirSubcomandoBunker() {
        return Commands.literal("bunker")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("estado")
                        .executes(ctx -> ejecutarComandoEstado(ctx.getSource())))
                .then(Commands.literal("limpiar_bunker")
                        .executes(ctx -> ejecutarComandoLimpiar(ctx.getSource())));
    }

    private static int ejecutarComandoEstado(CommandSourceStack source) {
        ServerLevel overworld = source.getServer().overworld();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(overworld);
        if (!data.isActive()) {
            source.sendSuccess(() -> Component.literal("§e[Bunker Oguh] No hay ningun bunker efimero activo."), false);
            return 1;
        }
        BlockPos origin = data.getOrigin();
        long remTicks = Math.max(0L, data.getExpireGameTime() - overworld.getGameTime());
        long remSec = remTicks / 20L;
        String puerta = data.isPuertaCerrada() ? "CERRADA" : "ABIERTA";
        String refugio = eventoRefugioActivo ? "SI" : "NO";
        int bloques = data.getSnapshots().size();
        source.sendSuccess(() -> Component.literal(
                "§a[Bunker Oguh] Activo en X:" + origin.getX() + " Y:" + origin.getY() + " Z:" + origin.getZ()
                        + " | Facing: " + data.getFacing().getName()
                        + " | Puerta: " + puerta
                        + " | Proteccion evento: " + refugio
                        + " | Snapshot: " + bloques + " bloques"
                        + " | Expira en: " + remTicks + " ticks (" + remSec + "s)"
        ), false);
        return 1;
    }

    private static int ejecutarComandoLimpiar(CommandSourceStack source) {
        MinecraftServer srv = source.getServer();
        BunkerOguhSavedData data = BunkerOguhSavedData.get(srv.overworld());
        if (!data.isActive()) {
            source.sendSuccess(() -> Component.literal("§e[Bunker Oguh] No habia ningun bunker activo para limpiar."), false);
            return 1;
        }
        desmaterializarYRestaurar(srv, false);
        source.sendSuccess(() -> Component.literal("§a[Bunker Oguh] Bunker desmaterializado y terreno restaurado."), true);
        return 1;
    }
}
