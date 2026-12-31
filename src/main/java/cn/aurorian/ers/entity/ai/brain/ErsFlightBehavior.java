package cn.aurorian.ers.entity.ai.brain;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

final class ErsFlightBehavior<E extends ErsFlyableVehicle<?>> extends Behavior<E> {
    private static final double ARRIVAL_DISTANCE_SQR = 36;
    private static final double LANDING_SPEED = 0.75;
    private final Activity activity;
    private final ErsFlyableBrain.AirFollow air;
    private long nextUpdate;
    private int hoverTicks;

    ErsFlightBehavior(Activity activity, ErsFlyableBrain.AirFollow air) {
        super(Map.of());
        this.activity = activity;
        this.air = air;
    }

    @Override
    protected void start(ServerLevel level, E mob, long time) {
        nextUpdate = time;
        hoverTicks = 0;
        mob.setSprinting(false);
        mob.getBrain().eraseMemory(WANTS_TO_FLY.get());
        if (activity == LAND.get()) return;
        if (mob.onGround() && !mob.isFlying()) mob.beginAiTakeoff();
        else mob.beginAiFlight();
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E mob, long time) {
        return mob.getBrain().isActive(activity);
    }

    @Override
    protected void stop(ServerLevel level, E mob, long time) {
        mob.cancelAiTakeoff();
        mob.getNavigation().stop();
        mob.getBrain().eraseMemory(WANTS_TO_LAND.get());
        mob.getBrain().eraseMemory(LANDING_TARGET.get());
    }

    @Override
    protected void tick(ServerLevel level, E mob, long time) {
        if (mob.isAiTakingOff() || !mob.isFlying()) return;
        if (activity == LAND.get()) land(mob, time);
        else if (activity == AIR_FOLLOW.get()) follow(mob, time);
        else cruise(mob, time);
    }

    private void follow(E mob, long time) {
        var owner = mob.getOwner();
        if (owner == null) return;
        Vec3 target = owner.position().add(0, owner.onGround() ? 6 : Math.max(2, owner.getBbHeight()), 0);
        mob.getLookControl().setLookAt(target.x, target.y, target.z, 10, mob.getMaxHeadXRot());
        // The controller can reach the elevated waypoint before entering the owner radius.
        if (mob.distanceToSqr(owner) <= air.stop() * air.stop() || mob.distanceToSqr(target) <= ARRIVAL_DISTANCE_SQR) {
            if (mob.getNavigation().isInProgress()) mob.getNavigation().stop();
            nextUpdate = time;
            if (!owner.onGround()) hoverTicks = 0;
            else if (++hoverTicks >= 200) mob.getBrain().setMemory(WANTS_TO_LAND.get(), true);
            return;
        }
        hoverTicks = 0;
        if (time >= nextUpdate) {
            nextUpdate = time + 20;
            double scale = Mth.clamp(mob.position().distanceTo(target) / 24, 0.35, 1);
            mob.moveAiFlightTo(target, air.speed() * scale);
        }
    }

    private void cruise(E mob, long time) {
        var brain = mob.getBrain();
        if (time % 2 == 0 && mob.getRandom().nextInt(700) == 0 && !mob.isOverAiFlightDanger()) {
            brain.setMemory(WANTS_TO_LAND.get(), true);
            return;
        }
        Vec3 target = brain.getMemory(CRUISE_TARGET.get()).orElse(null);
        boolean stuck = mob.isAiFlightControllerStuck();
        if (target == null || mob.distanceToSqr(target) <= ARRIVAL_DISTANCE_SQR || stuck
                || ((time % 20 == 0 || mob.getNavigation().isDone()) && !mob.isValidAiFlightTarget(target))) {
            target = mob.findAiFlightTarget(180, 40, 70, 45, stuck);
            if (target == null) return;
            brain.setMemoryWithExpiry(CRUISE_TARGET.get(), target, 600);
            mob.moveAiFlightTo(target, 1);
        } else if (mob.getNavigation().isDone()) {
            mob.moveAiFlightTo(target, 1);
        }
        mob.getLookControl().setLookAt(target.x, target.y, target.z, 10, mob.getMaxHeadXRot());
    }

    private void land(E mob, long time) {
        if (time < nextUpdate) return;
        nextUpdate = time + 20;
        var brain = mob.getBrain();
        Vec3 target = brain.getMemory(LANDING_TARGET.get()).orElse(null);
        if (target != null && !mob.isAiFlightControllerStuck()
                && mob.isValidAiLandingSurface(BlockPos.containing(target).below())) {
            if (mob.getNavigation().isDone()) mob.moveAiFlightTo(target, LANDING_SPEED);
            return;
        }
        mob.getNavigation().stop();
        brain.eraseMemory(LANDING_TARGET.get());
        target = mob.findAiLandingTarget();
        if (target == null) {
            // A wild flier over open water must keep looking for land instead of hovering forever.
            if (ErsFlyableBrain.canStartWildCruise(mob)) {
                mob.beginAiFlight();
                brain.eraseMemory(CRUISE_TARGET.get());
                brain.setMemoryWithExpiry(WANTS_TO_FLY.get(), true, 2);
            }
            return;
        }
        brain.setMemoryWithExpiry(LANDING_TARGET.get(), target, 300);
        mob.beginAiLanding();
        mob.moveAiFlightTo(target, LANDING_SPEED);
    }
}
