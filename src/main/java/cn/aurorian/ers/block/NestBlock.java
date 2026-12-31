package cn.aurorian.ers.block;

import cn.aurorian.ers.block.be.NestBlockEntity;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.util.TickHelper;
import java.util.UUID;
import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class NestBlock extends BaseEntityBlock {
    public static final MapCodec<NestBlock> CODEC = simpleCodec(properties -> new NestBlock(properties, () -> null));
    private final Supplier<BlockEntityType<NestBlockEntity>> blockEntityType;

    protected static final VoxelShape AABB = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    private static final VoxelShape AABB2 = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    public NestBlock(Properties pProperties, Supplier<BlockEntityType<NestBlockEntity>> blockEntityType) {
        super(pProperties);
        this.blockEntityType = blockEntityType;
    }

    public static void tryScheduleNest(
            ErsTamableVehicle<?> builder, MobSpawnType reason, Block nest, double forwardOffset) {
        if (reason != MobSpawnType.NATURAL || !builder.isMature() || builder.getRandom().nextFloat() >= 0.15F) return;
        if (!(builder.level() instanceof ServerLevel level)) return;
        TickHelper.tickLater(level, 20, () -> {
            if (!builder.isAlive() || builder.level() != level) return;
            double yaw = Math.toRadians(builder.getYRot());
            BlockPos pos = builder.blockPosition().offset(
                    (int) (-Math.sin(yaw) * forwardOffset), 0, (int) (Math.cos(yaw) * forwardOffset));
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).isAir()) return;
            BlockPos below = pos.below();
            if (!level.getBlockState(below).isSolidRender(level, below)) return;
            if (level.setBlock(pos, nest.defaultBlockState(), Block.UPDATE_ALL)
                    && level.getBlockEntity(pos) instanceof NestBlockEntity placed) {
                placed.setBuilderId(builder.getUUID());
            }
        });
    }

    @Override
    public boolean onDestroyedByPlayer(
            BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        // Removal discards the block entity. Read its owner first, but only react to a successful break.
        UUID builderId = level instanceof ServerLevel && level.getBlockEntity(pos) instanceof NestBlockEntity nest
                ? nest.getBuilderId() : null;
        boolean removed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        if (removed && builderId != null && level instanceof ServerLevel server
                && !player.isCreative() && !player.isSpectator() && player.isAlive()
                && server.getEntity(builderId) instanceof ErsTamableVehicle<?> builder
                && builder.isAlive() && !builder.isOwnedBy(player) && !builder.isAlliedTo(player)
                && builder.canAttack(player)) {
            builder.setLastHurtByMob(player);
            builder.setTarget(player);
        }
        return removed;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new NestBlockEntity(blockPos, blockState);
    }

    @Override
    public @NotNull VoxelShape getShape(
            @NotNull BlockState pState,
            @NotNull BlockGetter pLevel,
            @NotNull BlockPos pPos,
            @NotNull CollisionContext pContext) {
        return AABB2;
    }

    public BlockEntityType<NestBlockEntity> getBlockEntityType() {
        return blockEntityType.get();
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}
