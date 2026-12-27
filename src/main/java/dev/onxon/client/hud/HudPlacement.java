package dev.onxon.client.hud;

import dev.onxon.client.gui.Theme;

/**
 * Where and how one HUD element is drawn. Position is stored as fractions of the
 * free screen space (0 = left or top edge, 1 = right or bottom edge), so the
 * layout survives window resizes and GUI scale changes.
 */
public class HudPlacement {
    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 2.0f;

    public float xFrac;
    public float yFrac;
    public float scale = 1.0f;
    public int textColor = Theme.TEXT;
    public boolean background = false;
    public int backgroundOpacity = 160;

    /** Required by Gson. */
    public HudPlacement() {}

    public HudPlacement(float xFrac, float yFrac) {
        this.xFrac = xFrac;
        this.yFrac = yFrac;
    }

    /** Repairs values a hand-edited config could leave out of range. */
    public void sanitise() {
        xFrac = clamp01(xFrac);
        yFrac = clamp01(yFrac);
        if (Float.isNaN(scale)) scale = 1.0f;
        scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
        textColor |= 0xFF000000; // fully opaque text
        backgroundOpacity = Math.max(0, Math.min(255, backgroundOpacity));
    }

    private static float clamp01(float value) {
        return Float.isNaN(value) ? 0f : Math.max(0f, Math.min(1f, value));
    }
}
