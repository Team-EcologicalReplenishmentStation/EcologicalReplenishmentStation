package cn.aurorian.oasis.data;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.block.UmbrellaTreeBlock;
import cn.aurorian.oasis.init.OasisBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class OasisBlockStateProvider extends BlockStateProvider {

    public OasisBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Oasis.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        axisBlock(
                (UmbrellaTreeBlock) OasisBlocks.UMBRELLA_TREE.get(),
                modLoc("block/umbrella_tree"),
                modLoc("block/umbrella_tree"));
        axisBlock(
                (UmbrellaTreeBlock) OasisBlocks.UMBRELLA_TREE_WOOD.get(),
                modLoc("block/umbrella_tree_wood"),
                modLoc("block/umbrella_tree_wood"));
        simpleBlock(
                OasisBlocks.UMBRELLA_TREE_LEAVES.get(),
                models().withExistingParent("umbrella_tree_leaves", mcLoc("block/leaves"))
                        .texture("all", modLoc("block/umbrella_tree_leaves"))
                        .renderType("cutout_mipped"));
    }
}
