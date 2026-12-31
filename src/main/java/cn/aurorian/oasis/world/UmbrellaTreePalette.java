package cn.aurorian.oasis.world;

import cn.aurorian.oasis.block.UmbrellaLeavesBlock;
import cn.aurorian.oasis.init.OasisBlocks;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Runtime palette conversion and initial support distances; source NBT remains untouched. */
public final class UmbrellaTreePalette {
    private UmbrellaTreePalette() {}

    public static boolean isWood(BlockState state) {
        return state.is(OasisBlocks.UMBRELLA_TREE.get())
                || state.is(OasisBlocks.UMBRELLA_TREE_WOOD.get())
                || state.is(Blocks.BIRCH_WOOD)
                || state.is(Blocks.BIRCH_LOG)
                || state.is(Blocks.STRIPPED_BIRCH_WOOD)
                || state.is(Blocks.STRIPPED_BIRCH_LOG);
    }

    public static boolean isLeaves(BlockState state) {
        return state.is(OasisBlocks.UMBRELLA_TREE_LEAVES.get())
                || state.is(Blocks.MANGROVE_LEAVES)
                || state.is(Blocks.BIRCH_LEAVES);
    }

    public static Map<BlockPos, BlockState> prepare(Map<BlockPos, BlockState> source) {
        Map<BlockPos, BlockState> result = new LinkedHashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        source.forEach((pos, original) -> {
            BlockState state = original;
            if (isWood(state)) {
                // Rebuild the shell after module composition, including newly inserted joints.
                boolean interior = true;
                for (Direction direction : Direction.values()) {
                    BlockState adjacent = source.get(pos.relative(direction));
                    if (adjacent == null || !isWood(adjacent)) {
                        interior = false;
                        break;
                    }
                }
                state = (interior ? OasisBlocks.UMBRELLA_TREE_WOOD : OasisBlocks.UMBRELLA_TREE)
                        .get()
                        .defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS, original.getValue(RotatedPillarBlock.AXIS));
            } else if (isLeaves(state)) {
                state = OasisBlocks.UMBRELLA_TREE_LEAVES
                        .get()
                        .defaultBlockState()
                        .setValue(LeavesBlock.PERSISTENT, false)
                        .setValue(LeavesBlock.WATERLOGGED, original.getValue(LeavesBlock.WATERLOGGED));
            }
            result.put(pos, state);
            if (isWood(state)) queue.add(pos);
        });
        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            BlockState state = result.get(pos);
            int distance = isWood(state) ? 1 : state.getValue(UmbrellaLeavesBlock.SUPPORT_DISTANCE) + 1;
            if (distance >= UmbrellaLeavesBlock.MAX_DISTANCE) continue;
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        BlockPos next = pos.offset(x, y, z);
                        BlockState leaf = result.get(next);
                        if (leaf != null
                                && leaf.is(OasisBlocks.UMBRELLA_TREE_LEAVES.get())
                                && leaf.getValue(UmbrellaLeavesBlock.SUPPORT_DISTANCE) > distance) {
                            result.put(next, UmbrellaLeavesBlock.withDistance(leaf, distance));
                            queue.addLast(next);
                        }
                    }
                }
            }
        }
        for (BlockState state : result.values()) {
            if (state.is(OasisBlocks.UMBRELLA_TREE_LEAVES.get())
                    && state.getValue(UmbrellaLeavesBlock.SUPPORT_DISTANCE) == UmbrellaLeavesBlock.MAX_DISTANCE) {
                throw new IllegalStateException("树冠存在未连接木质支撑的叶片，已取消生成。");
            }
        }
        return result;
    }
}
