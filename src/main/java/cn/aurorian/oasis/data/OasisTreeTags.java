package cn.aurorian.oasis.data;

import cn.aurorian.oasis.init.OasisBlocks;
import cn.aurorian.oasis.init.OasisItems;
import java.util.function.Function;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Shared tag providers call here so each vanilla tag file has only one writer. */
public final class OasisTreeTags {
    private OasisTreeTags() {}

    public static void blocks(Function<TagKey<Block>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block>> tag) {
        tag.apply(BlockTags.LOGS_THAT_BURN).add(OasisBlocks.UMBRELLA_TREE.get(), OasisBlocks.UMBRELLA_TREE_WOOD.get());
        tag.apply(BlockTags.MINEABLE_WITH_AXE)
                .add(OasisBlocks.UMBRELLA_TREE.get(), OasisBlocks.UMBRELLA_TREE_WOOD.get());
        tag.apply(BlockTags.LEAVES).add(OasisBlocks.UMBRELLA_TREE_LEAVES.get());
    }

    public static void items(Function<TagKey<Item>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item>> tag) {
        tag.apply(ItemTags.LOGS_THAT_BURN).add(OasisItems.UMBRELLA_TREE.get(), OasisItems.UMBRELLA_TREE_WOOD.get());
        tag.apply(ItemTags.LEAVES).add(OasisItems.UMBRELLA_TREE_LEAVES.get());
    }
}
