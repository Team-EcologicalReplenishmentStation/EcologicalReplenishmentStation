package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
    private void ers$renderParentWhenPartIsVisible(Entity entity, Frustum frustum, double camX, double camY,
            double camZ, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && entity instanceof SubHitboxProvider
                && entity.shouldRender(camX, camY, camZ)
                && SubHitboxEntity.anyClientPartMatches(entity, part -> frustum.isVisible(part.getBoundingBox()))) {
            result.setReturnValue(true);
        }
    }
}
