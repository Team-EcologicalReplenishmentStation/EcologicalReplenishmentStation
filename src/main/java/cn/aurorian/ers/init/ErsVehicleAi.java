package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.ai.AquicornisForageSensor;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai.CristatodromeusPredatorSensor;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.ai.DentisaurusFishSensor;
import cn.aurorian.ers.entity.ai.brain.ErsTakeoffSensor;
import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ErsVehicleAi {
    private static final DeferredRegister<MemoryModuleType<?>> MEMORIES =
            DeferredRegister.create(Registries.MEMORY_MODULE_TYPE, EcologicalReplenishmentStation.MODID);
    private static final DeferredRegister<SensorType<?>> SENSORS =
            DeferredRegister.create(Registries.SENSOR_TYPE, EcologicalReplenishmentStation.MODID);
    private static final DeferredRegister<Activity> ACTIVITIES =
            DeferredRegister.create(Registries.ACTIVITY, EcologicalReplenishmentStation.MODID);

    public static final Supplier<MemoryModuleType<BlockPos>> DIG_POS =
            MEMORIES.register("dig_pos", () -> new MemoryModuleType<BlockPos>(Optional.empty()));
    public static final Supplier<MemoryModuleType<BlockPos>> BERRY_POS =
            MEMORIES.register("berry_pos", () -> new MemoryModuleType<BlockPos>(Optional.empty()));
    public static final Supplier<MemoryModuleType<BlockPos>> UNREACHABLE_POS =
            MEMORIES.register("unreachable_pos", () -> new MemoryModuleType<BlockPos>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Boolean>> DIG_COOLDOWN =
            MEMORIES.register("dig_cooldown", () -> new MemoryModuleType<>(Optional.of(Codec.BOOL)));
    public static final Supplier<SensorType<AquicornisForageSensor>> AQUICORNIS_FORAGE =
            SENSORS.register("aquicornis_forage", () -> new SensorType<>(AquicornisForageSensor::new));
    public static final Supplier<Activity> FOLLOW_OWNER =
            ACTIVITIES.register("follow_owner", () -> new Activity("ers:follow_owner"));
    public static final Supplier<Activity> CRUISE =
            ACTIVITIES.register("cruise", () -> new Activity("ers:cruise"));
    public static final Supplier<Activity> AIR_FOLLOW =
            ACTIVITIES.register("air_follow", () -> new Activity("ers:air_follow"));
    public static final Supplier<Activity> LAND =
            ACTIVITIES.register("land", () -> new Activity("ers:land"));
    public static final Supplier<MemoryModuleType<Vec3>> CRUISE_TARGET =
            MEMORIES.register("cruise_target", () -> new MemoryModuleType<Vec3>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Vec3>> LANDING_TARGET =
            MEMORIES.register("landing_target", () -> new MemoryModuleType<Vec3>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Boolean>> TAKEOFF_COOLDOWN =
            MEMORIES.register("takeoff_cooldown", () -> new MemoryModuleType<Boolean>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Boolean>> WANTS_TO_FLY =
            MEMORIES.register("wants_to_fly", () -> new MemoryModuleType<Boolean>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Boolean>> WANTS_TO_LAND =
            MEMORIES.register("wants_to_land", () -> new MemoryModuleType<Boolean>(Optional.empty()));
    public static final Supplier<SensorType<ErsTakeoffSensor>> FLYABLE_TAKEOFF =
            SENSORS.register("dux_takeoff", () -> new SensorType<>(ErsTakeoffSensor::new));

    public static final Supplier<MemoryModuleType<AbstractFish>> NEAREST_FISH =
            MEMORIES.register("nearest_fish", () -> new MemoryModuleType<AbstractFish>(Optional.empty()));
    public static final Supplier<MemoryModuleType<AbstractFish>> UNREACHABLE_FISH =
            MEMORIES.register("unreachable_fish", () -> new MemoryModuleType<AbstractFish>(Optional.empty()));
    public static final Supplier<SensorType<DentisaurusFishSensor>> DENTISAURUS_FISH =
            SENSORS.register("dentisaurus_fish", () -> new SensorType<>(DentisaurusFishSensor::new));
    public static final Supplier<Activity> CATCH_FISH =
            ACTIVITIES.register("catch_fish", () -> new Activity("ers:catch_fish"));

    public static final Supplier<MemoryModuleType<Vec3>> LAST_DANGER_POS =
            MEMORIES.register("last_danger_pos", () -> new MemoryModuleType<Vec3>(Optional.empty()));
    public static final Supplier<MemoryModuleType<Boolean>> FLEE_RETRY_COOLDOWN =
            MEMORIES.register("flee_retry_cooldown", () -> new MemoryModuleType<Boolean>(Optional.empty()));
    public static final Supplier<SensorType<CristatodromeusPredatorSensor>> CRISTATODROMEUS_PREDATOR =
            SENSORS.register("cristatodromeus_predator", () -> new SensorType<>(CristatodromeusPredatorSensor::new));

    public static void register(IEventBus bus) {
        MEMORIES.register(bus);
        SENSORS.register(bus);
        ACTIVITIES.register(bus);
    }
}
