package com.luishugomod01.mixin;

import com.luishugomod01.oguh.forja.ForjaOguhManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {

    @Shadow
    @Final
    private Player player;

    @Shadow
    private int removeCount;

    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void ruleta$onForjaOguhCrafted(ItemStack stack, CallbackInfo ci) {
        if (this.removeCount > 0 && !stack.isEmpty() && this.player instanceof ServerPlayer serverPlayer) {
            ForjaOguhManager.onItemCrafted(serverPlayer, stack);
        }
    }
}
