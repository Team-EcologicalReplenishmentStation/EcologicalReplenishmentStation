package cn.aurorian.ers.entity.creatures.pterochirusdux.ai;

import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.MobRotDirection;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.jetbrains.annotations.NotNull;

public class PterochirusDuxMeleeAttackGoal extends MeleeAttackGoal {
    PterochirusDuxEntity entity;

    public PterochirusDuxMeleeAttackGoal(
            PterochirusDuxEntity pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
        super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen);
        entity = pMob;
    }

    @Override
    public boolean canUse() {
        return entity.isMature() && super.canUse() && entity.getControllingPassenger() == null;
    }

    @Override
    public boolean canContinueToUse() {
        return entity.isMature() && super.canContinueToUse() && entity.getControllingPassenger() == null;
    }

    @Override
    public void start() {
        super.start();
        entity.setSprinting(true);
    }

    @Override
    public void stop() {
        super.stop();
        entity.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
        entity.setSprinting(false);
    }

    @Override
    protected void checkAndPerformAttack(@NotNull LivingEntity pEnemy) {
        double pDistToEnemySqr = this.mob.distanceToSqr(pEnemy);
        double d0 = (this.mob.getBbWidth() * 2.0F) * (this.mob.getBbWidth() * 2.0F) + pEnemy.getBbWidth();
        if (pDistToEnemySqr <= d0 && isTimeToAttack() && entity.getAttackState().isEmpty()) {
            this.resetAttackCooldown();
            if (entity.isAlliedTo(pEnemy)) {
                return;
            }

            entity.startAttack(AttackType.DUX_ATTACK);

            this.entity.swing(InteractionHand.MAIN_HAND);
        }

        if (pDistToEnemySqr > d0 - 2) {
            entity.setSprinting(true);
        }
    }
}
