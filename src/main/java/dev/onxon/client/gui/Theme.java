package dev.onxon.client.gui;

/**
 * Shared ONXON CLIENT palette and sizes. Every screen and HUD element reads from
 * here so the client looks like one product. The accent colour is user-chosen
 * and read from the config at draw time; the constant below is only the default.
 */
public final class Theme {
    public static final int PANEL = 0xE60B0B0E;          // deep black, slightly see-through
    public static final int PANEL_BORDER = 0xFF2A2D33;   // graphite
    public static final int BUTTON = 0xFF15171B;         // resting button surface
    public static final int BUTTON_HOVER = 0xFF23262C;   // hovered button surface
    public static final int TEXT = 0xFFEDEDED;           // off-white
    public static final int TEXT_MUTED = 0xFF8A8F98;     // subtle grey
    public static final int ACCENT_DEFAULT = 0xFF22D3EE; // electric cyan

    private Theme() {}
}
