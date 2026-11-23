package invhud2gtnh;

import java.util.Collections;
import java.util.Set;
import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiSlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public final class HudGui extends GuiScreen {
    private static final int CARD_BOTTOM = 143;
    private static final int GUIDE_COLOR = 0x60dde0ec, SNAPPED_COLOR = 0xff9ce6d5;
    private final GuiScreen parent;
    private InventoryLayout box;
    private boolean dragMode, dragging, moved;
    private int offsetX, offsetY, dragStartX, dragStartY;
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
        dragging = false;
        box = null;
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
        int full = 3 * col - 2, half = (full - 2) / 2;
        slider(10, x, 28, full, "scale", HudSettings.MIN_SCALE, HudSettings.MAX_SCALE, s.scalePercent,
            slider -> s.scalePercent = slider.getValueInt());
        slider(11, x, 50, half, "opacity", HudSettings.MIN_OPACITY, HudSettings.MAX_OPACITY, s.opacityPercent,
            slider -> s.opacityPercent = slider.getValueInt());
        slider(12, x + half + 2, 50, full - half - 2, "icons", HudSettings.MIN_ICON_SCALE, HudSettings.MAX_ICON_SCALE,
            s.iconScalePercent, slider -> s.iconScalePercent = slider.getValueInt());
        button(0, x, 72, col - 2, state("show", s.enabled));
        button(1, x + col, 72, col - 2, value("layout", tr(s.vertical ? "vertical" : "horizontal")));
        button(4, x + 2 * col, 72, col - 2, state("hideempty", s.hideEmpty));
        button(5, x, 94, col - 2, state("animation", s.animate));
        button(6, x + col, 94, col - 2, state("debug", s.debug));
        button(7, x + 2 * col, 94, col - 2, tr("reset"));
        button(9, x, 116, col - 2, tr("drag"));
        button(8, x + col, 116, col * 2 - 2, tr("done"));
    }

    @SuppressWarnings("unchecked") private void button(int id, int x, int y, int w, String label) {
        field_146292_n.add(new GuiButton(id, x, y, w, 20, label));
    }

    @SuppressWarnings("unchecked") private void slider(int id, int x, int y, int w, String key, int min, int max,
        int value, GuiSlider.ISlider update) {
        field_146292_n.add(new GuiSlider(id, x, y, w, 20, tr(key) + ": ", "%", min, max, value, false, true, update));
    }

    @Override protected void func_146284_a(GuiButton button) {
        HudSettings s = InvHud2Gtnh.settings;
        switch (button.field_146127_k) {
            case 0: s.enabled = !s.enabled; break;
            case 1: s.vertical = !s.vertical; break;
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
        HudSettings s = InvHud2Gtnh.settings;
        int centerX = field_146294_l / 2, centerY = field_146295_m / 2;
        boolean snapping = dragging && !func_146272_n();
        func_73734_a(centerX, 0, centerX + 1, field_146295_m,
            snapping && s.x == HudSettings.NORMAL / 2 ? SNAPPED_COLOR : GUIDE_COLOR);
        func_73734_a(0, centerY, field_146294_l, centerY + 1,
            snapping && s.y == HudSettings.NORMAL / 2 ? SNAPPED_COLOR : GUIDE_COLOR);
        box = InvHud2Gtnh.renderer.draw(s, field_146294_l, field_146295_m, partialTicks, true);
        if (!dragMode) {
            func_73734_a(cardX, 6, cardX + cardW, CARD_BOTTOM, 0xec202027);
            func_73734_a(cardX + 1, 6, cardX + cardW - 1, 7, 0xffa8aec0);
            func_73732_a(field_146289_q, tr("title"), field_146294_l / 2, 14, 0xfff2f1f7);
        }
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override protected void func_73864_a(int x, int y, int button) {
        boolean controls = dragMode ? y >= 8 && y < 28 && Math.abs(x - field_146294_l / 2) <= 52
            : x >= cardX && x < cardX + cardW && y >= 6 && y < CARD_BOTTOM;
        if (button == 0 && !controls && box != null && box.contains(x, y)) {
            dragging = true;
            moved = false;
            dragStartX = x;
            dragStartY = y;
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
        if (box == null || (!moved && x == dragStartX && y == dragStartY)) return;
        moved = true;
        boolean snap = !func_146272_n();
        HudSettings settings = InvHud2Gtnh.settings;
        settings.x = box.anchorX(x - offsetX, settings.x, snap);
        settings.y = box.anchorY(y - offsetY, settings.y, snap);
    }

    @Override protected void func_73869_a(char typed, int key) {
        if (key == 1) close();
    }
    private void close() { field_146297_k.func_147108_a(parent); }
    @Override public boolean func_73868_f() { return false; }
    @Override public void func_146281_b() { InvHud2Gtnh.settings.save(); }
}
