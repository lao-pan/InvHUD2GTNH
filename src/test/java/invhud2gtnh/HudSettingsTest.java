package invhud2gtnh;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import cpw.mods.fml.relauncher.FMLInjectionData;
import net.minecraftforge.common.config.Configuration;

public final class HudSettingsTest {
    public static void main(String[] args) throws Exception {
        File home = Files.createDirectory(Paths.get(args[0], "forge-configs")).toFile();
        // Forge normally receives this directory from its launcher before loading configs.
        Field minecraftHome = FMLInjectionData.class.getDeclaredField("minecraftHome");
        minecraftHome.setAccessible(true);
        minecraftHome.set(null, home);

        Boolean[] flags = {null, Boolean.TRUE, Boolean.FALSE};
        for (Boolean general : flags) for (Boolean inventory : flags) {
            File path = new File(home, "legacy-" + general + "-" + inventory + ".cfg");
            Configuration old = new Configuration(path);
            if (general != null) old.get("general", "enabled", general).set(general.booleanValue());
            if (inventory != null) old.get("inventory", "enabled", inventory).set(inventory.booleanValue());
            old.get("inventory", "scaleIndex", 2).set(2);
            old.get("inventory", "compact", true).set(true);
            old.get("inventory", "slotOpacityIndex", 4).set(4);
            old.save();

            boolean enabled = !Boolean.FALSE.equals(general) && !Boolean.FALSE.equals(inventory);
            HudSettings settings = new HudSettings(path);
            check(settings.enabled == enabled, path + ": wrong legacy visibility");
            check(settings.scalePercent == 100, path + ": old compact scale was not migrated");
            check(settings.opacityPercent == 100, path + ": old opacity was not migrated");
            check(settings.iconScalePercent == 100, path + ": item icons should default to full size");
            expectKey(new Configuration(path), "general", "hudEnabled", enabled);

            settings.animate = false;
            settings.opacityPercent = 23;
            settings.scalePercent = 49;
            settings.iconScalePercent = 64;
            settings.save();
            Configuration saved = new Configuration(path);
            expectKey(saved, "general", "enabled", general);
            expectKey(saved, "inventory", "enabled", inventory);

            settings.enabled = !enabled;
            settings.save();
            HudSettings reloaded = new HudSettings(path);
            check(reloaded.enabled != enabled, path + ": legacy keys overrode the new key");
            check(reloaded.opacityPercent == 23 && reloaded.scalePercent == 49 && reloaded.iconScalePercent == 64,
                path + ": precise values were not preserved");
            check(!reloaded.animate, "Pickup animation toggle was not saved");
            check(reloaded.useSchematic(), "49% should show the schematic");
            reloaded.scalePercent = 50;
            check(!reloaded.useSchematic(), "50% should show real slots");
            saved = new Configuration(path);
            check(saved.get("inventory", "scaleIndex", -1).getInt() == 2, "Legacy scale index was rewritten");
            check(saved.get("inventory", "slotOpacityIndex", -1).getInt() == 4, "Legacy opacity index was rewritten");
            expectKey(saved, "general", "enabled", general);
            expectKey(saved, "inventory", "enabled", inventory);
        }

        File indexedPath = new File(home, "grid-index.cfg");
        Configuration indexed = new Configuration(indexedPath);
        indexed.get("inventory", "gridScaleIndex", 3).set(3);
        indexed.get("inventory", "scaleIndex", 0).set(0);
        indexed.get("inventory", "compact", true).set(true);
        indexed.save();
        check(new HudSettings(indexedPath).scalePercent == 150, "Grid scale index must take precedence over compact");

        for (boolean compact : new boolean[] {false, true}) {
            File path = new File(home, "invalid-grid-index-" + compact + ".cfg");
            Configuration old = new Configuration(path);
            old.get("inventory", "scaleIndex", 3).set(3);
            old.get("inventory", "gridScaleIndex", 1).set("abc");
            if (compact) old.get("inventory", "compact", true).set(true);
            old.save();
            check(new HudSettings(path).scalePercent == 150, path + ": invalid grid index must use raw scaleIndex");
            Configuration saved = new Configuration(path);
            check("abc".equals(saved.getCategory("inventory").get("gridScaleIndex").getString()),
                "Invalid legacy grid scale index was rewritten");
            check(saved.get("inventory", "scaleIndex", -1).getInt() == 3, "Legacy scale index was rewritten");
        }

        File freshPath = new File(home, "fresh.cfg");
        HudSettings defaults = new HudSettings(freshPath);
        check(defaults.enabled, "Fresh config should enable the HUD");
        check(defaults.scalePercent == 100 && defaults.opacityPercent == 75 && defaults.iconScalePercent == 100,
            "Fresh config defaults should match the old appearance");
        Configuration fresh = new Configuration(freshPath);
        expectKey(fresh, "general", "hudEnabled", true);
        expectKey(fresh, "general", "enabled", null);
        expectKey(fresh, "inventory", "enabled", null);
        check(!fresh.hasKey("inventory", "gridScaleIndex") && !fresh.hasKey("inventory", "slotOpacityIndex"),
            "Fresh config contains obsolete keys");

        fresh.get("inventory", "gridScalePercent", -1).set(-1);
        fresh.get("inventory", "slotOpacityPercent", 101).set(101);
        fresh.get("inventory", "iconScalePercent", 200).set(200);
        fresh.save();
        HudSettings clamped = new HudSettings(freshPath);
        check(clamped.scalePercent == 10 && clamped.opacityPercent == 100 && clamped.iconScalePercent == 100,
            "Out-of-range values weren't clamped");
        clamped.scalePercent = 300;
        clamped.opacityPercent = 0;
        clamped.iconScalePercent = 25;
        clamped.save();
        HudSettings endpoints = new HudSettings(freshPath);
        check(endpoints.scalePercent == 300 && endpoints.opacityPercent == 0 && endpoints.iconScalePercent == 25,
            "Slider endpoints weren't preserved");
        System.out.println("HUD settings migration and range checks passed");
    }

    private static void expectKey(Configuration config, String category, String key, Boolean expected) {
        String name = category + "." + key;
        check(config.hasKey(category, key) == (expected != null), "Wrong presence for " + name);
        if (expected != null) {
            check(config.get(category, key, !expected).getBoolean(!expected) == expected, "Wrong value for " + name);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
