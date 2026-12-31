package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractArrow.class)
public abstract class MixinAbstractArrow {
    @WrapOperation(method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/IntOpenHashSet;add(I)Z"))
    private boolean ers$recordPiercedParent(IntOpenHashSet ids, int id, Operation<Boolean> original,
            @Local(argsOnly = true) EntityHitResult hit) {
        return original.call(ids, ers$piercingTargetId(hit.getEntity(), id));
    }

    @WrapOperation(method = "canHitEntity",
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/IntOpenHashSet;contains(I)Z"))
    private boolean ers$skipPiercedParent(IntOpenHashSet ids, int id, Operation<Boolean> original,
            @Local(argsOnly = true) Entity target) {
        return original.call(ids, ers$piercingTargetId(target, id));
    }

    @Unique
    private static int ers$piercingTargetId(Entity target, int id) {
        Entity parent = target instanceof SubHitboxEntity part ? part.getParent() : null;
        return parent == null ? id : parent.getId();
    }
}
