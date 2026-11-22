package invhud2gtnh;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import cpw.mods.fml.common.FMLLog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** A titleless, read-only view of the player's 27 main inventory slots. */
final class HudRenderer extends Gui implements IResourceManagerReloadListener {
    private static final int RESCALE_NORMAL = 0x803A;
    private static final int GUIDE = 0xffdde0ec;
    private static final ResourceLocation STEEL = new ResourceLocation("gregtech", "textures/gui/slot/item_steel.png");
    private ResourceLocation steelTexture;
    private final Minecraft mc;
    private final RenderItem items = new RenderItem();
    private final Set<Item> failedWorldItems = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<Item> failedMenuItems = Collections.newSetFromMap(new IdentityHashMap<>());
    private ItemStack[] samples;

    HudRenderer(Minecraft minecraft) {
        mc = minecraft;
        IResourceManager resources = minecraft.func_110442_L();
        if (resources instanceof IReloadableResourceManager) {
            ((IReloadableResourceManager) resources).func_110542_a(this);
        } else if (resources != null) func_110549_a(resources);
    }

    @Override public void func_110549_a(IResourceManager resources) {
        failedWorldItems.clear();
        failedMenuItems.clear();
        // Reference the active pack at runtime; the mod does not redistribute GregTech textures.
        try (InputStream stream = resources.func_110536_a(STEEL).func_110527_b()) {
            steelTexture = stream == null ? null : STEEL;
        } catch (IOException absent) {
            steelTexture = null;
        }
    }

    boolean hasSteelTexture() { return steelTexture != null; }

    InventoryLayout draw(HudSettings s, int width, int height, float partialTicks, boolean preview) {
        boolean inWorld = mc.field_71439_g != null;
        if (!preview && !inWorld) return null;
        ItemStack[] stacks = preview ? sampleStacks() : mc.field_71439_g.field_71071_by.field_70462_a;
        if (!preview && (s.hideEmpty || s.opacity() == 0) && isEmpty(stacks)) return null;
        final int cols = s.vertical ? 3 : 9;
        final int rows = s.vertical ? 9 : 3;
        InventoryLayout box = new InventoryLayout(width, height, s.scale(), s.x, s.y, s.vertical);
        Set<Item> failedItems = inWorld ? failedWorldItems : failedMenuItems;
        int attribDepth = GL11.glGetInteger(GL11.GL_ATTRIB_STACK_DEPTH);
        int modelviewDepth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
        float itemZ = items.field_77023_b;
        boolean itemFailed = false;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(box.x, box.y, 0);
            GL11.glScalef(box.scale, box.scale, 1);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            if (s.opacity() > 0) drawSlots(cols, rows, s.opacity());
            if (preview) drawGuide(cols * InventoryLayout.CELL, rows * InventoryLayout.CELL);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(RESCALE_NORMAL);
            RenderHelper.func_74520_c();
            slots: for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    int slot = InventoryLayout.slotAt(col, row, s.vertical);
                    ItemStack stack = slot < stacks.length ? stacks[slot] : null;
                    if (stack == null || stack.field_77994_a <= 0) continue;
                    Item item = stack.func_77973_b();
                    if (item == null || failedItems.contains(item)) continue;
                    float motion = !preview && s.animate ? stack.field_77992_b - partialTicks : 0;
                    try {
                        drawItem(stack, col * InventoryLayout.CELL + 1, row * InventoryLayout.CELL + 1, motion, inWorld);
                    } catch (RuntimeException failure) {
                        itemFailed = true;
                        failedItems.add(item);
                        logItemFailure(item, failure);
                        // Don't draw other slots with state left behind by the failed renderer.
                        break slots;
                    }
                }
            }
        } finally {
            RenderHelper.func_74518_a();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            if (itemFailed) {
                items.field_77023_b = itemZ;
                // Forge's inventory hook can throw after pushing its own modelview matrix.
                for (int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH); depth > modelviewDepth; depth--) {
                    GL11.glPopMatrix();
                }
                for (int depth = GL11.glGetInteger(GL11.GL_ATTRIB_STACK_DEPTH); depth > attribDepth; depth--) {
                    GL11.glPopAttrib();
                }
            } else {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
            }
        }
        return box;
    }

    private void drawSlots(int cols, int rows, int opacity) {
        if (!hasSteelTexture()) {
            int a = (Math.round(opacity * 2.55f) << 24);
            for (int row = 0; row < rows; row++) for (int col = 0; col < cols; col++) {
                int x = col * InventoryLayout.CELL, y = row * InventoryLayout.CELL;
                func_73734_a(x, y, x + InventoryLayout.CELL, y + 1, a | 0xd9dbe4);
                func_73734_a(x, y + 1, x + 1, y + InventoryLayout.CELL, a | 0xc9cbd7);
                func_73734_a(x + 1, y + 1, x + InventoryLayout.CELL - 1, y + InventoryLayout.CELL - 1, a | 0xa7a9ba);
                func_73734_a(x + InventoryLayout.CELL - 1, y + 1, x + InventoryLayout.CELL, y + InventoryLayout.CELL - 1, a | 0x737686);
                func_73734_a(x + 1, y + InventoryLayout.CELL - 1, x + InventoryLayout.CELL, y + InventoryLayout.CELL, a | 0x686b79);
            }
            return;
        }
        mc.func_110434_K().func_110577_a(steelTexture);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, opacity / 100f);
        Tessellator batch = Tessellator.field_78398_a;
        batch.func_78382_b();
        for (int row = 0; row < rows; row++) for (int col = 0; col < cols; col++) {
            int x = col * InventoryLayout.CELL, y = row * InventoryLayout.CELL;
            batch.func_78374_a(x, y + InventoryLayout.CELL, 0, 0, 1);
            batch.func_78374_a(x + InventoryLayout.CELL, y + InventoryLayout.CELL, 0, 1, 1);
            batch.func_78374_a(x + InventoryLayout.CELL, y, 0, 1, 0);
            batch.func_78374_a(x, y, 0, 0, 0);
        }
        batch.func_78381_a();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void drawGuide(int width, int height) {
        func_73734_a(-2, -2, width + 2, -1, GUIDE);
        func_73734_a(-2, height + 1, width + 2, height + 2, GUIDE);
        func_73734_a(-2, -1, -1, height + 1, GUIDE);
        func_73734_a(width + 1, -1, width + 2, height + 1, GUIDE);
    }

    private void drawItem(ItemStack stack, int x, int y, float motion, boolean inWorld) {
        boolean pop = motion > 0;
        if (pop) {
            float factor = 1 + Math.min(5f, motion) * .025f;
            GL11.glPushMatrix();
            GL11.glTranslatef(x + 8, y + 8, 0);
            GL11.glScalef(factor, factor, 1);
            GL11.glTranslatef(-x - 8, -y - 8, 0);
        }
        try {
            GL11.glColor4f(1, 1, 1, 1);
            if (!inWorld) {
                // Third-party item renderer hooks can assume a player exists. Skip them in menu preview.
                items.func_77015_a(mc.field_71466_p, mc.func_110434_K(), stack, x, y);
            } else items.func_82406_b(mc.field_71466_p, mc.func_110434_K(), stack, x, y);
        } finally {
            if (pop) {
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPopMatrix();
            }
        }
        items.func_94148_a(mc.field_71466_p, mc.func_110434_K(), stack, x, y, null);
    }

    private static void logItemFailure(Item item, RuntimeException failure) {
        StringWriter trace = new StringWriter();
        failure.printStackTrace(new PrintWriter(trace));
        FMLLog.warning("InvHUD2GTNH: skipping item id %d in this HUD context until the next resource reload.%n%s",
            Item.func_150891_b(item), trace.toString());
    }

    private ItemStack[] sampleStacks() {
        if (samples == null) {
            samples = new ItemStack[36];
            samples[9] = new ItemStack(Items.field_151025_P, 18);
            samples[10] = new ItemStack(Blocks.field_150348_b, 64);
            samples[11] = new ItemStack(Blocks.field_150478_aa, 36);
            samples[13] = new ItemStack(Items.field_151032_g, 24);
            samples[18] = new ItemStack(Items.field_151046_w, 1, 200);
            samples[19] = new ItemStack(Items.field_151161_ac);
        }
        return samples;
    }

    private static boolean isEmpty(ItemStack[] stacks) {
        for (int i = 9; i < Math.min(36, stacks.length); i++) {
            if (stacks[i] != null && stacks[i].field_77994_a > 0) return false;
        }
        return true;
    }
}
