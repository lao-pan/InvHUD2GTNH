package invhud2gtnh;

/** Maps the HUD to GUI-scaled coordinates without loading Minecraft or OpenGL. */
final class InventoryLayout {
    static final int CELL = 18;
    static final int NORMAL = 10000;
    private static final int EDGE = 6;
    private static final int SNAP = 6;

    final int x, y, w, h, cols, rows;
    final float scale;
    private final int roomX, roomY;
    private final boolean vertical;

    InventoryLayout(int width, int height, float preferredScale, int anchorX, int anchorY, boolean vertical) {
        this.vertical = vertical;
        cols = vertical ? 3 : 9;
        rows = vertical ? 9 : 3;
        int unscaledW = cols * CELL;
        int unscaledH = rows * CELL;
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

    int anchorX(int target, int current, boolean snap) { return anchor(target, roomX, current, snap); }
    int anchorY(int target, int current, boolean snap) { return anchor(target, roomY, current, snap); }

    private static int anchor(int target, int room, int current, boolean snap) {
        if (room == 0) return current;
        int offset = target - EDGE;
        if (snap) {
            int start = Math.abs(offset), end = Math.abs(offset - room);
            int center = Math.abs(offset - Math.round(room / 2f));
            // Use the nearest guide when there isn't enough free space to separate their snap zones.
            if (center <= SNAP && center <= Math.min(start, end)) return NORMAL / 2;
            if (start <= SNAP && start <= end) return 0;
            if (end <= SNAP) return NORMAL;
        }
        return Math.max(0, Math.min(NORMAL, Math.round(offset * (float) NORMAL / room)));
    }

    int slotAt(int col, int row) {
        // Storage starts at index 9; indices 0–8 are the hotbar. The tall grid rotates clockwise.
        return vertical ? (cols - col) * rows + row : 9 + row * cols + col;
    }
}
