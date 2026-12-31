package cn.aurorian.ers.entity.ai.brain;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.schedule.Activity;

/** Runs the first eligible goal exclusively, preserving the goal selector's tick cadence. */
final class VehicleGoalBehavior<E extends ErsTamableVehicle<?>> extends Behavior<E> {
    private final Goal[] alternatives;
    private Goal goal;
    private long started;

    VehicleGoalBehavior(Goal... alternatives) {
        super(Map.of());
        this.alternatives = alternatives;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E mob) {
        // Match the selector's alternate-tick polling for random idle actions.
        if (mob.getBrain().isActive(Activity.IDLE) && (mob.tickCount + mob.getId()) % 2 != 0) return false;
        for (Goal candidate : alternatives) {
            if (candidate.canUse()) {
                goal = candidate;
                return true;
            }
        }
        return false;
    }

    @Override
    protected void start(ServerLevel level, E mob, long time) {
        started = time;
        goal.start();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E mob, long time) {
        // FollowOwner installs its first path in tick(), after start().
        return time == started || goal.canContinueToUse();
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected void tick(ServerLevel level, E mob, long time) {
        if (goal.requiresUpdateEveryTick() || (time - started) % 2 == 0) goal.tick();
    }

    @Override
    protected void stop(ServerLevel level, E mob, long time) {
        goal.stop();
    }
}
