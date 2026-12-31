package cn.aurorian.ers.block;

import cn.aurorian.ers.quest.CreatureQuests;
import cn.aurorian.ers.block.be.ArtificialNestBlockEntity;
import cn.aurorian.ers.init.ErsBlockEntities;
import cn.aurorian.ers.item.egg.ErsEgg;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ArtificialNestBlock extends BaseEntityBlock {
    public static final MapCodec<ArtificialNestBlock> CODEC = simpleCodec(ArtificialNestBlock::new);
    public ArtificialNestBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    private static final VoxelShape AABB2 = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new ArtificialNestBlockEntity(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            @NotNull Level pLevel, @NotNull BlockState pState, @NotNull BlockEntityType<T> pBlockEntityType) {
        return createTickerHelper(
                pBlockEntityType, ErsBlockEntities.ARTIFICIAL_NEST_BLOCK_ENTITY.get(), ArtificialNestBlockEntity::tick);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @NotNull VoxelShape getShape(
            @NotNull BlockState pState,
            @NotNull BlockGetter pLevel,
            @NotNull BlockPos pPos,
            @NotNull CollisionContext pContext) {
        return AABB2;
    }

    @Override
    public void onRemove(
            BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity tileEntity = level.getBlockEntity(pos);
            if (tileEntity instanceof ArtificialNestBlockEntity entity) {
                if (!entity.getEgg().isEmpty())
                    level.addFreshEntity(new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), entity.getEgg()));
                level.updateNeighbourForOutputSignal(pos, this);
            }

            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull Player player,
            @NotNull BlockHitResult pHit) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof ErsEgg<?> egg) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            } else {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof ArtificialNestBlockEntity nest) {
                    if (nest.getEgg().isEmpty()) {
                        level.playSound(
                                player,
                                pos,
                                net.minecraft.sounds.SoundEvents.TURTLE_EGG_CRACK,
                                player.getSoundSource(),
                                0.7F,
                                0.9F + level.random.nextFloat() * 0.2F);
                        nest.setEgg(stack.copy());
                        CreatureQuests.placedEgg(player, egg);
                        if (!player.getAbilities().instabuild) stack.shrink(1);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }
}
