package cn.aurorian.ers.item;

import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.init.ErsItems;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

public class ErsMobLargeBucket extends MobBucketItem {
    private final EntityType<?> bucketEntityType;

    public ErsMobLargeBucket(
            EntityType<?> entityType,
            Fluid fluid,
            SoundEvent emptySound,
            Properties properties) {
        super(entityType, fluid, emptySound, properties);
        this.bucketEntityType = entityType;
    }

    @Override
    public void checkExtraContent(Player player, Level level, ItemStack stack, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            release(player, serverLevel, stack, pos);
        }
    }

    private boolean release(Player player, ServerLevel level, ItemStack stack, BlockPos pos) {
        Entity entity = bucketEntityType.create(
                level, EntityType.createDefaultStackConfig(level, stack, null), pos, MobSpawnType.BUCKET, true, false);
        if (!(entity instanceof Bucketable bucketable)) return false;

        // Some ERS creatures restore their UUID from the bucket data.
        bucketable.loadFromBucketTag(stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag());
        bucketable.setFromBucket(true);
        if (!level.addFreshEntity(entity)) return false;
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        return true;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(
            @NotNull Level pLevel, Player pPlayer, @NotNull InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.NONE);
        if (blockhitresult.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(itemstack);
        } else if (blockhitresult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(itemstack);
        } else {
            BlockPos blockpos = blockhitresult.getBlockPos();
            Direction direction = blockhitresult.getDirection();
            BlockPos blockpos1 = blockpos.relative(direction);

            if (pLevel.mayInteract(pPlayer, blockpos) && pPlayer.mayUseItemAt(blockpos1, direction, itemstack)) {
                BlockState blockstate = pLevel.getBlockState(blockpos);
                BlockPos blockpos2 = canBlockContainFluid(pPlayer, pLevel, blockpos, blockstate) ? blockpos : blockpos1;

                if (this.emptyContents(pPlayer, pLevel, blockpos2, blockhitresult, itemstack)) {
                    if (pLevel instanceof ServerLevel serverLevel
                            && !release(pPlayer, serverLevel, itemstack, blockpos2)) {
                        return InteractionResultHolder.fail(itemstack);
                    }

                    if (pPlayer instanceof ServerPlayer) {
                        CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer) pPlayer, blockpos2, itemstack);
                    }

                    pPlayer.awardStat(Stats.ITEM_USED.get(this));

                    // 返回空的大桶（在创造模式下保持原样）
                    return InteractionResultHolder.sidedSuccess(
                            !pPlayer.getAbilities().instabuild ? new ItemStack(ErsItems.LARGE_BUCKET.get()) : itemstack,
                            pLevel.isClientSide());
                } else {
                    return InteractionResultHolder.fail(itemstack);
                }
            } else {
                return InteractionResultHolder.fail(itemstack);
            }
        }
    }

    public static <T extends LivingEntity & Bucketable> Optional<InteractionResult> bucketMobPickup(
            Player player, InteractionHand interactionHand, T entity) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        if (itemstack.getItem() == ErsItems.LARGE_WATER_BUCKET.get() && entity.isAlive()) {
            if (entity instanceof ErsTamable<?> tamable && tamable.isSoul()) {
                return Optional.empty();
            }
            entity.playSound(entity.getPickupSound(), 1.0F, 1.0F);
            ItemStack itemstack1 = entity.getBucketItemStack();
            entity.saveToBucketTag(itemstack1);
            ItemStack itemstack2 = ItemUtils.createFilledResult(itemstack, player, itemstack1, false);
            player.setItemInHand(interactionHand, itemstack2);
            Level level = entity.level();
            if (!level.isClientSide) {
                CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, itemstack1);
            }

            entity.discard();
            return Optional.of(InteractionResult.sidedSuccess(level.isClientSide));
        } else {
            return Optional.empty();
        }
    }
}
