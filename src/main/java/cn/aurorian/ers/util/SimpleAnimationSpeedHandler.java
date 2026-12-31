package cn.aurorian.ers.util;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class SimpleAnimationSpeedHandler {
    private static final float BASE_SPEED = 1.0F;
    private static final float SLOW_REDUCTION_PER_LEVEL = 0.15F;
    private static final float MIN_SPEED = 0.1F;

    public static double getMovementSlowdownSpeed(LivingEntity entity) {
        int slowLevel = entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                ? entity.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() + 1
                : 0;

        float speed = BASE_SPEED - (slowLevel * SLOW_REDUCTION_PER_LEVEL);
        return Math.max(speed, MIN_SPEED);
    }
}
