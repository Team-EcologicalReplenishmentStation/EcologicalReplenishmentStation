package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class MixinPlayerEntityInteraction {
    @ModifyVariable(method = "interactOn", at = @At("HEAD"), argsOnly = true)
    private Entity ers$resolveInteractionTarget(Entity target,
            @Share("ers$interactionPart") LocalRef<SubHitboxEntity> interactionPart) {
        if (target instanceof SubHitboxEntity part && !part.isRemoved()) {
            Entity parent = part.getParent();
            if (parent != null && parent.isAlive()) {
                interactionPart.set(part);
                return parent;
            }
        }
        return target;
    }

    @WrapOperation(method = "interactOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult ers$interactWithPart(Entity target, Player player, InteractionHand hand,
            Operation<InteractionResult> original, @Share("ers$interactionPart") LocalRef<SubHitboxEntity> interactionPart) {
        SubHitboxEntity part = interactionPart.get();
        return original.call(part == null ? target : part, player, hand);
    }
}
