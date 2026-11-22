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
            old.save();

            boolean enabled = !Boolean.FALSE.equals(general) && !Boolean.FALSE.equals(inventory);
            HudSettings settings = new HudSettings(path);
            check(settings.enabled == enabled, path + ": wrong legacy visibility");
            check(settings.scale == 1, path + ": old compact scale was not migrated");
            expectKey(new Configuration(path), "general", "hudEnabled", enabled);

            settings.opacity = 1;
            settings.save();
            Configuration saved = new Configuration(path);
            expectKey(saved, "general", "enabled", general);
            expectKey(saved, "inventory", "enabled", inventory);

            settings.enabled = !enabled;
            settings.save();
            HudSettings reloaded = new HudSettings(path);
            check(reloaded.enabled != enabled, path + ": legacy keys overrode the new key");
            check(reloaded.opacity == 1 && reloaded.scale == 1, path + ": unrelated settings were not preserved");
            saved = new Configuration(path);
            expectKey(saved, "general", "enabled", general);
            expectKey(saved, "inventory", "enabled", inventory);
        }

        File freshPath = new File(home, "fresh.cfg");
        check(new HudSettings(freshPath).enabled, "Fresh config should enable the HUD");
        Configuration fresh = new Configuration(freshPath);
        expectKey(fresh, "general", "hudEnabled", true);
        expectKey(fresh, "general", "enabled", null);
        expectKey(fresh, "inventory", "enabled", null);
        System.out.println("HUD settings migration checks passed");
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
