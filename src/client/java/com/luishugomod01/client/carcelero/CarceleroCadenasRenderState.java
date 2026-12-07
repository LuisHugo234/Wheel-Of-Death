package com.luishugomod01.client.carcelero;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class CarceleroCadenasRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState throwChainAnimationState = new AnimationState();
    public final AnimationState anvilSlamAnimationState = new AnimationState();
    public final AnimationState meleeAnimationState = new AnimationState();

    public int entityId = -1;
    public double entityX = 0.0;
    public double entityY = 0.0;
    public double entityZ = 0.0;
    public boolean isAnvilSlamming = false;
    public boolean hasChain = false;
    public float chainStartX = 0.0F;
    public float chainStartY = 0.0F;
    public float chainStartZ = 0.0F;
    public float chainEndX = 0.0F;
    public float chainEndY = 0.0F;
    public float chainEndZ = 0.0F;
    public float chainTension = 0.0F;
}
