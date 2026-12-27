package dev.onxon.client.gui;

import net.minecraft.client.gui.DrawContext;

/** Small drawing helpers shared by ONXON widgets and the HUD. */
public final class Draw {
    private Draw() {}

    /** Draws a 1-pixel rectangle border. */
    public static void outline(DrawContext context, int x, int y, int width, int height, int colour) {
        context.fill(x, y, x + width, y + 1, colour);
        context.fill(x, y + height - 1, x + width, y + height, colour);
        context.fill(x, y, x + 1, y + height, colour);
        context.fill(x + width - 1, y, x + width, y + height, colour);
    }

    /** Replaces the alpha channel of an RGB colour. */
    public static int withOpacity(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    /** Blends two ARGB colours channel by channel. {@code t} is 0 for {@code a}, 1 for {@code b}. */
    public static int lerp(int a, int b, float t) {
        int alpha = channel(a, b, 24, t);
        int red = channel(a, b, 16, t);
        int green = channel(a, b, 8, t);
        int blue = channel(a, b, 0, t);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int channel(int a, int b, int shift, float t) {
        int from = (a >> shift) & 0xFF;
        int to = (b >> shift) & 0xFF;
        return Math.round(from + (to - from) * t);
    }
}
