package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.LugoJuiceHelper;
import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.network.SplashToonSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class SplashToonMinijuego implements MinijuegoLugo {

    private static final int EQUIPO_NARANJA = 1;
    private static final int EQUIPO_CIAN = 2;
    private static final int COLOR_NARANJA_RGB = 0xFF8C1A;
    private static final int COLOR_CIAN_RGB = 0x1AD9E6;
    private static final String TEAM_NARANJA_ID = "lugo_st_naranja";
    private static final String TEAM_CIAN_ID = "lugo_st_cian";

    private static final int ARENA_HALF = 17;
    private static final int DURACION_NORMAL_TICKS = 1800;
    private static final int DURACION_DESEMPATE_TICKS = 300;
    private static final int COOLDOWN_BOMBA_TICKS = 120;
    private static final int INTERVALO_POWERUP_TICKS = 400;
    private static final int DURACION_RODILLO_TICKS = 120;
    private static final int TICKS_CONTEO_FINAL = 48;
    private static final int TICKS_REVELACION_GANADOR = 40;
    private static final double RADIO_BOMBA_TINTA = 3.5D;

    private enum FaseJuego {
        JUGANDO,
        CONTEO_FINAL,
        REVELACION_GANADOR
    }

    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Map<BlockPos, Integer> estadoPintura = new HashMap<>();
    private final List<UUID> equipoNaranjaIds = new ArrayList<>();
    private final List<UUID> equipoCianIds = new ArrayList<>();
    private final List<UUID> ordenParticipantesSpawn = new ArrayList<>();
    private final Map<UUID, Integer> equipoPorJugador = new HashMap<>();
    private final Map<UUID, Integer> cooldownBomba = new HashMap<>();
    private final Map<UUID, Integer> ticksRodillo = new HashMap<>();

    private BlockPos ultimoOrigen = null;
    private int bloquesNaranja = 0;
    private int bloquesCian = 0;
    private int totalPintables = 1;
    private int tiempoRestante = DURACION_NORMAL_TICKS;
    private int ticksHastaPowerup = INTERVALO_POWERUP_TICKS;
    private boolean powerupActivo = false;
    private boolean enDesempate = false;
    private boolean juegoConDosEquipos = false;
    private boolean finalizado = false;
    private FaseJuego faseJuego = FaseJuego.JUGANDO;
    private int ticksFaseCierre = 0;
    private int ganadorCierre = SplashToonSyncPayload.GANADOR_EMPATE;
    private int pctNaranjaCierre = 0;
    private int pctCianCierre = 0;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.porId("splashtoon").orElse(null);
    }

    @Override
    public void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
        this.equipoNaranjaIds.clear();
        this.equipoCianIds.clear();
        this.ordenParticipantesSpawn.clear();
        this.equipoPorJugador.clear();
        this.cooldownBomba.clear();
        this.ticksRodillo.clear();
        this.tiempoRestante = DURACION_NORMAL_TICKS;
        this.ticksHastaPowerup = INTERVALO_POWERUP_TICKS;
        this.powerupActivo = false;
        this.enDesempate = false;
        this.finalizado = false;
        this.faseJuego = FaseJuego.JUGANDO;
        this.ticksFaseCierre = 0;
        this.ganadorCierre = SplashToonSyncPayload.GANADOR_EMPATE;
        this.pctNaranjaCierre = 0;
        this.pctCianCierre = 0;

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
        List<ServerPlayer> naranjas = equipos.get(0);
        List<ServerPlayer> cianes = equipos.get(1);
        this.juegoConDosEquipos = !naranjas.isEmpty() && !cianes.isEmpty();

        Scoreboard scoreboard = server.getScoreboard();
        PlayerTeam teamNaranja = asegurarEquipoScoreboard(scoreboard, TEAM_NARANJA_ID, "Naranja", TeamColor.GOLD);
        PlayerTeam teamCian = asegurarEquipoScoreboard(scoreboard, TEAM_CIAN_ID, "Cian", TeamColor.AQUA);

        for (ServerPlayer sp : naranjas) {
            configurarJugadorEquipo(sp, EQUIPO_NARANJA, scoreboard, teamNaranja);
        }
        for (ServerPlayer sp : cianes) {
            configurarJugadorEquipo(sp, EQUIPO_CIAN, scoreboard, teamCian);
        }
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

    private void configurarJugadorEquipo(ServerPlayer sp, int equipo, Scoreboard scoreboard, PlayerTeam team) {
        UUID uuid = sp.getUUID();
        this.equipoPorJugador.put(uuid, equipo);
        if (equipo == EQUIPO_NARANJA) {
            this.equipoNaranjaIds.add(uuid);
        } else {
            this.equipoCianIds.add(uuid);
        }
        scoreboard.addPlayerToTeam(sp.getScoreboardName(), team);

        sp.getInventory().clearContent();
        int rgb = equipo == EQUIPO_NARANJA ? COLOR_NARANJA_RGB : COLOR_CIAN_RGB;
        String label = equipo == EQUIPO_NARANJA ? "§6§lEquipo Naranja" : "§b§lEquipo Cian";

        ItemStack casco = new ItemStack(Items.LEATHER_HELMET, 1);
        casco.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
        casco.set(DataComponents.CUSTOM_NAME, Component.literal(label));
        sp.setItemSlot(EquipmentSlot.HEAD, casco);

        ItemStack pechera = new ItemStack(Items.LEATHER_CHESTPLATE, 1);
        pechera.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
        pechera.set(DataComponents.CUSTOM_NAME, Component.literal(label));
        sp.setItemSlot(EquipmentSlot.CHEST, pechera);

        sp.inventoryMenu.broadcastChanges();
        sp.sendSystemMessage(Component.literal(equipo == EQUIPO_NARANJA
                ? "§6§l[SplashToon] §7Perteneces al §6Equipo Naranja§7. ¡Pinta la mayor área posible!"
                : "§b§l[SplashToon] §7Perteneces al §bEquipo Cian§7. ¡Pinta la mayor área posible!"));
    }

    private ItemStack crearBombaTinta() {
        ItemStack stack = new ItemStack(Items.SLIME_BALL, 1);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§e§lBomba de Tinta §7[Click Derecho]"));
        return stack;
    }

    private void sincronizarHotbar(ServerPlayer sp, int cdTicks) {
        Inventory inv = sp.getInventory();
        boolean changed = false;
        ItemStack slot0 = inv.getItem(0);
        if (cdTicks <= 0) {
            if (!slot0.is(Items.SLIME_BALL)) {
                inv.setItem(0, crearBombaTinta());
                changed = true;
            }
        } else if (!slot0.isEmpty()) {
            inv.setItem(0, ItemStack.EMPTY);
            changed = true;
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
        }
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        if (origen != null) {
            this.ultimoOrigen = origen.immutable();
        }
        int equipo = indiceJugador % 2 == 0 ? EQUIPO_NARANJA : EQUIPO_CIAN;
        int posEnEquipo = indiceJugador / 2;
        int totalEnEquipo = Math.max(1, (totalJugadores + (equipo == EQUIPO_NARANJA ? 1 : 0)) / 2);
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
                List<UUID> lista = equipo == EQUIPO_NARANJA ? this.equipoNaranjaIds : this.equipoCianIds;
                int posEnEquipo = Math.max(0, lista.indexOf(uuid));
                int totalEnEquipo = Math.max(1, lista.size());
                return calcularSpawnEquipo(origen, equipo, posEnEquipo, totalEnEquipo);
            }
        }
        return getSpawnInicial(origen, indiceJugador, totalJugadores);
    }

    @Override
    public float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        int equipo = indiceJugador % 2 == 0 ? EQUIPO_NARANJA : EQUIPO_CIAN;
        if (indiceJugador >= 0 && indiceJugador < this.ordenParticipantesSpawn.size()) {
            UUID uuid = this.ordenParticipantesSpawn.get(indiceJugador);
            Integer eq = this.equipoPorJugador.get(uuid);
            if (eq != null) {
                equipo = eq;
                if (this.ultimoOrigen != null) {
                    List<UUID> lista = equipo == EQUIPO_NARANJA ? this.equipoNaranjaIds : this.equipoCianIds;
                    Vec3 spawn = calcularSpawnEquipo(this.ultimoOrigen, equipo, Math.max(0, lista.indexOf(uuid)), Math.max(1, lista.size()));
                    return calcularYawHaciaCentro(this.ultimoOrigen, spawn);
                }
            }
        }
        return equipo == EQUIPO_NARANJA ? 0.0F : 180.0F;
    }

    private float calcularYawHaciaCentro(BlockPos origen, Vec3 spawn) {
        double dx = (origen.getX() + 0.5D) - spawn.x;
        double dz = (origen.getZ() + 0.5D) - spawn.z;
        return (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
    }

    private Vec3 calcularSpawnEquipo(BlockPos origen, int equipo, int indiceEnEquipo, int totalEnEquipo) {
        double y = origen.getY() + 1.0D;
        double z = equipo == EQUIPO_NARANJA ? origen.getZ() - 13.5D : origen.getZ() + 14.5D;
        if (totalEnEquipo <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, z);
        }
        double ancho = 18.0D;
        double frac = (double) indiceEnEquipo / (double) (totalEnEquipo - 1);
        double dx = -ancho * 0.5D + frac * ancho;
        return new Vec3(origen.getX() + 0.5D + dx, y, z);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        double minY = origen.getY() - 1.0D;
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int total = Math.max(1, vivos.size());
        for (int i = 0; i < vivos.size(); i++) {
            ServerPlayer sp = vivos.get(i);
            if (sp.getY() < minY) {
                Vec3 spawn = getSpawnInicial(sp, origen, i, total);
                float yaw = getSpawnYawInicial(i, total);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, spawn.x, spawn.y, spawn.z, Set.of(), yaw, 0.0F, true);
            }
        }
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state, boolean pintable) {
        BlockPos imm = pos.immutable();
        this.bloquesConstruidos.add(imm);
        if (pintable) {
            this.estadoPintura.put(imm, 0);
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

        for (int dx = -ARENA_HALF; dx <= ARENA_HALF; dx++) {
            for (int dz = -ARENA_HALF; dz <= ARENA_HALF; dz++) {
                boolean esBorde = Math.abs(dx) == ARENA_HALF || Math.abs(dz) == ARENA_HALF;
                BlockPos pisoPos = new BlockPos(ox + dx, oy, oz + dz);

                if (esBorde) {
                    colocarBloque(level, pisoPos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), false);
                    for (int dy = 1; dy <= 4; dy++) {
                        Block muro;
                        if (dy == 1) {
                            muro = dz == -ARENA_HALF ? Blocks.CONCRETE.orange()
                                    : (dz == ARENA_HALF ? Blocks.CONCRETE.cyan() : Blocks.DEEPSLATE_BRICKS);
                        } else if (dy == 2 && (Math.abs(dx) % 4 == 0 || Math.abs(dz) % 4 == 0)) {
                            muro = Blocks.SEA_LANTERN;
                        } else if (dy == 3) {
                            muro = Blocks.STAINED_GLASS.gray();
                        } else if (dy == 4 && (Math.abs(dx) % 4 == 0 || Math.abs(dz) % 4 == 0)) {
                            muro = Blocks.SEA_LANTERN;
                        } else {
                            muro = Blocks.POLISHED_DEEPSLATE;
                        }
                        colocarBloque(level, new BlockPos(ox + dx, oy + dy, oz + dz), muro.defaultBlockState(), false);
                    }
                    continue;
                }

                boolean plazaCentro = Math.abs(dx) <= 2 && Math.abs(dz) <= 2;
                boolean bordePlaza = plazaCentro && (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                if (bordePlaza) {
                    Block mat = (Math.abs(dx) == 2 && Math.abs(dz) == 2) ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ;
                    colocarBloque(level, pisoPos, mat.defaultBlockState(), false);
                } else {
                    Block neutro = ((dx + dz) & 1) == 0 ? Blocks.CONCRETE.white() : Blocks.CONCRETE.lightGray();
                    colocarBloque(level, pisoPos, neutro.defaultBlockState(), true);
                }
            }
        }

        int[][] pilares = new int[][] {
                { -8, -8 }, { 8, -8 }, { -8, 8 }, { 8, 8 },
                { 0, -9 }, { 0, 9 }, { -11, 0 }, { 11, 0 }
        };
        for (int[] p : pilares) {
            int px = ox + p[0];
            int pz = oz + p[1];
            colocarBloque(level, new BlockPos(px, oy + 1, pz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), false);
            colocarBloque(level, new BlockPos(px + 1, oy + 1, pz), Blocks.SMOOTH_STONE.defaultBlockState(), false);
            colocarBloque(level, new BlockPos(px - 1, oy + 1, pz), Blocks.SMOOTH_STONE.defaultBlockState(), false);
            colocarBloque(level, new BlockPos(px, oy + 2, pz), Blocks.SHROOMLIGHT.defaultBlockState(), false);
        }

        for (int dx = -15; dx <= 15; dx += 6) {
            for (int dz = -15; dz <= 15; dz += 6) {
                colocarBloque(level, new BlockPos(ox + dx, oy + 3, oz + dz), Blocks.LIGHT.defaultBlockState(), false);
            }
        }

        this.totalPintables = Math.max(1, this.estadoPintura.size());
        this.bloquesNaranja = 0;
        this.bloquesCian = 0;
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        if (level != null) {
            if (level.getServer() != null) {
                enviarInactivoATodos(level.getServer());
            }
            if (origen != null) {
                AABB box = new AABB(
                        origen.getX() - 22.0D, origen.getY() - 5.0D, origen.getZ() - 22.0D,
                        origen.getX() + 22.0D, origen.getY() + 12.0D, origen.getZ() + 22.0D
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
        this.bloquesConstruidos.clear();
        this.estadoPintura.clear();
        this.bloquesNaranja = 0;
        this.bloquesCian = 0;
        this.powerupActivo = false;
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.ultimoOrigen = origen != null ? origen.immutable() : this.ultimoOrigen;
        this.tiempoRestante = DURACION_NORMAL_TICKS;
        this.ticksHastaPowerup = INTERVALO_POWERUP_TICKS;
        this.powerupActivo = false;
        this.enDesempate = false;
        this.finalizado = false;
        this.faseJuego = FaseJuego.JUGANDO;
        this.ticksFaseCierre = 0;
        this.ganadorCierre = SplashToonSyncPayload.GANADOR_EMPATE;
        this.pctNaranjaCierre = 0;
        this.pctCianCierre = 0;
        this.cooldownBomba.clear();
        this.ticksRodillo.clear();

        if (this.equipoPorJugador.isEmpty()) {
            asignarEquipos(server, participantes);
        }

        for (ServerPlayer sp : participantes) {
            UUID uuid = sp.getUUID();
            this.cooldownBomba.put(uuid, 0);
            this.ticksRodillo.put(uuid, 0);
            sincronizarHotbar(sp, 0);
        }

        MomentoLugoServerManager.enviarHudPersonalizado(server,
                "§6Naranja: 0% §8| §bCian: 0%",
                DURACION_NORMAL_TICKS / 20, DURACION_NORMAL_TICKS / 20, COLOR_NARANJA_RGB);
        enviarSyncATodos(server, level, 0, false);
    }

    private boolean pintarBloque(ServerLevel level, BlockPos pos, int equipo) {
        Integer actual = this.estadoPintura.get(pos);
        if (actual == null || actual == equipo) {
            return false;
        }
        if (actual == EQUIPO_NARANJA) {
            this.bloquesNaranja = Math.max(0, this.bloquesNaranja - 1);
        } else if (actual == EQUIPO_CIAN) {
            this.bloquesCian = Math.max(0, this.bloquesCian - 1);
        }

        this.estadoPintura.put(pos, equipo);
        if (equipo == EQUIPO_NARANJA) {
            this.bloquesNaranja++;
            level.setBlock(pos, Blocks.CONCRETE.orange().defaultBlockState(), 2);
        } else {
            this.bloquesCian++;
            level.setBlock(pos, Blocks.CONCRETE.cyan().defaultBlockState(), 2);
        }
        return true;
    }

    private void pintarPatronJugador(ServerLevel level, BlockPos centro, int equipo, boolean sprint, boolean rodillo) {
        int colorRgb = equipo == EQUIPO_NARANJA ? COLOR_NARANJA_RGB : COLOR_CIAN_RGB;
        int pintados = 0;

        if (rodillo) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (pintarBloque(level, centro.offset(dx, 0, dz), equipo)) {
                        pintados++;
                    }
                }
            }
            if (pintados > 0) {
                level.sendParticles(new DustParticleOptions(colorRgb, 1.15F),
                        centro.getX() + 0.5D, centro.getY() + 1.15D, centro.getZ() + 0.5D, 4, 0.8D, 0.1D, 0.8D, 0.0D);
            }
        } else if (sprint) {
            if (pintarBloque(level, centro, equipo)) {
                pintados++;
            }
            if (pintarBloque(level, centro.north(), equipo)) {
                pintados++;
            }
            if (pintarBloque(level, centro.south(), equipo)) {
                pintados++;
            }
            if (pintarBloque(level, centro.east(), equipo)) {
                pintados++;
            }
            if (pintarBloque(level, centro.west(), equipo)) {
                pintados++;
            }
            if (pintados > 0) {
                level.sendParticles(new DustParticleOptions(colorRgb, 0.9F),
                        centro.getX() + 0.5D, centro.getY() + 1.1D, centro.getZ() + 0.5D, 2, 0.4D, 0.1D, 0.4D, 0.0D);
            }
        } else {
            if (pintarBloque(level, centro, equipo)) {
                level.sendParticles(new DustParticleOptions(colorRgb, 0.8F),
                        centro.getX() + 0.5D, centro.getY() + 1.1D, centro.getZ() + 0.5D, 1, 0.15D, 0.05D, 0.15D, 0.0D);
            }
        }
    }

    @Override
    public void alUsarItem(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, InteractionHand hand, ItemStack stack) {
        if (this.finalizado || this.faseJuego != FaseJuego.JUGANDO || player == null || level == null || stack == null || !stack.is(Items.SLIME_BALL)) {
            return;
        }
        UUID uuid = player.getUUID();
        Integer equipo = this.equipoPorJugador.get(uuid);
        if (equipo == null || this.cooldownBomba.getOrDefault(uuid, 0) > 0) {
            return;
        }

        this.cooldownBomba.put(uuid, COOLDOWN_BOMBA_TICKS);
        sincronizarHotbar(player, COOLDOWN_BOMBA_TICKS);

        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        right = right.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(0.95D)).add(right.scale(0.25D)).add(0.0D, -0.2D, 0.0D);

        Snowball bomba = new Snowball(level, player, new ItemStack(Items.SLIME_BALL));
        bomba.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bomba.setDeltaMovement(new Vec3(look.x * 1.45D, look.y * 1.45D + 0.28D, look.z * 1.45D));
        level.addFreshEntity(bomba);

        LugoJuiceHelper.sonidoPosicionalCapas(level, spawnPos.x, spawnPos.y, spawnPos.z,
                new LugoJuiceHelper.CapaSonido(SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 0.9F, 1.2F, 0.05F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.7F, 0.95F, 0.04F));
    }

    @Override
    public void alImpactarBolaNieveBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, BlockPos pos, BlockState state) {
        if (this.finalizado || this.faseJuego != FaseJuego.JUGANDO || lanzador == null || level == null || pos == null) {
            return;
        }
        Integer equipo = this.equipoPorJugador.get(lanzador.getUUID());
        if (equipo == null) {
            return;
        }
        explotarBombaTinta(level, origen, Vec3.atCenterOf(pos), equipo);
    }

    @Override
    public void alImpactarBolaNieveJugador(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, ServerPlayer victima, Vec3 velocidadProyectil) {
        if (this.finalizado || this.faseJuego != FaseJuego.JUGANDO || lanzador == null || victima == null || level == null) {
            return;
        }
        Integer equipo = this.equipoPorJugador.get(lanzador.getUUID());
        if (equipo == null) {
            return;
        }
        explotarBombaTinta(level, origen, victima.position(), equipo);
    }

    private void explotarBombaTinta(ServerLevel level, BlockPos origen, Vec3 centro, int equipo) {
        int oy = origen.getY();
        int r = Mth.ceil(RADIO_BOMBA_TINTA);
        double radioSq = RADIO_BOMBA_TINTA * RADIO_BOMBA_TINTA;
        int cx = Mth.floor(centro.x);
        int cz = Mth.floor(centro.z);

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz <= radioSq) {
                    pintarBloque(level, new BlockPos(cx + dx, oy, cz + dz), equipo);
                }
            }
        }

        int colorRgb = equipo == EQUIPO_NARANJA ? COLOR_NARANJA_RGB : COLOR_CIAN_RGB;
        level.sendParticles(new DustParticleOptions(colorRgb, 1.4F), centro.x, oy + 1.2D, centro.z, 22, 1.6D, 0.45D, 1.6D, 0.03D);
        level.sendParticles(ParticleTypes.SPLASH, centro.x, oy + 1.2D, centro.z, 18, 1.5D, 0.35D, 1.5D, 0.12D);
        LugoJuiceHelper.anilloParticulas(level, centro.x, oy + 1.15D, centro.z, RADIO_BOMBA_TINTA, colorRgb, 20);
        LugoJuiceHelper.sonidoPosicionalCapas(level, centro.x, oy + 1.2D, centro.z,
                new LugoJuiceHelper.CapaSonido(SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0F, 0.9F, 0.06F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.85F, 1.1F, 0.05F));
    }

    @Override
    public void alGolpearParticipante(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer atacante, ServerPlayer victima) {
        if (this.finalizado || this.faseJuego != FaseJuego.JUGANDO || atacante == null || victima == null) {
            return;
        }
        Integer eqAt = this.equipoPorJugador.get(atacante.getUUID());
        Integer eqVi = this.equipoPorJugador.get(victima.getUUID());
        if (eqAt == null || eqVi == null || eqAt.equals(eqVi)) {
            return;
        }
        double dx = victima.getX() - atacante.getX();
        double dz = victima.getZ() - atacante.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        double nx = len > 0.001D ? dx / len : 0.0D;
        double nz = len > 0.001D ? dz / len : 1.0D;
        victima.setDeltaMovement(victima.getDeltaMovement().add(nx * 0.65D, 0.28D, nz * 0.65D));
        victima.needsSync = true;
        LugoJuiceHelper.sonidoPosicional(level, victima.getX(), victima.getY() + 1.0D, victima.getZ(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.7F, 1.1F, 0.05F);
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

        if (this.faseJuego == FaseJuego.CONTEO_FINAL) {
            tickConteoFinal(server, level, origen, vivos);
            return;
        }
        if (this.faseJuego == FaseJuego.REVELACION_GANADOR) {
            tickRevelacionGanador(server, level, origen, vivos);
            return;
        }

        int oy = origen.getY();

        if (!this.powerupActivo) {
            this.ticksHastaPowerup--;
            if (this.ticksHastaPowerup <= 0) {
                this.powerupActivo = true;
                MomentoLugoServerManager.enviarTituloGlobal(server, "§e§l¡MODO RODILLO!", "§7¡Recoge el rodillo en el centro!", 2, 26, 6);
                LugoJuiceHelper.sonidoCapasGlobal(level,
                        new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.85F, 1.3F, 0.02F),
                        new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.8F, 1.4F, 0.02F));
                enviarSyncATodos(server, level, 0, false);
            }
        } else if (server.getTickCount() % 8 == 0) {
            LugoJuiceHelper.anilloParticulas(level, origen.getX() + 0.5D, oy + 1.25D, origen.getZ() + 0.5D, 1.5D, 0xFFD54F, 12);
        }

        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            Integer equipo = this.equipoPorJugador.get(uuid);
            if (equipo == null) {
                continue;
            }

            int cd = this.cooldownBomba.getOrDefault(uuid, 0);
            if (cd > 0) {
                cd--;
                this.cooldownBomba.put(uuid, cd);
            }
            sincronizarHotbar(sp, cd);

            int rodillo = this.ticksRodillo.getOrDefault(uuid, 0);
            if (rodillo > 0) {
                rodillo--;
                this.ticksRodillo.put(uuid, rodillo);
            }

            if (this.powerupActivo) {
                double dx = sp.getX() - (origen.getX() + 0.5D);
                double dz = sp.getZ() - (origen.getZ() + 0.5D);
                if (dx * dx + dz * dz <= 2.25D && Math.abs(sp.getY() - (oy + 1.0D)) <= 2.0D) {
                    this.powerupActivo = false;
                    this.ticksHastaPowerup = INTERVALO_POWERUP_TICKS;
                    rodillo = DURACION_RODILLO_TICKS;
                    this.ticksRodillo.put(uuid, rodillo);
                    LugoJuiceHelper.anilloParticulas(level, sp.getX(), sp.getY() + 0.4D, sp.getZ(), 2.0D, 0xFFD54F, 18);
                    LugoJuiceHelper.sonidoPosicionalCapas(level, sp.getX(), sp.getY() + 1.0D, sp.getZ(),
                            new LugoJuiceHelper.CapaSonido(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9F, 1.35F, 0.02F),
                            new LugoJuiceHelper.CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.85F, 1.2F, 0.02F));
                    sp.sendSystemMessage(Component.literal("§e§l[SplashToon] §a¡Activaste MODO RODILLO (3×3) por 6s!"));
                    enviarSyncATodos(server, level, 0, false);
                }
            }

            if (sp.getY() < oy - 2.0D) {
                sp.teleportTo(level, origen.getX() + 0.5D, oy + 1.0D,
                        origen.getZ() + (equipo == EQUIPO_NARANJA ? -13.5D : 14.5D),
                        Set.of(), equipo == EQUIPO_NARANJA ? 0.0F : 180.0F, 0.0F, true);
            }

            if (sp.getY() <= oy + 2.2D) {
                BlockPos bajoPies = new BlockPos(Mth.floor(sp.getX()), oy, Mth.floor(sp.getZ()));
                Integer tintaAntes = this.estadoPintura.get(bajoPies);

                if (rodillo > 0) {
                    sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 1, true, false, true));
                } else if (tintaAntes != null && tintaAntes.equals(equipo)) {
                    sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 0, true, false, true));
                } else if (tintaAntes != null && tintaAntes != 0) {
                    sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 0, true, false, true));
                }

                pintarPatronJugador(level, bajoPies, equipo, sp.isSprinting(), rodillo > 0);
            }
        }

        if (this.tiempoRestante > 0) {
            this.tiempoRestante--;
        }

        if (server.getTickCount() % 20 == 0) {
            int pctNaranja = (this.bloquesNaranja * 100) / this.totalPintables;
            int pctCian = (this.bloquesCian * 100) / this.totalPintables;
            int seg = Math.max(0, (this.tiempoRestante + 19) / 20);
            String prefijo = this.enDesempate ? "§c§l¡DESEMPATE! " : "";
            int totalSeg = (this.enDesempate ? DURACION_DESEMPATE_TICKS : DURACION_NORMAL_TICKS) / 20;
            MomentoLugoServerManager.enviarHudPersonalizado(server,
                    prefijo + "§6Naranja: " + pctNaranja + "% §8| §bCian: " + pctCian + "%",
                    seg, totalSeg, this.enDesempate ? 0xFF3B30 : COLOR_NARANJA_RGB);
        }

        if (server.getTickCount() % 10 == 0) {
            for (ServerPlayer sp : vivos) {
                UUID uuid = sp.getUUID();
                int cd = this.cooldownBomba.getOrDefault(uuid, 0);
                int rodillo = this.ticksRodillo.getOrDefault(uuid, 0);
                String bombaTxt = cd <= 0
                        ? "§aBomba: §fLista §7[Click Derecho]"
                        : "§eBomba: §c" + ((cd + 19) / 20) + "s";
                String msg = rodillo > 0
                        ? "§6§lRODILLO 3×3 §e(" + ((rodillo + 19) / 20) + "s) §8| " + bombaTxt
                        : bombaTxt;
                sp.sendOverlayMessage(Component.literal(msg));
            }
        }

        if (this.tiempoRestante <= 0) {
            resolverFinal(server, level);
        }
    }

    private void resolverFinal(MinecraftServer server, ServerLevel level) {
        if (this.bloquesNaranja == this.bloquesCian && !this.enDesempate) {
            this.enDesempate = true;
            this.tiempoRestante = DURACION_DESEMPATE_TICKS;
            MomentoLugoServerManager.enviarTituloGlobal(server, "§c§l¡DESEMPATE!", "§e15 segundos extra - ¡Pinta todo!", 2, 36, 8);
            LugoJuiceHelper.sonidoCapasGlobal(level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.9F, 1.0F, 0.02F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.MASTER, 0.9F, 1.4F, 0.02F));
            return;
        }
        if (this.bloquesNaranja == this.bloquesCian && this.juegoConDosEquipos) {
            this.tiempoRestante = DURACION_DESEMPATE_TICKS;
            return;
        }

        if (this.bloquesNaranja > this.bloquesCian) {
            this.ganadorCierre = SplashToonSyncPayload.GANADOR_NARANJA;
        } else if (this.bloquesCian > this.bloquesNaranja) {
            this.ganadorCierre = SplashToonSyncPayload.GANADOR_CIAN;
        } else {
            this.ganadorCierre = SplashToonSyncPayload.GANADOR_EMPATE;
        }
        this.pctNaranjaCierre = (this.bloquesNaranja * 100) / Math.max(1, this.totalPintables);
        this.pctCianCierre = (this.bloquesCian * 100) / Math.max(1, this.totalPintables);
        this.powerupActivo = false;
        this.faseJuego = FaseJuego.CONTEO_FINAL;
        this.ticksFaseCierre = TICKS_CONTEO_FINAL;

        BlockPos origen = this.ultimoOrigen;
        if (origen != null) {
            AABB box = new AABB(
                    origen.getX() - 22.0D, origen.getY() - 5.0D, origen.getZ() - 22.0D,
                    origen.getX() + 22.0D, origen.getY() + 12.0D, origen.getZ() + 22.0D
            );
            for (Snowball sb : level.getEntitiesOfClass(Snowball.class, box)) {
                sb.discard();
            }
        }

        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.removeEffect(MobEffects.SPEED);
            sp.removeEffect(MobEffects.SLOWNESS);
            sp.getInventory().setItem(0, ItemStack.EMPTY);
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.sendOverlayMessage(Component.empty());
        }
        MomentoLugoServerManager.enviarHudInactivoATodos(server);
        MomentoLugoServerManager.enviarTituloGlobal(server, "§e§l¡TIEMPO!", "§7Calculando pintura...", 2, 24, 6);
        LugoJuiceHelper.sonidoCapasGlobal(level,
                new LugoJuiceHelper.CapaSonido(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.9F, 1.0F, 0.02F),
                new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_SNARE.value(), SoundSource.MASTER, 0.75F, 0.9F, 0.02F));
        enviarSyncATodos(server, level, TICKS_CONTEO_FINAL * 50, true);
    }

    private void tickConteoFinal(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        for (ServerPlayer sp : vivos) {
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
        }
        int elapsed = TICKS_CONTEO_FINAL - this.ticksFaseCierre;
        boolean golpe;
        if (elapsed < 18) {
            golpe = elapsed % 6 == 0;
        } else if (elapsed < 34) {
            golpe = elapsed % 4 == 0;
        } else {
            golpe = elapsed % 2 == 0;
        }
        if (golpe) {
            float prog = Mth.clamp((float) elapsed / (float) TICKS_CONTEO_FINAL, 0.0F, 1.0F);
            float pitch = 0.85F + prog * 0.70F;
            LugoJuiceHelper.sonidoCapasGlobal(level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_SNARE.value(), SoundSource.MASTER, 0.65F, pitch, 0.02F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.45F, pitch * 1.15F, 0.02F));
        }

        this.ticksFaseCierre--;
        if (this.ticksFaseCierre <= 0) {
            this.faseJuego = FaseJuego.REVELACION_GANADOR;
            this.ticksFaseCierre = TICKS_REVELACION_GANADOR;
            int winRgb = this.ganadorCierre == SplashToonSyncPayload.GANADOR_NARANJA
                    ? COLOR_NARANJA_RGB
                    : (this.ganadorCierre == SplashToonSyncPayload.GANADOR_CIAN ? COLOR_CIAN_RGB : 0xFFD700);
            LugoJuiceHelper.sonidoCapasGlobal(level,
                    new LugoJuiceHelper.CapaSonido(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 0.9F, 1.05F, 0.02F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.MASTER, 0.8F, 1.1F, 0.04F),
                    new LugoJuiceHelper.CapaSonido(SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.MASTER, 0.85F, 1.2F, 0.04F));
            LugoJuiceHelper.ondaSuelo(level, origen.getX() + 0.5D, origen.getY() + 0.15D, origen.getZ() + 0.5D, 1.5F, 21.0F, 1400, winRgb);
            lanzarParticulasRevelacion(level, origen, winRgb);
            enviarSyncATodos(server, level, TICKS_REVELACION_GANADOR * 50, true);
        }
    }

    private void tickRevelacionGanador(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> vivos) {
        for (ServerPlayer sp : vivos) {
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
        }
        int winRgb = this.ganadorCierre == SplashToonSyncPayload.GANADOR_NARANJA
                ? COLOR_NARANJA_RGB
                : (this.ganadorCierre == SplashToonSyncPayload.GANADOR_CIAN ? COLOR_CIAN_RGB : 0xFFD700);
        if (this.ticksFaseCierre % 10 == 0) {
            lanzarParticulasRevelacion(level, origen, winRgb);
        }

        this.ticksFaseCierre--;
        if (this.ticksFaseCierre <= 0) {
            enviarInactivoATodos(server);
            for (ServerPlayer sp : vivos) {
                sp.resetFallDistance();
            }
            if (this.ganadorCierre == SplashToonSyncPayload.GANADOR_NARANJA) {
                celebrarYFinalizar(server, level, "EQUIPO NARANJA", COLOR_NARANJA_RGB, this.equipoNaranjaIds);
            } else if (this.ganadorCierre == SplashToonSyncPayload.GANADOR_CIAN) {
                celebrarYFinalizar(server, level, "EQUIPO CIAN", COLOR_CIAN_RGB, this.equipoCianIds);
            } else {
                this.finalizado = true;
                MomentoLugoServerManager.finalizarSinGanadores(server);
            }
        }
    }

    private void lanzarParticulasRevelacion(ServerLevel level, BlockPos origen, int rgb) {
        if (level == null || origen == null) {
            return;
        }
        double cx = origen.getX() + 0.5D;
        double cy = origen.getY() + 4.5D;
        double cz = origen.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.FIREWORK, cx, cy, cz, 14, 7.5D, 2.5D, 7.5D, 0.14D);
        level.sendParticles(new DustParticleOptions(rgb, 1.8F), cx, cy - 1.5D, cz, 20, 9.0D, 1.8D, 9.0D, 0.04D);
    }

    private void enviarSyncATodos(MinecraftServer server, ServerLevel level, int duracionMs, boolean enfocarCamara) {
        if (server == null || level == null || this.ultimoOrigen == null) {
            return;
        }
        String dimId = level.dimension().identifier().toString();
        double cx = this.ultimoOrigen.getX() + 0.5D;
        double cy = this.ultimoOrigen.getY();
        double cz = this.ultimoOrigen.getZ() + 0.5D;
        int faseId = switch (this.faseJuego) {
            case CONTEO_FINAL -> SplashToonSyncPayload.FASE_CONTEO_FINAL;
            case REVELACION_GANADOR -> SplashToonSyncPayload.FASE_REVELACION_GANADOR;
            default -> SplashToonSyncPayload.FASE_JUGANDO;
        };
        int pctN = this.faseJuego == FaseJuego.JUGANDO
                ? (this.bloquesNaranja * 100) / Math.max(1, this.totalPintables)
                : this.pctNaranjaCierre;
        int pctC = this.faseJuego == FaseJuego.JUGANDO
                ? (this.bloquesCian * 100) / Math.max(1, this.totalPintables)
                : this.pctCianCierre;
        int gan = this.faseJuego == FaseJuego.JUGANDO ? SplashToonSyncPayload.GANADOR_EMPATE : this.ganadorCierre;

        SplashToonSyncPayload payload = new SplashToonSyncPayload(
                true, dimId, cx, cy, cz,
                faseId, duracionMs,
                this.powerupActivo && this.faseJuego == FaseJuego.JUGANDO,
                cx, cy + 1.0D, cz,
                pctN, pctC, gan, enfocarCamara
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
        SplashToonSyncPayload off = SplashToonSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    private void celebrarYFinalizar(MinecraftServer server, ServerLevel level, String nombreEquipo, int colorRgb, List<UUID> equipoIds) {
        this.finalizado = true;
        boolean efectoPrincipal = false;
        for (UUID uuid : equipoIds) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null) {
                continue;
            }
            if (!efectoPrincipal) {
                LugoJuiceHelper.efectoVictoria(sp);
                efectoPrincipal = true;
            } else {
                LugoJuiceHelper.anilloParticulas(level, sp.getX(), sp.getY() + 0.2D, sp.getZ(), 1.6D, colorRgb, 12);
                level.sendParticles(ParticleTypes.FIREWORK, sp.getX(), sp.getY() + 1.2D, sp.getZ(), 6, 0.35D, 0.4D, 0.35D, 0.1D);
            }
        }
        MomentoLugoServerManager.finalizarConEquipoGanador(server, nombreEquipo, colorRgb, new ArrayList<>(equipoIds));
    }

    private void removerDeEquiposScoreboard(Scoreboard scoreboard, String playerName) {
        PlayerTeam current = scoreboard.getPlayersTeam(playerName);
        if (current != null && (TEAM_NARANJA_ID.equals(current.getName()) || TEAM_CIAN_ID.equals(current.getName()))) {
            scoreboard.removePlayerFromTeam(playerName, current);
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        this.cooldownBomba.remove(uuid);
        this.ticksRodillo.remove(uuid);
        player.removeEffect(MobEffects.SPEED);
        player.removeEffect(MobEffects.SLOWNESS);
        if (player.level().getServer() != null) {
            removerDeEquiposScoreboard(player.level().getServer().getScoreboard(), player.getScoreboardName());
        }
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastChanges();
        player.resetFallDistance();
        ServerPlayNetworking.send(player, SplashToonSyncPayload.inactivo());
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (server != null) {
            enviarInactivoATodos(server);
            Scoreboard scoreboard = server.getScoreboard();
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                removerDeEquiposScoreboard(scoreboard, sp.getScoreboardName());
            }
            PlayerTeam teamNaranja = scoreboard.getPlayerTeam(TEAM_NARANJA_ID);
            if (teamNaranja != null) {
                scoreboard.removePlayerTeam(teamNaranja);
            }
            PlayerTeam teamCian = scoreboard.getPlayerTeam(TEAM_CIAN_ID);
            if (teamCian != null) {
                scoreboard.removePlayerTeam(teamCian);
            }
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                sp.removeEffect(MobEffects.SPEED);
                sp.removeEffect(MobEffects.SLOWNESS);
                sp.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                sp.getInventory().clearContent();
                sp.inventoryMenu.broadcastChanges();
                sp.resetFallDistance();
            }
        }
        this.equipoNaranjaIds.clear();
        this.equipoCianIds.clear();
        this.ordenParticipantesSpawn.clear();
        this.equipoPorJugador.clear();
        this.cooldownBomba.clear();
        this.ticksRodillo.clear();
        this.powerupActivo = false;
        this.faseJuego = FaseJuego.JUGANDO;
        this.ticksFaseCierre = 0;
        this.finalizado = true;
    }
}
