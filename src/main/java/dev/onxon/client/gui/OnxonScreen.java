package dev.onxon.client.gui;

import dev.onxon.client.OnxonClient;
import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.feature.Feature;
import dev.onxon.client.gui.components.OnxonButton;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Main ONXON CLIENT menu. A centred panel holds one switch per {@link Feature},
 * then the HUD editor, reduced motion and Done. Switches save immediately.
 */
public class OnxonScreen extends Screen {
    private static final int PANEL_WIDTH = 240;
    private static final int PADDING = 14;
    private static final int HEADER_HEIGHT = 34;
    private static final int BUTTON_WIDTH = PANEL_WIDTH - PADDING * 2;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_SPACING = 24;
    private static final int FOOTER_GAP = 8;
    /** Distance from the top of the row after the last one to the Done button. */
    private static final int DONE_OFFSET = FOOTER_GAP - (ROW_SPACING - BUTTON_HEIGHT);
    private static final int ACCENT_RULE_HEIGHT = 2;
    /** Rows that are not feature switches: HUD editor and reduced motion. */
    private static final int EXTRA_ROWS = 2;

    private final Screen parent;
    private int panelX;
    private int panelY;
    private int panelHeight;

    public OnxonScreen(Screen parent) {
        super(Text.literal(OnxonClient.MOD_NAME));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OnxonConfig cfg = OnxonClient.config();

        int rows = Feature.values().length + EXTRA_ROWS;
        panelHeight = PADDING + HEADER_HEIGHT + rows * ROW_SPACING + DONE_OFFSET + BUTTON_HEIGHT + PADDING;
        panelX = this.width / 2 - PANEL_WIDTH / 2;
        panelY = Math.max(4, this.height / 2 - panelHeight / 2);

        int x = panelX + PADDING;
        int y = panelY + PADDING + HEADER_HEIGHT;

        for (Feature feature : Feature.values()) {
            addDrawableChild(new OnxonButton(x, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Text.literal(feature.displayName()),
                    () -> cfg.isEnabled(feature),
                    b -> {
                        cfg.setEnabled(feature, !cfg.isEnabled(feature));
                        cfg.save();
                    }));
            y += ROW_SPACING;
        }

        addDrawableChild(new OnxonButton(x, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                Text.literal("Edit HUD layout"), null,
                b -> client.setScreen(new HudEditorScreen(this))));
        y += ROW_SPACING;

        addDrawableChild(new OnxonButton(x, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                Text.literal("Reduced motion"),
                () -> cfg.reducedMotion,
                b -> {
                    cfg.reducedMotion = !cfg.reducedMotion;
                    cfg.save();
                }));
        y += ROW_SPACING;

        addDrawableChild(new OnxonButton(x, y + DONE_OFFSET, BUTTON_WIDTH, BUTTON_HEIGHT,
                Text.literal("Done"), null, b -> close()));
    }

    /**
     * Draws the panel behind the widgets. Overriding the background hook keeps the
     * panel under the buttons; drawing it after super.render would cover them.
     * VERIFY for 1.21.11: confirm this hook name and signature.
     */
    @Override
    protected void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        int accent = OnxonClient.config().accentArgb;
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + panelHeight, Theme.PANEL);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 1, Theme.PANEL_BORDER);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + ACCENT_RULE_HEIGHT, accent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer, OnxonClient.MOD_NAME,
                panelX + PADDING, panelY + PADDING, Theme.TEXT);
        context.drawTextWithShadow(this.textRenderer, "Feature toggles",
                panelX + PADDING, panelY + PADDING + 11, Theme.TEXT_MUTED);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
