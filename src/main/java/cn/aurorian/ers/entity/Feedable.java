package cn.aurorian.ers.entity;

import cn.aurorian.ers.quest.CreatureQuests;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Player feeding only. Hunting prey and eating from an inventory never enter this path. */
public interface Feedable {
    EntityType<?> getType();

    default void recordFeeding(Player player) {
        CreatureQuests.fed(player, getType());
    }

    /** Check custom food and interaction conditions. Vanilla breeding still uses Animal.isFood. */
    boolean canFeed(Player player, ItemStack stack);

    /** Apply effects on the server while the original food is still available. */
    void onFeed(Player player, ItemStack stack);

    default ItemStack feedRemainder(ItemStack stack) {
        return ItemStack.EMPTY;
    }

    default boolean tryFeed(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || player.isSpectator() || !canFeed(player, stack)) return false;
        if (!player.level().isClientSide) {
            onFeed(player, stack);
            consumeFood(player, hand, stack, feedRemainder(stack));
        }
        return true;
    }

    default void consumeFood(Player player, InteractionHand hand, ItemStack stack, ItemStack remainder) {
        if (player.level().isClientSide || stack.isEmpty()) return;
        stack.consume(1, player);
        if (!player.getAbilities().instabuild && !remainder.isEmpty()) {
            if (stack.isEmpty()) player.setItemInHand(hand, remainder);
            else if (!player.addItem(remainder)) player.drop(remainder, false);
        }
        recordFeeding(player);
    }
}
