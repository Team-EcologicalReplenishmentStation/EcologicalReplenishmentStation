package cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;
import static net.minecraft.world.entity.ai.memory.MemoryModuleType.AVOID_TARGET;

import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.EosuchosaurusAntiquusEntity;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public final class CristatodromeusPredatorSensor extends Sensor<CristatodromeusBrachypterusEntity> {
    public static final double RANGE = 16;
    private static final int INTERVAL = 5;
    private static final int MEMORY_TICKS = 60;
    private final TargetingConditions visiblePredator = TargetingConditions.forCombat()
            .range(RANGE).selector(CristatodromeusPredatorSensor::isPredator);

    public CristatodromeusPredatorSensor() {
        super(INTERVAL);
    }

    public static boolean isPredator(LivingEntity entity) {
        return entity instanceof TerridensaurusSaevusEntity
                || entity instanceof DentisaurusLongirostrisEntity
                || entity instanceof EosuchosaurusAntiquusEntity;
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(AVOID_TARGET, LAST_DANGER_POS.get(), FLEE_RETRY_COOLDOWN.get());
    }

    @Override
    protected void doTick(ServerLevel level, CristatodromeusBrachypterusEntity mob) {
        if (CristatodromeusBrain.isControlled(mob)) return;
        // Keep one scan per second while asleep, regardless of the sensor's randomized tick offset.
        if (mob.mightBeSleeping() && (mob.tickCount / INTERVAL) % 4 != 0) return;
        var brain = mob.getBrain();
        var predator = level.getNearestEntity(LivingEntity.class, visiblePredator, mob,
                mob.getX(), mob.getEyeY(), mob.getZ(), mob.getBoundingBox().inflate(RANGE, 3, RANGE));
        if (predator == null) {
            // Continue away from the last sighting without tracking a hidden predator.
            brain.eraseMemory(AVOID_TARGET);
            return;
        }
        mob.alertToDanger();
        if (!brain.isMemoryValue(AVOID_TARGET, predator)) brain.eraseMemory(FLEE_RETRY_COOLDOWN.get());
        brain.setMemoryWithExpiry(AVOID_TARGET, predator, INTERVAL + 1);
        brain.setMemoryWithExpiry(LAST_DANGER_POS.get(), predator.position(), MEMORY_TICKS);
    }
}
