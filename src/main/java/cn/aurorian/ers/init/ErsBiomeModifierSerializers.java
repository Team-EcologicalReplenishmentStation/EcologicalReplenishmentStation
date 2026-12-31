package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.data.BiomeSpawnCostModifier;
import cn.aurorian.ers.data.ConfigurableAddSpawnsBiomeModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsBiomeModifierSerializers {
    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS = DeferredRegister.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, EcologicalReplenishmentStation.MODID);

    private static boolean isInitialised = false;

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<BiomeSpawnCostModifier>> ADD_MOB_SPAWN_COST =
            SERIALIZERS.register("add_mob_spawn_cost", BiomeSpawnCostModifier::makeCodec);
    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<ConfigurableAddSpawnsBiomeModifier>> CONFIGURABLE_ADD_SPAWNS =
            SERIALIZERS.register("configurable_add_spawns", () -> ConfigurableAddSpawnsBiomeModifier.CODEC);

    /**
     * Registers the {@link DeferredRegister} instance with the mod event bus.
     *
     * <p>This should be called during mod construction.
     *
     * @param modEventBus The mod event bus
     */
    public static void register(final IEventBus modEventBus) {
        if (isInitialised) {
            throw new IllegalStateException("Already initialised");
        }

        SERIALIZERS.register(modEventBus);

        isInitialised = true;
    }
}
