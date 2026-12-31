package cn.aurorian.ers.api.hitbox;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** Networked, non-persistent child entity. Position denotes the bottom center of its AABB. */
public final class SubHitboxEntity extends Entity {
    // Store IDs so the values do not hold the client level alive after disconnecting.
    private static final Map<Level, Map<UUID, Set<Integer>>> CLIENT_PARTS = new WeakHashMap<>();
    private static final EntityDataAccessor<Integer> PARENT_ID =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> PARENT_UUID =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> NAME =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> WIDTH =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DEPTH =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> SOLID =
            SynchedEntityData.defineId(SubHitboxEntity.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    private UUID indexedParent;
    @Nullable
    private SubHitboxManager.Part part;

    public SubHitboxEntity(EntityType<? extends SubHitboxEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PARENT_ID, -1);
        builder.define(PARENT_UUID, Optional.empty());
        builder.define(NAME, "");
        builder.define(WIDTH, 1F);
        builder.define(HEIGHT, 1F);
        builder.define(DEPTH, 1F);
        builder.define(SOLID, false);
    }

    void bind(Entity parent, SubHitboxManager.Part part) {
        this.part = part;
        entityData.set(PARENT_ID, parent.getId());
        entityData.set(PARENT_UUID, Optional.of(parent.getUUID()));
        entityData.set(NAME, part.name());
    }

    @Nullable
    public Entity getParent() {
        Entity parent = level().getEntity(entityData.get(PARENT_ID));
        return parent != null && entityData.get(PARENT_UUID).filter(parent.getUUID()::equals).isPresent()
                ? parent : null;
    }

    public String getPartName() { return entityData.get(NAME); }

    public float damageMultiplier() {
        return part == null ? 1F : part.damageMultiplier();
    }

    /** Tests the tracked parts of a parent on the client thread. */
    public static boolean anyClientPartMatches(Entity parent, Predicate<SubHitboxEntity> predicate) {
        if (!parent.level().isClientSide) return false;
        Map<UUID, Set<Integer>> byParent = CLIENT_PARTS.get(parent.level());
        if (byParent == null) return false;
        Set<Integer> partIds = byParent.get(parent.getUUID());
        if (partIds == null) return false;

        for (int partId : partIds) {
            if (parent.level().getEntity(partId) instanceof SubHitboxEntity part
                    && !part.isRemoved() && part.getParent() == parent && predicate.test(part)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (level().isClientSide) indexClientPart();
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        if (level().isClientSide) unindexClientPart();
    }

    private void indexClientPart() {
        unindexClientPart();
        indexedParent = entityData.get(PARENT_UUID).orElse(null);
        if (indexedParent != null) {
            CLIENT_PARTS.computeIfAbsent(level(), ignored -> new HashMap<>())
                    .computeIfAbsent(indexedParent, ignored -> new HashSet<>()).add(getId());
        }
    }

    private void unindexClientPart() {
        if (indexedParent == null) return;
        Map<UUID, Set<Integer>> byParent = CLIENT_PARTS.get(level());
        if (byParent != null) {
            Set<Integer> partIds = byParent.get(indexedParent);
            if (partIds != null) {
                partIds.remove(getId());
                if (partIds.isEmpty()) byParent.remove(indexedParent);
            }
            if (byParent.isEmpty()) CLIENT_PARTS.remove(level());
        }
        indexedParent = null;
    }

    void setSize(float width, float height, float depth) {
        entityData.set(WIDTH, width);
        entityData.set(HEIGHT, height);
        entityData.set(DEPTH, depth);
        setBoundingBox(makeBoundingBox());
    }

    void setSolid(boolean solid) { entityData.set(SOLID, solid); }

    @Override
    protected AABB makeBoundingBox() {
        double halfWidth = entityData.get(WIDTH) / 2D;
        double halfDepth = entityData.get(DEPTH) / 2D;
        return new AABB(getX() - halfWidth, getY(), getZ() - halfDepth,
                getX() + halfWidth, getY() + entityData.get(HEIGHT), getZ() + halfDepth);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PARENT_UUID.equals(key) && level().isClientSide && isAddedToLevel()) {
            indexClientPart();
        }
        if (WIDTH.equals(key) || HEIGHT.equals(key) || DEPTH.equals(key)) {
            setBoundingBox(makeBoundingBox());
        }
    }

    @Override
    public void tick() {
        super.tick();
        Entity parent = getParent();
        // On clients the parent can arrive after the child; let the server remove orphaned parts.
        if (!level().isClientSide && (parent == null || !parent.isAlive())) discard();
    }

    @Override
    public boolean isPickable() {
        Entity parent = getParent();
        return !isRemoved() && parent != null && parent.isAlive();
    }

    @Override
    public boolean canBeCollidedWith() { return isPickable() && entityData.get(SOLID); }

    @Override
    public boolean canCollideWith(Entity other) {
        Entity parent = getParent();
        return parent != null && canBeCollidedWith() && other != parent && !other.isPassengerOfSameVehicle(parent)
                && !(other instanceof SubHitboxEntity part && part.getParent() == parent);
    }

    @Override
    public Entity getRootVehicle() {
        Entity parent = getParent();
        // Vanilla collision and projectile owner filtering must treat parts as part of their parent.
        return parent == null ? this : parent.getRootVehicle();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !(getParent() instanceof SubHitboxProvider provider)) return false;

        float multiplier = damageMultiplier();
        return multiplier > 0F && provider.hurtSubHitbox(this, source, amount * multiplier);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        Entity parent = getParent();
        return parent instanceof SubHitboxProvider provider
                ? provider.interactSubHitbox(this, player, hand) : InteractionResult.PASS;
    }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
