package cn.aurorian.ers.entity.ai.goal;

/** Tracks continuous close pursuit between actual hits. Goal checks may skip ticks. */
final class HighGroundPursuit {
    private static final int MISS_TICKS = 60;
    private int since;
    private int lastCheck = -1;

    static boolean elevated(double heightDifference) {
        return heightDifference >= 1.75;
    }

    void reset() {
        lastCheck = -1;
    }

    boolean shouldRetreat(int now, boolean hasRoute) {
        if (lastCheck < 0 || now - lastCheck > 10) since = now;
        lastCheck = now;
        // Allow extra time for stairs or a route around a ledge.
        return now - since >= (hasRoute ? 2 * MISS_TICKS : MISS_TICKS);
    }
}
