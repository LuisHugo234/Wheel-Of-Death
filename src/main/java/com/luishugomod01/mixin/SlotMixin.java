package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearRecogerCadenaVacio(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (this.getItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearColocarEnCadenaVacio(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(Ruleta_Hardcore.CADENA_VACIO) || this.getItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
            cir.setReturnValue(false);
        }
    }
}
