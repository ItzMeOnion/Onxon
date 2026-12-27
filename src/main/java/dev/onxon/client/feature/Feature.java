package dev.onxon.client.feature;

/**
 * Every user-toggleable feature. Adding a constant here makes it appear in the
 * ONXON CLIENT menu, the HUD editor and the config file with no other wiring.
 * The default HUD position is a fraction of the free screen space, so it adapts
 * to any resolution.
 */
public enum Feature {
    FPS("fps", "FPS Counter", true, 0f, 0f),
    COORDS("coords", "Coordinates", true, 0f, 0.04f),
    CLOCK("clock", "Clock", false, 1f, 0f),
    CPS("cps", "CPS Counter", false, 1f, 0.04f);

    private final String id;
    private final String displayName;
    private final boolean defaultEnabled;
    private final float defaultXFrac;
    private final float defaultYFrac;

    Feature(String id, String displayName, boolean defaultEnabled, float defaultXFrac, float defaultYFrac) {
        this.id = id;
        this.displayName = displayName;
        this.defaultEnabled = defaultEnabled;
        this.defaultXFrac = defaultXFrac;
        this.defaultYFrac = defaultYFrac;
    }

    /** Stable key used in the config file. Do not change once released. */
    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean defaultEnabled() {
        return defaultEnabled;
    }

    public float defaultXFrac() {
        return defaultXFrac;
    }

    public float defaultYFrac() {
        return defaultYFrac;
    }
}
