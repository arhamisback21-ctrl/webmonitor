package com.webmonitor.mixin;

import com.webmonitor.client.ScreenPointer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void webmonitor$startAttack(CallbackInfoReturnable<Boolean> cir) {
        if (ScreenPointer.target() != null) cir.setReturnValue(false);
    }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void webmonitor$continueAttack(boolean held, CallbackInfo ci) {
        if (ScreenPointer.target() != null) ci.cancel();
    }
}
