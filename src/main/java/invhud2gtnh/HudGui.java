package invhud2gtnh;

import java.util.Collections;
import java.util.Set;
import cpw.mods.fml.client.IModGuiFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public final class HudGui extends GuiScreen {
    private final GuiScreen parent;
    private InventoryLayout box;
    private boolean dragMode, dragging;
    private int offsetX, offsetY;
    private int cardX, cardW;

    public HudGui(GuiScreen parent) { this.parent = parent; }

    public static final class Factory implements IModGuiFactory {
        @Override public void initialize(Minecraft mc) {}
        @Override public Class<? extends GuiScreen> mainConfigGuiClass() { return HudGui.class; }
        @Override public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() { return Collections.emptySet(); }
        @Override public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement category) { return null; }
    }

    private static String tr(String key) { return InvHud2Gtnh.tr(key); }
    private static String value(String key, String name) { return tr(key) + ": " + name; }
    private static String state(String key, boolean value) { return value(key, tr(value ? "on" : "off")); }

    @Override public void func_73866_w_() {
        field_146292_n.clear();
        HudSettings s = InvHud2Gtnh.settings;
        int width = Math.min(314, field_146294_l - 16);
        int col = width / 3;
        cardW = col * 3 + 8;
        cardX = (field_146294_l - cardW) / 2;
        int x = cardX + 5;
        if (dragMode) {
            button(9, field_146294_l / 2 - 52, 8, 104, tr("options"));
            return;
        }
        button(0, x, 28, col - 2, state("show", s.enabled));
        button(1, x + col, 28, col - 2, value("layout", tr(s.vertical ? "vertical" : "horizontal")));
        button(2, x + 2 * col, 28, col - 2, value("scale", HudSettings.SCALES[s.scale] + "%"));
        button(3, x, 50, col - 2, value("opacity", s.opacity() + "%"));
        button(4, x + col, 50, col - 2, state("hideempty", s.hideEmpty));
        button(5, x + 2 * col, 50, col - 2, state("animation", s.animate));
        button(6, x, 72, col - 2, state("debug", s.debug));
        button(7, x + col, 72, col - 2, tr("reset"));
        button(9, x + 2 * col, 72, col - 2, tr("drag"));
        button(8, x + col, 94, col - 2, tr("done"));
    }

    @SuppressWarnings("unchecked") private void button(int id, int x, int y, int w, String label) {
        field_146292_n.add(new GuiButton(id, x, y, w, 20, label));
    }

    @Override protected void func_146284_a(GuiButton button) {
        HudSettings s = InvHud2Gtnh.settings;
        switch (button.field_146127_k) {
            case 0: s.enabled = !s.enabled; break;
            case 1: s.vertical = !s.vertical; break;
            case 2: s.scale = (s.scale + 1) % HudSettings.SCALES.length; break;
            case 3: s.opacity = (s.opacity + 1) % HudSettings.OPACITIES.length; break;
            case 4: s.hideEmpty = !s.hideEmpty; break;
            case 5: s.animate = !s.animate; break;
            case 6: s.debug = !s.debug; break;
            case 7: s.resetPosition(); break;
            case 8: close(); return;
            case 9: dragMode = !dragMode; break;
            default: return;
        }
        func_73866_w_();
    }

    @Override public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        func_146276_q_();
        box = InvHud2Gtnh.renderer.draw(InvHud2Gtnh.settings, field_146294_l, field_146295_m, partialTicks, true);
        if (!dragMode) {
            func_73734_a(cardX, 6, cardX + cardW, 121, 0xec202027);
            func_73734_a(cardX + 1, 6, cardX + cardW - 1, 7, 0xffa8aec0);
            func_73732_a(field_146289_q, tr("title"), field_146294_l / 2, 14, 0xfff2f1f7);
        }
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override protected void func_73864_a(int x, int y, int button) {
        boolean controls = dragMode ? y >= 8 && y < 28 && Math.abs(x - field_146294_l / 2) <= 52
            : x >= cardX && x < cardX + cardW && y >= 6 && y < 121;
        if (button == 0 && !controls && box != null && box.contains(x, y)) {
            dragging = true;
            offsetX = x - box.x;
            offsetY = y - box.y;
            return;
        }
        super.func_73864_a(x, y, button);
    }

    @Override protected void func_146273_a(int x, int y, int button, long elapsed) {
        if (button == 0 && dragging) move(x, y);
    }

    @Override protected void func_146286_b(int x, int y, int button) {
        if (button == 0 && dragging) {
            move(x, y);
            dragging = false;
        }
        super.func_146286_b(x, y, button);
    }

    private void move(int x, int y) {
        if (box == null) return;
        HudSettings settings = InvHud2Gtnh.settings;
        settings.x = box.anchorX(x - offsetX, settings.x);
        settings.y = box.anchorY(y - offsetY, settings.y);
    }

    @Override protected void func_73869_a(char typed, int key) {
        if (key == 1) close();
    }
    private void close() { field_146297_k.func_147108_a(parent); }
    @Override public boolean func_73868_f() { return false; }
    @Override public void func_146281_b() { InvHud2Gtnh.settings.save(); }
}
