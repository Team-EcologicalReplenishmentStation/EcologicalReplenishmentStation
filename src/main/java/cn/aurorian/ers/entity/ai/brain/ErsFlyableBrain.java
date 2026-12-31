package cn.aurorian.ers.entity.ai.brain;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;

/** Share the configuration per species. Each create call installs fresh behaviors for one entity. */
public final class ErsFlyableBrain<E extends ErsFlyableVehicle<?>> {
    static final int TAKEOFF_CLEARANCE = 10;
    private static final int LANDING_COOLDOWN = 80;

    public record AirFollow(double speed, double start, double stop) {}

    private final ErsVehicleBrain.Follow ground;
    private final AirFollow air;
    private final Function<E, Activity> selector = this::chooseActivity;

    public ErsFlyableBrain(ErsVehicleBrain.Follow ground, AirFollow air) {
        this.ground = ground;
        this.air = air;
    }

    public Brain.Provider<E> provider() {
        return Brain.provider(List.of(MemoryModuleType.ATTACK_TARGET, CRUISE_TARGET.get(), LANDING_TARGET.get(),
                TAKEOFF_COOLDOWN.get(), WANTS_TO_FLY.get(), WANTS_TO_LAND.get()), List.of(FLYABLE_TAKEOFF.get()));
    }

    public Brain<E> create(E mob, Dynamic<?> data, Goal melee, float lookRange, Goal... idleMovement) {
        var brain = provider().makeBrain(data);
        ErsVehicleBrain.registerCommon(brain, mob, melee, ground, lookRange, idleMovement);
        registerFlight(brain);
        return brain;
    }

    public void registerFlight(Brain<E> brain) {
        for (Activity activity : List.of(CRUISE.get(), AIR_FOLLOW.get(), LAND.get())) {
            brain.addActivity(activity, 0, ImmutableList.of(new ErsFlightBehavior<E>(activity, air)));
        }
    }

    public void tick(ServerLevel level, E mob, Brain<E> brain, boolean canFight) {
        tick(level, mob, brain, canFight, false);
    }

    /** Yield movement to an active species-specific goal, such as food temptation. */
    public void tick(ServerLevel level, E mob, Brain<E> brain, boolean canFight, boolean yieldMovement) {
        if (!mob.isFlying() && !mob.isAiTakingOff()
                && (brain.isActive(LAND.get()) || brain.isActive(CRUISE.get()) || brain.isActive(AIR_FOLLOW.get()))) {
            brain.setMemoryWithExpiry(TAKEOFF_COOLDOWN.get(), true, LANDING_COOLDOWN);
        }
        ErsVehicleBrain.tick(level, mob, brain, canFight, yieldMovement ? ignored -> Activity.REST : selector);
    }

    private static boolean canFly(ErsFlyableVehicle<?> mob) {
        return mob.isMature() && !mob.isVehicle() && !mob.isPassenger()
                && !mob.isInWaterOrBubble() && !mob.isInLava();
    }

    static boolean canStartWildCruise(ErsFlyableVehicle<?> mob) {
        return !mob.isTame() && canFly(mob) && mob.getCommand() == 0
                && !mob.mightBeSleeping() && mob.getTarget() == null;
    }

    private Activity chooseActivity(E mob) {
        if (mob.isVehicle() || mob.isPassenger()) return Activity.REST;
        var brain = mob.getBrain();
        boolean canFly = canFly(mob);
        boolean airborne = canFly && mob.isFlying();
        if (mob.getCommand() == 1) return airborne ? LAND.get() : Activity.REST;
        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            if (mob.isAiLanding()) mob.beginAiFlight();
            return Activity.FIGHT;
        }

        var owner = ErsVehicleBrain.followOwner(mob);
        if (owner != null) {
            double distance = mob.distanceToSqr(owner);
            boolean far = distance >= air.start() * air.start();
            if (airborne) {
                if (!far && (brain.isActive(LAND.get()) || brain.hasMemoryValue(WANTS_TO_LAND.get()))) {
                    return LAND.get();
                }
                return AIR_FOLLOW.get();
            }
            if (canFly && (mob.isAiTakingOff()
                    || (far && mob.hasAiTakeoffClearance(TAKEOFF_CLEARANCE)))) {
                return AIR_FOLLOW.get();
            }
            if (ground.shouldFollow(mob, owner)) return FOLLOW_OWNER.get();
        }
        if (canStartWildCruise(mob) && (!brain.isActive(LAND.get()) || brain.hasMemoryValue(WANTS_TO_FLY.get()))
                && !brain.hasMemoryValue(WANTS_TO_LAND.get())
                && (airborne || mob.isAiTakingOff() || brain.hasMemoryValue(WANTS_TO_FLY.get()))) return CRUISE.get();
        return airborne ? LAND.get() : Activity.IDLE;
    }
}
