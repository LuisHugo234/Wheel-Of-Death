package com.luishugomod01.client.frogzilla;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FrogzillaRenderState extends LivingEntityRenderState {
    public float mouthOpen = 0.0F;
    public float tongueBlocks = 0.0F;
    public float tonguePitch = 0.0F;
    public boolean hasSwallowed = false;
    public boolean isBellyFlopping = false;
}
