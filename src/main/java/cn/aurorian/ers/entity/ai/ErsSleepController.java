package cn.aurorian.ers.entity.ai;

/** Server-side sleep timing shared by Goal and Brain mounts. Times are entity ticks. */
public final class ErsSleepController {
    public enum Phase { AWAKE, DROWSY, SLEEPING, WAKING_UP }

    public enum Schedule {
        DAY, NIGHT;

        // ERS sky darkness increases at night and in bad weather.
        public boolean matches(int darkness) {
            return this == DAY ? darkness < 4 : darkness > 8;
        }
    }

    private static final int SETTLE_TICKS = 60;
    private static final int WAKE_TICKS = 20;
    private Phase phase = Phase.AWAKE;
    private long nextTransition;
    private long alertUntil;
    private boolean sleepTime;
    private boolean inCombat;

    public Phase phase() {
        return phase;
    }

    public void updateSchedule(boolean sleepTime) {
        this.sleepTime = sleepTime;
    }

    public void interrupt() {
        phase = Phase.AWAKE;
    }

    public void alert(long now, int duration) {
        interrupt();
        alertUntil = Math.max(alertUntil, now + duration);
    }

    public void tick(long now, boolean eligible, boolean moving, boolean fighting, int combatCooldown) {
        if (fighting) {
            inCombat = true;
            interrupt();
            return;
        }
        if (inCombat) {
            inCombat = false;
            alert(now, combatCooldown);
        }
        if (!eligible || now < alertUntil) {
            interrupt();
            return;
        }
        switch (phase) {
            case AWAKE -> {
                if (sleepTime) {
                    phase = Phase.DROWSY;
                    nextTransition = now + SETTLE_TICKS;
                }
            }
            case DROWSY -> {
                if (!sleepTime) interrupt();
                else if (moving) nextTransition = now + SETTLE_TICKS;
                else if (now >= nextTransition) phase = Phase.SLEEPING;
            }
            case SLEEPING -> {
                if (!sleepTime) {
                    phase = Phase.WAKING_UP;
                    nextTransition = now + WAKE_TICKS;
                } else if (moving) {
                    interrupt();
                }
            }
            case WAKING_UP -> {
                if (now >= nextTransition) interrupt();
            }
        }
    }
}
