package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.EnterBlockTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.TameAnimalTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import org.jetbrains.annotations.NotNull;

public class ErsAdvancementProvider extends AdvancementProvider {

    private static final ResourceLocation BACKGROUND_LOCATION =
            EcologicalReplenishmentStation.prefix("textures/block/soul_cube_side.png");

    public ErsAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new ErsAdvancements()));
    }

    private static class ErsAdvancements implements AdvancementProvider.AdvancementGenerator {
        @Override
        public void generate(
                HolderLookup.@NotNull Provider provider,
                @NotNull Consumer<AdvancementHolder> consumer,
                @NotNull ExistingFileHelper existingFileHelper) {
            AdvancementHolder enterWorld = createAdvancement(
                            "enter_world",
                            null,
                            ErsItems.SOUL_CUBE.get(),
                            BACKGROUND_LOCATION,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("entered_world", EnterBlockTrigger.TriggerInstance.entersBlock(Blocks.AIR))
                    .save(consumer, EcologicalReplenishmentStation.MODID + ":enter_world");

            AdvancementHolder swamp_dragon_egg = createAdvancement(
                            "swamp_dragon_egg",
                            enterWorld,
                            ErsItems.SWAMP_DRAGON_EGG.get(),
                            AdvancementType.TASK,
                            true,
                            true,
                            true)
                    .addCriterion(
                            "has_swamp_dragon_egg",
                            net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
                                    ErsItems.SWAMP_DRAGON_EGG.get()))
                    .save(consumer, EcologicalReplenishmentStation.MODID + ":swamp_dragon_egg");
            createAdvancement(
                            "tame_swamp_dragon",
                            swamp_dragon_egg,
                            ErsItems.SWAMP_DRAGON_SADDLE.get(),
                            AdvancementType.TASK,
                            true,
                            true,
                            true)
                    .addCriterion(
                            "tamed_swamp_dragon",
                            TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity()
                                    .of(ErsEntities.DENTISAURUS_LONGIROSTRIS.get())))
                    .save(consumer, EcologicalReplenishmentStation.MODID + ":tame_swamp_dragon");

            AdvancementHolder saevus_egg = createAdvancement(
                            "saevus_egg", enterWorld, ErsItems.SAEVUS_EGG.get(), AdvancementType.TASK, true, true, true)
                    .addCriterion(
                            "has_saevus_egg",
                            net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
                                    ErsItems.SAEVUS_EGG.get()))
                    .save(consumer, EcologicalReplenishmentStation.MODID + ":saevus_egg");
            createAdvancement("tame_saevus", saevus_egg, ErsItems.SAEVUS_SADDLE.get(), AdvancementType.TASK, true, true, true)
                    .addCriterion(
                            "tamed_saevus",
                            TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity()
                                    .of(ErsEntities.TERRIDENSAURUS_SAEVUS.get())))
                    .save(consumer, EcologicalReplenishmentStation.MODID + ":tame_saevus");
        }
    }

    private static Advancement.Builder createAdvancement(
            String name,
            AdvancementHolder parent,
            ItemLike icon,
            ResourceLocation backGround,
            AdvancementType frame,
            boolean showToast,
            boolean announceToChat,
            boolean hidden) {
        Advancement.Builder builder = Advancement.Builder.advancement();
        if (parent != null) {
            builder.parent(parent);
        }
        return builder.display(
                        icon,
                        Component.translatable(
                                "advancements." + EcologicalReplenishmentStation.MODID + "." + name + ".title"),
                        Component.translatable(
                                "advancements." + EcologicalReplenishmentStation.MODID + "." + name + ".desc"),
                        backGround,
                        frame,
                        showToast,
                        announceToChat,
                        hidden);
    }

    private static Advancement.Builder createAdvancement(
            String name,
            AdvancementHolder parent,
            ItemLike icon,
            AdvancementType frame,
            boolean showToast,
            boolean announceToChat,
            boolean hidden) {
        return createAdvancement(name, parent, icon, null, frame, showToast, announceToChat, hidden);
    }
}
