package com.webmonitor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.webmonitor.block.MonitorBlock;
import com.webmonitor.block.MonitorEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class MonitorRenderer implements BlockEntityRenderer<MonitorEntity, MonitorRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        Direction facing;
        Identifier texture;
        int width, height;
    }
    @Override public State createRenderState() { return new State(); }
    @Override public boolean shouldRenderOffScreen() { return true; }
    @Override public void extractRenderState(MonitorEntity entity, State state, float partial, Vec3 camera,
            ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, overlay);
        state.facing = entity.getBlockState().getValue(MonitorBlock.FACING);
        state.width = entity.width;
        state.height = entity.height;
        if (!entity.isAnchor()) { state.texture = null; return; }
        var session = BrowserSessions.get(entity.getBlockPos());
        state.texture = session != null && session.browser != null && session.browser.getTextureView() != null
            ? session.textureId : null;
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.texture == null) return;
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.facing.toYRot()));
        pose.translate(-.5, 0, -.5);
        float left = -MonitorBlock.center(state.width) + .06f;
        float right = state.width - MonitorBlock.center(state.width) - .06f;
        float top = state.height - .06f;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(state.texture), (p, v) -> {
            v.addVertex(p, left, top, -.002f).setColor(-1).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, -1);
            v.addVertex(p, right, top, -.002f).setColor(-1).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, -1);
            v.addVertex(p, right, .06f, -.002f).setColor(-1).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, -1);
            v.addVertex(p, left, .06f, -.002f).setColor(-1).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, -1);
        });
        pose.popPose();
    }
}
