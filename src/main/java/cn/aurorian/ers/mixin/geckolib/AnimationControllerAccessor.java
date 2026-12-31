package cn.aurorian.ers.mixin.geckolib;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

@Mixin(value = AnimationController.class, remap = false)
public interface AnimationControllerAccessor {
    @Accessor("transitionLength")
    double ers$getTransitionLength();

    @Accessor("triggerableAnimations")
    Map<String, RawAnimation> ers$getTriggerableAnimations();
}
