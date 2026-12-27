package dev.onxon.client.gui;

import dev.onxon.client.OnxonClient;
import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.feature.Feature;
import dev.onxon.client.gui.components.OnxonButton;
import dev.onxon.client.hud.HudLayout;
import dev.onxon.client.hud.HudLayout.Rect;
import dev.onxon.client.hud.HudPlacement;
import dev.onxon.client.hud.HudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Layout editor for enabled HUD elements. Drag an element to move it; it snaps to
 * the screen edges and centre and shows a guide line when it does. Click an element
 * to select it, then adjust its scale, background and colour in the control rows.
 * Positions save as the screen changes size, so they stay on screen.
 */
public class HudEditorScreen extends Screen {
    private static final int SNAP_DISTANCE = 4;
    private static final int MARGIN = 8;
    private static final int CONTROL_HEIGHT = 20;
    private static final int CONTROL_GAP = 4;
    private static final int MAX_CONTROL_WIDTH = 92;
    private static final int MIN_CONTROL_WIDTH = 40;
    private static final int INFO_HEIGHT = 14;
    private static final float SCALE_STEP = 0.1f;
    private static final int[] COLOURS = {Theme.TEXT, Theme.ACCENT_DEFAULT, 0xFF4ADE80, 0xFFFACC15, 0xFFF87171};

    private final Screen parent;
    /** Snap guides for the current drag: {1 = vertical / 0 = horizontal, screen position}. */
    private final List<int[]> guides = new ArrayList<>();
    private Feature selected;
    private Feature dragging;
    private int grabX;
    private int grabY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OnxonConfig cfg = OnxonClient.config();
        BooleanSupplier backgroundOn = () -> selected != null && cfg.placement(selected).background;

        addDrawableChild(control(0, 4, settingsRowY(), "Scale -", null, b -> nudgeScale(-SCALE_STEP)));
        addDrawableChild(control(1, 4, settingsRowY(), "Scale +", null, b -> nudgeScale(SCALE_STEP)));
        addDrawableChild(control(2, 4, settingsRowY(), "Background", backgroundOn, b -> toggleBackground()));
        addDrawableChild(control(3, 4, settingsRowY(), "Text colour", null, b -> cycleColour()));

        addDrawableChild(control(0, 3, bottomRowY(), "Reset element", null, b -> resetSelected()));
        addDrawableChild(control(1, 3, bottomRowY(), "Reset all", null, b -> resetAll()));
        addDrawableChild(control(2, 3, bottomRowY(), "Done", null, b -> close()));
    }

    // ---- layout helpers -------------------------------------------------

    private int bottomRowY() {
        return this.height - MARGIN - CONTROL_HEIGHT;
    }

    private int settingsRowY() {
        return bottomRowY() - CONTROL_GAP - CONTROL_HEIGHT;
    }

    /** Top of the control area. Clicks below this line go to controls, not HUD elements. */
    private int controlsTop() {
        return settingsRowY() - INFO_HEIGHT - 4;
    }

    private int slotWidth(int count) {
        int available = this.width - MARGIN * 2 - CONTROL_GAP * (count - 1);
        return Math.max(MIN_CONTROL_WIDTH, Math.min(MAX_CONTROL_WIDTH, available / count));
    }

    private int slotX(int index, int count) {
        int w = slotWidth(count);
        int total = count * w + (count - 1) * CONTROL_GAP;
        return this.width / 2 - total / 2 + index * (w + CONTROL_GAP);
    }

    private OnxonButton control(int index, int count, int y, String label,
                                BooleanSupplier indicator, Consumer<OnxonButton> action) {
        return new OnxonButton(slotX(index, count), y, slotWidth(count), CONTROL_HEIGHT,
                Text.literal(label), indicator, action);
    }

    // ---- element data ---------------------------------------------------

    private List<Feature> visibleFeatures() {
        OnxonConfig cfg = OnxonClient.config();
        MinecraftClient client = this.client;
        List<Feature> visible = new ArrayList<>();
        for (Feature feature : Feature.values()) {
            if (cfg.isEnabled(feature) && !HudLayout.text(feature, client, cfg).isEmpty()) {
                visible.add(feature);
            }
        }
        return visible;
    }

    /** Current bounds of a visible element, or null if it cannot be shown right now. */
    private Rect boundsOf(Feature feature) {
        OnxonConfig cfg = OnxonClient.config();
        String text = HudLayout.text(feature, this.client, cfg);
        if (text.isEmpty()) return null;
        return HudLayout.bounds(feature, this.client, cfg, text);
    }

    /** Topmost visible element under the cursor, ignoring the control area. */
    private Feature hitTest(double mouseX, double mouseY) {
        if (mouseY >= controlsTop()) return null;
        List<Feature> visible = visibleFeatures();
        for (int i = visible.size() - 1; i >= 0; i--) {
            Feature feature = visible.get(i);
            Rect r = boundsOf(feature);
            if (r != null && mouseX >= r.x() && mouseX < r.x() + r.width()
                    && mouseY >= r.y() && mouseY < r.y() + r.height()) {
                return feature;
            }
        }
        return null;
    }

    // ---- actions --------------------------------------------------------

    private void nudgeScale(float delta) {
        if (selected == null) return;
        OnxonConfig cfg = OnxonClient.config();
        HudPlacement p = cfg.placement(selected);
        float next = Math.max(HudPlacement.MIN_SCALE, Math.min(HudPlacement.MAX_SCALE, p.scale + delta));
        p.scale = Math.round(next * 10) / 10f;
        cfg.save();
    }

    private void toggleBackground() {
        if (selected == null) return;
        OnxonConfig cfg = OnxonClient.config();
        HudPlacement p = cfg.placement(selected);
        p.background = !p.background;
        cfg.save();
    }

    private void cycleColour() {
        if (selected == null) return;
        OnxonConfig cfg = OnxonClient.config();
        HudPlacement p = cfg.placement(selected);
        int index = 0;
        for (int i = 0; i < COLOURS.length; i++) {
            if (COLOURS[i] == p.textColor) index = i;
        }
        p.textColor = COLOURS[(index + 1) % COLOURS.length];
        cfg.save();
    }

    private void resetSelected() {
        if (selected == null) return;
        OnxonConfig cfg = OnxonClient.config();
        cfg.resetPlacement(selected);
        cfg.save();
    }

    private void resetAll() {
        OnxonConfig cfg = OnxonClient.config();
        cfg.resetAllPlacements();
        cfg.save();
    }

    // ---- input ----------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;

        Feature hit = hitTest(mouseX, mouseY);
        selected = hit;
        if (hit != null) {
            dragging = hit;
            Rect r = boundsOf(hit);
            if (r != null) {
                grabX = (int) (mouseX - r.x());
                grabY = (int) (mouseY - r.y());
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null || button != 0) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        Rect r = boundsOf(dragging);
        if (r == null) return true;

        int maxX = Math.max(0, this.width - r.width());
        int maxY = Math.max(0, this.height - r.height());
        int nx = clamp((int) (mouseX - grabX), 0, maxX);
        int ny = clamp((int) (mouseY - grabY), 0, maxY);

        guides.clear();
        // Targets are the element's left/top edge when aligned to the start, centre or end of the screen.
        nx = snap(nx, new int[]{0, maxX / 2, maxX}, new int[]{0, this.width / 2, this.width}, true);
        ny = snap(ny, new int[]{0, maxY / 2, maxY}, new int[]{0, this.height / 2, this.height}, false);

        HudPlacement p = OnxonClient.config().placement(dragging);
        p.xFrac = maxX == 0 ? 0f : nx / (float) maxX;
        p.yFrac = maxY == 0 ? 0f : ny / (float) maxY;
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) {
            dragging = null;
            guides.clear();
            OnxonClient.config().save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private int snap(int value, int[] targets, int[] guideLines, boolean vertical) {
        for (int i = 0; i < targets.length; i++) {
            if (Math.abs(value - targets[i]) <= SNAP_DISTANCE) {
                guides.add(new int[]{vertical ? 1 : 0, guideLines[i]});
                return targets[i];
            }
        }
        return value;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // ---- drawing --------------------------------------------------------

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        OnxonConfig cfg = OnxonClient.config();
        MinecraftClient mc = this.client;
        int accent = cfg.accentArgb;

        context.drawTextWithShadow(this.textRenderer, "HUD Editor", MARGIN, MARGIN, Theme.TEXT);
        context.drawTextWithShadow(this.textRenderer,
                "Drag elements to move. They snap to edges and the centre.",
                MARGIN, MARGIN + 11, Theme.TEXT_MUTED);

        List<Feature> visible = visibleFeatures();
        if (visible.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    "Turn on elements in the ONXON menu to place them.",
                    this.width / 2, this.height / 2, Theme.TEXT_MUTED);
        }

        for (Feature feature : visible) {
            String text = HudLayout.text(feature, mc, cfg);
            Rect r = HudLayout.bounds(feature, mc, cfg, text);
            HudRenderer.drawElement(context, mc, cfg.placement(feature), text, r);
            int border = feature == selected ? accent : Draw.withOpacity(0x80, Theme.TEXT_MUTED);
            Draw.outline(context, r.x() - 2, r.y() - 2, r.width() + 4, r.height() + 4, border);
        }

        for (int[] guide : guides) {
            if (guide[0] == 1) {
                context.fill(guide[1], 0, guide[1] + 1, this.height, accent);
            } else {
                context.fill(0, guide[1], this.width, guide[1] + 1, accent);
            }
        }

        String info = selected == null
                ? "Nothing selected. Click an element to select it."
                : String.format(Locale.ROOT, "%s  -  scale %.1fx", selected.displayName(),
                cfg.placement(selected).scale);
        context.drawTextWithShadow(this.textRenderer, info, MARGIN, controlsTop() + 4, Theme.TEXT);
    }

    @Override
    public void close() {
        OnxonClient.config().save();
        this.client.setScreen(parent);
    }
}
