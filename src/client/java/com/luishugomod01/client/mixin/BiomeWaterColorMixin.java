package com.luishugomod01.client.mixin;

import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeWaterColorMixin {

    @Unique
    private static final int RULETA$ACID_WATER_ARGB = ARGB.opaque(0x2AD83C);

    @Inject(method = "getWaterColor", at = @At("HEAD"), cancellable = true)
    private void ruleta$aguaVerdeMaresAcidos(CallbackInfoReturnable<Integer> cir) {
        if (BloodMoonClientState.isMaresAcidosActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.level != null && mc.level.dimension().equals(Level.OVERWORLD)) {
                cir.setReturnValue(RULETA$ACID_WATER_ARGB);
            }
        }
    }
}
