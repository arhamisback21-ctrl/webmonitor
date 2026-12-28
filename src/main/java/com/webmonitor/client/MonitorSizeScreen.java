package com.webmonitor.client;

import com.webmonitor.MonitorSizePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class MonitorSizeScreen extends Screen {
    private final BlockPos pos;
    private EditBox widthField, heightField;
    private String error = "";
    public MonitorSizeScreen(BlockPos pos) {
        super(Component.literal("Choose monitor size"));
        this.pos = pos.immutable();
    }
    @Override protected void init() {
        int left = width / 2 - 105;
        int top = height / 2 - 35;
        widthField = new EditBox(font, left, top, 90, 20, Component.literal("Width"));
        widthField.setValue("3");
        widthField.setMaxLength(3);
        widthField.setFilter(value -> value.isEmpty() || value.chars().allMatch(Character::isDigit));
        heightField = new EditBox(font, left + 120, top, 90, 20, Component.literal("Height"));
        heightField.setValue("3");
        heightField.setMaxLength(3);
        heightField.setFilter(value -> value.isEmpty() || value.chars().allMatch(Character::isDigit));
        addRenderableWidget(widthField);
        addRenderableWidget(heightField);
        addRenderableWidget(Button.builder(Component.literal("Place Screen"), b -> place())
            .bounds(width / 2 - 75, top + 38, 150, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> minecraft.setScreen(null))
            .bounds(width / 2 - 45, top + 67, 90, 20).build());
        setInitialFocus(widthField);
    }
    private void place() {
        try {
            int w = Integer.parseInt(widthField.getValue());
            int h = Integer.parseInt(heightField.getValue());
            if (w < 1 || w > 100 || h < 1 || h > 100) {
                error = "Enter a width and height from 1 to 100.";
                return;
            }
            if (!ClientPlayNetworking.canSend(MonitorSizePayload.TYPE)) {
                error = "The server does not support monitor sizing.";
                return;
            }
            ClientPlayNetworking.send(new MonitorSizePayload(pos, w, h));
            minecraft.setScreen(null);
        } catch (NumberFormatException e) {
            error = "Enter both width and height.";
        }
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == 257 || event.key() == 335) { place(); return true; }
        return super.keyPressed(event);
    }
    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        g.fill(0, 0, width, height, 0x99000000);
        int left = width / 2 - 105, top = height / 2 - 70;
        g.drawCenteredString(font, "Choose screen size (1–100 blocks)", width / 2, top, -1);
        g.drawCenteredString(font, "Width", left + 45, top + 22, -1);
        g.drawCenteredString(font, "Height", left + 165, top + 22, -1);
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, top + 100, 0xFFFF7777);
        super.render(g, x, y, partial);
    }
}
