package cn.aurorian.ers.api.hitbox;

import cn.aurorian.ers.init.ErsEntities;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Per-parent manager. Define parts once in the entity constructor, identically on both sides. */
public final class SubHitboxManager {
    private final Entity parent;
    private final int updateInterval;
    private final Map<String, Part> parts = new LinkedHashMap<>();
    private int ticksUntilUpdate;

    public SubHitboxManager(Entity parent) {
        this(parent, 1);
    }

    /** Positions and resizes children every updateInterval server ticks. */
    public SubHitboxManager(Entity parent, int updateInterval) {
        if (updateInterval < 1) throw new IllegalArgumentException("Update interval must be positive");
        this.parent = Objects.requireNonNull(parent);
        this.updateInterval = updateInterval;
    }

    public Entity getParent() { return parent; }

    /** Offsets are in blocks: local X, +Y up, +Z forward, relative to body yaw. */
    public Part add(String name, float width, float height, float depth, Vec3 offset) {
        if (name == null || name.isBlank() || parts.containsKey(name)) {
            throw new IllegalArgumentException("Empty or duplicate sub-hitbox name: " + name);
        }
        Part part = new Part(name, width, height, depth, offset);
        parts.put(name, part);
        return part;
    }

    public Part get(String name) {
        Part part = parts.get(name);
        if (part == null) throw new IllegalArgumentException("Unknown sub-hitbox: " + name);
        return part;
    }

    public Collection<Part> parts() { return Collections.unmodifiableCollection(parts.values()); }

    /** Normally invoked automatically by ERS. Updates are authoritative on the server only. */
    public void tick() {
        if (parent.level().isClientSide) return;
        if (!parent.isAlive()) {
            discard();
            return;
        }
        if (!(parent instanceof SubHitboxProvider provider) || provider.getSubHitboxes() != this) {
            throw new IllegalStateException("Parent must expose its own SubHitboxManager");
        }
        provider.tickSubHitboxState();
        if (ticksUntilUpdate > 0) {
            ticksUntilUpdate--;
            return;
        }
        ticksUntilUpdate = updateInterval - 1;
        provider.updateSubHitboxes(this);
        float yaw = parent instanceof LivingEntity living ? living.yBodyRot : parent.getYRot();
        for (Part part : parts.values()) {
            if (!part.enabled) {
                part.discardEntities();
                continue;
            }
            Vec3 position = parent.position().add(part.offset.yRot((float) Math.toRadians(-yaw)));
            part.entity = updateChild(part, part.entity, position, part.width, part.height, part.depth);
            part.trimAdditionalEntities(part.additionalBounds.size());
            for (int index = 0; index < part.additionalBounds.size(); index++) {
                AABB bounds = part.additionalBounds.get(index);
                Vec3 center = bounds.getCenter();
                Vec3 childPosition = parent.position().add(center.x, bounds.minY, center.z);
                if (index == part.additionalEntities.size()) part.additionalEntities.add(null);
                SubHitboxEntity child = updateChild(part, part.additionalEntities.get(index), childPosition,
                        (float) bounds.getXsize(), (float) bounds.getYsize(), (float) bounds.getZsize());
                part.additionalEntities.set(index, child);
            }
        }
    }

    private SubHitboxEntity updateChild(Part part, SubHitboxEntity child, Vec3 position,
            float width, float height, float depth) {
        if (child != null && child.level() != parent.level()) {
            child.discard();
            child = null;
        }
        boolean spawn = child == null || child.isRemoved();
        if (spawn) {
            child = new SubHitboxEntity(ErsEntities.SUB_HITBOX.get(), parent.level());
            child.bind(parent, part);
        }
        child.setSize(width, height, depth);
        child.setSolid(part.solid);
        child.setPos(position);
        return !spawn || parent.level().addFreshEntity(child) ? child : null;
    }

    public void discard() {
        ticksUntilUpdate = 0;
        for (Part part : parts.values()) part.discardEntities();
    }

    public static final class Part {
        private final String name;
        private float width, height, depth;
        private float damageMultiplier = 1F;
        private Vec3 offset;
        private boolean enabled = true;
        private boolean solid;
        private SubHitboxEntity entity;
        private List<AABB> additionalBounds = List.of();
        private final List<SubHitboxEntity> additionalEntities = new ArrayList<>();

        private Part(String name, float width, float height, float depth, Vec3 offset) {
            this.name = name;
            size(width, height, depth);
            offset(offset);
        }

        public String name() { return name; }
        public Vec3 offset() { return offset; }
        public boolean enabled() { return enabled; }
        float damageMultiplier() { return damageMultiplier; }
        /** Primary server-side runtime child; null before spawning or while disabled. */
        public SubHitboxEntity entity() { return entity; }

        /** Additional world-axis boxes relative to the parent position. */
        void additionalBounds(List<AABB> bounds) { additionalBounds = bounds; }

        private void trimAdditionalEntities(int count) {
            while (additionalEntities.size() > count) {
                SubHitboxEntity child = additionalEntities.removeLast();
                if (child != null) child.discard();
            }
        }

        private void discardEntities() {
            if (entity != null) entity.discard();
            entity = null;
            trimAdditionalEntities(0);
        }

        public Part offset(Vec3 offset) {
            Objects.requireNonNull(offset);
            if (!Double.isFinite(offset.x) || !Double.isFinite(offset.y) || !Double.isFinite(offset.z)) {
                throw new IllegalArgumentException("Sub-hitbox offset must be finite");
            }
            this.offset = offset;
            return this;
        }

        public Part size(float width, float height, float depth) {
            if (!Float.isFinite(width) || !Float.isFinite(height) || !Float.isFinite(depth)
                    || width <= 0 || height <= 0 || depth <= 0) {
                throw new IllegalArgumentException("Sub-hitbox dimensions must be finite and positive");
            }
            this.width = width;
            this.height = height;
            this.depth = depth;
            return this;
        }

        public Part enabled(boolean enabled) { this.enabled = enabled; return this; }

        /** Scales incoming damage before forwarding it to the parent. Zero disables damage forwarding. */
        public Part damageMultiplier(float multiplier) {
            if (!Float.isFinite(multiplier) || multiplier < 0F) {
                throw new IllegalArgumentException("Damage multiplier must be finite and non-negative");
            }
            this.damageMultiplier = multiplier;
            return this;
        }

        /** Opt in to blocking other entities. Does not alter parent navigation/block collision. */
        public Part solid(boolean solid) { this.solid = solid; return this; }
    }
}
