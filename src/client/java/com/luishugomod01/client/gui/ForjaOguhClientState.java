package com.luishugomod01.client.gui;

import com.luishugomod01.network.ForjaOguhSyncPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;

public final class ForjaOguhClientState {

    private static boolean active = false;
    private static String currentItemId = "";
    private static ItemStack cachedStack = ItemStack.EMPTY;

    private ForjaOguhClientState() {
    }

    public static void actualizar(ForjaOguhSyncPayload payload) {
        if (payload == null || !payload.active() || payload.itemId() == null || payload.itemId().isBlank()) {
            reset();
            return;
        }
        String itemId = payload.itemId().trim();
        if (!itemId.equals(currentItemId) || cachedStack.isEmpty()) {
            currentItemId = itemId;
            Identifier id = Identifier.tryParse(itemId);
            if (id != null) {
                Optional<Item> opt = BuiltInRegistries.ITEM.getOptional(id);
                if (opt.isPresent() && opt.get() != Items.AIR) {
                    cachedStack = new ItemStack(opt.get());
                } else {
                    cachedStack = ItemStack.EMPTY;
                }
            } else {
                cachedStack = ItemStack.EMPTY;
            }
        }
        active = !cachedStack.isEmpty();
    }

    public static boolean hasItem() {
        return active && !cachedStack.isEmpty();
    }

    public static ItemStack getItemStack() {
        return cachedStack;
    }

    public static void reset() {
        active = false;
        currentItemId = "";
        cachedStack = ItemStack.EMPTY;
    }
}
