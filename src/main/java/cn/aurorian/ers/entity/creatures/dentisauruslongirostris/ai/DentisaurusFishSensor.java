package cn.aurorian.ers.entity.creatures.dentisauruslongirostris.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.AbstractFish;

public final class DentisaurusFishSensor extends Sensor<DentisaurusLongirostrisEntity> {
    public DentisaurusFishSensor() {
        super(20);
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(NEAREST_FISH.get(), UNREACHABLE_FISH.get());
    }

    public static boolean canHunt(DentisaurusLongirostrisEntity mob) {
        return mob.getCommand() == 0 && mob.getControllingPassenger() == null && !mob.isPassenger()
                && !mob.isRestingForSleep() && !mob.isCatchingFish() && mob.getHunger() < 50
                && (mob.isInWater() || mob.updateSkyBrightness() > 4);
    }

    @Override
    protected void doTick(ServerLevel level, DentisaurusLongirostrisEntity mob) {
        var brain = mob.getBrain();
        if (mob.getTarget() != null || !canHunt(mob)) return;
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        var blocked = brain.getMemory(UNREACHABLE_FISH.get()).orElse(null);
        var conditions = TargetingConditions.forCombat().range(range).selector(fish -> fish != blocked);
        var fish = level.getNearestEntity(AbstractFish.class, conditions, mob, mob.getX(), mob.getEyeY(),
                mob.getZ(), mob.getBoundingBox().inflate(range, 4, range));
        if (fish != null) brain.setMemoryWithExpiry(NEAREST_FISH.get(), fish, 20);
        else brain.eraseMemory(NEAREST_FISH.get());
    }
}
