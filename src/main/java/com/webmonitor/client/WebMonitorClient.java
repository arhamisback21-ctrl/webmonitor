package com.webmonitor.client;

import com.webmonitor.WebMonitor;
import com.webmonitor.block.MonitorBlock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;

public final class WebMonitorClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("mcef-modern")) {
            ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
                if (client.player != null) client.player.displayClientMessage(
                    Component.literal("WebMonitor requires MCEF Modern on this client."), false);
            });
            return;
        }
        BlockEntityRenderers.register(WebMonitor.MONITOR_ENTITY, context -> new MonitorRenderer());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            BrowserSessions.tick();
            BrowserTyping.update();
            if (client.level == null || client.screen != null || !(client.hitResult instanceof BlockHitResult hit)) return;
            var state = client.level.getBlockState(hit.getBlockPos());
            if (state.is(WebMonitor.MONITOR) && hit.getDirection() == state.getValue(MonitorBlock.FACING)) {
                var session = BrowserSessions.get(MonitorBlock.anchor(hit.getBlockPos(), state, client.level));
                if (session != null && session.browser != null) {
                    double[] xy = coordinates(hit, state);
                    session.browser.onMouseMoved((int) xy[0], (int) xy[1]);
                }
            }
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.isClientSide()) return InteractionResult.PASS;
            var state = level.getBlockState(hit.getBlockPos());
            if (!state.is(WebMonitor.MONITOR) || player.isShiftKeyDown()) return InteractionResult.PASS;
            var pos = MonitorBlock.anchor(hit.getBlockPos(), state, level);
            if (BrowserSessions.get(pos) == null || hit.getDirection() != state.getValue(MonitorBlock.FACING))
                Minecraft.getInstance().setScreen(new AddressScreen(pos, null));
            else BrowserTyping.resume();
            return InteractionResult.SUCCESS;
        });
    }
    public static double[] coordinates(BlockHitResult hit, net.minecraft.world.level.block.state.BlockState state) {
        var p = hit.getLocation().subtract(hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
        double x = switch (state.getValue(MonitorBlock.FACING)) {
            case NORTH -> p.x;
            case SOUTH -> 1 - p.x;
            case EAST -> p.z;
            case WEST -> 1 - p.z;
            default -> .5;
        };
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getBlockEntity(hit.getBlockPos()) instanceof com.webmonitor.block.MonitorEntity part))
            return new double[] {-1, -1};
        int width = part.width, height = part.height;
        double localX = part.column - MonitorBlock.center(width) + x;
        double localY = part.row + p.y;
        return new double[] { (width - MonitorBlock.center(width) - .06 - localX) / (width - .12) * BrowserSessions.WIDTH,
            (height - .06 - localY) / (height - .12) * BrowserSessions.HEIGHT };
    }
}
