package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClearAllStatusEffectsConsumeEffect.class)
public abstract class ClearAllStatusEffectsConsumeEffectMixin {

    @Inject(method = "apply", at = @At("HEAD"), cancellable = true)
    private void ruleta$intoleranciaLactea(Level level, ItemStack stack, LivingEntity user, CallbackInfoReturnable<Boolean> cir) {
        if (CursosActivos.isIntoleranciaLactea() && user instanceof Player) {
            if (!level.isClientSide()) {
                user.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0, false, true, true));
            }
            cir.setReturnValue(false);
        }
    }
}
