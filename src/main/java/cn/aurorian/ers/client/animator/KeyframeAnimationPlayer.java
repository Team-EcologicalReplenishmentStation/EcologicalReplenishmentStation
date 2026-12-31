package cn.aurorian.ers.client.animator;

public class KeyframeAnimationPlayer {
    private KeyframeAnimation animation;
    private float currentTime = -1f; // -1表示未播放
    private boolean finished = false;

    public KeyframeAnimationPlayer() {}

    public KeyframeAnimationPlayer(KeyframeAnimation animation) {
        this.animation = animation;
    }

    public void setAnimation(KeyframeAnimation animation) {
        this.animation = animation;
    }

    public void start() {
        if (animation != null) {
            currentTime = 0f;
            finished = false;
        }
    }

    public void stop() {
        currentTime = -1f;
        finished = false;
    }

    public void tick(float deltaTime) {
        if (isPlaying()) {
            currentTime += deltaTime;
            if (!animation.looping() && currentTime >= animation.duration()) {
                finished = true;
                currentTime = animation.duration();
            } else if (animation.looping()) {
                currentTime %= animation.duration();
            }
        }
    }

    public boolean isPlaying() {
        return currentTime >= 0f && animation != null;
    }

    public boolean isFinished() {
        return finished;
    }

    public float getCurrentTime() {
        return currentTime;
    }

    public float getProgress() {
        if (!isPlaying() || animation == null) return 0f;
        return currentTime / animation.duration();
    }

    public float sampleRotX(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasRotX()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.rotX(), currentTime);
    }

    public float sampleRotY(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasRotY()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.rotY(), currentTime);
    }

    public float sampleRotZ(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasRotZ()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.rotZ(), currentTime);
    }

    public float samplePosX(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasPosX()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.posX(), currentTime);
    }

    public float samplePosY(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasPosY()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.posY(), currentTime);
    }

    public float samplePosZ(String boneName) {
        if (!isPlaying() || animation == null) return 0f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasPosZ()) return 0f;
        return CatmullRomSampler.sample(kf.times(), kf.posZ(), currentTime);
    }

    public float sampleScaleX(String boneName) {
        if (!isPlaying() || animation == null) return 1f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasScaleX()) return 1f;
        return CatmullRomSampler.sample(kf.times(), kf.scaleX(), currentTime);
    }

    public float sampleScaleY(String boneName) {
        if (!isPlaying() || animation == null) return 1f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasScaleY()) return 1f;
        return CatmullRomSampler.sample(kf.times(), kf.scaleY(), currentTime);
    }

    public float sampleScaleZ(String boneName) {
        if (!isPlaying() || animation == null) return 1f;
        KeyframeAnimation.BoneKeyframes kf = animation.getBoneKeyframes(boneName);
        if (kf == null || !kf.hasScaleZ()) return 1f;
        return CatmullRomSampler.sample(kf.times(), kf.scaleZ(), currentTime);
    }
}
