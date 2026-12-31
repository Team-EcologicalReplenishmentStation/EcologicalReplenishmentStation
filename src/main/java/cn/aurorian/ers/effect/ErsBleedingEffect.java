package cn.aurorian.ers.effect;

import cn.aurorian.ers.init.ErsDamageSource;
import cn.aurorian.ers.init.ErsMobEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class ErsBleedingEffect extends MobEffect {
    private static final Map<LivingEntity, Vec3> previousPositions = new WeakHashMap<>();
    private static final Map<LivingEntity, Boolean> still = new WeakHashMap<>();

    public ErsBleedingEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity pLivingEntity, int pAmplifier) {
        if (pLivingEntity.level().isClientSide) return true;

        if (pLivingEntity.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)) {
            pLivingEntity.removeEffect(ErsMobEffects.BLEEDING);
            return true;
        }

        MobEffectInstance instance = pLivingEntity.getEffect(ErsMobEffects.BLEEDING);
        if (instance == null) return true;

        Vec3 currentPosition = pLivingEntity.position();
        Vec3 previousPosition = previousPositions.get(pLivingEntity);

        if (Boolean.TRUE.equals(still.get(pLivingEntity))) {
            still.put(pLivingEntity, false);
            if (pAmplifier == 0) {
                if (pLivingEntity.removeEffect(ErsMobEffects.BLEEDING)) {
                    previousPositions.remove(pLivingEntity);
                    still.remove(pLivingEntity);
                    return true;
                }
            } else {
                // The original instance will be ticked down after this callback.
                int remainingDuration = instance.isInfiniteDuration() ? instance.getDuration() : instance.getDuration() - 1;
                pLivingEntity.forceAddEffect(
                        new MobEffectInstance(ErsMobEffects.BLEEDING, remainingDuration, pAmplifier - 1,
                                instance.isAmbient(), instance.isVisible(), instance.showIcon()), null);
                instance = pLivingEntity.getEffect(ErsMobEffects.BLEEDING);
                if (instance == null) return true;
            }
        }

        float modifier = 1f;
        if (currentPosition.equals(previousPosition)) {
            modifier = 0.5f;
            still.put(pLivingEntity, true);
        } else {
            if (pLivingEntity.isSprinting()) modifier = 2f;
            still.put(pLivingEntity, false);
        }

        pLivingEntity.hurt(
                ErsDamageSource.getDamageSource(pLivingEntity.level(), ErsDamageSource.DIE_OF_BLEED),
                pLivingEntity.getMaxHealth() * 0.01f * (instance.getAmplifier() + 1) * modifier);

        previousPositions.put(pLivingEntity, currentPosition);
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return pDuration > 0 && pDuration % 120 == 0;
    }

    public static void giveBleedingEffect(LivingEntity target, int maxAmp) {
        giveBleedingEffect(target, 1, maxAmp);
    }

    public static void giveBleedingEffect(LivingEntity target, int step, int maxAmp) {
        if (target.level().isClientSide) return;

        if (target.isDeadOrDying() || target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)) {
            return;
        }

        MobEffectInstance instance = target.getEffect(ErsMobEffects.BLEEDING);
        if (instance == null) {
            previousPositions.remove(target);
            still.remove(target);
            target.addEffect(new MobEffectInstance(ErsMobEffects.BLEEDING, 1200, 0, false, false, true));
        } else {
            int amplifier = Math.min(instance.getAmplifier() + step, maxAmp);
            target.addEffect(new MobEffectInstance(ErsMobEffects.BLEEDING, 1200, amplifier, false, false, true));
            previousPositions.remove(target);
        }
    }

    public static void removeBleedingEffect(LivingEntity target) {
        if (target == null || target.level().isClientSide || target.isDeadOrDying()) {
            return;
        }

        MobEffectInstance instance = target.getEffect(ErsMobEffects.BLEEDING);

        if (instance == null) return;

        int currentAmp = instance.getAmplifier();
        if (!target.removeEffect(ErsMobEffects.BLEEDING)) return;

        int duration = instance.getDuration();
        if (currentAmp > 0) {
            target.addEffect(
                    new MobEffectInstance(ErsMobEffects.BLEEDING, duration, currentAmp - 1, false, false, true));
        }
    }
}
