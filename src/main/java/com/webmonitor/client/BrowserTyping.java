package com.webmonitor.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import java.util.HashMap;
import java.util.Map;

public final class BrowserTyping {
    private static BrowserSessions.Session active, suspended;
    private static final Map<Integer, BrowserSessions.Session> held = new HashMap<>();
    private static boolean escapeHeld;
    private BrowserTyping() {}
    public static void update() {
        var target = ScreenPointer.target();
        var next = target == null ? null : target.session();
        if (next != suspended) suspended = null;
        if (next == suspended) next = null;
        if (next != null && next.browser == null) next = null;
        if (active == next) return;
        if (active != null && !active.interactive) active.setFocused(false);
        active = next;
        if (active != null) {
            KeyMapping.releaseAll();
            active.setFocused(true);
        }
    }
    public static void resume() { suspended = null; update(); }
    public static boolean key(int action, KeyEvent event) {
        update();
        int key = event.key();
        if (key == 256 && escapeHeld && action == 0) { escapeHeld = false; return true; }
        if (action == 0) {
            var owner = held.remove(key);
            if (owner == null) return false;
            if (owner.browser != null) BrowserKeyEvents.released(owner.browser, event);
            return true;
        }
        if (active == null) return false;
        if (key == 256) {
            suspended = active;
            escapeHeld = true;
            update();
            return true;
        }
        held.put(key, active);
        BrowserKeyEvents.pressed(active.browser, event);
        return true;
    }
    public static boolean character(CharacterEvent event) {
        update();
        if (active == null) return false;
        BrowserKeyEvents.typed(active.browser, event);
        return true;
    }
}
