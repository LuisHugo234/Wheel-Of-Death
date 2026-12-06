package com.luishugomod01.client.mixin;

import com.luishugomod01.client.GhastRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GhastRenderState.class)
public class GhastRenderStateMixin implements GhastRenderStateAccessor {

    @Unique
    private boolean ruleta$isGhastDemoniaco;

    @Override
    public boolean ruleta$isGhastDemoniaco() {
        return this.ruleta$isGhastDemoniaco;
    }

    @Override
    public void ruleta$setGhastDemoniaco(boolean demoniaco) {
        this.ruleta$isGhastDemoniaco = demoniaco;
    }
}
