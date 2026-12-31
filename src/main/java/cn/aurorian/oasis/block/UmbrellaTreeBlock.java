package cn.aurorian.oasis.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

public class UmbrellaTreeBlock extends RotatedPillarBlock {
    public UmbrellaTreeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide && state.getBlock() != old.getBlock()) UmbrellaLeavesBlock.scheduleAround(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (!level.isClientSide && state.getBlock() != next.getBlock()) UmbrellaLeavesBlock.scheduleAround(level, pos);
    }
}
