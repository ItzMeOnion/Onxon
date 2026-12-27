package dev.onxon.client.hud;

import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.feature.Clicks;
import dev.onxon.client.feature.Feature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Text and on-screen bounds for each HUD element. The renderer and the HUD
 * editor both use this class, so what you see in the editor matches the game.
 */
public final class HudLayout {
    /** Padding inside an element's bounds, in unscaled pixels. */
    public static final int PAD = 2;

    private static final DateTimeFormatter CLOCK_24H = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
    private static final DateTimeFormatter CLOCK_12H = DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ROOT);

    private HudLayout() {}

    /** Screen-space rectangle in GUI-scaled pixels. */
    public record Rect(int x, int y, int width, int height) {}

    /** The text an element shows right now. Empty when it cannot be shown (for example, no world loaded). */
    public static String text(Feature feature, MinecraftClient client, OnxonConfig cfg) {
        switch (feature) {
            case FPS:
                return client.getCurrentFps() + " FPS";
            case COORDS: {
                ClientPlayerEntity p = client.player;
                if (p == null) return "";
                return String.format(Locale.ROOT, "X %.1f  Y %.1f  Z %.1f", p.getX(), p.getY(), p.getZ());
            }
            case CLOCK:
                return LocalTime.now().format(cfg.use24HourClock ? CLOCK_24H : CLOCK_12H);
            case CPS:
                return Clicks.leftCps() + " L  |  " + Clicks.rightCps() + " R CPS";
            default:
                return "";
        }
    }

    /** Where the element sits on the current screen, clamped so it never leaves the window. */
    public static Rect bounds(Feature feature, MinecraftClient client, OnxonConfig cfg, String text) {
        HudPlacement p = cfg.placement(feature);
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int width = Math.round((client.textRenderer.getWidth(text) + PAD * 2) * p.scale);
        int height = Math.round((client.textRenderer.fontHeight + PAD * 2) * p.scale);
        int x = Math.round(p.xFrac * Math.max(0, screenW - width));
        int y = Math.round(p.yFrac * Math.max(0, screenH - height));
        return new Rect(x, y, width, height);
    }
}
