package cn.aurorian.oasis.data.loot;

import cn.aurorian.oasis.init.OasisBlocks;
import net.minecraft.data.loot.packs.VanillaBlockLoot;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class OasisBlockLoot extends VanillaBlockLoot {
    public OasisBlockLoot(HolderLookup.Provider registries) {
        super(registries);
    }

    @Override
    protected void generate() {
        this.dropSelf(OasisBlocks.UMBRELLA_TREE.get());
        this.dropSelf(OasisBlocks.UMBRELLA_TREE_WOOD.get());
        this.add(
                OasisBlocks.UMBRELLA_TREE_LEAVES.get(),
                block -> this.createLeavesDrops(block, OasisBlocks.UMBRELLA_TREE.get(), NORMAL_LEAVES_SAPLING_CHANCES));

        this.add(
                OasisBlocks.DUROVELA_SPECIMEN.get(),
                block -> this.createSingleItemTable(OasisBlocks.DUROVELA_SPECIMEN.get()));
        this.add(
                OasisBlocks.CLYDEROTUNDA_SPECIMEN.get(),
                block -> this.createSingleItemTable(OasisBlocks.CLYDEROTUNDA_SPECIMEN.get()));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return OasisBlocks.BLOCKS.getEntries().stream().map(holder -> (Block) holder.value())::iterator;
    }
}
