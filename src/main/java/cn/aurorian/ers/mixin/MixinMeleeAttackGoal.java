package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.sensing.Sensing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MeleeAttackGoal.class)
public abstract class MixinMeleeAttackGoal {
    @WrapOperation(method = "canPerformAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/sensing/Sensing;hasLineOfSight(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean ers$useMeleePartVisibility(Sensing sensing, Entity target, Operation<Boolean> original) {
        // The preceding melee range check already checks visibility of each reachable part.
        return (target instanceof SubHitboxProvider provider && provider.usesOnlySubHitboxesForAttacks())
                || original.call(sensing, target);
    }
}
