package cn.aurorian.ers.mixin;

import cn.aurorian.ers.init.ErsMobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {
    @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
    private boolean ers$preventFractureSprinting(boolean sprinting) {
        // Guard both the sprint flag and speed modifier on the client and server.
        return sprinting && !((LivingEntity) (Object) this).hasEffect(ErsMobEffects.FRACTURE);
    }
}
