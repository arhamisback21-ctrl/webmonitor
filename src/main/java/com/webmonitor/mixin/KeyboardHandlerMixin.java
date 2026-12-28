package com.webmonitor.mixin;

import com.webmonitor.client.BrowserTyping;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void webmonitor$key(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (BrowserTyping.key(action, event)) ci.cancel();
    }
    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void webmonitor$char(long window, CharacterEvent event, CallbackInfo ci) {
        if (BrowserTyping.character(event)) ci.cancel();
    }
}
