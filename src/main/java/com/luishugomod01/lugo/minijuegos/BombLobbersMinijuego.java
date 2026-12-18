package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class BombLobbersMinijuego implements MinijuegoLugo {

    private static final int EQUIPO_ROJO = 0;
    private static final int EQUIPO_AZUL = 1;
    private static final int COLOR_ROJO_RGB = 0xE53935;
    private static final int COLOR_AZUL_RGB = 0x1E88E5;
    private static final String TEAM_ROJO_ID = "lugo_gb_rojo";
    private static final String TEAM_AZUL_ID = "lugo_gb_azul";

    private static final int ISLA_HALF_W = 10;
    private static final int ROJO_Z_MIN = -24;
    private static final int ROJO_Z_MAX = -8;
    private static final int AZUL_Z_MIN = 8;
    private static final int AZUL_Z_MAX = 24;

    private static final int MAX_BOMBAS = 3;
    private static final int TICKS_RECARGA_NORMAL = 50;
    private static final int TICKS_RECARGA_MUERTE_SUBITA = 24;
    private static final int COOLDOWN_LANZAMIENTO = 6;
    private static final int MAX_VIDA_BOMBA = 85;
    private static final double RADIO_EXPLOSION = 2.6D;
    private static final double RADIO_EMPUJE = 3.8D;
    private static final int DURACION_TOTAL_TICKS = 1800;

    private static final class BombaActiva {
        final UUID entityUuid;
        final int equipoLanzador;
        int ticksVida;

        BombaActiva(UUID entityUuid, int equipoLanzador) {
            this.entityUuid = entityUuid;
            this.equipoLanzador = equipoLanzador;
            this.ticksVida = 0;
        }
    }

    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Set<BlockPos> bloquesIslaRoja = new HashSet<>();
    private final Set<BlockPos> bloquesIslaAzul = new HashSet<>();
    private final List<UUID> equipoRojoIds = new ArrayList<>();
    private final List<UUID> equipoAzulIds = new ArrayList<>();
    private final List<UUID> ordenParticipantesSpawn = new ArrayList<>();
    private final Map<UUID, Integer> equipoPorJugador = new HashMap<>();
    private final Map<UUID, Integer> bombasJugador = new HashMap<>();
    private final Map<UUID, Integer> ticksRecargaJugador = new HashMap<>();
    private final Map<UUID, Integer> cooldownLanzamiento = new HashMap<>();
    private final List<BombaActiva> bombasActivas = new ArrayList<>();

    private BlockPos ultimoOrigen = null;
    private int tiempoRestante = DURACION_TOTAL_TICKS;
    private boolean muerteSubita = false;
    private boolean juegoConDosEquipos = false;
    private boolean finalizado = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.porId("guerra_bombas").orElse(null);
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        this.equipoRojoIds.clear();
        this.equipoAzulIds.clear();
        this.ordenParticipantesSpawn.clear();
        this.equipoPorJugador.clear();
        this.bombasJugador.clear();
        this.ticksRecargaJugador.clear();
        this.cooldownLanzamiento.clear();
        this.bombasActivas.clear();
        this.tiempoRestante = DURACION_TOTAL_TICKS;
        this.muerteSubita = false;
        this.finalizado = false;

        if (participantes != null) {
            for (ServerPlayer sp : participantes) {
                if (sp != null) {
                    this.ordenParticipantesSpawn.add(sp.getUUID());
                }
            }
        }
        asignarEquipos(server, participantes);
    }

    private void asignarEquipos(MinecraftServer server, List<ServerPlayer> participantes) {
        List<List<ServerPlayer>> equipos = MomentoLugoServerManager.dividirEnDosEquipos(participantes);
        List<ServerPlayer> rojos = equipos.get(0);
        List<ServerPlayer> azules = equipos.get(1);
        this.juegoConDosEquipos = !rojos.isEmpty() && !azules.isEmpty();

        Scoreboard scoreboard = server.getScoreboard();
        PlayerTeam teamRojo = asegurarEquipoScoreboard(scoreboard, TEAM_ROJO_ID, "Rojo", TeamColor.RED);
        PlayerTeam teamAzul = asegurarEquipoScoreboard(scoreboard, TEAM_AZUL_ID, "Azul", TeamColor.BLUE);

        for (ServerPlayer sp : rojos) {
            configurarJugadorEquipo(sp, EQUIPO_ROJO, scoreboard, teamRojo);
        }
        for (ServerPlayer sp : azules) {
            configurarJugadorEquipo(sp, EQUIPO_AZUL, scoreboard, teamAzul);
        }
    }

    private void configurarJugadorEquipo(ServerPlayer sp, int equipo, Scoreboard scoreboard, PlayerTeam team) {
        UUID uuid = sp.getUUID();
        this.equipoPorJugador.put(uuid, equipo);
        if (equipo == EQUIPO_ROJO) {
            this.equipoRojoIds.add(uuid);
        } else {
            this.equipoAzulIds.add(uuid);
        }
        scoreboard.addPlayerToTeam(sp.getScoreboardName(), team);

        sp.getInventory().clearContent();
        ItemStack casco = new ItemStack(Items.LEATHER_HELMET, 1);
        casco.set(DataComponents.DYED_COLOR, new DyedItemColor(equipo == EQUIPO_ROJO ? COLOR_ROJO_RGB : COLOR_AZUL_RGB));
        casco.set(DataComponents.CUSTOM_NAME, Component.literal(equipo == EQUIPO_ROJO ? "§c§lCasco Rojo" : "§9§lCasco Azul"));
        sp.setItemSlot(EquipmentSlot.HEAD, casco);
        sp.inventoryMenu.broadcastChanges();

        sp.sendSystemMessage(Component.literal(equipo == EQUIPO_ROJO
                ? "§c§l[Guerra de Bombas] §7Perteneces al §cEquipo Rojo§7. ¡Usa clic derecho con tus bombas!"
                : "§9§l[Guerra de Bombas] §7Perteneces al §9Equipo Azul§7. ¡Usa clic derecho con tus bombas!"));
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (origen != null) {
            this.ultimoOrigen = origen.immutable();
        }
        int equipo = indiceJugador % 2 == 0 ? EQUIPO_ROJO : EQUIPO_AZUL;
        int posEnEquipo = indiceJugador / 2;
        int totalEnEquipo = Math.max(1, (totalJugadores + (equipo == EQUIPO_ROJO ? 1 : 0)) / 2);
        return calcularSpawnEquipo(origen, equipo, posEnEquipo, totalEnEquipo);
    }

    @Override
    public Vec3 getSpawnInicial(ServerPlayer player, BlockPos origen, int indiceJugador, int totalJugadores) {
        if (origen != null) {
            this.ultimoOrigen = origen.immutable();
        }
        if (player != null) {
            UUID uuid = player.getUUID();
            Integer equipo = this.equipoPorJugador.get(uuid);
            if (equipo != null) {
                List<UUID> lista = equipo == EQUIPO_ROJO ? this.equipoRojoIds : this.equipoAzulIds;
                int posEnEquipo = Math.max(0, lista.indexOf(uuid));
                int totalEnEquipo = Math.max(1, lista.size());
                return calcularSpawnEquipo(origen, equipo, posEnEquipo, totalEnEquipo);
            }
        }
        return getSpawnInicial(origen, indiceJugador, totalJugadores);
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        if (indiceJugador >= 0 && indiceJugador < this.ordenParticipantesSpawn.size()) {
            UUID uuid = this.ordenParticipantesSpawn.get(indiceJugador);
            Integer equipo = this.equipoPorJugador.get(uuid);
            if (equipo != null) {
                if (this.ultimoOrigen != null) {
                    List<UUID> lista = equipo == EQUIPO_ROJO ? this.equipoRojoIds : this.equipoAzulIds;
                    int posEnEquipo = Math.max(0, lista.indexOf(uuid));
                    int totalEnEquipo = Math.max(1, lista.size());
                    Vec3 spawn = calcularSpawnEquipo(this.ultimoOrigen, equipo, posEnEquipo, totalEnEquipo);
                    return calcularYawHaciaRival(this.ultimoOrigen, spawn, equipo);
                }
                return equipo == EQUIPO_ROJO ? 0.0F : 180.0F;
            }
        }
        int equipo = indiceJugador % 2 == 0 ? EQUIPO_ROJO : EQUIPO_AZUL;
        if (this.ultimoOrigen != null) {
            int posEnEquipo = indiceJugador / 2;
            int totalEnEquipo = Math.max(1, (totalJugadores + (equipo == EQUIPO_ROJO ? 1 : 0)) / 2);
            Vec3 spawn = calcularSpawnEquipo(this.ultimoOrigen, equipo, posEnEquipo, totalEnEquipo);
            return calcularYawHaciaRival(this.ultimoOrigen, spawn, equipo);
        }
        return equipo == EQUIPO_ROJO ? 0.0F : 180.0F;
    }

    @Override
    public float getSpawnYawInicial(ServerPlayer player) {
        if (player != null) {
            UUID uuid = player.getUUID();
            Integer equipo = this.equipoPorJugador.get(uuid);
            if (equipo != null) {
                if (this.ultimoOrigen != null) {
                    List<UUID> lista = equipo == EQUIPO_ROJO ? this.equipoRojoIds : this.equipoAzulIds;
                    int posEnEquipo = Math.max(0, lista.indexOf(uuid));
                    int totalEnEquipo = Math.max(1, lista.size());
                    Vec3 spawn = calcularSpawnEquipo(this.ultimoOrigen, equipo, posEnEquipo, totalEnEquipo);
                    return calcularYawHaciaRival(this.ultimoOrigen, spawn, equipo);
                }
                return equipo == EQUIPO_ROJO ? 0.0F : 180.0F;
            }
        }
        return 0.0F;
    }

    private float calcularYawHaciaRival(BlockPos origen, Vec3 spawn, int equipo) {
        double targetX = origen.getX() + 0.5D;
        double targetZ = equipo == EQUIPO_ROJO ? origen.getZ() + 16.5D : origen.getZ() - 16.5D;
        double dx = targetX - spawn.x;
        double dz = targetZ - spawn.z;
        return (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
    }

    private Vec3 calcularSpawnEquipo(BlockPos origen, int equipo, int indiceEnEquipo, int totalEnEquipo) {
        double y = origen.getY() + 1.0D;
        double z = equipo == EQUIPO_ROJO ? origen.getZ() - 16.5D : origen.getZ() + 17.5D;
        if (totalEnEquipo <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, z);
        }
        double anchoUtil = 12.0D;
        double frac = (double) indiceEnEquipo / (double) (totalEnEquipo - 1);
        double dx = -anchoUtil * 0.5D + frac * anchoUtil;
        return new Vec3(origen.getX() + 0.5D + dx, y, z);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (origen != null) {
            this.ultimoOrigen = origen.immutable();
        }
        double minY = origen.getY() - 1.0D;
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int total = Math.max(1, vivos.size());
        for (int i = 0; i < vivos.size(); i++) {
            ServerPlayer sp = vivos.get(i);
            if (sp.getY() < minY) {
                Vec3 spawn = getSpawnInicial(sp, origen, i, total);
                float yaw = getSpawnYawInicial(sp);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, spawn.x, spawn.y, spawn.z, Set.of(), yaw, 0.0F, true);
            }
        }
    }

    private void colocarBloqueIsla(ServerLevel level, BlockPos pos, BlockState state, int equipo) {
        BlockPos imm = pos.immutable();
        this.bloquesConstruidos.add(imm);
        if (equipo == EQUIPO_ROJO) {
            this.bloquesIslaRoja.add(imm);
        } else {
            this.bloquesIslaAzul.add(imm);
        }
        level.setBlock(imm, state, 2);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        this.ultimoOrigen = origen.immutable();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        construirIsla(level, ox, oy, oz, EQUIPO_ROJO, ROJO_Z_MIN, ROJO_Z_MAX, ROJO_Z_MAX);
        construirIsla(level, ox, oy, oz, EQUIPO_AZUL, AZUL_Z_MIN, AZUL_Z_MAX, AZUL_Z_MIN);
    }

    private void construirIsla(ServerLevel level, int ox, int oy, int oz, int equipo, int zMin, int zMax, int zFrente) {
        Block ladrilloEquipo = equipo == EQUIPO_ROJO ? Blocks.RED_NETHER_BRICKS : Blocks.PRISMARINE_BRICKS;
        Block pisoPrincipal = equipo == EQUIPO_ROJO ? Blocks.DYED_TERRACOTTA.red() : Blocks.DYED_TERRACOTTA.blue();
        Block pisoAcento = equipo == EQUIPO_ROJO ? Blocks.CONCRETE.red() : Blocks.CONCRETE.blue();
        Block pisoDetalle = equipo == EQUIPO_ROJO ? Blocks.DYED_TERRACOTTA.orange() : Blocks.DYED_TERRACOTTA.lightBlue();
        Block banderaLana = equipo == EQUIPO_ROJO ? Blocks.WOOL.red() : Blocks.WOOL.blue();
        int dirHaciaCentro = equipo == EQUIPO_ROJO ? 1 : -1;

        for (int dx = -ISLA_HALF_W; dx <= ISLA_HALF_W; dx++) {
            for (int dz = zMin; dz <= zMax; dz++) {
                int distBordeX = ISLA_HALF_W - Math.abs(dx);
                int distBordeZ = Math.min(dz - zMin, zMax - dz);
                int distBorde = Math.min(distBordeX, distBordeZ);

                boolean esquinaRecortada = distBordeX == 0 && distBordeZ == 0;
                if (esquinaRecortada) {
                    continue;
                }

                Block piso;
                if (distBorde == 0) {
                    piso = Blocks.DEEPSLATE_BRICKS;
                } else if (distBorde == 1) {
                    piso = pisoAcento;
                } else if (Math.abs(dx) <= 6 && ((dz - zFrente) * dirHaciaCentro <= -6 && (dz - zFrente) * dirHaciaCentro >= -11)) {
                    piso = ((dx + dz) & 1) == 0 ? pisoPrincipal : Blocks.SMOOTH_STONE;
                } else if (((dx + dz) & 1) == 0) {
                    piso = pisoPrincipal;
                } else {
                    piso = pisoDetalle;
                }
                colocarBloqueIsla(level, new BlockPos(ox + dx, oy, oz + dz), piso.defaultBlockState(), equipo);

                colocarBloqueIsla(level, new BlockPos(ox + dx, oy - 1, oz + dz), ladrilloEquipo.defaultBlockState(), equipo);

                if (distBorde >= 2) {
                    Block capa2 = ((dx + dz) & 1) == 0 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE;
                    colocarBloqueIsla(level, new BlockPos(ox + dx, oy - 2, oz + dz), capa2.defaultBlockState(), equipo);
                }
            }
        }

        int[] lucesX = new int[] { -6, 0, 6 };
        int[] lucesZ = new int[] { zFrente - dirHaciaCentro * 3, zFrente - dirHaciaCentro * 9, zFrente - dirHaciaCentro * 13 };
        for (int lx : lucesX) {
            for (int lz : lucesZ) {
                colocarBloqueIsla(level, new BlockPos(ox + lx, oy, oz + lz), Blocks.SEA_LANTERN.defaultBlockState(), equipo);
            }
        }

        for (int dx = -(ISLA_HALF_W - 1); dx <= ISLA_HALF_W - 1; dx++) {
            colocarBloqueIsla(level, new BlockPos(ox + dx, oy + 1, oz + zFrente), ladrilloEquipo.defaultBlockState(), equipo);
            if (Math.abs(dx) % 2 == 0) {
                colocarBloqueIsla(level, new BlockPos(ox + dx, oy + 2, oz + zFrente), pisoAcento.defaultBlockState(), equipo);
            }
        }

        int zTorreFront = zFrente - dirHaciaCentro * 11;
        int zTorreBack = zFrente - dirHaciaCentro * 13;
        int zEscalon1 = zFrente - dirHaciaCentro * 9;
        int zEscalon2 = zFrente - dirHaciaCentro * 10;
        for (int signo : new int[] { -1, 1 }) {
            int bx1 = signo * 7;
            int bx2 = signo * 9;
            int xMin = Math.min(bx1, bx2);
            int xMax = Math.max(bx1, bx2);
            int z1 = Math.min(zTorreFront, zTorreBack);
            int z2 = Math.max(zTorreFront, zTorreBack);
            for (int bx = xMin; bx <= xMax; bx++) {
                for (int bz = z1; bz <= z2; bz++) {
                    colocarBloqueIsla(level, new BlockPos(ox + bx, oy + 1, oz + bz), ladrilloEquipo.defaultBlockState(), equipo);
                    colocarBloqueIsla(level, new BlockPos(ox + bx, oy + 2, oz + bz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), equipo);
                    boolean esAntepecho = bz == zTorreFront && Math.abs(bx) == 8;
                    if (esAntepecho) {
                        colocarBloqueIsla(level, new BlockPos(ox + bx, oy + 3, oz + bz), pisoAcento.defaultBlockState(), equipo);
                    }
                }
            }
            for (int sx : new int[] { signo * 7, signo * 8 }) {
                colocarBloqueIsla(level, new BlockPos(ox + sx, oy + 1, oz + zEscalon1), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), equipo);
                colocarBloqueIsla(level, new BlockPos(ox + sx, oy + 1, oz + zEscalon2), ladrilloEquipo.defaultBlockState(), equipo);
                colocarBloqueIsla(level, new BlockPos(ox + sx, oy + 2, oz + zEscalon2), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), equipo);
            }
            colocarBloqueIsla(level, new BlockPos(ox + signo * 9, oy + 3, oz + zTorreBack), Blocks.SEA_LANTERN.defaultBlockState(), equipo);
        }

        int zParapetoInterno = zFrente - dirHaciaCentro * 4;
        for (int cx : new int[] { -5, -4, -3, 3, 4, 5 }) {
            colocarBloqueIsla(level, new BlockPos(ox + cx, oy + 1, oz + zParapetoInterno), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), equipo);
            if (Math.abs(cx) == 4) {
                colocarBloqueIsla(level, new BlockPos(ox + cx, oy + 2, oz + zParapetoInterno), pisoAcento.defaultBlockState(), equipo);
            } else if (Math.abs(cx) == 3 || Math.abs(cx) == 5) {
                colocarBloqueIsla(level, new BlockPos(ox + cx, oy + 1, oz + zParapetoInterno), ladrilloEquipo.defaultBlockState(), equipo);
            }
        }

        int zBarricadaTrasera = zFrente - dirHaciaCentro * 13;
        for (int bx : new int[] { -4, -3, 3, 4 }) {
            colocarBloqueIsla(level, new BlockPos(ox + bx, oy + 1, oz + zBarricadaTrasera), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), equipo);
        }

        int zBandera = zFrente - dirHaciaCentro * 14;
        for (int signo : new int[] { -1, 1 }) {
            int fx = signo * 8;
            for (int fy = 1; fy <= 5; fy++) {
                colocarBloqueIsla(level, new BlockPos(ox + fx, oy + fy, oz + zBandera), Blocks.DARK_OAK_FENCE.defaultBlockState(), equipo);
            }
            colocarBloqueIsla(level, new BlockPos(ox + fx, oy + 6, oz + zBandera), Blocks.SEA_LANTERN.defaultBlockState(), equipo);
            for (int fy = 3; fy <= 5; fy++) {
                colocarBloqueIsla(level, new BlockPos(ox + fx - signo, oy + fy, oz + zBandera), banderaLana.defaultBlockState(), equipo);
                colocarBloqueIsla(level, new BlockPos(ox + fx - signo * 2, oy + fy, oz + zBandera),
                        fy == 4 ? pisoAcento.defaultBlockState() : banderaLana.defaultBlockState(), equipo);
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        if (level != null) {
            for (BombaActiva bomba : this.bombasActivas) {
                Entity ent = level.getEntity(bomba.entityUuid);
                if (ent != null) {
                    ent.discard();
                }
            }
            if (origen != null) {
                AABB box = new AABB(
                        origen.getX() - 24.0D, origen.getY() - 24.0D, origen.getZ() - 34.0D,
                        origen.getX() + 24.0D, origen.getY() + 34.0D, origen.getZ() + 34.0D
                );
                for (Snowball sb : level.getEntitiesOfClass(Snowball.class, box)) {
                    sb.discard();
                }
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                    item.discard();
                }
            }
            for (BlockPos pos : this.bloquesConstruidos) {
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        this.bombasActivas.clear();
        this.bloquesConstruidos.clear();
        this.bloquesIslaRoja.clear();
        this.bloquesIslaAzul.clear();
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.ultimoOrigen = origen != null ? origen.immutable() : this.ultimoOrigen;
        this.bombasJugador.clear();
        this.ticksRecargaJugador.clear();
        this.cooldownLanzamiento.clear();
        this.bombasActivas.clear();
        this.tiempoRestante = DURACION_TOTAL_TICKS;
        this.muerteSubita = false;
        this.finalizado = false;

        if (this.equipoPorJugador.isEmpty()) {
            asignarEquipos(server, participantes);
        }

        for (ServerPlayer sp : participantes) {
            UUID uuid = sp.getUUID();
            if (!this.equipoPorJugador.containsKey(uuid)) {
                int equipo = this.equipoRojoIds.size() <= this.equipoAzulIds.size() ? EQUIPO_ROJO : EQUIPO_AZUL;
                Scoreboard scoreboard = server.getScoreboard();
                PlayerTeam team = asegurarEquipoScoreboard(
                        scoreboard,
                        equipo == EQUIPO_ROJO ? TEAM_ROJO_ID : TEAM_AZUL_ID,
                        equipo == EQUIPO_ROJO ? "Rojo" : "Azul",
                        equipo == EQUIPO_ROJO ? TeamColor.RED : TeamColor.BLUE
                );
                configurarJugadorEquipo(sp, equipo, scoreboard, team);
                List<UUID> lista = equipo == EQUIPO_ROJO ? this.equipoRojoIds : this.equipoAzulIds;
                Vec3 spawn = calcularSpawnEquipo(origen, equipo, Math.max(0, lista.indexOf(uuid)), Math.max(1, lista.size()));
                float yaw = calcularYawHaciaRival(origen, spawn, equipo);
                sp.teleportTo(level, spawn.x, spawn.y, spawn.z, Set.of(), yaw, 0.0F, true);
            } else {
                float yaw = getSpawnYawInicial(sp);
                sp.setYRot(yaw);
                sp.setYHeadRot(yaw);
            }
            this.bombasJugador.put(uuid, MAX_BOMBAS);
            this.ticksRecargaJugador.put(uuid, 0);
            this.cooldownLanzamiento.put(uuid, 0);
            sincronizarBombasHotbar(sp, MAX_BOMBAS);
        }

        int vivosRojo = contarVivosEquipo(server, EQUIPO_ROJO);
        int vivosAzul = contarVivosEquipo(server, EQUIPO_AZUL);
        MomentoLugoServerManager.enviarHudPersonalizado(server,
                "§cRojo: " + vivosRojo + " §8| §9Azul: " + vivosAzul,
                DURACION_TOTAL_TICKS / 20, DURACION_TOTAL_TICKS / 20, 0xFF6B35);
    }

    private PlayerTeam asegurarEquipoScoreboard(Scoreboard scoreboard, String id, String nombre, TeamColor color) {
        PlayerTeam team = scoreboard.getPlayerTeam(id);
        if (team == null) {
            team = scoreboard.addPlayerTeam(id);
        }
        team.setDisplayName(Component.literal(nombre));
        team.setColor(Optional.of(color));
        team.setAllowFriendlyFire(false);
        team.setSeeFriendlyInvisibles(true);
        team.setNameTagVisibility(Team.Visibility.ALWAYS);
        return team;
    }

    private ItemStack crearStackBombas(int cantidad) {
        ItemStack stack = new ItemStack(Items.TNT, Math.max(1, Math.min(MAX_BOMBAS, cantidad)));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§6§lBomba"));
        stack.set(DataComponents.MAX_STACK_SIZE, MAX_BOMBAS);
        return stack;
    }

    private void sincronizarBombasHotbar(ServerPlayer sp, int cantidad) {
        Inventory inv = sp.getInventory();
        boolean changed = false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (i == 0 || i == EquipmentSlot.HEAD.getIndex(36)) {
                continue;
            }
            if (!inv.getItem(i).isEmpty()) {
                inv.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        ItemStack slot0 = inv.getItem(0);
        if (cantidad <= 0) {
            if (!slot0.isEmpty()) {
                inv.setItem(0, ItemStack.EMPTY);
                changed = true;
            }
        } else {
            if (!slot0.is(Items.TNT) || slot0.getCount() != cantidad) {
                inv.setItem(0, crearStackBombas(cantidad));
                changed = true;
            }
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
        }
    }

    @Override
    public void alUsarItem(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, InteractionHand hand, ItemStack stack) {
        if (this.finalizado || player == null || level == null || stack == null || !stack.is(Items.TNT)) {
            return;
        }
        UUID uuid = player.getUUID();
        Integer equipo = this.equipoPorJugador.get(uuid);
        if (equipo == null) {
            return;
        }
        if (this.cooldownLanzamiento.getOrDefault(uuid, 0) > 0) {
            return;
        }
        int disponibles = this.bombasJugador.getOrDefault(uuid, 0);
        if (disponibles <= 0) {
            return;
        }

        this.bombasJugador.put(uuid, disponibles - 1);
        this.cooldownLanzamiento.put(uuid, COOLDOWN_LANZAMIENTO);
        sincronizarBombasHotbar(player, disponibles - 1);

        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        right = right.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(1.0D)).add(right.scale(0.30D)).add(0.0D, -0.25D, 0.0D);
        Vec3 vel = new Vec3(look.x * 1.72D, look.y * 1.72D + 0.34D, look.z * 1.72D);

        Snowball bomb = new Snowball(level, player, new ItemStack(Items.TNT));
        bomb.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bomb.setDeltaMovement(vel);
        level.addFreshEntity(bomb);

        this.bombasActivas.add(new BombaActiva(bomb.getUUID(), equipo));
        LugoJuiceHelper.sonidoPosicionalCapas(level, spawnPos.x, spawnPos.y, spawnPos.z,
                new LugoJuiceHelper.CapaSonido(SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.85F, 1.15F, 0.06F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.65F, 0.85F, 0.05F));
    }

    @Override
    public void alImpactarBolaNieveBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, BlockPos pos, BlockState state) {
        if (this.finalizado || lanzador == null || level == null || pos == null) {
            return;
        }
        Integer eqLanzador = this.equipoPorJugador.get(lanzador.getUUID());
        if (eqLanzador == null) {
            return;
        }
        Vec3 hitCenter = Vec3.atCenterOf(pos);
        if (esIslaPropia(eqLanzador, pos, origen, hitCenter)) {
            level.sendParticles(ParticleTypes.SMOKE, hitCenter.x, hitCenter.y + 0.45D, hitCenter.z,
                    5, 0.12D, 0.12D, 0.12D, 0.01D);
            LugoJuiceHelper.sonidoPosicional(level, hitCenter.x, hitCenter.y, hitCenter.z,
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35F, 1.25F, 0.05F);
            return;
        }
        detonarBomba(level, hitCenter, eqLanzador, MomentoLugoServerManager.getParticipantesVivos(server));
    }

    @Override
    public void alImpactarBolaNieveJugador(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, ServerPlayer victima, Vec3 velocidadProyectil) {
        if (this.finalizado || lanzador == null || victima == null || level == null) {
            return;
        }
        Integer eqLanzador = this.equipoPorJugador.get(lanzador.getUUID());
        Integer eqVictima = this.equipoPorJugador.get(victima.getUUID());
        if (eqLanzador == null || eqVictima == null || eqLanzador.equals(eqVictima)) {
            return;
        }
        detonarBomba(level, victima.position().add(0.0D, 0.7D, 0.0D), eqLanzador, MomentoLugoServerManager.getParticipantesVivos(server));
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.finalizado) {
            return;
        }

        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            this.finalizado = true;
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        int intervaloRecarga = this.muerteSubita ? TICKS_RECARGA_MUERTE_SUBITA : TICKS_RECARGA_NORMAL;
        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            int cd = this.cooldownLanzamiento.getOrDefault(uuid, 0);
            if (cd > 0) {
                this.cooldownLanzamiento.put(uuid, cd - 1);
            }

            int actual = this.bombasJugador.getOrDefault(uuid, 0);
            if (actual < MAX_BOMBAS) {
                int recarga = this.ticksRecargaJugador.getOrDefault(uuid, 0) + 1;
                if (recarga >= intervaloRecarga) {
                    actual++;
                    this.bombasJugador.put(uuid, actual);
                    this.ticksRecargaJugador.put(uuid, 0);
                    LugoJuiceHelper.sonidoCapasGlobal(List.of(sp),
                            new LugoJuiceHelper.CapaSonido(SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.55F, 1.35F, 0.04F));
                } else {
                    this.ticksRecargaJugador.put(uuid, recarga);
                }
            } else {
                this.ticksRecargaJugador.put(uuid, 0);
            }
            sincronizarBombasHotbar(sp, actual);
        }

        actualizarBombasActivas(level, origen, vivos);

        int oy = origen.getY();
        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (sp.getY() < oy - 4.0D) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío en Guerra de Bombas");
            }
        }

        AABB box = new AABB(
                origen.getX() - 24.0D, origen.getY() - 24.0D, origen.getZ() - 34.0D,
                origen.getX() + 24.0D, origen.getY() + 34.0D, origen.getZ() + 34.0D
        );
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            item.discard();
        }

        if (!this.muerteSubita && this.tiempoRestante > 0) {
            this.tiempoRestante--;
        }

        verificarEstadoVictoria(server, level, origen, vivos);
        if (this.finalizado) {
            return;
        }

        int vivosRojo = contarVivosEquipo(server, EQUIPO_ROJO);
        int vivosAzul = contarVivosEquipo(server, EQUIPO_AZUL);
        if (server.getTickCount() % 20 == 0) {
            if (this.muerteSubita) {
                MomentoLugoServerManager.enviarHudPersonalizado(server,
                        "§c§lMUERTE SÚBITA §8| §cRojo: " + vivosRojo + " §8| §9Azul: " + vivosAzul,
                        1, 1, 0xE53935);
            } else {
                int seg = Math.max(0, (this.tiempoRestante + 19) / 20);
                MomentoLugoServerManager.enviarHudPersonalizado(server,
                        "§cRojo: " + vivosRojo + " §8| §9Azul: " + vivosAzul,
                        seg, DURACION_TOTAL_TICKS / 20, 0xFF6B35);
            }
        }

        if (server.getTickCount() % 10 == 0) {
            for (ServerPlayer sp : vivos) {
                int actual = this.bombasJugador.getOrDefault(sp.getUUID(), 0);
                String msg = actual >= MAX_BOMBAS
                        ? "§6Bombas: §a" + actual + "/" + MAX_BOMBAS + " §7[Click Derecho]"
                        : "§6Bombas: §e" + actual + "/" + MAX_BOMBAS + " §7(Recargando...)";
                sp.sendOverlayMessage(Component.literal(msg));
            }
        }
    }

    private void actualizarBombasActivas(ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        Iterator<BombaActiva> it = this.bombasActivas.iterator();
        while (it.hasNext()) {
            BombaActiva bomba = it.next();
            Entity ent = level.getEntity(bomba.entityUuid);
            if (ent == null || !ent.isAlive()) {
                it.remove();
                continue;
            }
            if (ent.getY() < origen.getY() - 12.0D) {
                ent.discard();
                it.remove();
                continue;
            }

            bomba.ticksVida++;
            if (bomba.ticksVida >= MAX_VIDA_BOMBA) {
                detonarBomba(level, ent.position(), bomba.equipoLanzador, vivos);
                ent.discard();
                it.remove();
                continue;
            }

            int pasoEstela = this.bombasActivas.size() > 14 ? 4 : 2;
            if (bomba.ticksVida % pasoEstela == 0) {
                int colorEquipo = bomba.equipoLanzador == EQUIPO_ROJO ? COLOR_ROJO_RGB : COLOR_AZUL_RGB;
                level.sendParticles(ParticleTypes.SMOKE, ent.getX(), ent.getY() + 0.15D, ent.getZ(),
                        1, 0.04D, 0.04D, 0.04D, 0.01D);
                level.sendParticles(new DustParticleOptions(colorEquipo, 0.85F), ent.getX(), ent.getY() + 0.15D, ent.getZ(),
                        1, 0.04D, 0.04D, 0.04D, 0.0D);
                if (bomba.ticksVida % (pasoEstela * 2) == 0) {
                    level.sendParticles(ParticleTypes.SMALL_FLAME, ent.getX(), ent.getY() + 0.15D, ent.getZ(),
                            1, 0.03D, 0.03D, 0.03D, 0.01D);
                }
            }
        }
    }

    private boolean esIslaPropia(int equipoLanzador, BlockPos hitBlock, BlockPos origen, Vec3 hitPos) {
        Set<BlockPos> propio = equipoLanzador == EQUIPO_ROJO ? this.bloquesIslaRoja : this.bloquesIslaAzul;
        if (propio.contains(hitBlock)) {
            return true;
        }
        if (origen != null) {
            return equipoLanzador == EQUIPO_ROJO ? hitPos.z <= origen.getZ() : hitPos.z >= origen.getZ();
        }
        return false;
    }

    private void detonarBomba(ServerLevel level, Vec3 centro, int equipoLanzador, List<ServerPlayer> vivos) {
        int colorEquipo = equipoLanzador == EQUIPO_ROJO ? COLOR_ROJO_RGB : COLOR_AZUL_RGB;
        LugoJuiceHelper.efectoExplosionCosmetica(level, centro.x, centro.y + 0.15D, centro.z, (float) RADIO_EXPLOSION, colorEquipo);
        LugoJuiceHelper.sonidoCapasGlobal(
                level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.58F, 0.92F, 0.06F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 0.42F, 1.12F, 0.05F)
        );

        Set<BlockPos> terrenoObjetivo = equipoLanzador == EQUIPO_ROJO ? this.bloquesIslaAzul : this.bloquesIslaRoja;
        int minX = Mth.floor(centro.x - RADIO_EXPLOSION);
        int maxX = Mth.floor(centro.x + RADIO_EXPLOSION);
        int minY = Mth.floor(centro.y - RADIO_EXPLOSION);
        int maxY = Mth.floor(centro.y + RADIO_EXPLOSION);
        int minZ = Mth.floor(centro.z - RADIO_EXPLOSION);
        int maxZ = Mth.floor(centro.z + RADIO_EXPLOSION);
        double radioSq = RADIO_EXPLOSION * RADIO_EXPLOSION;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = (x + 0.5D) - centro.x;
                    double dy = (y + 0.5D) - centro.y;
                    double dz = (z + 0.5D) - centro.z;
                    if (dx * dx + dy * dy + dz * dz <= radioSq) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (terrenoObjetivo.contains(pos) && !level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                            terrenoObjetivo.remove(pos);
                        }
                    }
                }
            }
        }

        double empujeSq = RADIO_EMPUJE * RADIO_EMPUJE;
        for (ServerPlayer sp : vivos) {
            Integer eq = this.equipoPorJugador.get(sp.getUUID());
            if (eq == null || eq == equipoLanzador) {
                continue;
            }
            Vec3 pPos = sp.position().add(0.0D, 0.8D, 0.0D);
            double distSq = pPos.distanceToSqr(centro);
            if (distSq <= empujeSq) {
                double dist = Math.sqrt(distSq);
                double factor = Math.max(0.25D, 1.0D - (dist / (RADIO_EMPUJE + 0.4D)));
                double dx = sp.getX() - centro.x;
                double dz = sp.getZ() - centro.z;
                double hLen = Math.sqrt(dx * dx + dz * dz);
                double nx = hLen > 0.001D ? dx / hLen : 0.0D;
                double nz = hLen > 0.001D ? dz / hLen : (equipoLanzador == EQUIPO_ROJO ? 1.0D : -1.0D);
                sp.setDeltaMovement(sp.getDeltaMovement().add(nx * 0.85D * factor, 0.42D * factor, nz * 0.85D * factor));
                sp.needsSync = true;
            }
        }
    }

    private int contarVivosEquipo(MinecraftServer server, int equipo) {
        int count = 0;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            Integer eq = this.equipoPorJugador.get(sp.getUUID());
            if (eq != null && eq == equipo) {
                count++;
            }
        }
        return count;
    }

    private void celebrarYFinalizarEquipo(MinecraftServer server, ServerLevel level, String nombreEquipo, int colorRgb, List<UUID> equipoIds) {
        this.finalizado = true;
        boolean efectoPrincipalAplicado = false;
        for (UUID uuid : equipoIds) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null || !sp.isAlive() || sp.isSpectator()) {
                continue;
            }
            if (!efectoPrincipalAplicado) {
                LugoJuiceHelper.efectoVictoria(sp);
                efectoPrincipalAplicado = true;
            } else {
                LugoJuiceHelper.anilloParticulas(level, sp.getX(), sp.getY() + 0.15D, sp.getZ(), 1.6D, colorRgb, 12);
                level.sendParticles(ParticleTypes.FIREWORK, sp.getX(), sp.getY() + 1.2D, sp.getZ(), 6, 0.35D, 0.4D, 0.35D, 0.1D);
            }
        }
        MomentoLugoServerManager.finalizarConEquipoGanador(server, nombreEquipo, colorRgb, new ArrayList<>(equipoIds));
    }

    private void verificarEstadoVictoria(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        int vivosRojo = contarVivosEquipo(server, EQUIPO_ROJO);
        int vivosAzul = contarVivosEquipo(server, EQUIPO_AZUL);

        if (this.juegoConDosEquipos) {
            if (vivosRojo == 0 && vivosAzul == 0) {
                this.finalizado = true;
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            if (vivosRojo == 0) {
                celebrarYFinalizarEquipo(server, level, "EQUIPO AZUL", COLOR_AZUL_RGB, this.equipoAzulIds);
                return;
            }
            if (vivosAzul == 0) {
                celebrarYFinalizarEquipo(server, level, "EQUIPO ROJO", COLOR_ROJO_RGB, this.equipoRojoIds);
                return;
            }
            if (this.muerteSubita) {
                if (vivosRojo > vivosAzul) {
                    celebrarYFinalizarEquipo(server, level, "EQUIPO ROJO", COLOR_ROJO_RGB, this.equipoRojoIds);
                } else if (vivosAzul > vivosRojo) {
                    celebrarYFinalizarEquipo(server, level, "EQUIPO AZUL", COLOR_AZUL_RGB, this.equipoAzulIds);
                }
                return;
            }
        }

        if (this.tiempoRestante <= 0) {
            if (vivosRojo > vivosAzul) {
                celebrarYFinalizarEquipo(server, level, "EQUIPO ROJO", COLOR_ROJO_RGB, this.equipoRojoIds);
            } else if (vivosAzul > vivosRojo) {
                celebrarYFinalizarEquipo(server, level, "EQUIPO AZUL", COLOR_AZUL_RGB, this.equipoAzulIds);
            } else {
                this.muerteSubita = true;
                MomentoLugoServerManager.enviarTituloGlobal(server, "§4§l¡MUERTE SÚBITA!", "§eBombas rápidas — ¡Primer caído pierde!", 2, 40, 8);
                LugoJuiceHelper.sonidoCapasGlobal(
                        level,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.ENDER_DRAGON_GROWL, SoundSource.MASTER, 0.7F, 1.15F, 0.03F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.9F, 0.85F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.TNT_PRIMED, SoundSource.MASTER, 0.7F, 1.35F, 0.04F)
                );
                LugoJuiceHelper.ondaSuelo(level, origen.getX() + 0.5D, origen.getY() + 0.1D, origen.getZ() + 0.5D, 1.0F, 18.0F, 700, 0xFF3B30);
                for (ServerPlayer sp : vivos) {
                    LugoJuiceHelper.anilloParticulas(level, sp.getX(), sp.getY() + 0.2D, sp.getZ(), 1.1D, 0xFF3B30, 10);
                }
            }
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        this.bombasJugador.remove(uuid);
        this.ticksRecargaJugador.remove(uuid);
        this.cooldownLanzamiento.remove(uuid);
        if (player.level().getServer() != null) {
            removerDeEquiposScoreboard(player.level().getServer().getScoreboard(), player.getScoreboardName());
        }
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastChanges();
    }

    private void removerDeEquiposScoreboard(Scoreboard scoreboard, String playerName) {
        PlayerTeam current = scoreboard.getPlayersTeam(playerName);
        if (current != null && (TEAM_ROJO_ID.equals(current.getName()) || TEAM_AZUL_ID.equals(current.getName()))) {
            scoreboard.removePlayerFromTeam(playerName, current);
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (level != null) {
            for (BombaActiva bomba : this.bombasActivas) {
                Entity ent = level.getEntity(bomba.entityUuid);
                if (ent != null) {
                    ent.discard();
                }
            }
            if (origen != null) {
                AABB box = new AABB(
                        origen.getX() - 24.0D, origen.getY() - 24.0D, origen.getZ() - 34.0D,
                        origen.getX() + 24.0D, origen.getY() + 34.0D, origen.getZ() + 34.0D
                );
                for (Snowball sb : level.getEntitiesOfClass(Snowball.class, box)) {
                    sb.discard();
                }
            }
        }
        this.bombasActivas.clear();

        if (server != null) {
            Scoreboard scoreboard = server.getScoreboard();
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                removerDeEquiposScoreboard(scoreboard, sp.getScoreboardName());
            }
            PlayerTeam teamRojo = scoreboard.getPlayerTeam(TEAM_ROJO_ID);
            if (teamRojo != null) {
                scoreboard.removePlayerTeam(teamRojo);
            }
            PlayerTeam teamAzul = scoreboard.getPlayerTeam(TEAM_AZUL_ID);
            if (teamAzul != null) {
                scoreboard.removePlayerTeam(teamAzul);
            }
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                sp.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                sp.getInventory().clearContent();
                sp.inventoryMenu.broadcastChanges();
            }
        }

        this.equipoRojoIds.clear();
        this.equipoAzulIds.clear();
        this.ordenParticipantesSpawn.clear();
        this.equipoPorJugador.clear();
        this.bombasJugador.clear();
        this.ticksRecargaJugador.clear();
        this.cooldownLanzamiento.clear();
    }
}
