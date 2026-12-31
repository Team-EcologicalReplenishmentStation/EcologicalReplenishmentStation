package cn.aurorian.ers.client.animator;

import java.util.ArrayList;
import java.util.List;

/**
 * 动画构建器 - 用于灵活地构建KeyframeAnimation
 * 支持链式调用，使代码更简洁
 */
public class AnimationBuilder {
    private float duration;
    private boolean looping = false;
    private List<KeyframeAnimation.BoneKeyframes> boneKeyframes = new ArrayList<>();

    public AnimationBuilder(float duration) {
        this.duration = duration;
    }

    /**
     * 设置是否循环
     */
    public AnimationBuilder looping(boolean loop) {
        this.looping = loop;
        return this;
    }

    /**
     * 添加一个骨骼的旋转关键帧（X轴）
     */
    public AnimationBuilder addRotationX(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, values, null, null, null, null, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的旋转关键帧（Y轴）
     */
    public AnimationBuilder addRotationY(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, values, null, null, null, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的旋转关键帧（Z轴）
     */
    public AnimationBuilder addRotationZ(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, values, null, null, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的所有旋转轴关键帧
     */
    public AnimationBuilder addRotation(String boneName, float[] times, float[] rotX, float[] rotY, float[] rotZ) {
        if (rotX != null) validateKeyframes(times, rotX);
        if (rotY != null) validateKeyframes(times, rotY);
        if (rotZ != null) validateKeyframes(times, rotZ);

        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, rotX, rotY, rotZ, null, null, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的位置关键帧（X轴）
     */
    public AnimationBuilder addPositionX(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, values, null, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的位置关键帧（Y轴）
     */
    public AnimationBuilder addPositionY(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, values, null, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的位置关键帧（Z轴）
     */
    public AnimationBuilder addPositionZ(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, null, values, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    /**
     * 添加一个骨骼的所有位置轴关键帧
     */
    public AnimationBuilder addPosition(String boneName, float[] times, float[] posX, float[] posY, float[] posZ) {
        if (posX != null) validateKeyframes(times, posX);
        if (posY != null) validateKeyframes(times, posY);
        if (posZ != null) validateKeyframes(times, posZ);

        KeyframeAnimation.BoneKeyframes kf = new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, posX, posY, posZ, null, null, null);
        boneKeyframes.add(kf);
        return this;
    }

    public AnimationBuilder addScaleX(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        boneKeyframes.add(new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, null, null, values, null, null));
        return this;
    }

    public AnimationBuilder addScaleY(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        boneKeyframes.add(new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, null, null, null, values, null));
        return this;
    }

    public AnimationBuilder addScaleZ(String boneName, float[] times, float[] values) {
        validateKeyframes(times, values);
        boneKeyframes.add(new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, null, null, null, null, values));
        return this;
    }

    public AnimationBuilder addScale(String boneName, float[] times, float[] scaleX, float[] scaleY, float[] scaleZ) {
        if (scaleX != null) validateKeyframes(times, scaleX);
        if (scaleY != null) validateKeyframes(times, scaleY);
        if (scaleZ != null) validateKeyframes(times, scaleZ);

        boneKeyframes.add(new KeyframeAnimation.BoneKeyframes(
                boneName, times, null, null, null, null, null, null, scaleX, scaleY, scaleZ));
        return this;
    }

    /**
     * 构建最终的动画对象
     */
    public KeyframeAnimation build() {
        if (boneKeyframes.isEmpty()) {
            throw new IllegalStateException("Animation must have at least one bone keyframe");
        }
        return new KeyframeAnimation(duration, boneKeyframes.toArray(new KeyframeAnimation.BoneKeyframes[0]), looping);
    }

    /**
     * 构建并立即注册到注册表
     */
    public KeyframeAnimation buildAndRegister(String key) {
        KeyframeAnimation animation = build();
        AnimationRegistry.getInstance().register(key, animation);
        return animation;
    }

    private void validateKeyframes(float[] times, float[] values) {
        if (times == null || values == null) {
            throw new IllegalArgumentException("times and values cannot be null");
        }
        if (times.length != values.length) {
            throw new IllegalArgumentException("times and values arrays must have the same length");
        }
        if (times.length < 2) {
            throw new IllegalArgumentException("Keyframes must have at least 2 points");
        }
    }
}
