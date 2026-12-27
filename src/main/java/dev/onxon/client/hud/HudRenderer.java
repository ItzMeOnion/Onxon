package dev.onxon.client.hud;

import dev.onxon.client.OnxonClient;
import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.feature.Feature;
import dev.onxon.client.gui.Draw;
import dev.onxon.client.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudRenderer {
    private HudRenderer() {}

    /** Draws every enabled HUD element at its own saved position. */
    public static void render(DrawContext context) {
        MinecraftClient client = OnxonClient.mc();
        OnxonConfig cfg = OnxonClient.config();
        if (client.options == null || client.options.hudHidden || client.player == null || client.textRenderer == null) {
            return;
        }
        for (Feature feature : Feature.values()) {
            if (!cfg.isEnabled(feature)) continue;
            String text = HudLayout.text(feature, client, cfg);
            if (text.isEmpty()) continue;
            drawElement(context, client, cfg.placement(feature), text, HudLayout.bounds(feature, client, cfg, text));
        }
    }

    /** Draws one element's background and text inside the given bounds. Shared with the HUD editor. */
    public static void drawElement(DrawContext context, MinecraftClient client, HudPlacement placement,
                                   String text, HudLayout.Rect bounds) {
        if (placement.background) {
            context.fill(bounds.x(), bounds.y(), bounds.x() + bounds.width(), bounds.y() + bounds.height(),
                    Draw.withOpacity(placement.backgroundOpacity, Theme.PANEL));
        }
        // Scale is applied through the matrix stack, so coordinates are divided by the scale.
        var matrices = context.getMatrices();
        matrices.pushMatrix(); // VERIFY for 1.21.11: DrawContext matrix stack API
        try {
            matrices.scale(placement.scale, placement.scale); // VERIFY for 1.21.11
            float inverse = 1.0f / placement.scale;
            int textX = Math.round((bounds.x() + HudLayout.PAD) * inverse);
            int textY = Math.round((bounds.y() + HudLayout.PAD) * inverse);
            context.drawTextWithShadow(client.textRenderer, text, textX, textY, placement.textColor);
        } finally {
            matrices.popMatrix();
        }
    }
}
