package cn.aurorian.ers.entity.creatures.dentisauruslongirostris.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.NEAREST_FISH;
import static cn.aurorian.ers.init.ErsVehicleAi.UNREACHABLE_FISH;

import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;

/** Let retaliation and owner defense preempt prey detected by the Brain. */
public final class DentisaurusAttackFishGoal extends TargetGoal {
    private final DentisaurusLongirostrisEntity hunter;
    private AbstractFish prey;
    private int lastProgress;
    private double bestDistance;

    public DentisaurusAttackFishGoal(DentisaurusLongirostrisEntity hunter) {
        super(hunter, true);
        this.hunter = hunter;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (hunter.getTarget() != null || !DentisaurusFishSensor.canHunt(hunter)) return false;
        prey = hunter.getBrain().getMemory(NEAREST_FISH.get()).orElse(null);
        return prey != null && prey.isAlive() && prey.level() == hunter.level() && hunter.canAttack(prey)
                && hunter.distanceToSqr(prey) <= getFollowDistance() * getFollowDistance()
                && hunter.getSensing().hasLineOfSight(prey);
    }

    @Override
    public void start() {
        super.start();
        hunter.getBrain().eraseMemory(NEAREST_FISH.get());
        hunter.setTarget(prey);
        lastProgress = hunter.tickCount;
        bestDistance = hunter.distanceTo(prey);
    }

    @Override
    public boolean canContinueToUse() {
        if (hunter.getTarget() != prey || !DentisaurusFishSensor.canHunt(hunter) || !super.canContinueToUse()) {
            return false;
        }
        double distance = hunter.distanceTo(prey);
        if (distance <= hunter.getBbWidth() * 2 || distance < bestDistance - 0.5) {
            bestDistance = distance;
            lastProgress = hunter.tickCount;
        }
        if (hunter.tickCount - lastProgress < 100) return true;
        hunter.getBrain().setMemoryWithExpiry(UNREACHABLE_FISH.get(), prey, 200);
        return false;
    }

    @Override
    public void stop() {
        super.stop();
        prey = null;
    }
}
