package cn.aurorian.oasis.entity.pterocursorxianluo.ai;

import cn.aurorian.ers.init.ErsMobEffects;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;

public class XianluoPreyTargetGoal<T extends LivingEntity> extends NonTameRandomTargetGoal<T> {
    private final PterocursorXianluoEntity xianluo;

    public XianluoPreyTargetGoal(PterocursorXianluoEntity mob, Class<T> targetType) {
        super(mob, targetType, true, null);
        this.xianluo = mob;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.xianluo.isTame()) {
            return false;
        }

        LivingEntity target = this.xianluo.getTarget();
        double range = this.getFollowDistance();
        if (target != null && target.isAlive() && target.hasEffect(ErsMobEffects.BLEEDING)
                && this.xianluo.canAttack(target) && !this.xianluo.isAlliedTo(target)
                && this.xianluo.distanceToSqr(target) <= range * range) {
            return true;
        }

        return super.canContinueToUse();
    }
}
