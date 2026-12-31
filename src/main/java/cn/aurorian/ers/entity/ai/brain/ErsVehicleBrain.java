package cn.aurorian.ers.entity.ai.brain;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.ai.ErsTamableLookAtPlayerGoal;
import cn.aurorian.ers.entity.ai.goal.MobFollowOwnerGoal;
import cn.aurorian.ers.init.ErsVehicleAi;
import com.google.common.collect.ImmutableList;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

public final class ErsVehicleBrain {
    private ErsVehicleBrain() {}

    public record Follow(double sprintSpeed, float start, float stop, boolean ignoreOwnerYInWater) {
        private MobFollowOwnerGoal goal(ErsTamableVehicle<?> mob) {
            return new MobFollowOwnerGoal(mob, sprintSpeed, start, stop, 64, false, ignoreOwnerYInWater);
        }

        public boolean shouldFollow(ErsTamableVehicle<?> mob, LivingEntity owner) {
            double distance = MobFollowOwnerGoal.distanceToOwnerSqr(mob, owner, ignoreOwnerYInWater);
            return distance >= start * start || (distance > stop * stop
                    && mob.getBrain().isActive(ErsVehicleAi.FOLLOW_OWNER.get()) && !mob.getNavigation().isDone());
        }

        public boolean shouldFollow(ErsTamableVehicle<?> mob) {
            var owner = followOwner(mob);
            return owner != null && shouldFollow(mob, owner);
        }
    }

    public static @Nullable LivingEntity followOwner(ErsTamableVehicle<?> mob) {
        if (mob.getCommand() != 2) return null;
        var owner = mob.getOwner();
        return owner != null && owner.isAlive() && !owner.isSpectator() ? owner : null;
    }

    public static <E extends ErsTamableVehicle<?>> void registerCommon(
            Brain<E> brain, E mob, Goal melee, Follow follow, float lookRange, Goal... idleMovement) {
        registerCommon(brain, melee, follow.goal(mob), idleMovement,
                new ErsTamableLookAtPlayerGoal(mob, Player.class, lookRange));
    }

    public static <E extends ErsTamableVehicle<?>> void registerCommon(
            Brain<E> brain, Goal melee, Goal groundFollow, Goal[] idleMovement, Goal... idleLook) {
        brain.addActivity(Activity.REST, 0, ImmutableList.of());
        brain.addActivity(Activity.FIGHT, 0, ImmutableList.of(new VehicleGoalBehavior<>(melee)));
        brain.addActivity(ErsVehicleAi.FOLLOW_OWNER.get(), 0, ImmutableList.of(new VehicleGoalBehavior<>(groundFollow)));
        brain.addActivity(Activity.IDLE, 0, ImmutableList.of(
                new VehicleGoalBehavior<>(idleMovement),
                new VehicleGoalBehavior<>(idleLook)));
        brain.setDefaultActivity(Activity.IDLE);
        brain.setActiveActivityIfPossible(Activity.IDLE);
    }

    public static <E extends ErsTamableVehicle<?>> void tick(
            ServerLevel level, E mob, Brain<E> brain, boolean canFight, Function<E, Activity> chooseActivity) {
        // Target goals retain their priority. Only rewrite memory when their selection changes.
        LivingEntity enemy = canFight ? mob.getTarget() : null;
        if (enemy != null && (!enemy.isAlive() || mob.isAlliedTo(enemy))) enemy = null;
        if (brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) != enemy) {
            if (enemy == null) brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            else brain.setMemory(MemoryModuleType.ATTACK_TARGET, enemy);
        }
        // The retreat goal owns navigation until it releases MOVE.
        Activity next = mob.isRetreatingFromHighGround() ? Activity.REST : chooseActivity.apply(mob);
        // Changing activities alone leaves running behaviors alive. Release navigation before takeover.
        if (!brain.isActive(next)) {
            brain.stopAll(level, mob);
            brain.setActiveActivityIfPossible(next);
        }
        brain.tick(level, mob);
    }
}
