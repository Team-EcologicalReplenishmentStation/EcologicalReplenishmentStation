package cn.aurorian.oasis.data;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.world.UmbrellaForestWorldgen;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class OasisBiomeTagProvider extends BiomeTagsProvider {
    public OasisBiomeTagProvider(
            PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper helper) {
        super(output, lookup, Oasis.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BiomeTags.IS_OVERWORLD).add(UmbrellaForestWorldgen.GIANT_UMBRELLA_TREE_FOREST);
        tag(BiomeTags.IS_FOREST).add(UmbrellaForestWorldgen.GIANT_UMBRELLA_TREE_FOREST);
    }
}
