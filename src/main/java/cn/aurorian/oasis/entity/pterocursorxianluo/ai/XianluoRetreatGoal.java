package cn.aurorian.oasis.entity.pterocursorxianluo.ai;

import cn.aurorian.ers.init.ErsMobEffects;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class XianluoRetreatGoal extends Goal {
    private static final double RETREAT_DISTANCE_SQR = 11.0 * 11.0;
    private static final double TRACK_DISTANCE_SQR = 14.0 * 14.0;

    private final PterocursorXianluoEntity mob;
    private int nextPathUpdate;

    public XianluoRetreatGoal(PterocursorXianluoEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.mob.canAttack(target) && !this.mob.isAlliedTo(target)
                && target.hasEffect(ErsMobEffects.BLEEDING) && !this.mob.isPassenger() && !this.mob.isOrderedToSit();
    }

    @Override
    public void start() {
        this.nextPathUpdate = this.mob.tickCount;
        this.mob.getNavigation().stop();
        this.mob.stopAttackAnimation();
        this.mob.setAggressive(true);
        this.mob.setSprinting(true);
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target);
        if (this.mob.tickCount < this.nextPathUpdate) {
            return;
        }
        this.nextPathUpdate = this.mob.tickCount + 8;

        Vec3 targetPosition = target.position();
        double distanceSqr = this.mob.distanceToSqr(target);
        if (distanceSqr < RETREAT_DISTANCE_SQR) {
            Vec3 retreat = LandRandomPos.getPosAway(this.mob, 5, 3, targetPosition);
            if (retreat != null && retreat.distanceToSqr(targetPosition) > distanceSqr) {
                this.mob.getNavigation().moveTo(retreat.x, retreat.y, retreat.z, 1.56);
                return;
            }
        } else if (distanceSqr > TRACK_DISTANCE_SQR) {
            Vec3 follow = LandRandomPos.getPosTowards(this.mob, 4, 3, targetPosition);
            if (follow != null && follow.distanceToSqr(targetPosition) >= RETREAT_DISTANCE_SQR
                    && follow.distanceToSqr(targetPosition) < distanceSqr) {
                this.mob.getNavigation().moveTo(follow.x, follow.y, follow.z, 1.2);
                return;
            }
        }
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.mob.setAggressive(false);
        this.mob.setSprinting(false);
    }
}
