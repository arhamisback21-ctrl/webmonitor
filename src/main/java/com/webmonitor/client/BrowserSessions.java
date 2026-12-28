package com.webmonitor.client;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.systems.RenderSystem;
import com.webmonitor.WebMonitor;
import com.webmonitor.block.MonitorBlock;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class BrowserSessions {
    public static final int WIDTH = 640, HEIGHT = 640;
    private static final Map<BlockPos, Session> sessions = new HashMap<>();
    private static Object world;

    public static final class Session {
        final Identifier textureId;
        final CompletableFuture<MCEFApi> engine = MCEFApi.getInstanceFuture();
        String url;
        MCEFBrowser browser;
        boolean registered;
        boolean failed;
        String error = "";
        final long startedAt = System.currentTimeMillis();
        boolean notified;
        boolean interactive;
        boolean focused;
        Session(BlockPos pos, String url) {
            this.url = url;
            this.textureId = WebMonitor.id("live/" + Long.toUnsignedString(pos.asLong()));
        }
        void tick() {
            if (failed || browser != null || !engine.isDone()) {
                reportStatus();
                return;
            }
            try {
                browser = engine.join().createBrowser(url, false);
                browser.resize(WIDTH, HEIGHT);
                browser.getCefBrowser().setWindowlessFrameRate(interactive ? 30 : 24);
                browser.setFocus(interactive);
                focused = interactive;
                Minecraft.getInstance().getTextureManager().register(textureId, new BrowserTexture(this));
                registered = true;
            } catch (RuntimeException | LinkageError e) {
                failed = true;
                error = e.toString();
                org.slf4j.LoggerFactory.getLogger("WebMonitor").error("Could not start browser", e);
            }
            reportStatus();
        }
        void setInteractive(boolean value) {
            if (interactive == value) return;
            interactive = value;
            if (browser != null) {
                browser.getCefBrowser().setWindowlessFrameRate(value ? 30 : 24);
                setFocused(value);
            }
        }
        void setFocused(boolean value) {
            if (browser != null && focused != value) {
                browser.setFocus(value);
                focused = value;
            }
        }
        private void reportStatus() {
            if (notified) return;
            var client = Minecraft.getInstance();
            if (client.player == null) return;
            if (failed) {
                notified = true;
                client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "WebMonitor: Chromium failed to start. Check the game log or reopen Address."), false);
            } else if (System.currentTimeMillis() - startedAt > 30000
                    && (browser == null || browser.getTextureView() == null)) {
                notified = true;
                client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "WebMonitor: No browser image yet. Check MCEF initialization in the game log."), false);
            }
        }
        void close() {
            if (registered) Minecraft.getInstance().getTextureManager().release(textureId);
            if (browser != null) {
                browser.close();
                browser = null;
            }
        }
    }
    private static final class BrowserTexture extends AbstractTexture {
        private final Session session;
        BrowserTexture(Session session) { this.session = session; }
        @Override public GpuTexture getTexture() { return session.browser.getTexture(); }
        @Override public GpuTextureView getTextureView() { return session.browser.getTextureView(); }
        @Override public GpuSampler getSampler() { return RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.LINEAR); }
        @Override public void close() { }
    }
    public static void tick() {
        Object current = Minecraft.getInstance().level;
        if (world != current) {
            sessions.values().forEach(Session::close);
            sessions.clear();
            world = current;
        }
        var client = Minecraft.getInstance();
        var iterator = sessions.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            BlockPos pos = entry.getKey();
            var state = client.level == null ? null : client.level.getBlockState(pos);
            boolean anchorExists = state != null && state.is(WebMonitor.MONITOR)
                && client.level.getBlockEntity(pos) instanceof com.webmonitor.block.MonitorEntity part && part.isAnchor();
            if (!anchorExists) {
                Session session = entry.getValue();
                iterator.remove();
                session.close();
                if (client.screen instanceof BrowserScreen browserScreen && browserScreen.targets(pos)
                        || client.screen instanceof AddressScreen addressScreen && addressScreen.targets(pos)) {
                    client.setScreen(null);
                }
            } else {
                entry.getValue().tick();
            }
        }
        if (client.screen instanceof AddressScreen address && !address.monitorExists()) client.setScreen(null);
    }
    public static Session get(BlockPos pos) { return sessions.get(pos); }
    public static Session open(BlockPos pos, String url) {
        Session old = sessions.remove(pos);
        if (old != null) old.close();
        Session session = new Session(pos, url);
        sessions.put(pos.immutable(), session);
        session.tick();
        return session;
    }
}
