package com.webmonitor.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;

public final class BrowserScreen extends Screen {
    private static final int TOP = 26;
    private final BlockPos pos;
    public BrowserScreen(BlockPos pos) { super(Component.literal("WebMonitor")); this.pos = pos.immutable(); }
    public boolean targets(BlockPos monitor) { return pos.equals(monitor); }
    private BrowserSessions.Session session() { return BrowserSessions.get(pos); }
    private net.dimaskama.mcef.api.MCEFBrowser browser() {
        var s = session();
        return s == null ? null : s.browser;
    }
    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { if (browser() != null) browser().getCefBrowser().goBack(); }).bounds(4, 3, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { if (browser() != null) browser().getCefBrowser().goForward(); }).bounds(29, 3, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reload"), b -> { if (browser() != null) browser().getCefBrowser().reload(); }).bounds(54, 3, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Address"), b -> minecraft.setScreen(new AddressScreen(pos, this))).bounds(107, 3, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(width - 54, 3, 50, 20).build());
        if (session() != null) session().setInteractive(true);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, 0xFF171B23);
        var b = browser();
        if (b != null && b.getTextureView() != null) {
            g.guiRenderState.submitBlitToCurrentLayer(new BlitRenderState(RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(b.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new Matrix3x2f(g.pose()), 0, TOP, width, height, 0, 1, 0, 1, -1, g.scissorStack.peek()));
            g.requestCursor(b.getCursorType());
        } else {
            var s = session();
            g.drawCenteredString(font, s != null && s.failed ? "Browser failed to start. Check the game log." : "Starting Chromium…", width / 2, height / 2, -1);
        }
        super.render(g, mx, my, partial);
    }
    private int bx(double x) { return (int) (x * BrowserSessions.WIDTH / Math.max(1, width)); }
    private int by(double y) { return (int) ((y - TOP) * BrowserSessions.HEIGHT / Math.max(1, height - TOP)); }
    private MouseButtonEvent mapped(MouseButtonEvent e) {
        return new MouseButtonEvent(bx(e.x()), by(e.y()), e.buttonInfo());
    }
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (e.y() >= TOP && browser() != null) {
            browser().onMouseClicked(mapped(e), doubled);
            return true;
        }
        return super.mouseClicked(e, doubled);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if (e.y() >= TOP && browser() != null) { browser().onMouseReleased(mapped(e)); return true; }
        return super.mouseReleased(e);
    }
    @Override public void mouseMoved(double x, double y) {
        if (y >= TOP && browser() != null) browser().onMouseMoved(bx(x), by(y));
        super.mouseMoved(x, y);
    }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (y >= TOP && browser() != null) { browser().onMouseScrolled(bx(x), by(y), vertical); return true; }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }
    @Override public boolean keyPressed(KeyEvent e) {
        if (e.key() == 256) { onClose(); return true; }
        if (browser() != null) { BrowserKeyEvents.pressed(browser(), e); return true; }
        return super.keyPressed(e);
    }
    @Override public boolean keyReleased(KeyEvent e) {
        if (browser() != null) { BrowserKeyEvents.released(browser(), e); return true; }
        return super.keyReleased(e);
    }
    @Override public boolean charTyped(CharacterEvent e) {
        if (browser() != null) { BrowserKeyEvents.typed(browser(), e); return true; }
        return super.charTyped(e);
    }
    @Override public void removed() { if (session() != null) session().setInteractive(false); }
    @Override public boolean isPauseScreen() { return false; }
}
