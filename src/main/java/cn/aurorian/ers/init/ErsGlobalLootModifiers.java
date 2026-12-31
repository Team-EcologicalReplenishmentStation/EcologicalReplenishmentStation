package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.loot.ArchaeologyLootModifier;
import cn.aurorian.ers.loot.StructureFeedLootModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsGlobalLootModifiers {

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS = DeferredRegister.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EcologicalReplenishmentStation.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ArchaeologyLootModifier>> ARCHAEOLOGY_LOOT_MODIFIER =
            SERIALIZERS.register("archaeology_loot_modifier", () -> ArchaeologyLootModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<StructureFeedLootModifier>> STRUCTURE_FEED_LOOT_MODIFIER =
            SERIALIZERS.register("structure_feed_loot_modifier", () -> StructureFeedLootModifier.CODEC);

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
