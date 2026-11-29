package invhud2gtnh;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

final class HudSettings {
    private static final String HUD_ENABLED = "hudEnabled";
    static final int NORMAL = InventoryLayout.NORMAL;
    static final int DEFAULT_X = 10000, DEFAULT_Y = 6500;
    static final int MIN_SCALE = 10, MAX_SCALE = 300, SCHEMATIC_BELOW = 50;
    static final int MIN_OPACITY = 0, MAX_OPACITY = 100;
    static final int MIN_ICON_SCALE = 25, MAX_ICON_SCALE = 100;
    private static final int[] LEGACY_SCALES = {75, 100, 125, 150};
    private static final int[] LEGACY_OPACITIES = {0, 25, 50, 75, 100};
    final Configuration file;
    boolean enabled, debug, hideEmpty, vertical, animate;
    int x, y, scalePercent, opacityPercent, iconScalePercent;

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
        scalePercent = num("gridScalePercent", file.hasKey("inventory", "gridScalePercent") ? 100 : legacyScale(),
            MIN_SCALE, MAX_SCALE);
        opacityPercent = num("slotOpacityPercent", file.hasKey("inventory", "slotOpacityPercent") ? 75
            : LEGACY_OPACITIES[legacyIndex("slotOpacityIndex", 3, LEGACY_OPACITIES.length)], MIN_OPACITY, MAX_OPACITY);
        iconScalePercent = num("iconScalePercent", 100, MIN_ICON_SCALE, MAX_ICON_SCALE);
        if (file.hasChanged()) file.save();
    }

    private boolean bool(String section, String key, boolean fallback) { return file.get(section, key, fallback).getBoolean(fallback); }
    private boolean legacyEnabled(String section) { return !file.hasKey(section, "enabled") || bool(section, "enabled", true); }
    private int num(String key, int fallback, int min, int max) {
        return clamp(file.get("inventory", key, fallback).getInt(fallback), min, max);
    }
    static int clamp(int v, int min, int max) { return Math.max(min, Math.min(v, max)); }

    private int legacyScale() {
        int index = legacyIndex("scaleIndex", 1, LEGACY_SCALES.length);
        if (file.hasKey("inventory", "gridScaleIndex")) {
            // Reading the property directly avoids Forge rewriting an unparseable legacy value.
            int gridIndex = file.getCategory("inventory").get("gridScaleIndex").getInt(index);
            return LEGACY_SCALES[clamp(gridIndex, 0, LEGACY_SCALES.length - 1)];
        }
        if (file.hasKey("inventory", "compact") && bool("inventory", "compact", false)) index = Math.max(0, index - 1);
        return LEGACY_SCALES[index];
    }

    private int legacyIndex(String key, int fallback, int length) {
        return file.hasKey("inventory", key) ? num(key, fallback, 0, length - 1) : fallback;
    }

    void resetPosition() { x = DEFAULT_X; y = DEFAULT_Y; }
    float scale() { return scalePercent / 100f; }
    float iconScale() { return iconScalePercent / 100f; }
    boolean useSchematic() { return scalePercent < SCHEMATIC_BELOW; }

    void save() {
        file.get("general", HUD_ENABLED, true).set(enabled);
        file.get("general", "showWithDebug", false).set(debug);
        file.get("inventory", "hideWhenEmpty", true).set(hideEmpty);
        file.get("inventory", "vertical", false).set(vertical);
        file.get("inventory", "animatePickup", true).set(animate);
        file.get("inventory", "x", DEFAULT_X).set(x);
        file.get("inventory", "y", DEFAULT_Y).set(y);
        file.get("inventory", "gridScalePercent", 100).set(scalePercent);
        file.get("inventory", "slotOpacityPercent", 75).set(opacityPercent);
        file.get("inventory", "iconScalePercent", 100).set(iconScalePercent);
        if (file.hasChanged()) file.save();
    }
}
