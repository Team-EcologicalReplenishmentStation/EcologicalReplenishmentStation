package cn.aurorian.oasis.entity.pterocursorxianluo.ai;

import cn.aurorian.ers.init.ErsMobEffects;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.jetbrains.annotations.NotNull;

public class XianluoAttackGoal extends MeleeAttackGoal {
    public XianluoAttackGoal(PterocursorXianluoEntity mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
    }

    @Override
    public void start() {
        super.start();
        this.mob.setSprinting(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.setSprinting(false);
    }

    @Override
    protected boolean canPerformAttack(@NotNull LivingEntity target) {
        return !target.hasEffect(ErsMobEffects.BLEEDING) && super.canPerformAttack(target);
    }
}
