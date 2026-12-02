package com.luishugomod01.client.vfx;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ModVfxRenderTypes {

    private static final DepthStencilState DEPTH_TEST_NO_WRITE =
            new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false);

    private static final RenderPipeline PIPELINE_ADDITIVE_NO_DEPTH = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LIGHTNING_SNIPPET)
                    .withLocation(Ruleta_Hardcore.id("pipeline/vfx_additive_no_depth"))
                    .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                    .withDepthStencilState(DEPTH_TEST_NO_WRITE)
                    .withCull(false)
                    .build()
    );

    private static final RenderPipeline PIPELINE_TRANSLUCENT_NO_DEPTH = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Ruleta_Hardcore.id("pipeline/vfx_translucent_no_depth"))
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(DEPTH_TEST_NO_WRITE)
                    .withCull(false)
                    .build()
    );

    private static final RenderType ADDITIVE_NO_DEPTH_WRITE = RenderType.create(
            "ruleta_vfx_additive_no_depth",
            RenderSetup.builder(PIPELINE_ADDITIVE_NO_DEPTH)
                    .setOitPipelines(RenderPipelines.OIT_LIGHTNING)
                    .sortOnUpload()
                    .createRenderSetup()
    );

    private static final RenderType TRANSLUCENT_NO_DEPTH_WRITE = RenderType.create(
            "ruleta_vfx_translucent_no_depth",
            RenderSetup.builder(PIPELINE_TRANSLUCENT_NO_DEPTH)
                    .setOitPipelines(RenderPipelines.OIT_DEBUG_QUADS)
                    .sortOnUpload()
                    .createRenderSetup()
    );

    private ModVfxRenderTypes() {
    }

    public static RenderType additiveNoDepthWrite() {
        return ADDITIVE_NO_DEPTH_WRITE;
    }

    public static RenderType translucentNoDepthWrite() {
        return TRANSLUCENT_NO_DEPTH_WRITE;
    }
}
