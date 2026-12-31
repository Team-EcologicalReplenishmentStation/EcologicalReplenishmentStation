package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Explosion.class)
public abstract class MixinExplosion {
    @Shadow @Final private ExplosionDamageCalculator damageCalculator;

    @WrapOperation(method = "explode",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/event/EventHooks;onExplosionDetonate(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/Explosion;Ljava/util/List;D)V",
                    remap = false)),
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private Iterator<Entity> ers$selectExplosionHits(List<Entity> candidates, Operation<Iterator<Entity>> original,
            @Share("ers$explosionDamage") LocalRef<Map<Entity, Float>> selectedDamage) {
        Explosion explosion = (Explosion) (Object) this;
        Map<Entity, Entity> winners = new HashMap<>();
        Map<Entity, Float> winnerScores = new HashMap<>();
        Map<Entity, Float> winnerDamage = new HashMap<>();
        Vec3 center = explosion.center();
        double reach = explosion.radius() * 2.0;
        double reachSquared = reach * reach;
        for (Entity candidate : candidates) {
            Entity target = ers$explosionTarget(candidate);
            if (!(target instanceof SubHitboxProvider provider)) continue;
            if (target == explosion.getDirectSourceEntity() || target.ignoreExplosion(explosion)
                    || candidate.ignoreExplosion(explosion) || !target.isAlive()
                    || (candidate == target && provider.usesOnlySubHitboxesForAttacks())
                    || candidate.distanceToSqr(center) > reachSquared) continue;

            double y = candidate instanceof PrimedTnt ? candidate.getY() : candidate.getEyeY();
            if (candidate.getX() == center.x && y == center.y && candidate.getZ() == center.z) continue;

            float rawDamage = damageCalculator.shouldDamageEntity(explosion, candidate)
                    ? damageCalculator.getEntityDamageAmount(explosion, candidate) : 0F;
            float score = rawDamage * (candidate instanceof SubHitboxEntity part ? part.damageMultiplier() : 1F);
            if (score > winnerScores.getOrDefault(target, Float.NEGATIVE_INFINITY)) {
                Entity previous = winners.put(target, candidate);
                if (previous != null) winnerDamage.remove(previous);
                winnerScores.put(target, score);
                winnerDamage.put(candidate, rawDamage);
            }
        }

        List<Entity> filtered = new ArrayList<>(candidates.size());
        for (Entity candidate : candidates) {
            Entity target = ers$explosionTarget(candidate);
            if (target instanceof SubHitboxProvider) {
                if (winners.remove(target, candidate) == false) continue;
            } else if (candidate instanceof SubHitboxEntity) {
                continue;
            }
            filtered.add(candidate);
        }
        selectedDamage.set(winnerDamage);
        return original.call(filtered);
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/ExplosionDamageCalculator;shouldDamageEntity(Lnet/minecraft/world/level/Explosion;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean ers$shouldDamageWinner(ExplosionDamageCalculator calculator, Explosion explosion, Entity entity,
            Operation<Boolean> original, @Share("ers$explosionDamage") LocalRef<Map<Entity, Float>> selectedDamage) {
        Float damage = selectedDamage.get().get(entity);
        return damage == null ? original.call(calculator, explosion, entity) : damage > 0F;
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/ExplosionDamageCalculator;getEntityDamageAmount(Lnet/minecraft/world/level/Explosion;Lnet/minecraft/world/entity/Entity;)F"))
    private float ers$getWinnerDamage(ExplosionDamageCalculator calculator, Explosion explosion, Entity entity,
            Operation<Float> original, @Share("ers$explosionDamage") LocalRef<Map<Entity, Float>> selectedDamage) {
        Float damage = selectedDamage.get().get(entity);
        return damage == null ? original.call(calculator, explosion, entity) : damage;
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/event/EventHooks;getExplosionKnockback(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/Explosion;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
            remap = false))
    private Vec3 ers$applyPartKnockback(Level level, Explosion explosion, Entity entity, Vec3 knockback,
            Operation<Vec3> original) {
        Entity target = ers$explosionTarget(entity);
        if (target == null || target == entity) {
            return original.call(level, explosion, entity, knockback);
        }
        if (target instanceof LivingEntity living) {
            knockback = knockback.scale(1.0 - living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
        }
        Vec3 applied = original.call(level, explosion, target, knockback);
        target.setDeltaMovement(target.getDeltaMovement().add(applied));
        return Vec3.ZERO;
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;onExplosionHit(Lnet/minecraft/world/entity/Entity;)V"))
    private void ers$notifyExplosionTarget(Entity entity, Entity source, Operation<Void> original) {
        Entity target = ers$explosionTarget(entity);
        original.call(target == null ? entity : target, source);
    }

    @Unique
    private static Entity ers$explosionTarget(Entity entity) {
        return entity instanceof SubHitboxEntity part ? part.getParent() : entity;
    }

}
