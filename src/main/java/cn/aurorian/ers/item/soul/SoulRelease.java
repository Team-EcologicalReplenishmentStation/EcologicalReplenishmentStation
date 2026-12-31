package cn.aurorian.ers.item.soul;

import net.minecraft.nbt.CompoundTag;

/** Stored on each soul so closing the menu or reconnecting never resets the timer. */
final class SoulRelease {
    private static final String TICKS = "ers:SoulReleaseTicks";
    private static final int DELAY = 10 * 60 * 20;

    private SoulRelease() {}

    static void setPending(CompoundTag entry, boolean pending) {
        if (!pending) entry.remove(TICKS);
        else if (!entry.contains(TICKS)) entry.putInt(TICKS, DELAY);
    }

    static int seconds(CompoundTag entry) {
        return (entry.getInt(TICKS) + 19) / 20;
    }

    // -1 is inactive. Zero signals expiry exactly once.
    static int tick(CompoundTag entry) {
        int remaining = entry.getInt(TICKS);
        if (remaining <= 0) return -1;
        if (remaining == 1) entry.remove(TICKS);
        else entry.putInt(TICKS, remaining - 1);
        return remaining - 1;
    }
}
