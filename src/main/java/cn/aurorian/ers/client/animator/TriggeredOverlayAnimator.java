package cn.aurorian.ers.client.animator;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * 支持触发系统的OverlayAnimator扩展类
 * 用于在setCustomAnimations中直接处理触发的动画
 */
public class TriggeredOverlayAnimator<T extends Mob & GeoAnimatable & OverlayAnimatedEntity>
        extends OverlayAnimator<T> {

    private KeyframeAnimation currentAnimation;

    public TriggeredOverlayAnimator(T entity) {
        super(entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (entity.level().isClientSide) {
            entity.getOverlayAnimationTrigger().tick();
        }
    }

    /**
     * 在setCustomAnimations中调用此方法来应用触发的动画
     * 自动从Registry中获取指定key的动画，并根据淡出进度调整强度
     * @param model GeoModel
     * @param animationState 动画状态
     */
    protected void applyTriggeredAnimation(GeoModel<T> model, AnimationState<T> animationState) {
        setCurrentModel(model);
        OverlayAnimationTrigger trigger = entity.getOverlayAnimationTrigger();

        String animKey = trigger.getCurrentAnimationKey();
        if (animKey.isEmpty()) {
            return;
        }

        KeyframeAnimation animation = AnimationRegistry.getInstance().get(animKey);
        if (animation == null) {
            return;
        }

        this.currentAnimation = animation;
        float time = trigger.getAnimationTime(animation.duration(), animationState.getPartialTick());

        if (time >= 0) {
            float fadeProgress = trigger.getFadeProgress();
            applyKeyframeAnimationWithFade(animation, time, fadeProgress);
        }
    }

    /**
     * 应用关键帧动画，根据淡出进度调整所有变形的幅度
     */
    private void applyKeyframeAnimationWithFade(KeyframeAnimation animation, float time, float fadeProgress) {
        if (animation == null || currentModel == null) return;

        for (KeyframeAnimation.BoneKeyframes kf : animation.boneKeyframes()) {
            String boneName = kf.boneName();

            if (kf.hasRotX()) {
                float applied = Mth.wrapDegrees(CatmullRomSampler.sample(kf.times(), kf.rotX(), time)) * fadeProgress;
                addAnimatedRotX(boneName, applied);
            }
            if (kf.hasRotY()) {
                float applied = Mth.wrapDegrees(CatmullRomSampler.sample(kf.times(), kf.rotY(), time)) * fadeProgress;
                addAnimatedRotY(boneName, applied);
            }
            if (kf.hasRotZ()) {
                float applied = Mth.wrapDegrees(CatmullRomSampler.sample(kf.times(), kf.rotZ(), time)) * fadeProgress;
                addAnimatedRotZ(boneName, applied);
            }
            if (kf.hasPosX()) {
                float applied = CatmullRomSampler.sample(kf.times(), kf.posX(), time) * fadeProgress;
                if (Math.abs(applied) > 0.001f) addPosX(boneName, applied);
            }
            if (kf.hasPosY()) {
                float applied = CatmullRomSampler.sample(kf.times(), kf.posY(), time) * fadeProgress;
                if (Math.abs(applied) > 0.001f) addPosY(boneName, applied);
            }
            if (kf.hasPosZ()) {
                float applied = CatmullRomSampler.sample(kf.times(), kf.posZ(), time) * fadeProgress;
                if (Math.abs(applied) > 0.001f) addPosZ(boneName, applied);
            }
            if (kf.hasScaleX()) {
                float applied = 1.0f + (CatmullRomSampler.sample(kf.times(), kf.scaleX(), time) - 1.0f) * fadeProgress;
                multiplyScaleX(boneName, applied);
            }
            if (kf.hasScaleY()) {
                float applied = 1.0f + (CatmullRomSampler.sample(kf.times(), kf.scaleY(), time) - 1.0f) * fadeProgress;
                multiplyScaleY(boneName, applied);
            }
            if (kf.hasScaleZ()) {
                float applied = 1.0f + (CatmullRomSampler.sample(kf.times(), kf.scaleZ(), time) - 1.0f) * fadeProgress;
                multiplyScaleZ(boneName, applied);
            }
        }
    }

    /**
     * 重载方法：如果想指定具体的动画对象（向后兼容）
     */
    protected void applyTriggeredAnimation(
            GeoModel<T> model, AnimationState<T> animationState, KeyframeAnimation animation) {
        setCurrentModel(model);
        this.currentAnimation = animation;

        OverlayAnimationTrigger trigger = entity.getOverlayAnimationTrigger();
        float time = trigger.getAnimationTime(animation.duration(), animationState.getPartialTick());

        if (time >= 0) {
            applyKeyframeAnimation(animation, time);
        }
    }

    /**
     * 获取当前动画进度（0~1）
     */
    public float getAnimationProgress(float partialTick) {
        if (currentAnimation == null) return 0f;
        return entity.getOverlayAnimationTrigger().getProgress(currentAnimation.duration(), partialTick);
    }
}
