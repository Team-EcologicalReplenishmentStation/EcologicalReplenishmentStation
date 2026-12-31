package cn.aurorian.ers.entity.creatures.pterochirusdux.ai;

import cn.aurorian.ers.entity.ai.brain.ErsFlyableBrain;
import cn.aurorian.ers.entity.ai.brain.ErsVehicleBrain;
import cn.aurorian.ers.entity.ai.goal.MobWanderGoal;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import com.mojang.serialization.Dynamic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;

public final class PterochirusDuxBrain {
    private static final ErsFlyableBrain<PterochirusDuxEntity> FLIGHT = new ErsFlyableBrain<>(
            new ErsVehicleBrain.Follow(1.6, 8, 4, true), new ErsFlyableBrain.AirFollow(1, 16, 10));

    public static Brain.Provider<PterochirusDuxEntity> provider() {
        return FLIGHT.provider();
    }

    public static Brain<PterochirusDuxEntity> create(PterochirusDuxEntity mob, Dynamic<?> data) {
        return FLIGHT.create(mob, data, new PterochirusDuxMeleeAttackGoal(mob, 1.25, false), 8,
                new MobWanderGoal(mob, 1));
    }

    public static void tick(ServerLevel level, PterochirusDuxEntity mob) {
        FLIGHT.tick(level, mob, mob.getBrain(), mob.isMature());
    }
}
