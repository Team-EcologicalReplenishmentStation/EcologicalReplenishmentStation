package cn.aurorian.ers.entity.ai.brain;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.schedule.Activity;

public final class ErsTakeoffSensor extends Sensor<ErsFlyableVehicle<?>> {
    public ErsTakeoffSensor() {
        // The former goal rolled every 10–19 alternate-tick checks.
        super(29);
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(WANTS_TO_FLY.get(), TAKEOFF_COOLDOWN.get());
    }

    @Override
    protected void doTick(ServerLevel level, ErsFlyableVehicle<?> mob) {
        var brain = mob.getBrain();
        if (!brain.isActive(Activity.IDLE) || brain.hasMemoryValue(TAKEOFF_COOLDOWN.get())
                || !ErsFlyableBrain.canStartWildCruise(mob) || mob.isFlying()) return;
        if (mob.isOverAiFlightDanger() || (mob.getRandom().nextInt(20) == 0
                && mob.hasAiTakeoffClearance(ErsFlyableBrain.TAKEOFF_CLEARANCE))) {
            brain.setMemoryWithExpiry(WANTS_TO_FLY.get(), true, 2);
        }
    }
}
