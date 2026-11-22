package invhud2gtnh;

/** Maps the HUD to GUI-scaled coordinates without loading Minecraft or OpenGL. */
final class InventoryLayout {
    static final int CELL = 18;
    static final int NORMAL = 10000;
    private static final int EDGE = 6;

    final int x, y, w, h;
    final float scale;
    private final int roomX, roomY;

    InventoryLayout(int width, int height, float preferredScale, int anchorX, int anchorY, boolean vertical) {
        int unscaledW = (vertical ? 3 : 9) * CELL;
        int unscaledH = (vertical ? 9 : 3) * CELL;
        scale = Math.min(preferredScale, Math.min(Math.max(1, width - 2 * EDGE) / (float) unscaledW,
            Math.max(1, height - 2 * EDGE) / (float) unscaledH));
        w = Math.round(unscaledW * scale);
        h = Math.round(unscaledH * scale);
        roomX = Math.max(0, width - w - 2 * EDGE);
        roomY = Math.max(0, height - h - 2 * EDGE);
        x = EDGE + Math.round(roomX * anchorX / (float) NORMAL);
        y = EDGE + Math.round(roomY * anchorY / (float) NORMAL);
    }

    boolean contains(int mx, int my) {
        return mx >= x - 3 && mx < x + w + 3 && my >= y - 3 && my < y + h + 3;
    }

    int anchorX(int target, int current) { return anchor(target, roomX, current); }
    int anchorY(int target, int current) { return anchor(target, roomY, current); }

    private static int anchor(int target, int room, int current) {
        return room == 0 ? current : Math.max(0, Math.min(NORMAL, Math.round((target - EDGE) * (float) NORMAL / room)));
    }

    static int slotAt(int col, int row, boolean vertical) {
        // Storage starts at index 9; indices 0–8 are the hotbar. The tall grid rotates clockwise.
        return vertical ? (3 - col) * 9 + row : 9 + row * 9 + col;
    }
}
