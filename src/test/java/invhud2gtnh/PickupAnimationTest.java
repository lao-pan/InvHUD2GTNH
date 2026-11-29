package invhud2gtnh;

public final class PickupAnimationTest {
    public static void main(String[] args) {
        moveDuringNetGain();
        pickupOffsetByConsumption();
        moveAcrossTicks();

        close(0.5f, PickupAnimation.horizontal(5f));
        close(1.5f, PickupAnimation.vertical(5f));
        close(1f / 1.5f, PickupAnimation.horizontal(2.5f));
        close(1.25f, PickupAnimation.vertical(2.5f));
        close(1f, PickupAnimation.horizontal(0f));
        close(1f, PickupAnimation.vertical(0f));

        PickupAnimation<Stack> pickup = newPickup();
        Stack[] stacks = new Stack[36];
        Object session = new Object();
        stacks[0] = new Stack("iron", 8);
        stacks[9] = new Stack("iron", 4);
        pickup.tick(session, stacks);
        close(0, pickup.remaining(9, stacks[9], 0)); // Existing inventory on join.

        stacks[9].count += 2;
        pickup.tick(session, stacks);
        close(4.5f, pickup.remaining(9, stacks[9], .5f));
        close(0, stacks[9].nativeTicks); // Never touch the native MC timer.
        for (int ticks = 4; ticks >= 0; ticks--) {
            pickup.tick(session, stacks);
            close(ticks, pickup.remaining(9, stacks[9], 0));
        }

        stacks[0].count -= 2;
        stacks[9].count += 2;
        pickup.tick(session, stacks);
        close(0, pickup.remaining(9, stacks[9], 0)); // Hotbar-to-storage move, no net gain.
        stacks[10] = stacks[9];
        stacks[9] = null;
        pickup.tick(session, stacks);
        close(0, pickup.remaining(10, stacks[10], 0)); // Storage-to-storage move.

        stacks[35] = new Stack("gold", 1);
        pickup.tick(session, stacks);
        close(5, pickup.remaining(35, stacks[35], 0));
        close(0, pickup.remaining(35, new Stack("apple", 1), 0)); // Replacement before the next tick.
        stacks[35].nativeTicks = 3;
        pickup.tick(session, stacks);
        close(2.5f, pickup.remaining(35, stacks[35], .5f)); // Prefer MC whenever it signals the pickup.
        stacks[35].nativeTicks = 0;
        close(0, pickup.remaining(35, stacks[35], 0)); // No fallback tail after the native animation.

        stacks[35].count += 2;
        pickup.tick(session, stacks);
        close(5, pickup.remaining(35, stacks[35], 0));
        stacks[35].count--;
        close(0, pickup.remaining(35, stacks[35], 0)); // Shrinking before the next tick.
        pickup.tick(session, stacks);
        close(0, pickup.remaining(35, stacks[35], 0));

        stacks[35].count++;
        pickup.tick(session, stacks);
        pickup.reset(); // Disabled or a GUI was opened.
        close(0, pickup.remaining(35, stacks[35], 0));
        stacks[35].count++;
        pickup.tick(session, stacks);
        close(0, pickup.remaining(35, stacks[35], 0)); // Fresh baseline, no retroactive pickup.
        stacks[35].count++;
        pickup.tick(session, stacks);
        close(5, pickup.remaining(35, stacks[35], 0));
        pickup.tick(new Object(), stacks);
        close(0, pickup.remaining(35, stacks[35], 0));
        System.out.println("Pickup animation curve and inventory checks passed");
    }

    private static void moveDuringNetGain() {
        PickupAnimation<Stack> pickup = newPickup();
        Stack[] stacks = new Stack[36];
        Object session = new Object();
        stacks[9] = new Stack("iron", 4);
        stacks[11] = new Stack("iron", 1);
        pickup.tick(session, stacks);

        stacks[10] = stacks[9];
        stacks[9] = null;
        stacks[11].count++;
        pickup.tick(session, stacks);
        expectTimer("moved stack during net gain", 5, pickup, stacks, 10);
        expectTimer("stack with the actual gain", 5, pickup, stacks, 11);
    }

    private static void pickupOffsetByConsumption() {
        PickupAnimation<Stack> pickup = newPickup();
        Stack[] stacks = new Stack[36];
        Object session = new Object();
        stacks[0] = new Stack("iron", 2);
        stacks[9] = new Stack("iron", 4);
        pickup.tick(session, stacks);

        stacks[0].count--;
        stacks[9].count++;
        pickup.tick(session, stacks);
        expectTimer("pickup offset by hotbar consumption", 0, pickup, stacks, 9);
    }

    private static void moveAcrossTicks() {
        PickupAnimation<Stack> pickup = newPickup();
        Object session = new Object();
        for (boolean sourceFirst : new boolean[] {true, false}) {
            pickup.reset();
            Stack[] stacks = new Stack[36];
            stacks[9] = new Stack("iron", 4);
            pickup.tick(session, stacks);

            if (sourceFirst) {
                Stack moved = stacks[9];
                stacks[9] = null;
                pickup.tick(session, stacks);
                stacks[10] = moved;
                pickup.tick(session, stacks);
                expectTimer("source-first move when destination arrives", 5, pickup, stacks, 10);
            } else {
                stacks[10] = new Stack("iron", 4);
                pickup.tick(session, stacks);
                expectTimer("destination-first move before source is cleared", 5, pickup, stacks, 10);
                stacks[9] = null;
                pickup.tick(session, stacks);
                expectTimer("destination-first move after source is cleared", 4, pickup, stacks, 10);
            }
        }
    }

    private static PickupAnimation<Stack> newPickup() {
        return new PickupAnimation<>(s -> s.count, s -> s.nativeTicks,
            (a, b) -> a.item.equals(b.item), s -> new Stack(s.item, s.count));
    }

    private static void expectTimer(String caseName, int expected, PickupAnimation<Stack> pickup, Stack[] stacks, int slot) {
        float actual = pickup.remaining(slot, stacks[slot], 0);
        if (expected != actual) throw new AssertionError(caseName + ": expected " + expected + " ticks, got " + actual);
    }

    private static void close(float expected, float actual) {
        if (!(Math.abs(expected - actual) < .00001f)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }

    private static final class Stack {
        final String item;
        int count, nativeTicks;
        Stack(String item, int count) { this.item = item; this.count = count; }
    }
}
