package cn.aurorian.oasis.item;

import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import cn.aurorian.oasis.init.OasisEntities;
import cn.aurorian.oasis.init.OasisItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class CaeruleusItem extends Item {
    public static final int GROWTH_TICKS = 20 * 60 * 20;
    private final boolean baby;

    public CaeruleusItem(boolean baby, Properties properties) {
        super(properties);
        this.baby = baby;
    }

    public static ItemStack capture(CaeruleusEntity entity) {
        ItemStack stack = new ItemStack(OasisItems.CAERULEUS.get());
        storeEntity(stack, entity);
        return stack;
    }

    public static void storeEntity(ItemStack stack, CaeruleusEntity entity) {
        CompoundTag data = new CompoundTag();
        entity.addAdditionalSaveData(data);
        data.remove("DistractionTicks");
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put("Rabbit", data));
        if (entity.hasCustomName()) stack.set(DataComponents.CUSTOM_NAME, entity.getCustomName());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (baby) return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (!player.mayUseItemAt(context.getClickedPos().relative(context.getClickedFace()),
                context.getClickedFace(), context.getItemInHand())) return InteractionResult.FAIL;
        CaeruleusEntity rabbit = OasisEntities.CAERULEUS.get().create(level);
        if (rabbit == null) return InteractionResult.FAIL;
        ItemStack stack = context.getItemInHand();
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("Rabbit")) rabbit.readAdditionalSaveData(tag.getCompound("Rabbit"));
        rabbit.setAge(Math.max(0, rabbit.getAge()));
        if (stack.has(DataComponents.CUSTOM_NAME)) rabbit.setCustomName(stack.getHoverName());
        Vec3 pos = context.getClickLocation().relative(context.getClickedFace(), 0.35);
        rabbit.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0);
        if (!level.noCollision(rabbit) || !level.getWorldBorder().isWithinBounds(rabbit.getBoundingBox())) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            if (!level.addFreshEntity(rabbit)) return InteractionResult.FAIL;
            rabbit.releaseAsDecoy(player);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!baby || level.isClientSide || !(entity instanceof Player player) || player.tickCount % 20 != 0) return;
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int growth = Math.min(GROWTH_TICKS, tag.getInt("GrowthTicks") + 20);
        if (growth < GROWTH_TICKS) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putInt("GrowthTicks", growth));
            return;
        }
        ItemStack adult = new ItemStack(OasisItems.CAERULEUS.get());
        adult.applyComponents(stack.getComponents());
        CustomData.update(DataComponents.CUSTOM_DATA, adult, data -> data.remove("GrowthTicks"));
        // Inventory ticks include the offhand slot; replace the same slot without needing spare space.
        player.getInventory().setItem(slot, adult);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(baby ? "tooltip.oasis.caeruleus_baby" : "tooltip.oasis.caeruleus"));
        if (baby) {
            int grown = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("GrowthTicks");
            lines.add(Component.translatable("tooltip.oasis.caeruleus_growth", Math.max(0, (GROWTH_TICKS - grown + 1199) / 1200)));
        }
    }
}
