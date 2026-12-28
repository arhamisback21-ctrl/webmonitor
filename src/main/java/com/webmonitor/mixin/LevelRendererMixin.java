package com.webmonitor.mixin;

import com.webmonitor.client.ScreenPointer;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void webmonitor$outline(MultiBufferSource.BufferSource buffers, PoseStack pose, boolean translucent,
            LevelRenderState state, CallbackInfo ci) {
        if (ScreenPointer.target() != null) ci.cancel();
    }
}
