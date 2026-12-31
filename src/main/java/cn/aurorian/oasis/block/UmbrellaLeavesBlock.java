package cn.aurorian.oasis.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Extended leaf support, including face, edge and corner connections in authored canopies. */
public class UmbrellaLeavesBlock extends LeavesBlock {
    public static final int MAX_DISTANCE = 32;
    public static final IntegerProperty SUPPORT_DISTANCE = IntegerProperty.create("support_distance", 1, MAX_DISTANCE);

    public UmbrellaLeavesBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SUPPORT_DISTANCE, MAX_DISTANCE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SUPPORT_DISTANCE);
    }

    public static BlockState withDistance(BlockState state, int distance) {
        return state.setValue(SUPPORT_DISTANCE, distance).setValue(DISTANCE, Math.min(7, distance));
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // Also revisit supported leaves after a neighboring chunk loads back in.
        return !state.getValue(PERSISTENT);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState updated = withDistance(state, supportDistance(state, level, pos));
        if (!updated.equals(state)) {
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            scheduleAround(level, pos);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Recheck immediately so a pending scheduled update cannot cause premature decay.
        BlockState updated = withDistance(state, supportDistance(state, level, pos));
        if (!updated.equals(state)) {
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            scheduleAround(level, pos);
        }
        if (!updated.getValue(PERSISTENT) && updated.getValue(SUPPORT_DISTANCE) == MAX_DISTANCE) {
            super.randomTick(updated, level, pos, random);
        }
    }

    private static int supportDistance(BlockState state, Level level, BlockPos pos) {
        int distance = MAX_DISTANCE;
        boolean unknown = false;
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    BlockPos neighbor = pos.offset(x, y, z);
                    if (level.isOutsideBuildHeight(neighbor)) continue;
                    if (!level.hasChunkAt(neighbor)) {
                        unknown = true;
                        continue;
                    }
                    BlockState adjacent = level.getBlockState(neighbor);
                    if (adjacent.is(BlockTags.LOGS)) return 1;
                    if (adjacent.hasProperty(SUPPORT_DISTANCE)) {
                        distance = Math.min(distance, adjacent.getValue(SUPPORT_DISTANCE) + 1);
                    }
                }
            }
        }
        // An unloaded chunk is not evidence that a support was cut.
        return unknown ? Math.min(distance, state.getValue(SUPPORT_DISTANCE)) : distance;
    }

    public static void scheduleAround(LevelAccessor level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos neighbor = pos.offset(x, y, z);
                    if (!level.hasChunkAt(neighbor)) continue;
                    BlockState state = level.getBlockState(neighbor);
                    if (state.getBlock() instanceof UmbrellaLeavesBlock)
                        level.scheduleTick(neighbor, state.getBlock(), 1);
                }
            }
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide && state.getBlock() != old.getBlock()) scheduleAround(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (!level.isClientSide && state.getBlock() != next.getBlock()) scheduleAround(level, pos);
    }
}
