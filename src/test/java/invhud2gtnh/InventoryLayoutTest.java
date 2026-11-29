package invhud2gtnh;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class InventoryLayoutTest {
    public static void main(String[] args) {
        InventoryLayout wide = new InventoryLayout(512, 320, 1, 10000, 0, false);
        InventoryLayout rotated = new InventoryLayout(512, 320, 1, 10000, 0, true);
        equal(9, wide.cols);
        equal(3, wide.rows);
        equal(3, rotated.cols);
        equal(9, rotated.rows);
        checkSlots(wide);
        checkSlots(rotated);
        for (int row = 0; row < wide.rows; row++) for (int col = 0; col < wide.cols; col++) {
            equal(9 + row * 9 + col, wide.slotAt(col, row));
            equal(wide.slotAt(col, row), rotated.slotAt(wide.rows - 1 - row, col));
        }
        equal(162, wide.w);
        equal(54, wide.h);
        equal(506, wide.x + wide.w);
        equal(6, wide.y);
        equal(10000, wide.anchorX(2000, 0, true));
        equal(0, wide.anchorY(-30, 10000, true));
        equal(5000, wide.anchorX(180, 10000, true));
        equal(5000, wide.anchorY(127, 0, true));
        equal(5207, wide.anchorX(182, 10000, true));
        equal(5148, wide.anchorX(180, 10000, false));
        equal(0, wide.anchorX(11, 10000, true));
        equal(10000, wide.anchorX(339, 0, true));
        equal(148, wide.anchorX(11, 10000, false));

        InventoryLayout centered = new InventoryLayout(512, 320, 1, 5000, 5000, false);
        equal(256, centered.x + centered.w / 2);
        equal(160, centered.y + centered.h / 2);
        InventoryLayout tight = new InventoryLayout(178, 240, 1, 0, 0, false);
        equal(5000, tight.anchorX(8, 0, true));
        equal(10000, tight.anchorX(10, 0, true));
        if (!wide.contains(wide.x, wide.y) || wide.contains(0, 0)) throw new AssertionError("Incorrect drag hitbox");

        InventoryLayout tall = new InventoryLayout(100, 102, 1.5f, 10000, 3456, true);
        equal(90, tall.h);
        equal(3456, tall.anchorY(-10, 3456, true));
        if (tall.x + tall.w > 94) throw new AssertionError("Scaled panel exceeds screen");
        checkFailedVariants();
        System.out.println("Inventory layout and HUD item failure checks passed");
    }

    private static void checkFailedVariants() {
        // A null item is a shared identity for this unit test; no Minecraft registry or GL context is needed.
        ItemStack failed = new ItemStack((Item) null, 1, 4);
        ItemStack sameVariant = new ItemStack((Item) null, 32, 4);
        sameVariant.field_77992_b = 3;
        ItemStack otherVariant = new ItemStack((Item) null, 1, 5);
        HudRenderer.FailedItems world = new HudRenderer.FailedItems();
        HudRenderer.FailedItems preview = new HudRenderer.FailedItems();
        HudRenderer.FailedItems menu = new HudRenderer.FailedItems();
        if (world.contains(failed)) throw new AssertionError("A variant must not be skipped before its first failure");
        world.add(failed);
        if (!world.contains(sameVariant)) throw new AssertionError("Count and pickup timer do not change the failed variant");
        if (world.contains(otherVariant)) throw new AssertionError("Other metadata must not be skipped");
        if (preview.contains(sameVariant) || menu.contains(sameVariant)) {
            throw new AssertionError("Render contexts must keep independent failure lists");
        }
        failed.func_77964_b(5);
        if (!world.contains(sameVariant) || world.contains(failed)) throw new AssertionError("Failure keys must be snapshots");
        world.clear();
        if (world.contains(sameVariant)) throw new AssertionError("Clearing failures must allow the variant to render again");
    }

    private static void checkSlots(InventoryLayout layout) {
        boolean[] seen = new boolean[36];
        for (int row = 0; row < layout.rows; row++) for (int col = 0; col < layout.cols; col++) {
            int slot = layout.slotAt(col, row);
            if (slot < 9 || slot >= seen.length || seen[slot]) throw new AssertionError("Invalid or repeated slot " + slot);
            seen[slot] = true;
        }
        for (int slot = 9; slot < seen.length; slot++) {
            if (!seen[slot]) throw new AssertionError("Missing slot " + slot);
        }
    }

    private static void equal(int expected, int actual) {
        if (expected != actual) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
}
