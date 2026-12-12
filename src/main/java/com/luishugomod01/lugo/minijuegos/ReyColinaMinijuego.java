package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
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

public class ReyColinaMinijuego implements MinijuegoLugo {

    private static final int RADIO_ISLA = 11;
    private static final int PUNTOS_VICTORIA = 30;
    private static final int DURACION_TOTAL_TICKS = 1800;

    private final RandomSource random = RandomSource.create();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Map<UUID, Integer> puntosJugador = new HashMap<>();
    private final Map<UUID, Long> ordenAlcanzado = new HashMap<>();
    private final Map<UUID, Integer> cooldownReaparicion = new HashMap<>();
    private final Map<UUID, Integer> inmunidadEmpuje = new HashMap<>();
    private final Map<UUID, Integer> cooldownGolpe = new HashMap<>();
    private final Set<UUID> empatadosPunta = new HashSet<>();

    private int tiempoRestante = DURACION_TOTAL_TICKS;
    private int tickPuntuacion = 0;
    private long secuenciaEmpate = 0L;
    private int estadoBordeColina = -1;
    private boolean golDeOro = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.REY_COLINA;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double y = origen.getY() + 1.0D;
        double ang = totalJugadores <= 1 ? 0.0D : (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = 8.0D;
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, y, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    @Override
    public boolean estaEnReaparicionTemporal(UUID uuid) {
        return uuid != null && this.cooldownReaparicion.containsKey(uuid);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        double cx = origen.getX() + 0.5D;
        double cz = origen.getZ() + 0.5D;
        double maxR2 = (double) RADIO_ISLA * RADIO_ISLA;
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        int total = Math.max(1, vivos.size());
        for (int i = 0; i < vivos.size(); i++) {
            ServerPlayer sp = vivos.get(i);
            double dx = sp.getX() - cx;
            double dz = sp.getZ() - cz;
            if (sp.getY() < origen.getY() - 1.0D || (dx * dx + dz * dz) > maxR2) {
                double ang = total <= 1 ? 0.0D : (2.0D * Math.PI * i) / total;
                double sx = cx + Math.cos(ang) * 8.0D;
                double sz = cz + Math.sin(ang) * 8.0D;
                float yaw = (float) Math.toDegrees(Math.atan2(cz - sz, cx - sx)) - 90.0F;
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, sx, origen.getY() + 1.0D, sz, Set.of(), yaw, 0.0F, true);
            }
        }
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

        for (int dx = -RADIO_ISLA; dx <= RADIO_ISLA; dx++) {
            for (int dz = -RADIO_ISLA; dz <= RADIO_ISLA; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > RADIO_ISLA * RADIO_ISLA) {
                    continue;
                }
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                Block b;
                if (ax <= 2 && az <= 2) {
                    if (ax == 2 && az == 2) {
                        b = Blocks.SEA_LANTERN;
                    } else if (ax == 2 || az == 2) {
                        b = Blocks.CONCRETE.yellow();
                    } else {
                        b = Blocks.GOLD_BLOCK;
                    }
                } else if (d2 >= 81) {
                    b = Blocks.POLISHED_DEEPSLATE;
                } else {
                    b = Blocks.DEEPSLATE_TILES;
                }
                colocarBloque(level, new BlockPos(ox + dx, oy, oz + dz), b.defaultBlockState());
            }
        }

        for (int i = -1; i <= 1; i++) {
            for (int dy = 1; dy <= 2; dy++) {
                colocarBloque(level, new BlockPos(ox + i, oy + dy, oz - 6), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + i, oy + dy, oz + 6), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                colocarBloque(level, new BlockPos(ox - 6, oy + dy, oz + i), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                colocarBloque(level, new BlockPos(ox + 6, oy + dy, oz + i), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
        this.estadoBordeColina = 0;
    }

    private void actualizarBordeColina(ServerLevel level, BlockPos origen, int nuevoEstado) {
        if (this.estadoBordeColina == nuevoEstado) {
            return;
        }
        this.estadoBordeColina = nuevoEstado;
        Block b = nuevoEstado == 1 ? Blocks.CONCRETE.lime()
                : (nuevoEstado == 2 ? Blocks.CONCRETE.orange() : Blocks.CONCRETE.yellow());
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if ((ax == 2 || az == 2) && !(ax == 2 && az == 2)) {
                    level.setBlock(new BlockPos(ox + dx, oy, oz + dz), b.defaultBlockState(), 2);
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
        for (int x = -13; x <= 13; x++) {
            for (int z = -13; z <= 13; z++) {
                for (int dy = -2; dy <= 5; dy++) {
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
        this.tiempoRestante = DURACION_TOTAL_TICKS;
        this.tickPuntuacion = 0;
        this.secuenciaEmpate = 0L;
        this.golDeOro = false;
        this.empatadosPunta.clear();
        this.puntosJugador.clear();
        this.ordenAlcanzado.clear();
        this.cooldownReaparicion.clear();
        this.inmunidadEmpuje.clear();
        this.cooldownGolpe.clear();

        ItemStack vara = crearVaraRey(server);
        for (ServerPlayer sp : participantes) {
            this.puntosJugador.put(sp.getUUID(), 0);
            this.ordenAlcanzado.put(sp.getUUID(), 0L);
            sp.getInventory().setItem(0, vara.copy());
            sp.inventoryMenu.broadcastChanges();
        }
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§l¡TOMA LA COLINA!", 2, 24, 6);
    }

    private ItemStack crearVaraRey(MinecraftServer server) {
        HolderLookup.RegistryLookup<Enchantment> enchReg = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack stick = new ItemStack(Items.STICK, 1);
        stick.set(DataComponents.CUSTOM_NAME, Component.literal("§6§lVara del Rey"));
        stick.enchant(enchReg.getOrThrow(Enchantments.KNOCKBACK), 2);
        return stick;
    }

    @Override
    public void alGolpearParticipante(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer atacante, ServerPlayer victima) {
        UUID vicId = victima.getUUID();
        if (this.cooldownReaparicion.containsKey(vicId) || this.cooldownReaparicion.containsKey(atacante.getUUID())) {
            return;
        }
        if (this.inmunidadEmpuje.getOrDefault(vicId, 0) > 0 || this.cooldownGolpe.getOrDefault(vicId, 0) > 0) {
            return;
        }

        this.cooldownGolpe.put(vicId, 10);
        double dx = victima.getX() - atacante.getX();
        double dz = victima.getZ() - atacante.getZ();
        double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
        victima.setDeltaMovement(victima.getDeltaMovement().add((dx / len) * 1.15D, 0.42D, (dz / len) * 1.15D));
        victima.needsSync = true;

        level.playSound(null, victima.getX(), victima.getY() + 1.0D, victima.getZ(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.9F, 1.0F);
        level.sendParticles(ParticleTypes.CRIT, victima.getX(), victima.getY() + 1.0D, victima.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.08D);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, victima.getX(), victima.getY() + 1.0D, victima.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        decrementarMapa(this.inmunidadEmpuje);
        decrementarMapa(this.cooldownGolpe);

        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        if (this.tiempoRestante % 8 == 0) {
            for (int sx : new int[] { -2, 2 }) {
                for (int sz : new int[] { -2, 2 }) {
                    level.sendParticles(ParticleTypes.END_ROD, ox + 0.5D + sx, oy + 1.2D, oz + 0.5D + sz, 1, 0.05D, 0.3D, 0.05D, 0.01D);
                }
            }
        }

        Iterator<Map.Entry<UUID, Integer>> respIt = this.cooldownReaparicion.entrySet().iterator();
        while (respIt.hasNext()) {
            Map.Entry<UUID, Integer> entry = respIt.next();
            UUID uuid = entry.getKey();
            int rem = entry.getValue() - 1;
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null || sp.hasDisconnected()) {
                respIt.remove();
                continue;
            }
            if (rem <= 0) {
                respIt.remove();
                double ang = this.random.nextDouble() * Math.PI * 2.0D;
                double sx = ox + 0.5D + Math.cos(ang) * 8.0D;
                double sz = oz + 0.5D + Math.sin(ang) * 8.0D;
                float yaw = (float) Math.toDegrees(Math.atan2(oz + 0.5D - sz, ox + 0.5D - sx)) - 90.0F;
                sp.setGameMode(GameType.ADVENTURE);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, sx, oy + 1.0D, sz, Set.of(), yaw, 0.0F, true);
                this.inmunidadEmpuje.put(uuid, 15);
                sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.35F);
                MomentoLugoServerManager.enviarTitulo(sp, "", "§a§l¡DE VUELTA!", 1, 16, 4);
            } else {
                entry.setValue(rem);
                sp.setDeltaMovement(Vec3.ZERO);
            }
        }

        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            if (!this.cooldownReaparicion.containsKey(uuid)) {
                asegurarVaraUnica(server, sp);
                if (sp.getY() < oy - 8.0D) {
                this.cooldownReaparicion.put(uuid, 60);
                sp.setGameMode(GameType.SPECTATOR);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, ox + 0.5D, oy + 10.0D, oz + 0.5D, Set.of(), sp.getYRot(), 35.0F, true);
                sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.9F);
                MomentoLugoServerManager.enviarTitulo(sp, "§c§l¡CAÍSTE!", "§7Reapareciendo en 3s...", 1, 36, 6);
            }
            }
        }

        List<ServerPlayer> enColina = new ArrayList<>();
        for (ServerPlayer sp : vivos) {
            if (this.cooldownReaparicion.containsKey(sp.getUUID())) {
                continue;
            }
            if (Math.abs(sp.getX() - (ox + 0.5D)) <= 2.65D
                    && Math.abs(sp.getZ() - (oz + 0.5D)) <= 2.65D
                    && sp.getY() >= oy
                    && sp.getY() <= oy + 4.0D) {
                enColina.add(sp);
            }
        }

        int estadoBorde = enColina.isEmpty() ? 0 : (enColina.size() == 1 ? 1 : 2);
        actualizarBordeColina(level, origen, estadoBorde);

        this.tickPuntuacion++;
        if (this.tickPuntuacion >= 20) {
            this.tickPuntuacion = 0;
            for (ServerPlayer sp : enColina) {
                UUID uuid = sp.getUUID();
                int nuevos = this.puntosJugador.getOrDefault(uuid, 0) + 1;
                this.puntosJugador.put(uuid, nuevos);
                this.ordenAlcanzado.put(uuid, ++this.secuenciaEmpate);
                float pitch = enColina.size() == 1 ? Math.min(1.8F, 0.85F + nuevos * 0.03F) : 0.75F;
                sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, pitch);
                if (nuevos >= PUNTOS_VICTORIA) {
                    finalizarPorPuntos(server);
                    return;
                }
            }
            if (this.golDeOro) {
                int maxActual = 0;
                int cantMax = 0;
                for (int pts : this.puntosJugador.values()) {
                    if (pts > maxActual) {
                        maxActual = pts;
                        cantMax = 1;
                    } else if (pts == maxActual && pts > 0) {
                        cantMax++;
                    }
                }
                if (maxActual > 0 && cantMax == 1) {
                    finalizarPorPuntos(server);
                    return;
                }
            }
        }

        if (!this.golDeOro) {
            this.tiempoRestante--;
            if (this.tiempoRestante <= 0) {
                int maxPts = 0;
                for (int pts : this.puntosJugador.values()) {
                    if (pts > maxPts) {
                        maxPts = pts;
                    }
                }
                if (maxPts <= 0) {
                    MomentoLugoServerManager.finalizarSinGanadores(server);
                    return;
                }
                this.empatadosPunta.clear();
                for (Map.Entry<UUID, Integer> entry : this.puntosJugador.entrySet()) {
                    if (entry.getValue() == maxPts) {
                        this.empatadosPunta.add(entry.getKey());
                    }
                }
                if (this.empatadosPunta.size() >= 2) {
                    this.golDeOro = true;
                    MomentoLugoServerManager.enviarTituloGlobal(server, "§6§l¡GOL DE ORO!", "§eEl próximo punto en la colina gana", 2, 40, 8);
                    MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.85F, 1.1F);
                    MomentoLugoServerManager.broadcast(server, "§6§l[Momento Lugo] ¡EMPATE EN LA PUNTA! §eEntrando en Gol de Oro — el próximo punto en la colina define al ganador.");
                } else {
                    finalizarPorPuntos(server);
                    return;
                }
            }
        }

        ServerPlayer lider = null;
        int liderPts = -1;
        for (ServerPlayer sp : vivos) {
            int pts = this.puntosJugador.getOrDefault(sp.getUUID(), 0);
            if (pts > liderPts) {
                liderPts = pts;
                lider = sp;
            }
        }
        String nombreLider = lider != null ? lider.getScoreboardName() : "-";
        int remSeg = Math.max(0, (this.tiempoRestante + 19) / 20);
        String clock = this.golDeOro ? "§6§l¡GOL DE ORO!" : ("§7Tiempo: " + String.format("%02d:%02d", remSeg / 60, remSeg % 60));

        for (ServerPlayer sp : vivos) {
            int misPts = this.puntosJugador.getOrDefault(sp.getUUID(), 0);
            sp.sendOverlayMessage(Component.literal("§6Rey de la Colina §8| §eTus Puntos: §f" + misPts + "/" + PUNTOS_VICTORIA
                    + " §8| §aLíder: §f" + nombreLider + " (" + Math.max(0, liderPts) + ") §8| " + clock));
        }
    }

    private void asegurarVaraUnica(MinecraftServer server, ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        boolean encontrada = false;
        boolean changed = false;
        for (int s = 0; s < 36; s++) {
            if (inv.getItem(s).is(Items.STICK)) {
                if (!encontrada) {
                    encontrada = true;
                } else {
                    inv.setItem(s, ItemStack.EMPTY);
                    changed = true;
                }
            }
        }
        if (sp.getOffhandItem().is(Items.STICK)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu.getCarried().is(Items.STICK)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.containerMenu.setCarried(ItemStack.EMPTY);
                changed = true;
            }
        }
        if (!encontrada) {
            inv.setItem(0, crearVaraRey(server));
            changed = true;
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
            if (sp.containerMenu != sp.inventoryMenu) {
                sp.containerMenu.sendAllDataToRemote();
            }
        }
    }

    private void decrementarMapa(Map<UUID, Integer> mapa) {
        mapa.entrySet().removeIf(e -> {
            int rem = e.getValue() - 1;
            if (rem <= 0) {
                return true;
            }
            e.setValue(rem);
            return false;
        });
    }

    private void finalizarPorPuntos(MinecraftServer server) {
        List<UUID> conPuntos = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : this.puntosJugador.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                conPuntos.add(entry.getKey());
            }
        }
        conPuntos.sort((a, b) -> {
            int pa = this.puntosJugador.getOrDefault(a, 0);
            int pb = this.puntosJugador.getOrDefault(b, 0);
            if (pb != pa) {
                return Integer.compare(pb, pa);
            }
            return Long.compare(this.ordenAlcanzado.getOrDefault(a, Long.MAX_VALUE), this.ordenAlcanzado.getOrDefault(b, Long.MAX_VALUE));
        });

        if (conPuntos.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
        } else {
            MomentoLugoServerManager.finalizarConGanadores(server, conPuntos, false);
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player != null) {
            this.cooldownReaparicion.remove(player.getUUID());
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastChanges();
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.cooldownReaparicion.clear();
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
        }
    }
}
