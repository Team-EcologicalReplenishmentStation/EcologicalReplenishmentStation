package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ErsBlockTagProvider extends BlockTagsProvider {
    public ErsBlockTagProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, EcologicalReplenishmentStation.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        cn.aurorian.oasis.data.OasisTreeTags.blocks(this::tag);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ErsBlocks.SOUL_CUBE.get());
        this.tag(BlockTags.NEEDS_DIAMOND_TOOL).add(ErsBlocks.SOUL_CUBE.get());
    }
}
