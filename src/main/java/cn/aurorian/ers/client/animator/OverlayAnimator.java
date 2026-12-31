package cn.aurorian.ers.client.animator;

import java.util.Optional;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class OverlayAnimator<T extends Mob & GeoAnimatable> extends GeneralAnimator<T> {
    protected KeyframeAnimationPlayer animationPlayer = new KeyframeAnimationPlayer();
    protected GeoModel<T> currentModel;

    public OverlayAnimator(T entity) {
        super(entity);
    }

    public void setCurrentModel(GeoModel<T> model) {
        this.currentModel = model;
    }

    public KeyframeAnimationPlayer getAnimationPlayer() {
        return animationPlayer;
    }

    public void playOverlayAnimation(KeyframeAnimation animation) {
        animationPlayer.setAnimation(animation);
        animationPlayer.start();
    }

    public void stopOverlayAnimation() {
        animationPlayer.stop();
    }

    @Override
    public void tick() {
        super.tick();
        animationPlayer.tick(1f / 20f); // Minecraft tick = 0.05秒
    }

    protected void addRotX(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotX(b.getRotX() + (float) Math.toRadians(degrees)));
    }

    protected void addAnimatedRotX(String boneName, float degrees) {
        if (currentModel == null) return;
        currentModel
                .getBone(boneName)
                .ifPresent(bone -> bone.setRotX(bone.getRotX() + (float) Math.toRadians(-degrees)));
    }

    protected void addRotY(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotY(b.getRotY() + (float) Math.toRadians(degrees)));
    }

    protected void addAnimatedRotY(String boneName, float degrees) {
        if (currentModel == null) return;
        currentModel
                .getBone(boneName)
                .ifPresent(bone -> bone.setRotY(bone.getRotY() + (float) Math.toRadians(-degrees)));
    }

    protected void addRotZ(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotZ(b.getRotZ() + (float) Math.toRadians(degrees)));
    }

    protected void addAnimatedRotZ(String boneName, float degrees) {
        if (currentModel == null) return;
        currentModel
                .getBone(boneName)
                .ifPresent(bone -> bone.setRotZ(bone.getRotZ() + (float) Math.toRadians(degrees)));
    }

    protected void setRotX(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotX((float) Math.toRadians(degrees)));
    }

    protected void setRotY(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotY((float) Math.toRadians(degrees)));
    }

    protected void setRotZ(String boneName, float degrees) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setRotZ((float) Math.toRadians(degrees)));
    }

    protected void addPos(String boneName, float x, float y, float z) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> {
            b.setPosX(b.getPosX() + x);
            b.setPosY(b.getPosY() + y);
            b.setPosZ(b.getPosZ() + z);
        });
    }

    protected void addPosX(String boneName, float x) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setPosX(b.getPosX() + x));
    }

    protected void addPosY(String boneName, float y) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setPosY(b.getPosY() + y));
    }

    protected void addPosZ(String boneName, float z) {
        if (currentModel == null) return;
        Optional<GeoBone> bone = currentModel.getBone(boneName);
        bone.ifPresent(b -> b.setPosZ(b.getPosZ() + z));
    }

    protected void multiplyScaleX(String boneName, float scale) {
        if (currentModel == null) return;
        currentModel.getBone(boneName).ifPresent(b -> b.setScaleX(b.getScaleX() * scale));
    }

    protected void multiplyScaleY(String boneName, float scale) {
        if (currentModel == null) return;
        currentModel.getBone(boneName).ifPresent(b -> b.setScaleY(b.getScaleY() * scale));
    }

    protected void multiplyScaleZ(String boneName, float scale) {
        if (currentModel == null) return;
        currentModel.getBone(boneName).ifPresent(b -> b.setScaleZ(b.getScaleZ() * scale));
    }

    protected void applyKeyframeAnimation(KeyframeAnimation animation, float time) {
        if (animation == null || currentModel == null) return;

        for (KeyframeAnimation.BoneKeyframes kf : animation.boneKeyframes()) {
            String boneName = kf.boneName();
            if (kf.hasRotX()) {
                addAnimatedRotX(boneName, CatmullRomSampler.sample(kf.times(), kf.rotX(), time));
            }
            if (kf.hasRotY()) {
                addAnimatedRotY(boneName, CatmullRomSampler.sample(kf.times(), kf.rotY(), time));
            }
            if (kf.hasRotZ()) {
                addAnimatedRotZ(boneName, CatmullRomSampler.sample(kf.times(), kf.rotZ(), time));
            }
            if (kf.hasPosX()) {
                addPosX(boneName, CatmullRomSampler.sample(kf.times(), kf.posX(), time));
            }
            if (kf.hasPosY()) {
                addPosY(boneName, CatmullRomSampler.sample(kf.times(), kf.posY(), time));
            }
            if (kf.hasPosZ()) {
                addPosZ(boneName, CatmullRomSampler.sample(kf.times(), kf.posZ(), time));
            }
            if (kf.hasScaleX()) {
                multiplyScaleX(boneName, CatmullRomSampler.sample(kf.times(), kf.scaleX(), time));
            }
            if (kf.hasScaleY()) {
                multiplyScaleY(boneName, CatmullRomSampler.sample(kf.times(), kf.scaleY(), time));
            }
            if (kf.hasScaleZ()) {
                multiplyScaleZ(boneName, CatmullRomSampler.sample(kf.times(), kf.scaleZ(), time));
            }
        }
    }
}
