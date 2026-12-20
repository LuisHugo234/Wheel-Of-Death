package com.luishugomod01.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.mixin.ServerPlayerGameModeAccessor;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class MomentoLugoSavedData {

    private static final EquipmentSlot[] SLOTS_EQUIPO = new EquipmentSlot[] {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.OFFHAND
    };

    public static final class PlayerLugoSnapshot {
        public String dimensionId;
        public double x;
        public double y;
        public double z;
        public float yRot;
        public float xRot;
        public int gameModeId;
        public int previousGameModeId = -1;
        public float health;
        public int foodLevel;
        public float saturation;
        public int xpLevel;
        public float xpProgress;
        public int totalXp;
        public final List<CompoundTag> efectosNbt = new ArrayList<>();
        public final Map<Integer, CompoundTag> inventarioNbt = new HashMap<>();
        public final Map<String, CompoundTag> equipoNbt = new HashMap<>();
        public final Map<Integer, ItemStack> inventarioMemoria = new HashMap<>();
        public final Map<EquipmentSlot, ItemStack> equipoMemoria = new EnumMap<>(EquipmentSlot.class);
        public boolean tieneMemoria = false;

        public static PlayerLugoSnapshot capturar(ServerPlayer sp, MinecraftServer server) {
            PlayerLugoSnapshot snap = new PlayerLugoSnapshot();
            snap.dimensionId = sp.level().dimension().identifier().toString();
            snap.x = sp.getX();
            snap.y = sp.getY();
            snap.z = sp.getZ();
            snap.yRot = sp.getYRot();
            snap.xRot = sp.getXRot();
            snap.gameModeId = sp.gameMode.getGameModeForPlayer().getId();
            GameType prevGm = sp.gameMode.getPreviousGameModeForPlayer();
            snap.previousGameModeId = prevGm != null ? prevGm.getId() : -1;
            snap.health = Math.max(1.0F, sp.getHealth());
            snap.foodLevel = sp.getFoodData().getFoodLevel();
            snap.saturation = sp.getFoodData().getSaturationLevel();
            snap.xpLevel = sp.experienceLevel;
            snap.xpProgress = sp.experienceProgress;
            snap.totalXp = sp.totalExperience;
            snap.tieneMemoria = true;

            DynamicOps<Tag> ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            for (MobEffectInstance eff : sp.getActiveEffects()) {
                try {
                    MobEffectInstance.CODEC.encodeStart(ops, eff).result().ifPresent(tag -> {
                        if (tag instanceof CompoundTag ct) {
                            snap.efectosNbt.add(ct);
                        }
                    });
                } catch (Exception ignored) {
                }
            }

            Inventory inv = sp.getInventory();
            int limit = Math.min(36, inv.getContainerSize());
            for (int i = 0; i < limit; i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty()) {
                    snap.inventarioMemoria.put(i, stack.copy());
                    final int slot = i;
                    try {
                        ItemStack.CODEC.encodeStart(ops, stack).result().ifPresent(tag -> {
                            if (tag instanceof CompoundTag ct) {
                                snap.inventarioNbt.put(slot, ct);
                            }
                        });
                    } catch (Exception ignored) {
                    }
                }
            }

            for (EquipmentSlot eqSlot : SLOTS_EQUIPO) {
                ItemStack eq = sp.getItemBySlot(eqSlot);
                if (!eq.isEmpty()) {
                    snap.equipoMemoria.put(eqSlot, eq.copy());
                    try {
                        ItemStack.CODEC.encodeStart(ops, eq).result().ifPresent(tag -> {
                            if (tag instanceof CompoundTag ct) {
                                snap.equipoNbt.put(eqSlot.getName(), ct);
                            }
                        });
                    } catch (Exception ignored) {
                    }
                }
            }
            return snap;
        }

        public void restaurar(ServerPlayer sp, MinecraftServer server) {
            Identifier dimId = Identifier.tryParse(this.dimensionId);
            ServerLevel dest = dimId != null
                    ? server.getLevel(ResourceKey.create(Registries.DIMENSION, dimId))
                    : null;
            if (dest == null) {
                dest = server.overworld();
            }

            sp.setCamera(sp);
            sp.stopRiding();
            sp.clearFire();
            sp.setTicksFrozen(0);
            sp.setAirSupply(sp.getMaxAirSupply());
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();

            sp.teleportTo(dest, this.x, this.y, this.z, Set.of(), this.yRot, this.xRot, true);

            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.needsSync = true;

            GameType gm = GameType.byId(this.gameModeId);
            sp.setGameMode(gm);
            ((ServerPlayerGameModeAccessor) sp.gameMode).ruleta$setPreviousGameMode(
                    this.previousGameModeId >= 0 ? GameType.byId(this.previousGameModeId) : null
            );

            sp.removeAllEffects();
            DynamicOps<Tag> ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            for (CompoundTag effTag : this.efectosNbt) {
                try {
                    MobEffectInstance.CODEC.parse(ops, effTag).result().ifPresent(sp::addEffect);
                } catch (Exception ignored) {
                }
            }
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false, false));

            Inventory inv = sp.getInventory();
            inv.clearContent();
            for (EquipmentSlot eqSlot : SLOTS_EQUIPO) {
                sp.setItemSlot(eqSlot, ItemStack.EMPTY);
            }

            if (this.tieneMemoria) {
                for (Map.Entry<Integer, ItemStack> entry : this.inventarioMemoria.entrySet()) {
                    int slot = entry.getKey();
                    if (slot >= 0 && slot < 36 && entry.getValue() != null && !entry.getValue().isEmpty()) {
                        inv.setItem(slot, entry.getValue().copy());
                    }
                }
                for (Map.Entry<EquipmentSlot, ItemStack> entry : this.equipoMemoria.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                        sp.setItemSlot(entry.getKey(), entry.getValue().copy());
                    }
                }
            } else {
                for (Map.Entry<Integer, CompoundTag> entry : this.inventarioNbt.entrySet()) {
                    int slot = entry.getKey();
                    if (slot >= 0 && slot < 36) {
                        try {
                            ItemStack.CODEC.parse(ops, entry.getValue()).result().ifPresent(stack -> inv.setItem(slot, stack));
                        } catch (Exception ignored) {
                        }
                    }
                }
                for (Map.Entry<String, CompoundTag> entry : this.equipoNbt.entrySet()) {
                    EquipmentSlot targetSlot = null;
                    for (EquipmentSlot eqSlot : SLOTS_EQUIPO) {
                        if (eqSlot.getName().equals(entry.getKey())) {
                            targetSlot = eqSlot;
                            break;
                        }
                    }
                    if (targetSlot != null) {
                        final EquipmentSlot resolved = targetSlot;
                        try {
                            ItemStack.CODEC.parse(ops, entry.getValue()).result().ifPresent(stack -> sp.setItemSlot(resolved, stack));
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            sp.setHealth(Math.clamp(this.health, 1.0F, sp.getMaxHealth()));
            sp.getFoodData().setFoodLevel(this.foodLevel);
            sp.getFoodData().setSaturation(this.saturation);
            sp.experienceLevel = this.xpLevel;
            sp.experienceProgress = this.xpProgress;
            sp.totalExperience = this.totalXp;

            sp.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 4, false, false, false));
            sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false, false));

            Ruleta_Hardcore.aplicarMochilaMaldita(sp);
            inv.setChanged();
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
            sp.sendOverlayMessage(Component.empty());
            sp.connection.send(new ClientboundClearTitlesPacket(true));
        }

        public CompoundTag toNbt() {
            CompoundTag tag = new CompoundTag();
            tag.putString("Dimension", this.dimensionId != null ? this.dimensionId : Level.OVERWORLD.identifier().toString());
            tag.putDouble("X", this.x);
            tag.putDouble("Y", this.y);
            tag.putDouble("Z", this.z);
            tag.putFloat("YRot", this.yRot);
            tag.putFloat("XRot", this.xRot);
            tag.putInt("GameMode", this.gameModeId);
            tag.putInt("PrevGameMode", this.previousGameModeId);
            tag.putFloat("Health", this.health);
            tag.putInt("Food", this.foodLevel);
            tag.putFloat("Saturation", this.saturation);
            tag.putInt("XpLevel", this.xpLevel);
            tag.putFloat("XpProgress", this.xpProgress);
            tag.putInt("TotalXp", this.totalXp);

            ListTag effList = new ListTag();
            effList.addAll(this.efectosNbt);
            tag.put("Efectos", effList);

            ListTag invList = new ListTag();
            for (Map.Entry<Integer, CompoundTag> entry : this.inventarioNbt.entrySet()) {
                CompoundTag itemEntry = new CompoundTag();
                itemEntry.putInt("Slot", entry.getKey());
                itemEntry.put("Item", entry.getValue());
                invList.add(itemEntry);
            }
            tag.put("Inventario", invList);

            ListTag eqList = new ListTag();
            for (Map.Entry<String, CompoundTag> entry : this.equipoNbt.entrySet()) {
                CompoundTag itemEntry = new CompoundTag();
                itemEntry.putString("Slot", entry.getKey());
                itemEntry.put("Item", entry.getValue());
                eqList.add(itemEntry);
            }
            tag.put("Equipo", eqList);
            return tag;
        }

        public static PlayerLugoSnapshot fromNbt(CompoundTag tag) {
            PlayerLugoSnapshot snap = new PlayerLugoSnapshot();
            snap.dimensionId = tag.getStringOr("Dimension", Level.OVERWORLD.identifier().toString());
            snap.x = tag.getDoubleOr("X", 0.0D);
            snap.y = tag.getDoubleOr("Y", 80.0D);
            snap.z = tag.getDoubleOr("Z", 0.0D);
            snap.yRot = tag.getFloatOr("YRot", 0.0F);
            snap.xRot = tag.getFloatOr("XRot", 0.0F);
            snap.gameModeId = tag.getIntOr("GameMode", GameType.SURVIVAL.getId());
            snap.previousGameModeId = tag.getIntOr("PrevGameMode", -1);
            snap.health = tag.getFloatOr("Health", 20.0F);
            snap.foodLevel = tag.getIntOr("Food", 20);
            snap.saturation = tag.getFloatOr("Saturation", 5.0F);
            snap.xpLevel = tag.getIntOr("XpLevel", 0);
            snap.xpProgress = tag.getFloatOr("XpProgress", 0.0F);
            snap.totalXp = tag.getIntOr("TotalXp", 0);
            snap.tieneMemoria = false;

            ListTag effList = tag.getListOrEmpty("Efectos");
            for (int i = 0; i < effList.size(); i++) {
                effList.getCompound(i).ifPresent(snap.efectosNbt::add);
            }

            ListTag invList = tag.getListOrEmpty("Inventario");
            for (int i = 0; i < invList.size(); i++) {
                invList.getCompound(i).ifPresent(itemEntry -> {
                    int slot = itemEntry.getIntOr("Slot", -1);
                    if (slot >= 0) {
                        itemEntry.getCompound("Item").ifPresent(ct -> snap.inventarioNbt.put(slot, ct));
                    }
                });
            }

            ListTag eqList = tag.getListOrEmpty("Equipo");
            for (int i = 0; i < eqList.size(); i++) {
                eqList.getCompound(i).ifPresent(itemEntry -> {
                    String slot = itemEntry.getStringOr("Slot", "");
                    if (!slot.isEmpty()) {
                        itemEntry.getCompound("Item").ifPresent(ct -> snap.equipoNbt.put(slot, ct));
                    }
                });
            }
            return snap;
        }
    }

    private static final Map<UUID, PlayerLugoSnapshot> SNAPSHOTS = new HashMap<>();
    private static final Map<UUID, List<Integer>> PREMIOS_PENDIENTES = new HashMap<>();

    private MomentoLugoSavedData() {
    }

    private static Path obtenerRutaArchivo(MinecraftServer server) {
        Path dataDir = server.getWorldPath(LevelResource.ROOT).resolve("data");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException ignored) {
        }
        return dataDir.resolve("momento_lugo.dat");
    }

    public static void limpiarMemoria() {
        SNAPSHOTS.clear();
        PREMIOS_PENDIENTES.clear();
    }

    public static void cargar(MinecraftServer server) {
        limpiarMemoria();
        if (server == null) {
            return;
        }
        try {
            Path file = obtenerRutaArchivo(server);
            if (!Files.exists(file)) {
                return;
            }
            CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());

            CompoundTag snapsTag = root.getCompoundOrEmpty("SnapshotsJugadores");
            for (String key : snapsTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    snapsTag.getCompound(key).ifPresent(ct -> SNAPSHOTS.put(uuid, PlayerLugoSnapshot.fromNbt(ct)));
                } catch (IllegalArgumentException ignored) {
                }
            }

            CompoundTag premiosTag = root.getCompoundOrEmpty("PremiosPendientes");
            for (String key : premiosTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    premiosTag.getIntArray(key).ifPresent(arr -> {
                        if (arr.length > 0) {
                            List<Integer> lista = new ArrayList<>(arr.length);
                            for (int p : arr) {
                                if (p >= 1 && p <= 3) {
                                    lista.add(p);
                                }
                            }
                            if (!lista.isEmpty()) {
                                PREMIOS_PENDIENTES.put(uuid, lista);
                            }
                        }
                    });
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error al cargar datos de Momento Lugo", e);
        }
    }

    public static void guardar(MinecraftServer server) {
        if (server == null) {
            return;
        }
        try {
            Path file = obtenerRutaArchivo(server);
            CompoundTag root = new CompoundTag();

            CompoundTag snapsTag = new CompoundTag();
            for (Map.Entry<UUID, PlayerLugoSnapshot> entry : SNAPSHOTS.entrySet()) {
                snapsTag.put(entry.getKey().toString(), entry.getValue().toNbt());
            }
            root.put("SnapshotsJugadores", snapsTag);

            CompoundTag premiosTag = new CompoundTag();
            for (Map.Entry<UUID, List<Integer>> entry : PREMIOS_PENDIENTES.entrySet()) {
                List<Integer> list = entry.getValue();
                if (list != null && !list.isEmpty()) {
                    int[] arr = new int[list.size()];
                    for (int i = 0; i < list.size(); i++) {
                        arr[i] = list.get(i);
                    }
                    premiosTag.put(entry.getKey().toString(), new IntArrayTag(arr));
                }
            }
            root.put("PremiosPendientes", premiosTag);

            NbtIo.writeCompressed(root, file);
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error al guardar datos de Momento Lugo", e);
        }
    }

    public static void guardarSnapshot(MinecraftServer server, ServerPlayer sp) {
        if (sp == null || server == null || SNAPSHOTS.containsKey(sp.getUUID())) {
            return;
        }
        SNAPSHOTS.put(sp.getUUID(), PlayerLugoSnapshot.capturar(sp, server));
        guardar(server);
    }

    public static boolean tieneSnapshot(UUID uuid) {
        return uuid != null && SNAPSHOTS.containsKey(uuid);
    }

    public static boolean consumirYRestaurarSnapshot(MinecraftServer server, ServerPlayer sp) {
        if (sp == null || server == null) {
            return false;
        }
        PlayerLugoSnapshot snap = SNAPSHOTS.remove(sp.getUUID());
        if (snap == null) {
            return false;
        }
        snap.restaurar(sp, server);
        guardar(server);
        return true;
    }

    public static void encolarPremio(MinecraftServer server, UUID uuid, int puesto) {
        if (uuid == null || puesto < 1 || puesto > 3) {
            return;
        }
        PREMIOS_PENDIENTES.computeIfAbsent(uuid, k -> new ArrayList<>()).add(puesto);
        guardar(server);
    }

    public static boolean tienePremios(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        List<Integer> list = PREMIOS_PENDIENTES.get(uuid);
        return list != null && !list.isEmpty();
    }

    public static int cantidadPremios(UUID uuid) {
        if (uuid == null) {
            return 0;
        }
        List<Integer> list = PREMIOS_PENDIENTES.get(uuid);
        return list != null ? list.size() : 0;
    }

    public static int consumirPremio(MinecraftServer server, UUID uuid) {
        if (uuid == null) {
            return -1;
        }
        List<Integer> list = PREMIOS_PENDIENTES.get(uuid);
        if (list == null || list.isEmpty()) {
            return -1;
        }
        int puesto = list.removeFirst();
        if (list.isEmpty()) {
            PREMIOS_PENDIENTES.remove(uuid);
        }
        guardar(server);
        return puesto;
    }
}
