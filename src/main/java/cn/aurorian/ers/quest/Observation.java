package cn.aurorian.ers.quest;

import java.util.UUID;

/** One continuous look at an individual, including its different body parts. */
final class Observation {
    private UUID target;
    private int ticks;

    boolean lookAt(UUID next) {
        if (!next.equals(target)) {
            target = next;
            ticks = 0;
        }
        return ++ticks >= 60;
    }
}
