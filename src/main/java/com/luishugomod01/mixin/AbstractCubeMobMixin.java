package com.luishugomod01.mixin;

import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractCubeMob.class)
public abstract class AbstractCubeMobMixin {

    @Inject(method = "getSplitCount", at = @At("HEAD"), cancellable = true)
    private void ruleta$evitarDivisionSlimeGigante(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof Slime slime && !((Object) this instanceof MagmaCube)) {
            if (slime.entityTags().contains("slime_gigante_pantano") || slime.entityTags().contains("slime_gigante")) {
                cir.setReturnValue(0);
            }
        }
    }
}
