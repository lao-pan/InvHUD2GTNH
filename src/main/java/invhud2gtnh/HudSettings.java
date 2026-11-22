package invhud2gtnh;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

final class HudSettings {
    private static final String HUD_ENABLED = "hudEnabled";
    static final int NORMAL = InventoryLayout.NORMAL;
    static final int DEFAULT_X = 10000, DEFAULT_Y = 6500;
    static final int[] SCALES = {75, 100, 125, 150};
    static final int[] OPACITIES = {0, 25, 50, 75, 100};
    final Configuration file;
    boolean enabled, debug, hideEmpty, vertical, animate;
    int x, y, scale, opacity;

    HudSettings(File path) {
        file = new Configuration(path);
        if (file.hasKey("general", HUD_ENABLED)) {
            enabled = bool("general", HUD_ENABLED, true);
        } else {
            // Keep the old effective value without adding or rewriting either legacy key.
            enabled = legacyEnabled("general") && legacyEnabled("inventory");
            file.get("general", HUD_ENABLED, enabled);
        }
        debug = bool("general", "showWithDebug", false);
        hideEmpty = bool("inventory", "hideWhenEmpty", true);
        vertical = bool("inventory", "vertical", false);
        animate = bool("inventory", "animatePickup", true);
        x = num("x", DEFAULT_X, 0, NORMAL);
        y = num("y", DEFAULT_Y, 0, NORMAL);
        int size = num("scaleIndex", 1, 0, SCALES.length - 1);
        if (!file.hasKey("inventory", "gridScaleIndex") && file.hasKey("inventory", "compact")
            && bool("inventory", "compact", false)) size = Math.max(0, size - 1);
        scale = num("gridScaleIndex", size, 0, SCALES.length - 1);
        opacity = num("slotOpacityIndex", 3, 0, OPACITIES.length - 1);
        if (file.hasChanged()) file.save();
    }

    private boolean bool(String section, String key, boolean fallback) { return file.get(section, key, fallback).getBoolean(fallback); }
    private boolean legacyEnabled(String section) { return !file.hasKey(section, "enabled") || bool(section, "enabled", true); }
    private int num(String key, int fallback, int min, int max) {
        return clamp(file.get("inventory", key, fallback).getInt(fallback), min, max);
    }
    static int clamp(int v, int min, int max) { return Math.max(min, Math.min(v, max)); }

    void resetPosition() { x = DEFAULT_X; y = DEFAULT_Y; }
    float scale() { return SCALES[scale] / 100f; }
    int opacity() { return OPACITIES[opacity]; }

    void save() {
        file.get("general", HUD_ENABLED, true).set(enabled);
        file.get("general", "showWithDebug", false).set(debug);
        file.get("inventory", "hideWhenEmpty", true).set(hideEmpty);
        file.get("inventory", "vertical", false).set(vertical);
        file.get("inventory", "animatePickup", true).set(animate);
        file.get("inventory", "x", DEFAULT_X).set(x);
        file.get("inventory", "y", DEFAULT_Y).set(y);
        file.get("inventory", "gridScaleIndex", 1).set(scale);
        file.get("inventory", "slotOpacityIndex", 3).set(opacity);
        if (file.hasChanged()) file.save();
    }
}
