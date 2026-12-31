package cn.aurorian.ers.api.guide;

import cn.aurorian.ers.init.ErsEntityRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/** Posted on NeoForge.EVENT_BUS on both sides. Register from common code for server tracking. First registration wins. */
public final class RegisterRidingGuideEvent extends Event {
    private final Map<ResourceLocation, Entry<?>> entries = new HashMap<>();

    public static Map<ResourceLocation, Entry<?>> collect() {
        var event = new RegisterRidingGuideEvent();
        ErsEntityRegistry.registerGuideEntries(event);
        NeoForge.EVENT_BUS.post(event);
        return event.entries();
    }

    public <T extends LivingEntity> boolean register(EntityType<T> type) {
        return register(type, GuideModels.single());
    }

    public <T extends LivingEntity> boolean register(EntityType<T> type, GuideModels<T> models) {
        return register(type, models, 0);
    }

    public <T extends LivingEntity> boolean register(EntityType<T> type, int requiredLevel) {
        return register(type, GuideModels.single(), requiredLevel);
    }

    /** Minimum lifetime peak taming level for the compass, independent of the search cost. */
    public <T extends LivingEntity> boolean register(EntityType<T> type, GuideModels<T> models, int requiredLevel) {
        var id = BuiltInRegistries.ENTITY_TYPE.getResourceKey(type).orElseThrow().location();
        return entries.putIfAbsent(id, new Entry<>(type, models, requiredLevel)) == null;
    }

    public Map<ResourceLocation, Entry<?>> entries() {
        return Map.copyOf(entries);
    }

    public record Entry<T extends LivingEntity>(EntityType<T> type, GuideModels<T> models, int requiredLevel) {
        public Entry {
            Objects.requireNonNull(models);
            if (requiredLevel < 0) throw new IllegalArgumentException("Negative compass unlock level");
        }

        public Entry(EntityType<T> type, GuideModels<T> models) {
            this(type, models, 0);
        }

        public T createPreview(Level level, int index) {
            T mob = type.create(level);
            if (mob != null) {
                models.forms().get(index).setup().accept(mob);
                mob.refreshDimensions();
            }
            return mob;
        }
    }
}
