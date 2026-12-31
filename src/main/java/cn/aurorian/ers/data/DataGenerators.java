package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.data.language.ErsChineseLanguageProvider;
import cn.aurorian.ers.data.language.ErsEnglishLanguageProvider;
import cn.aurorian.oasis.data.OasisItemModelProvider;
import cn.aurorian.oasis.data.OasisLanguageProvider;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper helper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new ErsItemModelProvider(output, helper));

        generator.addProvider(event.includeServer(), new ErsRecipeProvider(output, lookupProvider));
        generator.addProvider(event.includeClient(), new ErsEnglishLanguageProvider(output));
        generator.addProvider(event.includeClient(), new ErsChineseLanguageProvider(output));
        generator.addProvider(event.includeClient(), new OasisLanguageProvider(output, false));
        generator.addProvider(event.includeClient(), new OasisLanguageProvider(output, true));
        generator.addProvider(
                event.includeClient(), new cn.aurorian.oasis.data.OasisBlockStateProvider(output, helper));
        ModDatapackEntries datapackEntries = new ModDatapackEntries(output, lookupProvider);
        generator.addProvider(event.includeServer(), datapackEntries);
        generator.addProvider(
                event.includeServer(),
                new cn.aurorian.oasis.data.OasisBiomeTagProvider(
                        output, datapackEntries.getRegistryProvider(), helper));
        generator.addProvider(event.includeClient(), new ErsSoundDefinitionProvider(output, helper));
        generator.addProvider(event.includeServer(), new ErsLootTableProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new ErsGlobalLootModifierProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new ErsAdvancementProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new ErsDamageTypeTagsProvider(output, lookupProvider, helper));

        generator.addProvider(event.includeClient(), new OasisItemModelProvider(output, helper));

        ErsBlockTagProvider blockTagsProvider = new ErsBlockTagProvider(output, lookupProvider, helper);
        generator.addProvider(event.includeServer(), blockTagsProvider);
        generator.addProvider(
                event.includeServer(),
                new ErsItemTagProvider(output, lookupProvider, blockTagsProvider.contentsGetter(), helper));
        ErsEntityTypeTagsProvider entityTypeTagsProvider =
                new ErsEntityTypeTagsProvider(output, lookupProvider, EcologicalReplenishmentStation.MODID, helper);
        generator.addProvider(event.includeServer(), entityTypeTagsProvider);
    }
}
