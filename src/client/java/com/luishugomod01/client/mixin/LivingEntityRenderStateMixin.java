package com.luishugomod01.client.mixin;

import com.luishugomod01.client.CampeonRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements CampeonRenderStateAccessor {

    @Unique
    private byte ruleta$campeonTier = 0;

    @Override
    public byte ruleta$getCampeonTier() {
        return this.ruleta$campeonTier;
    }

    @Override
    public void ruleta$setCampeonTier(byte tier) {
        this.ruleta$campeonTier = tier;
    }
}
