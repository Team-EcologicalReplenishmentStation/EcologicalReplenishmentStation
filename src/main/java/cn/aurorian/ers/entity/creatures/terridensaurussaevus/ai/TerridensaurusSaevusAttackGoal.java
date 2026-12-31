package cn.aurorian.ers.entity.creatures.terridensaurussaevus.ai;

import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.MobRotDirection;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import cn.aurorian.ers.util.TickHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.jetbrains.annotations.NotNull;

public class TerridensaurusSaevusAttackGoal extends MeleeAttackGoal {
    TerridensaurusSaevusEntity entity;

    public TerridensaurusSaevusAttackGoal(
            TerridensaurusSaevusEntity pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
        super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen);
        entity = pMob;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && entity.getControllingPassenger() == null && entity.getCommand() != 1;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && entity.getControllingPassenger() == null;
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

        if (pDistToEnemySqr > d0
                && entity.isMature()
                && isTimeToAttack()
                && entity.getAttackState().isEmpty()
                && !entity.hasEffect(MobEffects.DAMAGE_RESISTANCE)) {
            this.resetAttackCooldown();
            entity.startAttack(AttackType.SAEVUS_ROAR);
        }

        if (pDistToEnemySqr <= d0 && isTimeToAttack() && entity.getAttackState().isEmpty()) {
            entity.setSprinting(false);
            this.resetAttackCooldown();

            if (entity.isAlliedTo(pEnemy)) {
                return;
            }

            float random = entity.getRandom().nextFloat();
            boolean enemyIsRiding = pEnemy.getVehicle() == entity;

            if (!entity.isMature()) {
                entity.startAttack(AttackType.SAEVUS_ATTACK);
            } else {
                if (enemyIsRiding && !entity.isInWater()) {
                    entity.startAttack(AttackType.SAEVUS_ATTACK_TURN);
                } else if (entity.onGround() && random > 0.85F) {
                    entity.startAttack(AttackType.SAEVUS_ATTACK_TURN);
                } else {
                    entity.startAttack(AttackType.SAEVUS_ATTACK);
                }
            }

            TickHelper.tickLater(this.mob.level(), 30, () -> {
                this.mob.swing(InteractionHand.MAIN_HAND);
            });
        }

        if (pDistToEnemySqr > d0 - 2) {
            entity.setSprinting(true);
        }
    }
}
