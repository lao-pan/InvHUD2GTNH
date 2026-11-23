package invhud2gtnh;

import java.util.Arrays;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

/** Supplies the vanilla pickup timer when the client receives no timer for a main-inventory slot. */
final class PickupAnimation<T> {
    private static final int HOTBAR = 9, SLOTS = 36, DURATION = 5;
    private final int[] ticks = new int[SLOTS];
    private final ToIntFunction<T> count, nativeTicks;
    private final BiPredicate<T, T> sameItem;
    private final UnaryOperator<T> copy;
    private T[] previous;
    private Object session;

    PickupAnimation(ToIntFunction<T> count, ToIntFunction<T> nativeTicks, BiPredicate<T, T> sameItem, UnaryOperator<T> copy) {
        this.count = count;
        this.nativeTicks = nativeTicks;
        this.sameItem = sameItem;
        this.copy = copy;
    }

    void reset() {
        previous = null;
        session = null;
        Arrays.fill(ticks, 0);
    }

    void tick(Object session, T[] current) {
        if (previous == null || this.session != session || previous.length != current.length) {
            reset();
            this.session = session;
            previous = current.clone();
            for (int i = 0; i < Math.min(previous.length, SLOTS); i++) previous[i] = snapshot(current[i]);
            return;
        }
        int end = Math.min(current.length, SLOTS);
        for (int i = HOTBAR; i < end; i++) {
            T stack = current[i], old = previous[i];
            int amount = size(stack), before = matches(stack, old) ? size(old) : 0;
            ticks[i] = before == 0 || amount < before ? 0 : Math.max(0, ticks[i] - 1);
            if (amount > 0 && nativeTicks.applyAsInt(stack) > 0) {
                ticks[i] = 0;
            } else if (amount > before && total(current, stack, end) > total(previous, stack, end)) {
                ticks[i] = DURATION;
            }
        }
        for (int i = 0; i < end; i++) {
            if (!matches(current[i], previous[i]) || size(current[i]) != size(previous[i])) {
                previous[i] = snapshot(current[i]);
            }
        }
    }

    float remaining(int slot, T stack, float partialTicks) {
        int vanilla = nativeTicks.applyAsInt(stack);
        if (vanilla > 0) return Math.max(0f, vanilla - partialTicks);
        if (ticks[slot] == 0 || previous == null) return 0f;
        T old = previous[slot];
        // A packet can replace or shrink this stack between the last tick and the render call.
        return matches(stack, old) && size(stack) >= size(old) ? Math.max(0f, ticks[slot] - partialTicks) : 0f;
    }

    // Minecraft 1.7.10 GuiIngame's hotbar pickup transform uses this stretch and an (8, 12) pivot.
    static float horizontal(float remaining) { return 1f / stretch(remaining); }
    static float vertical(float remaining) { return (stretch(remaining) + 1f) / 2f; }
    private static float stretch(float remaining) { return 1f + remaining / DURATION; }

    private T snapshot(T stack) { return size(stack) > 0 ? copy.apply(stack) : null; }
    private int size(T stack) { return stack == null ? 0 : Math.max(0, count.applyAsInt(stack)); }
    private boolean matches(T a, T b) { return a == b || a != null && b != null && sameItem.test(a, b); }

    private long total(T[] stacks, T item, int end) {
        long result = 0;
        for (int i = 0; i < end; i++) if (matches(item, stacks[i])) result += size(stacks[i]);
        return result;
    }
}
