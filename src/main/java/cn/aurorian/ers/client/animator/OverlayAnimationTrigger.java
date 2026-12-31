package cn.aurorian.ers.client.animator;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

/**
 * 管理叠加动画的触发系统
 * 用于跨端同步和状态管理
 */
public class OverlayAnimationTrigger {
    private final Entity entity;
    private final EntityDataAccessor<Integer> triggerId;
    private final EntityDataAccessor<String> animationKeyAccessor;
    private int lastSeenTriggerId = 0;
    private long animationStartTick = -1;

    private static final int FADE_OUT_TICKS = 4;
    private long fadeOutStartTick = -1;
    private float currentFadeProgress = 1.0f;

    public OverlayAnimationTrigger(
            Entity entity, EntityDataAccessor<Integer> triggerId, EntityDataAccessor<String> animationKeyAccessor) {
        this.entity = entity;
        this.triggerId = triggerId;
        this.animationKeyAccessor = animationKeyAccessor;
    }

    /**
     * 服务端调用：触发指定动画
     */
    public void trigger(String animationKey) {
        if (!entity.level().isClientSide) {
            entity.getEntityData().set(animationKeyAccessor, animationKey);
            int currentId = entity.getEntityData().get(triggerId);
            entity.getEntityData().set(triggerId, currentId + 1);
        }
    }

    /**
     * 服务端调用：触发一次动画（保留向后兼容）
     */
    public void trigger() {
        trigger("");
    }

    /**
     * 客户端每tick调用一次，用于检测状态变化和计时
     */
    public void tick() {
        if (!entity.level().isClientSide) return;

        int currentId = entity.getEntityData().get(triggerId);

        if (currentId != lastSeenTriggerId) {
            onTriggerSynced(currentId);
        }
    }

    /** Called when the trigger entity-data arrives from the server. */
    public void onTriggerSynced(int currentId) {
        if (!entity.level().isClientSide || currentId == lastSeenTriggerId) return;
        lastSeenTriggerId = currentId;
        animationStartTick = entity.level().getGameTime();
        fadeOutStartTick = -1;
        currentFadeProgress = 1.0f;
    }

    /**
     * 客户端调用：获取当前的动画key
     */
    public String getCurrentAnimationKey() {
        return entity.getEntityData().get(animationKeyAccessor);
    }

    /**
     * 在渲染阶段调用，获取当前的动画时间
     * @param duration 动画的持续时长（秒）
     * @param partialTick 部分tick（0~1，用于帧间插值）
     * @return 动画时间（秒），如果未播放返回-1
     */
    public float getAnimationTime(float duration, float partialTick) {
        if (animationStartTick < 0 || !entity.level().isClientSide) {
            return -1f;
        }

        long elapsed = entity.level().getGameTime() - animationStartTick;
        float time = (elapsed + partialTick) / 20f;

        if (time > duration) {
            if (fadeOutStartTick < 0) {
                fadeOutStartTick = entity.level().getGameTime();
            }
            long fadeElapsed = entity.level().getGameTime() - fadeOutStartTick;
            currentFadeProgress = Math.max(0.0f, 1.0f - (fadeElapsed / (float) FADE_OUT_TICKS));
            if (currentFadeProgress <= 0.0f) {
                animationStartTick = -1;
                fadeOutStartTick = -1;
                return -1f;
            }
            return duration * 0.99f;
        }

        currentFadeProgress = 1.0f;
        return time;
    }

    public float getFadeProgress() {
        return currentFadeProgress;
    }

    /**
     * 检查当前是否有动画正在播放
     */
    public boolean isPlaying() {
        return animationStartTick >= 0 && entity.level().isClientSide;
    }

    /**
     * 获取动画进度（0~1）
     */
    public float getProgress(float duration, float partialTick) {
        float time = getAnimationTime(duration, partialTick);
        if (time < 0) return 0f;
        return Math.min(1f, time / duration);
    }

    /**
     * 重置状态（通常不需要手动调用）
     */
    public void reset() {
        animationStartTick = -1;
        lastSeenTriggerId = 0;
    }
}
