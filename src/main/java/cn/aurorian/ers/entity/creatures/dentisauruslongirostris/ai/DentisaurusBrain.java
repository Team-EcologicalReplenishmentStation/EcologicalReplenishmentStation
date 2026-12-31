package cn.aurorian.ers.entity.creatures.dentisauruslongirostris.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.ai.ErsTamableVehicleRandomSwimGoal;
import cn.aurorian.ers.entity.ai.brain.ErsVehicleBrain;
import cn.aurorian.ers.entity.ai.goal.MobWanderGoal;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;

public final class DentisaurusBrain {
    private static final ErsVehicleBrain.Follow FOLLOW = new ErsVehicleBrain.Follow(2.2, 7, 4, false);

    public static Brain.Provider<DentisaurusLongirostrisEntity> provider() {
        return Brain.provider(List.of(MemoryModuleType.ATTACK_TARGET, NEAREST_FISH.get(), UNREACHABLE_FISH.get()),
                List.of(DENTISAURUS_FISH.get()));
    }

    public static Brain<DentisaurusLongirostrisEntity> create(DentisaurusLongirostrisEntity mob, Dynamic<?> data) {
        var brain = provider().makeBrain(data);
        var wander = new MobWanderGoal(mob, 1.2) {
            @Override
            public boolean canUse() {
                return ((DentisaurusLongirostrisEntity) this.mob).updateSkyBrightness() > 4 && super.canUse();
            }
        };
        ErsVehicleBrain.registerCommon(brain, mob,
                new DentisaurusLongirostrisMeleeAttackGoal(mob, 2, false), FOLLOW, 6,
                new ErsTamableVehicleRandomSwimGoal(mob, 1), wander);
        brain.addActivity(CATCH_FISH.get(), 0, ImmutableList.of(new DentisaurusCatchFish()));
        return brain;
    }

    // A new navigator has no path. Restore ongoing pursuits before the executors check isDone().
    public static void resumePursuit(DentisaurusLongirostrisEntity mob) {
        if (mob.getControllingPassenger() != null || mob.isPassenger() || mob.getCommand() == 1
                || !mob.getAttackState().getType().canMove()) return;
        var brain = mob.getBrain();
        var target = mob.getTarget();
        if (brain.isActive(Activity.FIGHT) && target != null && target.isAlive() && !mob.isAlliedTo(target)) {
            mob.getNavigation().moveTo(target, 2);
        } else if (brain.isActive(FOLLOW_OWNER.get())) {
            var owner = ErsVehicleBrain.followOwner(mob);
            if (owner != null) mob.getNavigation().moveTo(owner, mob.isSprinting() ? FOLLOW.sprintSpeed() : 1.2);
        }
    }

    public static void tick(ServerLevel level, DentisaurusLongirostrisEntity mob) {
        ErsVehicleBrain.tick(level, mob, mob.getBrain(), true, DentisaurusBrain::chooseActivity);
    }

    private static Activity chooseActivity(DentisaurusLongirostrisEntity mob) {
        if (mob.getControllingPassenger() != null || mob.isPassenger() || mob.getCommand() == 1) return Activity.REST;
        var brain = mob.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) return Activity.FIGHT;
        if (mob.isRestingForSleep()) return Activity.REST;
        if (FOLLOW.shouldFollow(mob)) return FOLLOW_OWNER.get();
        return DentisaurusCatchFish.canFish(mob) ? CATCH_FISH.get() : Activity.IDLE;
    }
}
