package dev.onxon.client.gui.components;

import dev.onxon.client.OnxonClient;
import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.gui.Draw;
import dev.onxon.client.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * ONXON CLIENT button. Flat graphite surface with an accent edge on hover, an
 * eased hover transition (skipped when reduced motion is on), and an optional
 * on/off switch drawn at the right edge.
 * VERIFY for 1.21.11: PressableWidget, renderWidget and narration method signatures.
 */
public class OnxonButton extends PressableWidget {
    private static final int TEXT_INSET = 8;
    private static final int SWITCH_WIDTH = 18;
    private static final int SWITCH_HEIGHT = 8;
    private static final int SWITCH_KNOB = 6;
    private static final float HOVER_EASE = 0.3f;

    private final BooleanSupplier indicator;
    private final Consumer<OnxonButton> action;
    private float hover;

    /**
     * @param indicator supplies the on/off state for the switch, or null for no switch
     * @param action    runs when the button is pressed
     */
    public OnxonButton(int x, int y, int width, int height, Text label,
                       BooleanSupplier indicator, Consumer<OnxonButton> action) {
        super(x, y, width, height, label);
        this.indicator = indicator;
        this.action = action;
    }

    @Override
    public void onPress() {
        action.accept(this);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        OnxonConfig cfg = OnxonClient.config();
        int accent = cfg.accentArgb;
        boolean hovered = this.active && this.isHovered();

        float target = hovered ? 1.0f : 0.0f;
        hover = cfg.reducedMotion ? target : hover + (target - hover) * HOVER_EASE;

        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        context.fill(x, y, x + w, y + h, Draw.lerp(Theme.BUTTON, Theme.BUTTON_HOVER, hover));
        Draw.outline(context, x, y, w, h, hovered ? Draw.withOpacity(0xB0, accent) : Theme.PANEL_BORDER);
        if (hover > 0.02f) {
            context.fill(x, y, x + 2, y + h, accent);
        }

        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int textColour = this.active ? Theme.TEXT : Theme.TEXT_MUTED;
        int textY = y + (h - font.fontHeight) / 2;
        context.drawTextWithShadow(font, getMessage(), x + TEXT_INSET, textY, textColour);

        if (indicator != null) {
            boolean on = indicator.getAsBoolean();
            int trackX = x + w - TEXT_INSET - SWITCH_WIDTH;
            int trackY = y + (h - SWITCH_HEIGHT) / 2;
            context.fill(trackX, trackY, trackX + SWITCH_WIDTH, trackY + SWITCH_HEIGHT, Theme.PANEL_BORDER);
            int knobX = on ? trackX + SWITCH_WIDTH - SWITCH_KNOB - 1 : trackX + 1;
            context.fill(knobX, trackY + 1, knobX + SWITCH_KNOB, trackY + 1 + SWITCH_KNOB,
                    on ? accent : Theme.TEXT_MUTED);
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
