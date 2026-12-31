package cn.aurorian.ers.api.hitbox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A living attack target and the entity that supplied its hitbox. */
public record AttackHit(LivingEntity target, Entity hitbox) {
    public static List<AttackHit> find(Entity attacker, AABB area) {
        return find(attacker, area, target -> true);
    }

    /** Applies target filters to the parent and returns the highest-multiplier hit per living target. */
    public static List<AttackHit> find(Entity attacker, AABB area, Predicate<? super LivingEntity> filter) {
        return find(attacker, area, filter, candidate -> true);
    }

    /** Adds a distance check measured from the body position or the closest point on a child hitbox. */
    public static List<AttackHit> findWithinRadius(Entity attacker, AABB area, Vec3 center, double radius,
            Predicate<? super LivingEntity> filter) {
        double radiusSquared = radius * radius;
        return find(attacker, area, filter, candidate -> (candidate instanceof SubHitboxEntity
                ? candidate.getBoundingBox().distanceToSqr(center)
                : candidate.distanceToSqr(center)) <= radiusSquared);
    }

    /** Filters each hitbox before selecting the highest-multiplier hit per living target. */
    public static List<AttackHit> find(Entity attacker, AABB area, Predicate<? super LivingEntity> filter,
            Predicate<? super Entity> hitboxFilter) {
        Map<LivingEntity, AttackHit> hits = new LinkedHashMap<>();
        for (Entity candidate : attacker.level().getEntities(attacker, area,
                entity -> entity instanceof LivingEntity || entity instanceof SubHitboxEntity)) {
            LivingEntity target;
            if (candidate instanceof SubHitboxEntity part) {
                if (!part.isPickable() || !(part.getParent() instanceof LivingEntity parent)) continue;
                target = parent;
            } else if (candidate instanceof LivingEntity living) {
                if (living instanceof SubHitboxProvider provider && provider.usesOnlySubHitboxesForAttacks()) continue;
                target = living;
            } else {
                continue;
            }
            if (target == attacker || !target.isAlive() || !filter.test(target) || !hitboxFilter.test(candidate)) continue;

            AttackHit previous = hits.get(target);
            if (previous == null || isPreferredHitbox(candidate, previous.hitbox())) {
                hits.put(target, new AttackHit(target, candidate));
            }
        }
        return new ArrayList<>(hits.values());
    }

    private static boolean isPreferredHitbox(Entity candidate, Entity previous) {
        float candidateMultiplier = candidate instanceof SubHitboxEntity part ? part.damageMultiplier() : 1F;
        float previousMultiplier = previous instanceof SubHitboxEntity part ? part.damageMultiplier() : 1F;
        // At equal multipliers, preserve the preference for a child over the main box.
        return candidateMultiplier > previousMultiplier || (candidateMultiplier == previousMultiplier
                && candidate instanceof SubHitboxEntity && !(previous instanceof SubHitboxEntity));
    }

    public boolean hurt(DamageSource source, float amount) {
        return hitbox.hurt(source, amount);
    }
}
