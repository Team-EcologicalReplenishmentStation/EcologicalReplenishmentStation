package cn.aurorian.ers.accessor;

import net.minecraft.world.entity.LivingEntity;

/** Interface added to LivingEntity by its Mixin so callers can invoke the generated accessor safely. */
public interface LivingEntityAccessorBridge {
    boolean ers$isJumping();

    static boolean ers$isJumping(LivingEntity entity) {
        return ((LivingEntityAccessorBridge) entity).ers$isJumping();
    }
}
