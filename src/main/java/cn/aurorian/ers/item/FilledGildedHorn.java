package cn.aurorian.ers.item;

import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.init.ErsItems;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

public class FilledGildedHorn extends Item {
    public FilledGildedHorn(Properties pProperties) {
        super(pProperties);
    }

    public void checkExtraContent(@Nullable Player pPlayer, Level pLevel, ItemStack pContainerStack, BlockPos pPos) {
        if (pLevel instanceof ServerLevel serverLevel) {
            this.release(pPlayer, serverLevel, pContainerStack, pPos);
        }
    }

    private boolean release(@Nullable Player player, ServerLevel level, ItemStack stack, BlockPos pos) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("EntityType"));
        if (id == null) return false;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
        Entity entity = type.create(
                level,
                EntityType.createDefaultStackConfig(level, stack, null),
                pos,
                MobSpawnType.BUCKET,
                true,
                false);
        if (!(entity instanceof ErsTamable<?> tamable)) return false;

        // The parent UUID must match in the spawn packet and in all sub-hitboxes.
        tamable.readAdditionalSaveData(tag);
        if (!level.addFreshEntity(tamable)) return false;
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        return true;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(
            @NotNull Level pLevel, Player pPlayer, @NotNull InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        CompoundTag tag = itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        if (!tag.contains("EntityType")) {
            return InteractionResultHolder.pass(itemstack);
        }

        BlockHitResult blockhitresult =
                getPlayerPOVHitResult(pLevel, pPlayer, net.minecraft.world.level.ClipContext.Fluid.NONE);
        if (blockhitresult.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(itemstack);
        } else if (blockhitresult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(itemstack);
        } else {
            BlockPos blockpos = blockhitresult.getBlockPos();
            Direction direction = blockhitresult.getDirection();
            BlockPos blockpos1 = blockpos.relative(direction);
            if (pLevel.mayInteract(pPlayer, blockpos) && pPlayer.mayUseItemAt(blockpos1, direction, itemstack)) {
                if (!(pLevel instanceof ServerLevel serverLevel)) {
                    return InteractionResultHolder.success(itemstack);
                }
                if (!this.release(pPlayer, serverLevel, itemstack, blockpos)) {
                    return InteractionResultHolder.fail(itemstack);
                }
                pPlayer.awardStat(Stats.ITEM_USED.get(this));
                return InteractionResultHolder.consume(getEmptySuccessItem(itemstack, pPlayer));
            } else {
                return InteractionResultHolder.fail(itemstack);
            }
        }
    }

    public static ItemStack getEmptySuccessItem(ItemStack pBucketStack, Player pPlayer) {
        return !pPlayer.getAbilities().instabuild ? new ItemStack(ErsItems.GILDED_HORN.get()) : pBucketStack;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack pStack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack pStack,
            @NotNull TooltipContext pContext,
            @NotNull List<Component> pTooltipComponents,
            @NotNull TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pContext, pTooltipComponents, pIsAdvanced);
        appendStoredEntityTooltip(pStack, pTooltipComponents);
    }

    static void appendStoredEntityTooltip(ItemStack stack, List<Component> tooltip) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.contains("EntityType")) {
            return;
        }
        MutableComponent entityType = Component.translatable(BuiltInRegistries.ENTITY_TYPE
                .get(ResourceLocation.parse(tag.getString("EntityType")))
                .getDescriptionId());
        tooltip.add(entityType.withStyle(ChatFormatting.GRAY));

        int ageInDays = tag.getInt("AgeTicks") / 24000;
        tooltip.add(Component.translatable("tooltip.ers.age", ageInDays));
    }

    public static <T extends ErsTamable<?>> Optional<InteractionResult> hornPickup(
            Player player, InteractionHand interactionHand, T entity) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        if (itemstack.getItem() == ErsItems.GILDED_HORN.get() && entity.isAlive() && !entity.isSoul()) {
            ItemStack itemstack1 = new ItemStack(ErsItems.FILLED_GILDED_HORN.get());
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack1, data -> {
                entity.addAdditionalSaveData(data);
                data.putString(
                            "EntityType",
                            BuiltInRegistries.ENTITY_TYPE
                                    .getKey(entity.getType())
                                    .toString());
            });
            ItemStack itemstack2 = ItemUtils.createFilledResult(itemstack, player, itemstack1, false);
            player.setItemInHand(interactionHand, itemstack2);
            Level level = entity.level();
            entity.discard();
            return Optional.of(InteractionResult.sidedSuccess(level.isClientSide));
        } else {
            return Optional.empty();
        }
    }
}
