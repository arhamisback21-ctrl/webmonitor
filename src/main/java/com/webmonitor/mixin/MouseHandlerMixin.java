package com.webmonitor.mixin;

import com.webmonitor.client.ScreenPointer;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void webmonitor$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (ScreenPointer.button(info, action)) ci.cancel();
    }
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void webmonitor$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ScreenPointer.scroll(vertical)) ci.cancel();
    }
}
