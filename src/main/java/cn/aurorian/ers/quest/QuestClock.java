package cn.aurorian.ers.quest;

/** Online ticks persist across logouts. Each quest tracks its own deadline. */
public final class QuestClock {
    public static final int COOLDOWN = 20 * 60 * 20;
    private long ticks;

    public QuestClock(long ticks) {
        this.ticks = ticks;
    }

    public long ticks() {
        return ticks;
    }

    public long nextDeadline() {
        return ticks + COOLDOWN;
    }

    public long remaining(long deadline) {
        // Shared-clock saves have no per-row deadline. Keep their elapsed progress.
        return Math.max(0L, (deadline == 0 ? COOLDOWN : deadline) - ticks);
    }

    public void advance() {
        ticks++;
    }
}
