package cn.aurorian.ers.item.equipment;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

public abstract class MountEquipmentItem extends Item implements MountEquipment {

    public MountEquipmentItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack pStack,
            @NotNull TooltipContext pContext,
            @NotNull List<Component> pTooltipComponents,
            @NotNull TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pContext, pTooltipComponents, pIsAdvanced);
        var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this);
        if (key != null) {
            pTooltipComponents.add(Component.translatable("tooltip." + key.getNamespace() + "." + key.getPath())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
