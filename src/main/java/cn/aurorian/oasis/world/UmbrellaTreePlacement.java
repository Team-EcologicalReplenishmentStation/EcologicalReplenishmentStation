package cn.aurorian.oasis.world;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Command placement stays atomic: validate the entire plan before changing the world. */
final class UmbrellaTreePlacement {
    private UmbrellaTreePlacement() {}

    static int place(LevelAccessor level, BlockPos origin, Map<BlockPos, BlockState> plan, boolean buriedRoots) {
        for (var entry : plan.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
                throw new IllegalStateException("树超出世界高度或边界，请换一个生成位置。");
            }
            BlockState old = level.getBlockState(pos);
            boolean root = buriedRoots
                    && pos.getY() < origin.getY()
                    && UmbrellaTreePalette.isWood(state)
                    && old.is(BlockTags.DIRT);
            if (!old.equals(state)
                    && ((!old.canBeReplaced() && !root)
                            || !old.getFluidState().isEmpty()
                            || level.getBlockEntity(pos) != null)) {
                throw new IllegalStateException("树的放置范围内有障碍，请在开阔地面生成；脚下位置对应树根底部。");
            }
        }
        int count = 0;
        for (var entry : plan.entrySet()) {
            if (level.setBlock(entry.getKey(), entry.getValue(), 2)) count++;
        }
        return count;
    }
}
