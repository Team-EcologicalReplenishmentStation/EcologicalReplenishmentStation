package cn.aurorian.ers.mixin;

import cn.aurorian.ers.client.MountCameraManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinCamera {
    @Inject(method = "setup", at = @At("TAIL"))
    private void ers$applyMountCameraOffset(
            BlockGetter level,
            Entity entity,
            boolean detached,
            boolean flipped,
            float partialTick,
            CallbackInfo ci) {
        MountCameraManager.setMountCameraAngles((Camera) (Object) this);
    }
}
