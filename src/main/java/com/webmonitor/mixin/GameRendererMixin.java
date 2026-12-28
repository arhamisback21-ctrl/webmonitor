package com.webmonitor.mixin;

import com.webmonitor.WebMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "pick", at = @At("TAIL"))
    private void webmonitor$monitorReach(float partial, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.screen != null) return;
        HitResult hit = client.player.pick(6.0, partial, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK
                || !client.level.getBlockState(block.getBlockPos()).is(WebMonitor.MONITOR)) return;
        var current = client.hitResult;
        var eye = client.player.getEyePosition(partial);
        if (current == null || current.getType() == HitResult.Type.MISS
                || eye.distanceToSqr(hit.getLocation()) <= eye.distanceToSqr(current.getLocation())) {
            client.hitResult = hit;
        }
    }
}
