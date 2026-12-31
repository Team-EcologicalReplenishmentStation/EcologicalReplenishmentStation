package cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.ai.ErsTamableVehicleRandomSwimGoal;
import cn.aurorian.ers.entity.ai.brain.ErsVehicleBrain;
import cn.aurorian.ers.entity.ai.goal.MobWanderGoal;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;

public final class AquicornisBrain {
    private static final ErsVehicleBrain.Follow FOLLOW = new ErsVehicleBrain.Follow(2.2, 7, 4, false);

    public static Brain.Provider<AquicornisDinosauriformisEntity> provider() {
        return Brain.provider(List.of(MemoryModuleType.ATTACK_TARGET, DIG_POS.get(), BERRY_POS.get(),
                UNREACHABLE_POS.get(), DIG_COOLDOWN.get()), List.of(AQUICORNIS_FORAGE.get()));
    }

    public static Brain<AquicornisDinosauriformisEntity> create(AquicornisDinosauriformisEntity mob, Dynamic<?> data) {
        var brain = provider().makeBrain(data);
        ErsVehicleBrain.registerCommon(brain, mob,
                new AquicornisDinosauriformisMeleeAttackGoal(mob, 1, false), FOLLOW, 6,
                new ErsTamableVehicleRandomSwimGoal(mob, 1), new MobWanderGoal(mob, 1.2));
        brain.addActivity(Activity.WORK, 0, ImmutableList.of(new AquicornisForageBehavior()));
        return brain;
    }

    public static void tick(ServerLevel level, AquicornisDinosauriformisEntity mob) {
        ErsVehicleBrain.tick(level, mob, mob.getBrain(), true, AquicornisBrain::chooseActivity);
    }

    private static Activity chooseActivity(AquicornisDinosauriformisEntity mob) {
        if (mob.getControllingPassenger() != null || mob.getCommand() == 1) return Activity.REST;
        var brain = mob.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) return Activity.FIGHT;
        if (FOLLOW.shouldFollow(mob)) return FOLLOW_OWNER.get();
        return AquicornisForageSensor.target(mob) != null ? Activity.WORK : Activity.IDLE;
    }
}
