package cn.aurorian.ers.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.material.Fluids;

public class MobWaterAvoidingRandomStrollGoal extends WaterAvoidingRandomStrollGoal {
    private final boolean ignoreYInWater;

    public MobWaterAvoidingRandomStrollGoal(PathfinderMob mob, double speedModifier) {
        this(mob, speedModifier, false);
    }

    public MobWaterAvoidingRandomStrollGoal(PathfinderMob mob, double speedModifier, boolean ignoreYInWater) {
        super(mob, speedModifier);
        this.ignoreYInWater = ignoreYInWater;
    }

    public MobWaterAvoidingRandomStrollGoal(
            PathfinderMob mob, double speedModifier, float probability, boolean ignoreYInWater) {
        super(mob, speedModifier, probability);
        this.ignoreYInWater = ignoreYInWater;
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }
        if (shouldIgnoreY()) {
            this.wantedY = this.mob.getY();
        }
        return true;
    }

    @Override
    public void start() {
        if (shouldIgnoreY()) {
            this.mob.getNavigation().moveTo(this.wantedX, this.mob.getY(), this.wantedZ, this.speedModifier);
        } else {
            super.start();
        }
    }

    private boolean shouldIgnoreY() {
        if (!ignoreYInWater || !this.mob.isInWater()) {
            return false;
        }
        BlockPos targetPos = BlockPos.containing(this.wantedX, this.wantedY, this.wantedZ);
        return this.mob.level().getFluidState(targetPos).is(Fluids.WATER);
    }
}
