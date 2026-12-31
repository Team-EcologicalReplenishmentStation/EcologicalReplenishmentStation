package cn.aurorian.ers.entity.ai;

import cn.aurorian.ers.entity.ErsTamable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;

public class ErsTamableLookAtPlayerGoal extends LookAtPlayerGoal {
    ErsTamable<?> mob;

    public ErsTamableLookAtPlayerGoal(Mob mob, Class<? extends LivingEntity> pLookAtType, float pLookDistance) {
        super(mob, pLookAtType, pLookDistance);
        this.mob = (ErsTamable<?>) mob;
    }

    private boolean canLook() {
        return !mob.isVehicle() && !mob.isRestingForSleep();
    }

    @Override
    public boolean canUse() {
        return canLook() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return canLook() && super.canContinueToUse();
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.getLookControl().setLookAt(this.mob);
    }
}
