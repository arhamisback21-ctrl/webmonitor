package com.webmonitor.mixin;

import com.webmonitor.WebMonitor;
import com.webmonitor.client.MonitorSizeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void webmonitor$chooseSize(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getLevel().isClientSide() && context.getItemInHand().is(WebMonitor.MONITOR.asItem())
                && cir.getReturnValue().consumesAction()) {
            Minecraft.getInstance().setScreen(new MonitorSizeScreen(context.getClickedPos()));
        }
    }
}
