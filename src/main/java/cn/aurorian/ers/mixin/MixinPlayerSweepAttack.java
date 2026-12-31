package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Player.class)
public abstract class MixinPlayerSweepAttack {
    @Unique
    private static final String ers$SWEEP_QUERY =
            "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;";

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = ers$SWEEP_QUERY))
    private <T extends LivingEntity> List<T> ers$selectSweepTargets(Level level, Class<T> type, AABB area,
            Operation<List<T>> original, @Local(argsOnly = true) Entity primary,
            @Share("ers$sweepParts") LocalRef<Map<LivingEntity, SubHitboxEntity>> sweepParts) {
        List<T> vanillaTargets = original.call(level, type, area);
        if (level.isClientSide) return vanillaTargets;

        Player player = (Player) (Object) this;
        Entity primaryOwner = primary instanceof SubHitboxEntity part ? part.getParent() : primary;
        double reachSquared = Mth.square(player.entityInteractionRange());
        Map<LivingEntity, SubHitboxEntity> parts = new LinkedHashMap<>();
        for (AttackHit hit : AttackHit.find(player, area,
                target -> target instanceof SubHitboxProvider && target != primaryOwner && type.isInstance(target)
                        && !player.isAlliedTo(target) && !(target instanceof ArmorStand stand && stand.isMarker()),
                hitbox -> ers$sweepDistanceSquared(player, hitbox) < reachSquared)) {
            if (hit.hitbox() instanceof SubHitboxEntity part) parts.put(hit.target(), part);
        }
        sweepParts.set(parts);

        Set<T> targets = new LinkedHashSet<>();
        for (T target : vanillaTargets) {
            if (target == primaryOwner) continue;
            if (target instanceof SubHitboxProvider provider
                    && provider.usesOnlySubHitboxesForAttacks() && !parts.containsKey(target)) continue;
            targets.add(target);
        }
        for (LivingEntity target : parts.keySet()) targets.add(type.cast(target));
        return new ArrayList<>(targets);
    }

    @WrapOperation(method = "attack",
            slice = @Slice(from = @At(value = "INVOKE", target = ers$SWEEP_QUERY)),
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"))
    private double ers$checkSweepReach(Player player, Entity target, Operation<Double> original,
            @Share("ers$sweepParts") LocalRef<Map<LivingEntity, SubHitboxEntity>> sweepParts) {
        Map<LivingEntity, SubHitboxEntity> parts = sweepParts.get();
        SubHitboxEntity part = parts == null ? null : parts.get(target);
        return part == null ? original.call(player, target) : ers$sweepDistanceSquared(player, part);
    }

    @WrapOperation(method = "attack",
            slice = @Slice(from = @At(value = "INVOKE", target = ers$SWEEP_QUERY)),
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean ers$hurtSweepPart(LivingEntity target, DamageSource source, float damage, Operation<Boolean> original,
            @Share("ers$sweepParts") LocalRef<Map<LivingEntity, SubHitboxEntity>> sweepParts) {
        Map<LivingEntity, SubHitboxEntity> parts = sweepParts.get();
        SubHitboxEntity part = parts == null ? null : parts.get(target);
        return part == null ? original.call(target, source, damage) : part.hurt(source, damage);
    }

    @Unique
    private static double ers$sweepDistanceSquared(Player player, Entity hitbox) {
        return hitbox instanceof SubHitboxEntity ? hitbox.getBoundingBox().distanceToSqr(player.position())
                : player.distanceToSqr(hitbox);
    }
}
