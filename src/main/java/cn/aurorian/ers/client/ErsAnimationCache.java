package cn.aurorian.ers.client;

import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedAnimations;

/** On-demand loading for ERS/Oasis files omitted by GeckoLib's bulk animation cache. */
public final class ErsAnimationCache {
    private static final Map<ResourceLocation, Optional<BakedAnimations>> ANIMATIONS = new ConcurrentHashMap<>();

    private ErsAnimationCache() {}

    public static Animation getAnimation(ResourceLocation location, String name) {
        return ANIMATIONS.computeIfAbsent(location, ErsAnimationCache::load)
                .map(animations -> animations.getAnimation(name))
                .orElse(null);
    }

    private static Optional<BakedAnimations> load(ResourceLocation location) {
        try {
            // FileLoaderMixin also decrypts packaged ERS/Oasis resources on this path.
            return Optional.ofNullable(FileLoader.loadAnimationsFile(
                    location, Minecraft.getInstance().getResourceManager()));
        } catch (RuntimeException exception) {
            // Cache failures too, so a broken file is only read and logged once per reload.
            LogUtils.getLogger().warn("Unable to load fallback animation file {}", location, exception);
            return Optional.empty();
        }
    }

    public static void clear() {
        ANIMATIONS.clear();
    }
}
