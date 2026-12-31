package cn.aurorian.ers.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraAccessor {
    @Invoker("move")
    void ers$move(float distanceOffset, float verticalOffset, float horizontalOffset);

    @Invoker("getMaxZoom")
    float ers$getMaxZoom(float distance);
}
