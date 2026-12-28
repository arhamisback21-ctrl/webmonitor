package com.webmonitor.client;

import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class BrowserKeyEvents {
    private BrowserKeyEvents() {}

    private static boolean editingKey(KeyEvent event) {
        return event.key() == 257 || event.key() == 335 || event.key() == 259;
    }

    private static boolean dispatch(MCEFBrowser browser, KeyEvent event, boolean down) {
        var cef = browser.getCefBrowser().getDevToolsClient();
        if (cef == null) return false;
        boolean backspace = event.key() == 259;
        String key = backspace ? "Backspace" : "Enter";
        String code = backspace ? "Backspace" : event.key() == 335 ? "NumpadEnter" : "Enter";
        int virtualKey = backspace ? 8 : 13;
        int glfw = event.modifiers();
        int modifiers = ((glfw & 4) != 0 ? 1 : 0) | ((glfw & 2) != 0 ? 2 : 0)
            | ((glfw & 8) != 0 ? 4 : 0) | ((glfw & 1) != 0 ? 8 : 0);
        String text = down && !backspace && (modifiers & 7) == 0 ? ",\"text\":\"\\r\",\"unmodifiedText\":\"\\r\"" : "";
        String json = "{\"type\":\"" + (down ? "keyDown" : "keyUp") + "\",\"key\":\"" + key
            + "\",\"code\":\"" + code + "\",\"windowsVirtualKeyCode\":" + virtualKey
            + ",\"modifiers\":" + modifiers + (event.key() == 335 ? ",\"isKeypad\":true" : "") + text + "}";
        cef.executeDevToolsMethod("Input.dispatchKeyEvent", json).exceptionally(error -> {
            org.slf4j.LoggerFactory.getLogger("WebMonitor").warn("Could not forward editing key", error);
            return null;
        });
        return true;
    }

    public static void pressed(MCEFBrowser browser, KeyEvent event) {
        if (editingKey(event) && dispatch(browser, event, true)) return;
        browser.onKeyPressed(event);
        if (editingKey(event)) browser.onCharTyped(new CharacterEvent(event.key() == 259 ? 8 : 13, event.modifiers()));
    }

    public static void released(MCEFBrowser browser, KeyEvent event) {
        if (editingKey(event) && dispatch(browser, event, false)) return;
        browser.onKeyReleased(event);
    }

    public static void typed(MCEFBrowser browser, CharacterEvent event) {
        int character = event.codepoint();
        if (character != 8 && character != 10 && character != 13) browser.onCharTyped(event);
    }
}
