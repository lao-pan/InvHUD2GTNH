package invhud2gtnh;

public final class InventoryLayoutTest {
    public static void main(String[] args) {
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) {
            int expected = 9 + row * 9 + col;
            equal(expected, InventoryLayout.slotAt(col, row, false));
            equal(expected, InventoryLayout.slotAt(2 - row, col, true));
        }
        InventoryLayout wide = new InventoryLayout(512, 320, 1, 10000, 0, false);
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
        System.out.println("Inventory layout checks passed");
    }

    private static void equal(int expected, int actual) {
        if (expected != actual) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
}
