package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

    @Shadow
    public abstract Slot getSlot(int slotId);

    @Shadow
    public abstract ItemStack getCarried();

    @Shadow
    public abstract void broadcastChanges();

    @Shadow
    public net.minecraft.core.NonNullList<Slot> slots;

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearCadenaVacioClick(int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
        if (this.getCarried().is(Ruleta_Hardcore.CADENA_VACIO)) {
            this.broadcastChanges();
            ci.cancel();
            return;
        }
        if (slotId >= 0 && slotId < this.slots.size()) {
            Slot target = this.getSlot(slotId);
            if (target != null && target.getItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
                this.broadcastChanges();
                ci.cancel();
                return;
            }
        }
        if (input == ContainerInput.SWAP && player != null) {
            ItemStack swapStack = (button >= 0 && button < 9)
                    ? player.getInventory().getItem(button)
                    : (button == 40 ? player.getOffhandItem() : ItemStack.EMPTY);
            if (swapStack.is(Ruleta_Hardcore.CADENA_VACIO)) {
                this.broadcastChanges();
                ci.cancel();
                return;
            }
        }
        if (input == ContainerInput.QUICK_CRAFT || input == ContainerInput.PICKUP_ALL) {
            for (Slot s : (List<Slot>) this.slots) {
                if (s != null && s.getItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
                    if (slotId >= 0 && slotId < this.slots.size()) {
                        Slot clicked = this.getSlot(slotId);
                        if (clicked != null && clicked.getItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
                            this.broadcastChanges();
                            ci.cancel();
                            return;
                        }
                    }
                }
            }
        }
    }
}
