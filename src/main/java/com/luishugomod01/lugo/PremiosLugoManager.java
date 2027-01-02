package com.luishugomod01.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;

public final class PremiosLugoManager {

    private record LotePremio(String nombre, List<ItemStack> items) {
    }

    private PremiosLugoManager() {
    }

    public static int reclamarPremio(ServerPlayer player, MinecraftServer server) {
        if (player == null || server == null) {
            return 0;
        }
        if (MomentoLugoServerManager.estaEnMomentoLugo(player.getUUID())
                || player.level().dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)
                || MomentoLugoSavedData.tieneSnapshot(player.getUUID())) {
            player.sendSystemMessage(Component.literal("§e[Momento Lugo] Espera a regresar a tu mundo normal para reclamar tu premio."));
            return 0;
        }
        if (!MomentoLugoSavedData.tienePremios(player.getUUID())) {
            player.sendSystemMessage(Component.literal("§7No tienes recompensas del Momento Lugo pendientes."));
            return 0;
        }
        int freeSlot = buscarSlotLibreSinCadena(player.getInventory());
        if (freeSlot < 0) {
            player.sendSystemMessage(Component.literal("§c[Momento Lugo] Necesitas al menos 1 espacio libre en tu inventario para reclamar tu Caja de Shulker."));
            return 0;
        }

        int puesto = MomentoLugoSavedData.consumirPremio(server, player.getUUID());
        if (puesto < 1 || puesto > 3) {
            player.sendSystemMessage(Component.literal("§7No tienes recompensas del Momento Lugo pendientes."));
            return 0;
        }

        return entregarShulkerPorPuesto(player, server, puesto, freeSlot, false);
    }

    public static int probarPremio(ServerPlayer player, MinecraftServer server, int puesto) {
        if (player == null || server == null || puesto < 1 || puesto > 3) {
            return 0;
        }
        int freeSlot = buscarSlotLibreSinCadena(player.getInventory());
        if (freeSlot < 0) {
            player.sendSystemMessage(Component.literal("§c[Momento Lugo] Necesitas al menos 1 espacio libre en tu inventario para recibir la Shulker de prueba."));
            return 0;
        }
        return entregarShulkerPorPuesto(player, server, puesto, freeSlot, true);
    }

    private static int entregarShulkerPorPuesto(ServerPlayer player, MinecraftServer server, int puesto, int freeSlot, boolean esPrueba) {
        HolderLookup.RegistryLookup<Enchantment> enchReg = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        RandomSource rng = player.getRandom();
        LotePremio lote = sortearLote(puesto, enchReg, rng);

        Item shulkerItem;
        String nombreShulker;
        if (puesto == 1) {
            shulkerItem = Items.DYED_SHULKER_BOX.yellow();
            nombreShulker = "§61.er Lugar - " + player.getScoreboardName();
        } else if (puesto == 2) {
            shulkerItem = Items.DYED_SHULKER_BOX.lightGray();
            nombreShulker = "§82.º Lugar - " + player.getScoreboardName();
        } else {
            shulkerItem = Items.DYED_SHULKER_BOX.orange();
            nombreShulker = "§c3.er Lugar - " + player.getScoreboardName();
        }

        ItemStack shulker = new ItemStack(shulkerItem, 1);
        shulker.set(DataComponents.CUSTOM_NAME, Component.literal(nombreShulker));
        shulker.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("§7Momento Lugo"),
                Component.literal("§eLote: §f" + lote.nombre())
        )));
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(lote.items()));

        player.getInventory().setItem(freeSlot, shulker);
        player.inventoryMenu.broadcastChanges();

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9F, 1.05F);
        if (player.level() instanceof ServerLevel sLvl) {
            sLvl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.45D, 0.55D, 0.45D, 0.12D);
            sLvl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.1D, player.getZ(), 12, 0.35D, 0.45D, 0.35D, 0.04D);
        }

        String etiquetaPuesto = puesto == 1 ? "§6§l1.er Lugar" : (puesto == 2 ? "§f§l2.º Lugar" : "§c§l3.er Lugar");
        if (esPrueba) {
            player.sendSystemMessage(Component.literal("§6§l[Momento Lugo — Prueba] §aShulker de " + etiquetaPuesto + " §a— §e" + lote.nombre()));
        } else {
            int restantes = MomentoLugoSavedData.cantidadPremios(player.getUUID());
            String extra = restantes > 0 ? " §7(Te quedan §e" + restantes + " §7en buzón — §a/ruleta reclamar§7)" : "";
            player.sendSystemMessage(Component.literal("§6§l[Momento Lugo] §a¡Recibiste tu Shulker de " + etiquetaPuesto + " §a— §e" + lote.nombre() + "§a!" + extra));
        }
        return 1;
    }

    private static int buscarSlotLibreSinCadena(Inventory inv) {
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getItem(i);
            if (st.isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private static LotePremio sortearLote(int puesto, HolderLookup.RegistryLookup<Enchantment> enchReg, RandomSource rng) {
        if (puesto == 1) {
            int idx = rng.nextInt(15);
            return construirPrimerLugar(idx, enchReg);
        }
        if (puesto == 2) {
            int idx = rng.nextInt(14);
            return construirSegundoLugar(idx, enchReg);
        }
        int idx = rng.nextInt(14);
        return construirTercerLugar(idx, enchReg);
    }

    private static LotePremio construirPrimerLugar(int idx, HolderLookup.RegistryLookup<Enchantment> ench) {
        List<ItemStack> items = new ArrayList<>();
        switch (idx) {
            case 0 -> {
                items.add(new ItemStack(Ruleta_Hardcore.CORAZON_ROJO, 1));
                items.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 6));
                return new LotePremio("Latido Extra", items);
            }
            case 1 -> {
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 4));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 4));
                return new LotePremio("Trío Inmortal", items);
            }
            case 2 -> {
                items.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 16));
                items.add(new ItemStack(Items.GOLDEN_CARROT, 32));
                return new LotePremio("Bendición Dorada", items);
            }
            case 3 -> {
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
                items.add(pocion(Items.POTION, Potions.STRONG_TURTLE_MASTER));
                items.add(pocion(Items.POTION, Potions.STRONG_TURTLE_MASTER));
                return new LotePremio("Doble Seguro", items);
            }
            case 4 -> {
                items.add(new ItemStack(Items.NETHERITE_INGOT, 2));
                items.add(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 2));
                items.add(new ItemStack(Items.DIAMOND, 12));
                return new LotePremio("Forja de Netherite", items);
            }
            case 5 -> {
                ItemStack elytra = new ItemStack(Items.ELYTRA, 1);
                elytra.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                elytra.enchant(ench.getOrThrow(Enchantments.MENDING), 1);
                items.add(elytra);
                items.add(cohetes(64, 3));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                return new LotePremio("Alas del Cielo", items);
            }
            case 6 -> {
                items.add(new ItemStack(Items.HEAVY_CORE, 1));
                items.add(new ItemStack(Items.BREEZE_ROD, 8));
                items.add(libro(ench, Enchantments.DENSITY, 4));
                items.add(libro(ench, Enchantments.UNBREAKING, 3));
                return new LotePremio("Reliquia de la Maza", items);
            }
            case 7 -> {
                items.add(new ItemStack(Items.BEACON, 1));
                items.add(new ItemStack(Items.IRON_BLOCK, 20));
                items.add(new ItemStack(Items.GOLD_BLOCK, 4));
                return new LotePremio("Corazón de Faro", items);
            }
            case 8 -> {
                items.add(libro(ench, Enchantments.PROTECTION, 4));
                items.add(libro(ench, Enchantments.PROTECTION, 4));
                items.add(libro(ench, Enchantments.MENDING, 1));
                items.add(libro(ench, Enchantments.UNBREAKING, 3));
                items.add(libro(ench, Enchantments.FEATHER_FALLING, 4));
                return new LotePremio("Grimorio Defensivo", items);
            }
            case 9 -> {
                items.add(libro(ench, Enchantments.SHARPNESS, 5));
                items.add(libro(ench, Enchantments.LOOTING, 3));
                items.add(libro(ench, Enchantments.MENDING, 1));
                items.add(libro(ench, Enchantments.FIRE_ASPECT, 2));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                return new LotePremio("Grimorio de Guerra", items);
            }
            case 10 -> {
                items.add(libro(ench, Enchantments.EFFICIENCY, 5));
                items.add(libro(ench, Enchantments.FORTUNE, 3));
                items.add(libro(ench, Enchantments.SILK_TOUCH, 1));
                items.add(libro(ench, Enchantments.MENDING, 1));
                items.add(new ItemStack(Items.DIAMOND_BLOCK, 2));
                return new LotePremio("Grimorio Minero", items);
            }
            case 11 -> {
                ItemStack trident = new ItemStack(Items.TRIDENT, 1);
                trident.enchant(ench.getOrThrow(Enchantments.LOYALTY), 3);
                trident.enchant(ench.getOrThrow(Enchantments.CHANNELING), 1);
                trident.enchant(ench.getOrThrow(Enchantments.IMPALING), 5);
                trident.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                trident.enchant(ench.getOrThrow(Enchantments.MENDING), 1);
                items.add(trident);
                return new LotePremio("Tridente de Tormenta", items);
            }
            case 12 -> {
                items.add(new ItemStack(Ruleta_Hardcore.CORAZON_DORADO, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 4));
                return new LotePremio("Ritual de Resurrección", items);
            }
            case 13 -> {
                items.add(new ItemStack(Items.DIAMOND_BLOCK, 6));
                items.add(new ItemStack(Items.GOLD_BLOCK, 4));
                items.add(new ItemStack(Items.NETHERITE_INGOT, 1));
                items.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 64));
                return new LotePremio("Bóveda Real", items);
            }
            default -> {
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 6));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.POTION, Potions.LONG_FIRE_RESISTANCE));
                items.add(pocion(Items.POTION, Potions.LONG_FIRE_RESISTANCE));
                return new LotePremio("Botiquín de Emergencia", items);
            }
        }
    }

    private static LotePremio construirSegundoLugar(int idx, HolderLookup.RegistryLookup<Enchantment> ench) {
        List<ItemStack> items = new ArrayList<>();
        switch (idx) {
            case 0 -> {
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 8));
                return new LotePremio("Salvavidas", items);
            }
            case 1 -> {
                items.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 8));
                items.add(new ItemStack(Items.GOLDEN_CARROT, 32));
                return new LotePremio("Fruta Encantada", items);
            }
            case 2 -> {
                items.add(new ItemStack(Items.NETHERITE_INGOT, 1));
                items.add(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1));
                items.add(new ItemStack(Items.DIAMOND, 4));
                return new LotePremio("Chatarra Ancestral", items);
            }
            case 3 -> {
                items.add(libro(ench, Enchantments.MENDING, 1));
                items.add(libro(ench, Enchantments.MENDING, 1));
                items.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 48));
                items.add(new ItemStack(Items.LAPIS_LAZULI, 16));
                return new LotePremio("Reparación y Magia", items);
            }
            case 4 -> {
                items.add(new ItemStack(Ruleta_Hardcore.CRISTAL_ENERGIA, 1));
                items.add(new ItemStack(Ruleta_Hardcore.NUCLEO_SLIME, 1));
                items.add(new ItemStack(Ruleta_Hardcore.COLMILLO_HOGLIN, 1));
                items.add(new ItemStack(Ruleta_Hardcore.ESENCIA_ENDERMITE, 1));
                return new LotePremio("Esencia de la Ruleta", items);
            }
            case 5 -> {
                items.add(libro(ench, Enchantments.PROTECTION, 4));
                items.add(libro(ench, Enchantments.PROTECTION, 4));
                items.add(libro(ench, Enchantments.FEATHER_FALLING, 4));
                items.add(new ItemStack(Items.DIAMOND, 12));
                return new LotePremio("Escudo Encantado", items);
            }
            case 6 -> {
                items.add(libro(ench, Enchantments.EFFICIENCY, 5));
                items.add(libro(ench, Enchantments.FORTUNE, 3));
                items.add(libro(ench, Enchantments.UNBREAKING, 3));
                items.add(new ItemStack(Items.DIAMOND, 10));
                return new LotePremio("Riqueza Minera", items);
            }
            case 7 -> {
                items.add(libro(ench, Enchantments.SHARPNESS, 5));
                items.add(libro(ench, Enchantments.UNBREAKING, 3));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                return new LotePremio("Filo y Respaldo", items);
            }
            case 8 -> {
                ItemStack bow = new ItemStack(Items.BOW, 1);
                bow.enchant(ench.getOrThrow(Enchantments.POWER), 5);
                bow.enchant(ench.getOrThrow(Enchantments.INFINITY), 1);
                bow.enchant(ench.getOrThrow(Enchantments.FLAME), 1);
                bow.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                items.add(bow);
                items.add(new ItemStack(Items.ARROW, 16));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                return new LotePremio("Arco del Vigía", items);
            }
            case 9 -> {
                items.add(new ItemStack(Items.DIAMOND_BLOCK, 3));
                items.add(new ItemStack(Items.GOLD_BLOCK, 3));
                items.add(new ItemStack(Items.EMERALD, 16));
                return new LotePremio("Cofre de Diamantes", items);
            }
            case 10 -> {
                items.add(new ItemStack(Items.GOLDEN_APPLE, 8));
                items.add(pocion(Items.POTION, Potions.STRONG_STRENGTH));
                items.add(pocion(Items.POTION, Potions.STRONG_STRENGTH));
                items.add(pocion(Items.POTION, Potions.STRONG_SWIFTNESS));
                items.add(pocion(Items.POTION, Potions.STRONG_SWIFTNESS));
                items.add(pocion(Items.POTION, Potions.STRONG_REGENERATION));
                items.add(pocion(Items.POTION, Potions.STRONG_REGENERATION));
                items.add(pocion(Items.POTION, Potions.TURTLE_MASTER));
                items.add(pocion(Items.POTION, Potions.TURTLE_MASTER));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 4));
                return new LotePremio("Alquimia de Combate", items);
            }
            case 11 -> {
                items.add(new ItemStack(Ruleta_Hardcore.CRISTAL_ENERGIA, 1));
                items.add(new ItemStack(Items.RECOVERY_COMPASS, 1));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 4));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 8));
                return new LotePremio("Explorador Profundo", items);
            }
            case 12 -> {
                ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE, 1);
                pickaxe.enchant(ench.getOrThrow(Enchantments.EFFICIENCY), 5);
                pickaxe.enchant(ench.getOrThrow(Enchantments.SILK_TOUCH), 1);
                pickaxe.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                items.add(pickaxe);
                items.add(new ItemStack(Items.ANVIL, 1));
                items.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 16));
                return new LotePremio("Taller del Herrero", items);
            }
            default -> {
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 8));
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 6));
                items.add(pocion(Items.POTION, Potions.LONG_NIGHT_VISION));
                items.add(pocion(Items.POTION, Potions.LONG_NIGHT_VISION));
                return new LotePremio("Mente Blindada", items);
            }
        }
    }

    private static LotePremio construirTercerLugar(int idx, HolderLookup.RegistryLookup<Enchantment> ench) {
        List<ItemStack> items = new ArrayList<>();
        switch (idx) {
            case 0 -> {
                items.add(new ItemStack(Items.GOLDEN_APPLE, 10));
                items.add(new ItemStack(Items.GOLDEN_CARROT, 32));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 2));
                return new LotePremio("Reserva Dorada", items);
            }
            case 1 -> {
                items.add(new ItemStack(Items.DIAMOND, 18));
                items.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 32));
                items.add(new ItemStack(Items.EMERALD, 16));
                return new LotePremio("Bolsa de Gemas", items);
            }
            case 2 -> {
                items.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 4));
                return new LotePremio("Golpe de Suerte", items);
            }
            case 3 -> {
                items.add(libro(ench, Enchantments.EFFICIENCY, 5));
                items.add(libro(ench, Enchantments.UNBREAKING, 3));
                items.add(new ItemStack(Items.DIAMOND, 6));
                return new LotePremio("Herramienta Eficiente", items);
            }
            case 4 -> {
                items.add(libro(ench, Enchantments.PROTECTION, 4));
                items.add(libro(ench, Enchantments.FEATHER_FALLING, 4));
                items.add(libro(ench, Enchantments.DEPTH_STRIDER, 3));
                return new LotePremio("Botas Seguras", items);
            }
            case 5 -> {
                items.add(new ItemStack(Items.NETHERITE_SCRAP, 3));
                items.add(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1));
                items.add(pocion(Items.POTION, Potions.LONG_FIRE_RESISTANCE));
                items.add(pocion(Items.POTION, Potions.LONG_FIRE_RESISTANCE));
                return new LotePremio("Expedición Nether", items);
            }
            case 6 -> {
                items.add(new ItemStack(Items.ENDER_PEARL, 16));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                items.add(pocion(Items.POTION, Potions.LONG_SLOW_FALLING));
                items.add(cohetes(48, 3));
                return new LotePremio("Escape Aéreo", items);
            }
            case 7 -> {
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.SPLASH_POTION, Potions.STRONG_HEALING));
                items.add(pocion(Items.POTION, Potions.STRONG_REGENERATION));
                items.add(pocion(Items.POTION, Potions.STRONG_REGENERATION));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 6));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 3));
                return new LotePremio("Primeros Auxilios", items);
            }
            case 8 -> {
                items.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 64));
                items.add(new ItemStack(Items.LAPIS_LAZULI, 32));
                items.add(libro(ench, Enchantments.MENDING, 1));
                return new LotePremio("Fuente de XP", items);
            }
            case 9 -> {
                items.add(libro(ench, Enchantments.SILK_TOUCH, 1));
                items.add(libro(ench, Enchantments.FORTUNE, 3));
                items.add(new ItemStack(Items.DIAMOND, 8));
                return new LotePremio("Toque Preciso", items);
            }
            case 10 -> {
                items.add(new ItemStack(Items.GOLD_BLOCK, 4));
                items.add(new ItemStack(Items.IRON_BLOCK, 4));
                items.add(new ItemStack(Items.EMERALD, 32));
                return new LotePremio("Lingotes y Comercio", items);
            }
            case 11 -> {
                ItemStack crossbow = new ItemStack(Items.CROSSBOW, 1);
                crossbow.enchant(ench.getOrThrow(Enchantments.MULTISHOT), 1);
                crossbow.enchant(ench.getOrThrow(Enchantments.QUICK_CHARGE), 3);
                crossbow.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                items.add(crossbow);
                items.add(new ItemStack(Items.ARROW, 32));
                items.add(new ItemStack(Items.GOLDEN_APPLE, 6));
                return new LotePremio("Tirador Rápido", items);
            }
            case 12 -> {
                items.add(new ItemStack(Items.ENDER_CHEST, 1));
                items.add(new ItemStack(Items.CHORUS_FRUIT, 16));
                items.add(new ItemStack(Items.ENDER_PEARL, 16));
                items.add(new ItemStack(Ruleta_Hardcore.CRISTAL_ENERGIA, 1));
                return new LotePremio("Kit del End", items);
            }
            default -> {
                ItemStack shield = new ItemStack(Items.SHIELD, 1);
                shield.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 3);
                shield.enchant(ench.getOrThrow(Enchantments.MENDING), 1);
                items.add(shield);
                items.add(new ItemStack(Items.GOLDEN_APPLE, 8));
                items.add(new ItemStack(Items.COOKED_BEEF, 32));
                items.add(new ItemStack(Ruleta_Hardcore.PASTILLA_CORDURA, 3));
                return new LotePremio("Ración de Batalla", items);
            }
        }
    }

    private static ItemStack libro(HolderLookup.RegistryLookup<Enchantment> enchReg, ResourceKey<Enchantment> key, int level) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK, 1);
        ItemEnchantments.Mutable mut = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        mut.set(enchReg.getOrThrow(key), level);
        book.set(DataComponents.STORED_ENCHANTMENTS, mut.toImmutable());
        return book;
    }

    private static ItemStack pocion(Item potionItem, Holder<Potion> potion) {
        return PotionContents.createItemStack(potionItem, potion);
    }

    private static ItemStack cohetes(int count, int flightDuration) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET, count);
        stack.set(DataComponents.FIREWORKS, new Fireworks(flightDuration, List.of()));
        return stack;
    }
}
