package cn.aurorian.ers.client.animator;

import net.minecraft.network.syncher.EntityDataAccessor;

/**
 * 支持叠加动画触发的实体接口
 * 实体类应该实现这个接口来支持动画触发系统
 */
public interface OverlayAnimatedEntity {
    /**
     * 获取用于同步触发ID的EntityDataAccessor
     * 每个不同的动画类型应该有自己的accessor
     */
    EntityDataAccessor<Integer> getOverlayAnimTriggerId();

    /**
     * 获取动画触发管理器
     */
    OverlayAnimationTrigger getOverlayAnimationTrigger();

    /**
     * 触发叠加动画
     */
    void triggerOverlayAnimation();

    /**
     * 获取对应的animator
     */
    Object getOverlayAnimator();
}
