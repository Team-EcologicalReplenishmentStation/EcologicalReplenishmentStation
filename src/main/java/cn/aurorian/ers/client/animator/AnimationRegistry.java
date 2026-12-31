package cn.aurorian.ers.client.animator;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 动画注册表 - 中央管理所有代码格式的关键帧动画
 * 支持链式注册和快速查询
 */
public class AnimationRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(AnimationRegistry.class);
    private static final Map<String, KeyframeAnimation> ANIMATIONS = new ConcurrentHashMap<>();
    private static final Set<String> MISSING_WARNINGS = ConcurrentHashMap.newKeySet();
    private static AnimationRegistry INSTANCE;

    private AnimationRegistry() {}

    public static AnimationRegistry getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new AnimationRegistry();
        }
        return INSTANCE;
    }

    /**
     * 注册一个动画
     */
    public synchronized void register(String key, KeyframeAnimation animation) {
        if (ANIMATIONS.containsKey(key)) {
            throw new IllegalArgumentException("Animation '" + key + "' is already registered");
        }
        ANIMATIONS.put(key, animation);
    }

    /**
     * 获取已注册的动画
     */
    public synchronized KeyframeAnimation get(String key) {
        KeyframeAnimation anim = ANIMATIONS.get(key);
        if (anim == null) {
            // Rendering can happen while client-side animation registration is still settling.
            // A missing overlay must not crash the render thread; it is simply skipped.
            if (MISSING_WARNINGS.add(key)) {
                LOGGER.warn("Animation '{}' is not registered; skipping overlay animation", key);
            }
        }
        return anim;
    }

    /**
     * 检查动画是否已注册
     */
    public boolean contains(String key) {
        return ANIMATIONS.containsKey(key);
    }

    /**
     * 清空所有注册的动画（通常在mod卸载时调用）
     */
    public void clear() {
        ANIMATIONS.clear();
        MISSING_WARNINGS.clear();
    }

    /**
     * 获取所有已注册的动画key
     */
    public java.util.Set<String> getKeys() {
        return ANIMATIONS.keySet();
    }
}
