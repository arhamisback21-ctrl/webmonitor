package com.webmonitor.client;

import com.webmonitor.WebMonitor;
import com.webmonitor.block.MonitorBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.phys.BlockHitResult;

public final class ScreenPointer {
    private static final BrowserSessions.Session[] pressed = new BrowserSessions.Session[2];
    private static final MouseButtonEvent[] last = new MouseButtonEvent[2];
    private ScreenPointer() {}
    public record Target(BrowserSessions.Session session, double x, double y) {}
    public static Target target() {
        Minecraft client = Minecraft.getInstance();
        if (client.screen != null || client.level == null || client.player == null
                || client.player.isShiftKeyDown() || !(client.hitResult instanceof BlockHitResult hit)) return null;
        var state = client.level.getBlockState(hit.getBlockPos());
        if (!state.is(WebMonitor.MONITOR) || hit.getDirection() != state.getValue(MonitorBlock.FACING)) return null;
        double[] xy = WebMonitorClient.coordinates(hit, state);
        if (xy[0] < 0 || xy[0] >= BrowserSessions.WIDTH || xy[1] < 0 || xy[1] >= BrowserSessions.HEIGHT) return null;
        return new Target(BrowserSessions.get(MonitorBlock.anchor(hit.getBlockPos(), state, client.level)), xy[0], xy[1]);
    }
    public static boolean button(MouseButtonInfo info, int action) {
        int button = info.button();
        if (button < 0 || button > 1) return false;
        if (action == 0 && pressed[button] != null) {
            var session = pressed[button];
            var event = last[button];
            pressed[button] = null;
            last[button] = null;
            if (session.browser != null) session.browser.onMouseReleased(event);
            return true;
        }
        Target target = target();
        if (target == null) return false;
        if (action == 1 && target.session != null && target.session.browser != null) {
            var session = target.session;
            BrowserTyping.resume();
            var event = new MouseButtonEvent(target.x, target.y, info);
            session.setFocused(true);
            session.browser.onMouseMoved((int) target.x, (int) target.y);
            session.browser.onMouseClicked(event, false);
            pressed[button] = session;
            last[button] = event;
            return true;
        }
        return button == 0;
    }
    public static boolean scroll(double vertical) {
        Target target = target();
        if (target == null || target.session == null || target.session.browser == null || vertical == 0) return false;
        target.session.browser.onMouseScrolled((int) target.x, (int) target.y, vertical);
        return true;
    }
}
