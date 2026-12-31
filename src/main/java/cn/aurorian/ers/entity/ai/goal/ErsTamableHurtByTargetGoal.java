package cn.aurorian.ers.entity.ai.goal;

import cn.aurorian.ers.entity.ErsTamable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;

public class ErsTamableHurtByTargetGoal extends ErsHurtByTargetGoal {
    ErsTamable<?> mob;
    boolean restore;

    public ErsTamableHurtByTargetGoal(PathfinderMob pMob, Class<?>... pToIgnoreDamage) {
        super(pMob, pToIgnoreDamage);
        this.mob = (ErsTamable<?>) pMob;
    }

    @Override
    public boolean canUse() {
        if (this.mob.getLastHurtByMob() instanceof TamableAnimal tamableAnimal) {
            if (this.mob.isTame() && tamableAnimal.getOwner() == this.mob.getOwner()) return false;
        }
        return super.canUse();
    }

    @Override
    public void start() {
        super.start();
        if (mob.getCommand() == 1) {
            mob.setCommand(0);
            restore = true;
        }
    }

    @Override
    public void stop() {
        super.stop();
        if (mob.getCommand() == 0 && restore) {
            mob.setCommand(1);
            restore = false;
        }
    }
}
