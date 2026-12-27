package dev.onxon.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.onxon.client.feature.Feature;
import dev.onxon.client.gui.Theme;
import dev.onxon.client.hud.HudPlacement;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Persistent client settings. Loading is defensive: a missing or corrupt file
 * falls back to defaults rather than crashing the game. Saving writes to a
 * temporary file first, so an interrupted save cannot leave a half-written config.
 * Only read or modify on the client thread.
 */
public class OnxonConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("onxon-client");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("onxon-client.json");

    /** Feature id -> enabled. Missing entries fall back to the feature's default. */
    public Map<String, Boolean> toggles = new LinkedHashMap<>();
    /** Feature id -> HUD placement. Missing entries fall back to the feature's default. */
    public Map<String, HudPlacement> hud = new LinkedHashMap<>();
    public int accentArgb = Theme.ACCENT_DEFAULT;
    public boolean use24HourClock = true;
    /** Turns off hover and transition animations in ONXON widgets. */
    public boolean reducedMotion = false;

    public static OnxonConfig load() {
        OnxonConfig cfg = new OnxonConfig();
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                OnxonConfig loaded = GSON.fromJson(r, OnxonConfig.class);
                if (loaded != null) cfg = loaded;
            } catch (Exception e) {
                LOGGER.warn("Could not read {}; using defaults", FILE, e);
            }
        }
        cfg.sanitise();
        return cfg;
    }

    public boolean isEnabled(Feature feature) {
        Boolean value = toggles.get(feature.id());
        return value != null ? value : feature.defaultEnabled();
    }

    public void setEnabled(Feature feature, boolean enabled) {
        toggles.put(feature.id(), enabled);
    }

    /** The feature's HUD placement, created from its default if it has none yet. */
    public HudPlacement placement(Feature feature) {
        return hud.computeIfAbsent(feature.id(), id -> defaultPlacement(feature));
    }

    public void resetPlacement(Feature feature) {
        hud.put(feature.id(), defaultPlacement(feature));
    }

    public void resetAllPlacements() {
        hud.clear();
    }

    public void save() {
        Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(temp)) {
                GSON.toJson(this, w);
            }
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", FILE, e);
        }
    }

    private static HudPlacement defaultPlacement(Feature feature) {
        return new HudPlacement(feature.defaultXFrac(), feature.defaultYFrac());
    }

    /** Repairs values that a hand-edited or older config file could leave invalid. */
    private void sanitise() {
        if (toggles == null) toggles = new LinkedHashMap<>();
        if (hud == null) hud = new LinkedHashMap<>();
        hud.values().removeIf(Objects::isNull);
        hud.values().forEach(HudPlacement::sanitise);
        accentArgb |= 0xFF000000;
    }
}
