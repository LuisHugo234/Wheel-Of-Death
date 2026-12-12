package com.luishugomod01.mixin;

import com.luishugomod01.lugo.MomentoLugoServerManager;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearAccionesItemsLugo(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (this.player == null || !MomentoLugoServerManager.estaEnMomentoLugo(this.player.getUUID())) {
            return;
        }
        ServerboundPlayerActionPacket.Action action = packet.getAction();
        if (action == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || action == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) {
            this.player.inventoryMenu.broadcastChanges();
            this.player.inventoryMenu.sendAllDataToRemote();
            ci.cancel();
            return;
        }
        if (action == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            ItemStack main = this.player.getMainHandItem();
            ItemStack off = this.player.getOffhandItem();
            if (esHerramientaFijaLugo(main) || esHerramientaFijaLugo(off)) {
                this.player.inventoryMenu.broadcastChanges();
                this.player.inventoryMenu.sendAllDataToRemote();
                ci.cancel();
            }
        }
    }

    private static boolean esHerramientaFijaLugo(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && (stack.is(Items.DIAMOND_SHOVEL) || stack.is(Items.STICK) || stack.is(Items.TNT));
    }
}
