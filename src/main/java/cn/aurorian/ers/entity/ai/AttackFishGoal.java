package cn.aurorian.ers.entity.ai;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

/** Target selector for vehicles without a dedicated prey sensor. */
public class AttackFishGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final ErsTamableVehicle<?> hunter;

    public AttackFishGoal(Mob mob, Class<T> prey, boolean mustSee) {
        super(mob, prey, mustSee);
        hunter = (ErsTamableVehicle<?>) mob;
    }

    @Override
    public boolean canUse() {
        return hunter.getHunger() < 50
                && hunter.getControllingPassenger() == null
                && hunter.getCommand() == 0
                && (hunter.isInWater() || hunter.updateSkyBrightness() > 4)
                && super.canUse();
    }
}
