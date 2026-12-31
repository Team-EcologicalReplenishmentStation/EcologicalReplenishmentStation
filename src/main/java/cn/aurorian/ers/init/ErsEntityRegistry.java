package cn.aurorian.ers.init;

import cn.aurorian.ers.api.guide.GuideModels;
import cn.aurorian.ers.api.guide.RegisterRidingGuideEvent;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Both mods declare their mobs here. No entity needs to be spawned to inspect its interfaces. */
public final class ErsEntityRegistry {
    private ErsEntityRegistry() {}

    private record Registration(Class<? extends Mob> mobClass, Consumer<RegisterRidingGuideEvent> guide) {}

    private static final Map<ResourceLocation, Registration> MOBS = new ConcurrentHashMap<>();

    public static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> register(
            DeferredRegister<EntityType<?>> registry, String name, Class<T> mobClass, Supplier<EntityType<T>> factory) {
        return register(registry, name, mobClass, GuideModels.single(), factory);
    }

    public static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> register(
            DeferredRegister<EntityType<?>> registry, String name, Class<T> mobClass,
            GuideModels<T> models, Supplier<EntityType<T>> factory) {
        return register(registry, name, mobClass, models, 0, factory);
    }

    public static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> register(
            DeferredRegister<EntityType<?>> registry, String name, Class<T> mobClass,
            int requiredLevel, Supplier<EntityType<T>> factory) {
        return register(registry, name, mobClass, GuideModels.single(), requiredLevel, factory);
    }

    public static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> register(
            DeferredRegister<EntityType<?>> registry, String name, Class<T> mobClass,
            GuideModels<T> models, int requiredLevel, Supplier<EntityType<T>> factory) {
        var holder = registry.register(name, factory);
        MOBS.put(holder.getId(), new Registration(mobClass, event -> event.register(holder.get(), models, requiredLevel)));
        return holder;
    }

    public static void registerGuideEntries(RegisterRidingGuideEvent event) {
        MOBS.values().forEach(mob -> mob.guide().accept(event));
    }

    public static Set<ResourceLocation> mobIds() {
        return Set.copyOf(MOBS.keySet());
    }

    public static boolean supports(ResourceLocation id, Class<?> capability) {
        var mob = MOBS.get(id);
        return mob != null && capability.isAssignableFrom(mob.mobClass());
    }
}
