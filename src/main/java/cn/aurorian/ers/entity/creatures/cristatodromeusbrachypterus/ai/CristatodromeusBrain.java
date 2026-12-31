package cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;
import static net.minecraft.world.entity.ai.memory.MemoryModuleType.AVOID_TARGET;

import cn.aurorian.ers.entity.ai.brain.ErsVehicleBrain;
import cn.aurorian.ers.entity.ai.goal.MobWanderGoal;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;

public final class CristatodromeusBrain {
    private static final ErsVehicleBrain.Follow FOLLOW = new ErsVehicleBrain.Follow(2, 7, 4, true);
    private static final double SAFE_DISTANCE = 20;

    public static Brain.Provider<CristatodromeusBrachypterusEntity> provider() {
        return Brain.provider(List.of(MemoryModuleType.ATTACK_TARGET, AVOID_TARGET, LAST_DANGER_POS.get(),
                FLEE_RETRY_COOLDOWN.get()), List.of(CRISTATODROMEUS_PREDATOR.get()));
    }

    public static Brain<CristatodromeusBrachypterusEntity> create(CristatodromeusBrachypterusEntity mob, Dynamic<?> data) {
        var brain = provider().makeBrain(data);
        ErsVehicleBrain.registerCommon(brain, mob,
                new CristatodromeusBrachypterusMeleeAttackGoal(mob, 2, false), FOLLOW, 6,
                new MobWanderGoal(mob, 1));
        brain.addActivity(Activity.AVOID, 0, ImmutableList.of(new CristatodromeusFlee()));
        return brain;
    }

    static boolean isControlled(CristatodromeusBrachypterusEntity mob) {
        return mob.getControllingPassenger() != null || mob.isPassenger() || mob.getCommand() == 1;
    }

    public static void tick(ServerLevel level, CristatodromeusBrachypterusEntity mob) {
        ErsVehicleBrain.tick(level, mob, mob.getBrain(), true, CristatodromeusBrain::chooseActivity);
    }

    private static Activity chooseActivity(CristatodromeusBrachypterusEntity mob) {
        var brain = mob.getBrain();
        var predator = brain.getMemory(AVOID_TARGET).orElse(null);
        var danger = brain.getMemory(LAST_DANGER_POS.get()).orElse(null);
        boolean rest = isControlled(mob) || mob.isRestingForSleep();
        boolean invalidPredator = predator != null
                && (!predator.isAlive() || predator.level() != mob.level() || mob.isAlliedTo(predator));
        if (invalidPredator || (danger != null && (rest || mob.distanceToSqr(danger) >= SAFE_DISTANCE * SAFE_DISTANCE))) {
            brain.eraseMemory(AVOID_TARGET);
            brain.eraseMemory(LAST_DANGER_POS.get());
            brain.eraseMemory(FLEE_RETRY_COOLDOWN.get());
            danger = null;
        }
        if (rest) return Activity.REST;
        if (danger != null && !brain.hasMemoryValue(FLEE_RETRY_COOLDOWN.get())) {
            return Activity.AVOID;
        }
        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) return Activity.FIGHT;
        if (FOLLOW.shouldFollow(mob)) return FOLLOW_OWNER.get();
        return Activity.IDLE;
    }
}
