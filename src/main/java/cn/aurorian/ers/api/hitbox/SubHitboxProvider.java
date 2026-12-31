package cn.aurorian.ers.api.hitbox;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

/** Implement on any entity, including a GeckoLib GeoEntity. No base class is required. */
public interface SubHitboxProvider {
    SubHitboxManager getSubHitboxes();

    /** Whether area attacks must overlap a child instead of the parent's movement box. */
    default boolean usesOnlySubHitboxesForAttacks() { return false; }

    /** Advances animation inputs after the parent's server tick, even between collision box updates. */
    default void tickSubHitboxState() {}

    /** Called at the manager's configured interval (every server tick by default), before positioning its children. */
    default void updateSubHitboxes(SubHitboxManager hitboxes) {}

    default boolean hurtSubHitbox(SubHitboxEntity part, DamageSource source, float amount) {
        return part.getParent() != null && part.getParent().hurt(source, amount);
    }

    default InteractionResult interactSubHitbox(SubHitboxEntity part, Player player, InteractionHand hand) {
        return part.getParent() == null ? InteractionResult.PASS : part.getParent().interact(player, hand);
    }
}
