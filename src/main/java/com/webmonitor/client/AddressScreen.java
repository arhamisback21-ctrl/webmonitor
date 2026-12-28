package com.webmonitor.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class AddressScreen extends Screen {
    private final BlockPos pos;
    private final Screen parent;
    private EditBox address;
    private String error = "";
    public AddressScreen(BlockPos pos, Screen parent) {
        super(Component.literal("Monitor address"));
        this.pos = pos.immutable();
        this.parent = parent;
    }
    public boolean targets(BlockPos monitor) { return pos.equals(monitor); }
    public boolean monitorExists() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        return level != null && level.getBlockState(pos).is(com.webmonitor.WebMonitor.MONITOR);
    }
    @Override protected void init() {
        int x = width / 2 - 130, y = height / 2;
        address = new EditBox(font, x, y - 18, 260, 20, Component.literal("Website URL"));
        address.setMaxLength(2048);
        var session = BrowserSessions.get(pos);
        address.setValue(session == null ? "https://www.youtube.com" : session.url);
        addRenderableWidget(address);
        setInitialFocus(address);
        addRenderableWidget(Button.builder(Component.literal("Open website"), b -> open()).bounds(x, y + 12, 126, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose()).bounds(x + 134, y + 12, 126, 20).build());
    }
    private void open() {
        String url = address.getValue().trim();
        if (!url.contains("://")) url = "https://" + url;
        if (url.isBlank()) { error = "Enter a website address."; return; }
        BrowserSessions.open(pos, url);
        minecraft.setScreen(null);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == 257 || event.key() == 335) { open(); return true; }
        return super.keyPressed(event);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, 0x88000000);
        int y = height / 2;
        g.fill(width / 2 - 144, y - 48, width / 2 + 144, y + 48, 0xFF202632);
        g.drawCenteredString(font, "Open website", width / 2, y - 38, 0xFFFFFFFF);
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, y + 36, 0xFFFF8888);
        super.render(g, mx, my, partial);
    }
}
