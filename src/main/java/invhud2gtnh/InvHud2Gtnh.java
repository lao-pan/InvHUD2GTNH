package invhud2gtnh;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = InvHud2Gtnh.ID, name = "InvHUD2GTNH",
    useMetadata = true,
    acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
    guiFactory = "invhud2gtnh.HudGui$Factory")
public final class InvHud2Gtnh {
    public static final String ID = "invhud2gtnh";
    static HudSettings settings;
    static HudRenderer renderer;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) settings = new HudSettings(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide() != Side.CLIENT) return;
        renderer = new HudRenderer(Minecraft.func_71410_x());
        Client listener = new Client();
        MinecraftForge.EVENT_BUS.register(listener);
        FMLCommonHandler.instance().bus().register(listener);
    }

    static String tr(String key) { return StatCollector.func_74838_a(ID + "." + key); }

    public static final class Client {
        private final KeyBinding settingsKey = new KeyBinding("invhud2gtnh.key.settings", 66, "invhud2gtnh.keys");
        private final KeyBinding toggleKey = new KeyBinding("invhud2gtnh.key.toggle.inventory", 0, "invhud2gtnh.keys");
        private Client() {
            ClientRegistry.registerKeyBinding(settingsKey);
            ClientRegistry.registerKeyBinding(toggleKey);
        }

        @SubscribeEvent public void input(InputEvent.KeyInputEvent event) { handleKeys(); }
        @SubscribeEvent public void mouse(InputEvent.MouseInputEvent event) { handleKeys(); }

        @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) renderer.tickPickup(settings);
        }

        private void handleKeys() {
            Minecraft mc = Minecraft.func_71410_x();
            boolean open = settingsKey.func_151468_f();
            boolean toggle = toggleKey.func_151468_f();
            if (mc.field_71462_r != null || mc.field_71439_g == null) return;
            if (open) mc.func_147108_a(new HudGui(null));
            if (toggle) {
                settings.enabled = !settings.enabled;
                settings.save();
            }
        }

        @SubscribeEvent
        public void render(RenderGameOverlayEvent.Post event) {
            if (event.type != RenderGameOverlayEvent.ElementType.ALL || !settings.enabled) return;
            Minecraft mc = Minecraft.func_71410_x();
            if (mc.field_71439_g == null || mc.field_71474_y.field_74319_N || mc.field_71462_r instanceof GuiContainer
                || mc.field_71462_r instanceof HudGui || (mc.field_71474_y.field_74330_P && !settings.debug)) return;
            renderer.draw(settings, event.resolution.func_78326_a(), event.resolution.func_78328_b(), event.partialTicks, false);
        }
    }
}
