package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MixinMobMeleeAttack {
    @Shadow
    protected abstract AABB getAttackBoundingBox();

    @Inject(method = "isWithinMeleeAttackRange", at = @At("HEAD"), cancellable = true)
    private void ers$checkMeleeParts(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (target instanceof SubHitboxProvider provider && provider.usesOnlySubHitboxesForAttacks()) {
            cir.setReturnValue(!ers$findMeleeHits(target).isEmpty());
        }
    }

    @WrapOperation(method = "doHurtTarget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean ers$hurtMeleePart(Entity target, DamageSource source, float damage, Operation<Boolean> original) {
        if (source.getEntity() instanceof Mob attacker && !attacker.level().isClientSide
                && target instanceof LivingEntity living && living instanceof SubHitboxProvider provider) {
            List<AttackHit> hits = ers$findMeleeHits(living);
            if (!hits.isEmpty() && hits.getFirst().hitbox() != target) {
                return hits.getFirst().hurt(source, damage);
            }
            if (provider.usesOnlySubHitboxesForAttacks()) return false;
        }
        return original.call(target, source, damage);
    }

    @Unique
    private List<AttackHit> ers$findMeleeHits(LivingEntity target) {
        Mob attacker = (Mob) (Object) this;
        return AttackHit.find(attacker, getAttackBoundingBox(), candidate -> candidate == target,
                attacker::hasLineOfSight);
    }
}
