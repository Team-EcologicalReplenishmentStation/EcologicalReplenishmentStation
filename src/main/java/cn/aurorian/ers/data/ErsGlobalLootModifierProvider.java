package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.loot.ArchaeologyLootModifier;
import cn.aurorian.ers.loot.StructureFeedLootModifier;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

public class ErsGlobalLootModifierProvider extends GlobalLootModifierProvider {

    public ErsGlobalLootModifierProvider(
            PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, EcologicalReplenishmentStation.MODID);
    }

    @Override
    protected void start() {
        addStructureFeed("ancient_city", "ancient_city");
        addStructureFeed("desert_pyramid", "desert_pyramid");
        addStructureFeed("end_city_treasure", "end_city_treasure");
        addStructureFeed("jungle_temple", "jungle_temple");

        for (String villageTable : List.of(
                "village_armorer",
                "village_butcher",
                "village_cartographer",
                "village_desert_house",
                "village_fisher",
                "village_fletcher",
                "village_mason",
                "village_plains_house",
                "village_savanna_house",
                "village_shepherd",
                "village_snowy_house",
                "village_taiga_house",
                "village_tannery",
                "village_temple",
                "village_toolsmith",
                "village_weaponsmith")) {
            addStructureFeed(villageTable, "village/" + villageTable);
        }

        List<ItemStack> eggAdditions = List.of(
                new ItemStack(ErsItems.SWAMP_DRAGON_EGG.get()),
                new ItemStack(ErsItems.SAEVUS_EGG.get()),
                new ItemStack(ErsItems.DINOSAURIFORMIS_EGG.get()),
                new ItemStack(ErsItems.ANTIQUUS_EGG.get()),
                new ItemStack(ErsItems.BRACHYPTERUS_EGG.get()),
                new ItemStack(ErsItems.DUX_EGG.get()));

        List<ItemStack> oceanEggAdditions = List.of(
                new ItemStack(ErsItems.SWAMP_DRAGON_EGG.get()), new ItemStack(ErsItems.DINOSAURIFORMIS_EGG.get()));

        add(
                "archaeology_desert_pyramid",
                new ArchaeologyLootModifier(
                        new LootItemCondition[] {
                            LootTableIdCondition.builder(
                                            ResourceLocation.withDefaultNamespace("archaeology/desert_pyramid"))
                                    .build()
                        },
                        eggAdditions,
                        2.0f / 98.0f));

        add(
                "archaeology_desert_well",
                new ArchaeologyLootModifier(
                        new LootItemCondition[] {
                            LootTableIdCondition.builder(
                                            ResourceLocation.withDefaultNamespace("archaeology/desert_well"))
                                    .build()
                        },
                        eggAdditions,
                        2.0f / 87.0f));

        add(
                "archaeology_ocean_ruin_warm",
                new ArchaeologyLootModifier(
                        new LootItemCondition[] {
                            LootTableIdCondition.builder(
                                            ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_warm"))
                                    .build()
                        },
                        oceanEggAdditions,
                        2.0f / 92.0f));
    }

    private void addStructureFeed(String name, String table) {
        add(
                "fast_growth_feed_" + name,
                new StructureFeedLootModifier(
                        new LootItemCondition[] {
                            LootTableIdCondition.builder(ResourceLocation.withDefaultNamespace("chests/" + table))
                                    .build()
                        },
                        new ItemStack(ErsItems.FAST_GROWTH_FEED.get()),
                        0.1f));
    }
}
