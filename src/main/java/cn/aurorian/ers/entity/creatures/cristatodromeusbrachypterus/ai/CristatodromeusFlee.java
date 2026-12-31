package cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

final class CristatodromeusFlee extends Behavior<CristatodromeusBrachypterusEntity> {
    private Vec3 plannedFrom;
    private long nextCheck;
    private Vec3 lastPosition;
    private long progressCheck;

    CristatodromeusFlee() {
        super(Map.of(LAST_DANGER_POS.get(), MemoryStatus.VALUE_PRESENT,
                FLEE_RETRY_COOLDOWN.get(), MemoryStatus.VALUE_ABSENT));
    }

    @Override
    protected boolean timedOut(long time) {
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, CristatodromeusBrachypterusEntity mob, long time) {
        return mob.getBrain().hasMemoryValue(LAST_DANGER_POS.get())
                && !mob.getBrain().hasMemoryValue(FLEE_RETRY_COOLDOWN.get());
    }

    @Override
    protected void tick(ServerLevel level, CristatodromeusBrachypterusEntity mob, long time) {
        var brain = mob.getBrain();
        var danger = brain.getMemory(LAST_DANGER_POS.get()).orElseThrow();
        var navigation = mob.getNavigation();
        if (!mob.getAttackState().getType().canMove()) {
            navigation.stop();
            mob.setSprinting(false);
            lastPosition = null;
            return;
        }

        if (lastPosition == null || time >= progressCheck) {
            if (lastPosition != null && mob.distanceToSqr(lastPosition) < 1) {
                retryLater(mob);
                return;
            }
            lastPosition = mob.position();
            progressCheck = time + 40;
        }

        double distance = mob.distanceToSqr(danger);
        // Preserve the original AvoidEntityGoal speed threshold and ERS sprint flag.
        double speed = distance < 49 ? 2 : 1;
        mob.setSprinting(distance < 64);
        navigation.setSpeedModifier(speed);
        if (!navigation.isDone() && plannedFrom != null
                && (time < nextCheck || plannedFrom.distanceToSqr(danger) < 9)) return;

        nextCheck = time + 5;
        for (int attempt = 0; attempt < 3; attempt++) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 7, danger);
            if (away == null || away.distanceToSqr(danger) <= distance) continue;
            var path = navigation.createPath(away.x, away.y, away.z, 0);
            if (path == null || path.getEndNode() == null
                    || path.getEndNode().asVec3().distanceToSqr(danger) <= distance) continue;
            if (navigation.moveTo(path, speed)) {
                plannedFrom = danger;
                return;
            }
        }
        retryLater(mob);
    }

    private void retryLater(CristatodromeusBrachypterusEntity mob) {
        // Give fighting or following a chance when cornered.
        mob.getBrain().setMemoryWithExpiry(FLEE_RETRY_COOLDOWN.get(), true, 20);
        mob.getNavigation().stop();
        mob.setSprinting(false);
    }

    @Override
    protected void stop(ServerLevel level, CristatodromeusBrachypterusEntity mob, long time) {
        plannedFrom = null;
        lastPosition = null;
        mob.getNavigation().stop();
        mob.setSprinting(false);
    }
}
