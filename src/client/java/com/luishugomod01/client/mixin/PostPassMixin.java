package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.MomentoLugoAnuncioClientManager;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.Map;

@Mixin(PostPass.class)
public abstract class PostPassMixin {

    @Shadow
    @Final
    private Map<String, GpuBuffer> customUniforms;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ruleta$prepararBufferDinamicoLugo(CallbackInfo ci) {
        GpuBuffer oldBuf = this.customUniforms.get("LugoDiscoConfig");
        if (oldBuf == null) {
            return;
        }
        oldBuf.close();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer initial = Std140Builder.onStack(stack, 16)
                    .putVec4(0.0F, 0.0F, 0.0F, 0.0F)
                    .get();
            GpuBuffer dynamicBuf = RenderSystem.getDevice().createBuffer(
                    () -> "LugoDiscoConfig",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST,
                    initial
            );
            this.customUniforms.put("LugoDiscoConfig", dynamicBuf);
        }
    }

    @Inject(method = "addToFrame", at = @At("HEAD"))
    private void ruleta$actualizarUniformLugoDisco(
            FrameGraphBuilder frameGraphBuilder,
            Map<Identifier, ResourceHandle<RenderTarget>> targets,
            GpuBufferSlice orthoMatrix,
            CallbackInfo ci
    ) {
        GpuBuffer buf = this.customUniforms.get("LugoDiscoConfig");
        if (buf == null) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer data = Std140Builder.onStack(stack, 16)
                    .putVec4(
                            MomentoLugoAnuncioClientManager.getWorldFilterHueShift(),
                            MomentoLugoAnuncioClientManager.getWorldFilterIntensity(),
                            MomentoLugoAnuncioClientManager.getWorldFilterBeatPulse(),
                            MomentoLugoAnuncioClientManager.getElapsedSeconds()
                    )
                    .get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buf.slice(), data);
        }
    }
}
