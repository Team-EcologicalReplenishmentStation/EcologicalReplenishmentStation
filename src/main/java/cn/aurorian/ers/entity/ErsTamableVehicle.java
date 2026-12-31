package cn.aurorian.ers.entity;

import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.ErsDataTickets;
import cn.aurorian.ers.client.MountCameraManager;
import cn.aurorian.ers.client.animator.OverlayAnimatedEntity;
import cn.aurorian.ers.client.animator.OverlayAnimationTrigger;
import cn.aurorian.ers.entity.ai.goal.HighGroundRetreatGoal;
import cn.aurorian.ers.init.ErsSerializers;
import cn.aurorian.ers.item.equipment.MountEquipment;
import cn.aurorian.ers.packet.MobPositionRiderPacket;
import cn.aurorian.ers.packet.MobTurnPacket;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.ers.util.TickHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Vector3d;
import org.joml.Vector3f;

public abstract class ErsTamableVehicle<T extends ErsTamableVehicle<?>> extends ErsTamable<T>
        implements ContainerListener, OverlayAnimatedEntity {
    protected ErsTamableVehicle(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        stableHead = false;
        this.overlayAnimationTrigger = new OverlayAnimationTrigger(this, OVERLAY_ANIM_TRIGGER_ID, OVERLAY_ANIM_KEY);
    }

    private static final EntityDataAccessor<MobRotDirection> ROT_DIRECTION =
            SynchedEntityData.defineId(ErsTamableVehicle.class, ErsSerializers.MOB_ROTATION_SERIALIZER.get());

    private static final EntityDataAccessor<Boolean> IS_DIVING =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> SWIM_STATE =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Float> STAMINA =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> ELITE =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> CAN_BE_ELITE =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> MATURE =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Float> RENDER_SIZE =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> BLOODY =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> ARMORED =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<BlockPos> RIDER_POS =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BLOCK_POS);

    private static final EntityDataAccessor<Boolean> IS_MOVING =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> OVERLAY_ANIM_TRIGGER_ID =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<String> OVERLAY_ANIM_KEY =
            SynchedEntityData.defineId(ErsTamableVehicle.class, EntityDataSerializers.STRING);

    protected float rideSpeed;
    private int shoreClimbUntil;
    private double shoreClimbLimit;

    private Vec3 previousMovementSyncPosition;

    public ErsTamableVehicle<?> leader;

    protected SimpleContainer inventory;

    protected boolean stableHead;

    private OverlayAnimationTrigger overlayAnimationTrigger;

    // Initialized by registerGoals during superclass construction.
    private @Nullable HighGroundRetreatGoal highGroundRetreat;

    protected final void registerHighGroundRetreat() {
        highGroundRetreat = new HighGroundRetreatGoal(this);
        goalSelector.addGoal(0, highGroundRetreat);
    }

    public final boolean isRetreatingFromHighGround() {
        return highGroundRetreat != null && highGroundRetreat.isRetreating();
    }

    public final void onPlayerDamaged(Player player) {
        if (highGroundRetreat != null) highGroundRetreat.recordHit(player);
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity target) {
        return super.canAttack(target) && (highGroundRetreat == null || !highGroundRetreat.avoids(target));
    }

    private MobRotDirection lastSentTurn;
    private Vec3 lastNavigationRecoveryPosition;
    private int navigationStuckTicks;


    public MobRotDirection getRotDirection() {
        return entityData.get(ROT_DIRECTION);
    }

    public void setRotDirection(MobRotDirection rotDirection) {
        setRotDirection(rotDirection, false);
    }

    public void setRotDirection(MobRotDirection rotDirection, boolean sync) {
        // Each direction/size pair is interned. Entity data also syncs to new trackers.
        boolean changed = getRotDirection() != rotDirection;
        if (changed) entityData.set(ROT_DIRECTION, rotDirection);
        if (sync && level().isClientSide && isControlledByLocalInstance()
                && (changed || lastSentTurn != rotDirection)) {
            PacketDistributor.sendToServer(new MobTurnPacket(this.getId(), rotDirection));
            lastSentTurn = rotDirection;
        }
    }

    public void onDiveKeyUpdate(boolean pressed) {
        if (!level().isClientSide) {
            entityData.set(IS_DIVING, pressed);
        }
    }

    public int getSwimState() {
        return entityData.get(SWIM_STATE);
    }

    public void setSwimState(int state) {
        entityData.set(SWIM_STATE, state);
    }

    public float getStamina() {
        return this.entityData.get(STAMINA);
    }

    public void setStamina(float i) {
        entityData.set(STAMINA, Math.max(Math.min(100f, i), 0f));
    }

    public boolean getStableHead() {
        return stableHead;
    }

    public void setStableHead(boolean stableHead) {
        this.stableHead = stableHead;
    }

    public double getThirdPersonCameraDistance(boolean isBackView) {
        return 7.0;
    }

    public double getThirdPersonCameraVerticalOffset(boolean isBackView) {
        return isBackView ? 4.0 : 3.5;
    }

    public boolean canBeElite() {
        return this.entityData.get(CAN_BE_ELITE);
    }

    public void setCanBeElite(boolean canBeElite) {
        this.entityData.set(CAN_BE_ELITE, canBeElite);
    }

    public boolean isElite() {
        return this.entityData.get(ELITE);
    }

    public void setElite(boolean elite) {
        this.entityData.set(ELITE, elite);
    }

    public boolean isMature() {
        return this.entityData.get(MATURE);
    }

    public void setMature(boolean mature) {
        this.entityData.set(MATURE, mature);
    }

    public float getRenderSize() {
        return entityData.get(RENDER_SIZE);
    }

    public void setRenderSize(float renderSize) {
        entityData.set(RENDER_SIZE, renderSize);
    }

    public void setBloody(boolean bloody) {
        entityData.set(BLOODY, bloody);
    }

    public boolean isBloody() {
        return entityData.get(BLOODY);
    }

    public boolean isArmored() {
        return entityData.get(ARMORED);
    }

    public void setArmored(boolean armored) {
        entityData.set(ARMORED, armored);
    }

    public BlockPos getRiderPos() {
        return entityData.get(RIDER_POS);
    }

    public void setRiderPos(BlockPos pos) {
        entityData.set(RIDER_POS, pos);
    }

    public void setIsMoving(boolean isMoving) {
        entityData.set(IS_MOVING, isMoving);
    }

    public boolean isMovingFlag() {
        return entityData.get(IS_MOVING);
    }

    public void setIsDiving(boolean diving) {
        entityData.set(IS_DIVING, diving);
    }

    public boolean isDiving() {
        return entityData.get(IS_DIVING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROT_DIRECTION, MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
        builder.define(IS_DIVING, false);
        builder.define(SWIM_STATE, 0);
        builder.define(DATA_VARIANT, 0);
        builder.define(STAMINA, 100f);
        builder.define(DATA_SADDLED, false);
        builder.define(CAN_BE_ELITE, false);
        builder.define(ELITE, false);
        builder.define(MATURE, false);
        builder.define(RENDER_SIZE, 1.0f);
        builder.define(BLOODY, false);
        builder.define(ARMORED, false);
        builder.define(RIDER_POS, BlockPos.ZERO);
        builder.define(IS_MOVING, false);
        builder.define(OVERLAY_ANIM_TRIGGER_ID, 0);
        builder.define(OVERLAY_ANIM_KEY, "");
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (RENDER_SIZE.equals(key) || ELITE.equals(key) || MATURE.equals(key)) {
            this.refreshDimensions();
        }
        if (OVERLAY_ANIM_TRIGGER_ID.equals(key) && level().isClientSide) {
            overlayAnimationTrigger.onTriggerSynced(entityData.get(OVERLAY_ANIM_TRIGGER_ID));
        }
    }

    @Override
    public EntityDataAccessor<Integer> getOverlayAnimTriggerId() {
        return OVERLAY_ANIM_TRIGGER_ID;
    }

    @Override
    public OverlayAnimationTrigger getOverlayAnimationTrigger() {
        return overlayAnimationTrigger;
    }

    @Override
    public void triggerOverlayAnimation() {
        overlayAnimationTrigger.trigger();
    }

    /**
     * 触发指定key的叠加动画
     */
    public void triggerOverlayAnimation(String animationKey) {
        if (!this.level().isClientSide) {
            this.entityData.set(OVERLAY_ANIM_KEY, animationKey);
            this.overlayAnimationTrigger.trigger(animationKey);
        }
    }

    @Override
    public Object getOverlayAnimator() {
        return null;
    }

    private int swimAnimationTicks;
    private boolean waterBottomWalking;

    protected boolean shouldPlaySwimAnimation() {
        return isInWater() && !isTouchingWaterBottom() && !waterBottomWalking && swimAnimationTicks >= 5;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            tickClientAnimations();
            return;
        }

        syncRiddenMovement();
        tickNavigationRecovery();
        tickStamina(WATER_ANIMAL, RECOVER_WHEN_WALK);
        if (isBloody() && (tickCount - getLastHurtMobTimestamp() > 2400 || isInWater())) {
            setBloody(false);
        }
        tickMountEquipment();
    }

    private void tickClientAnimations() {
        // Keep the walking animation while descending a single underwater block.
        // Only retain an existing walking state; nearby swimmers remain swimmers.
        if (!isInWater()) {
            waterBottomWalking = onGround();
        } else if (isTouchingWaterBottom()) {
            waterBottomWalking = true;
        } else if (getDeltaMovement().y > 0 || !hasWaterBottomSupport(1.05)) {
            waterBottomWalking = false;
        }
        // Ignore brief gaps while walking into water or over steps.
        swimAnimationTicks = isInWater() && !waterBottomWalking ? Math.min(swimAnimationTicks + 1, 5) : 0;
        overlayAnimationTrigger.tick();
        getAnimator().tick();
    }

    private void syncRiddenMovement() {
        // Rider movement arrives in vehicle packets, outside server travel().
        Vec3 position = this.position();
        setIsMoving(this.isVehicle()
                && this.previousMovementSyncPosition != null
                && ErsUtils.isMoving(
                        position.x - this.previousMovementSyncPosition.x,
                        position.z - this.previousMovementSyncPosition.z));
        this.previousMovementSyncPosition = position;
    }

    /**
     * Stops a path that has made no progress, then applies a small side-step if it remains blocked.
     * Behaviors will re-submit their target on the next update.
     */
    private void tickNavigationRecovery() {
        if (isVehicle() || isRetreatingFromHighGround() || isRestingForSleep() || (!getAttackState().isEmpty() && !getAttackState().getType().canMove())
                || !getNavigation().isInProgress()) {
            navigationStuckTicks = 0;
            lastNavigationRecoveryPosition = position();
            return;
        }
        Vec3 current = position();
        if (lastNavigationRecoveryPosition == null || current.distanceToSqr(lastNavigationRecoveryPosition) >= 0.04D) {
            navigationStuckTicks = 0;
        } else if (++navigationStuckTicks == 40) {
            getNavigation().stop();
            double angle = getRandom().nextDouble() * Math.PI * 2.0D;
            Vec3 offset = new Vec3(Math.cos(angle) * Math.max(0.6D, getBbWidth()),
                    0.0D, Math.sin(angle) * Math.max(0.6D, getBbWidth()));
            if (level().noCollision(this, getBoundingBox().move(offset))) {
                moveTo(current.x + offset.x, current.y, current.z + offset.z, getYRot(), getXRot());
            }
            navigationStuckTicks = 0;
        }
        lastNavigationRecoveryPosition = current;
    }

    private void tickMountEquipment() {
        for (int slot = 1; slot <= 3 && slot <= getInventorySize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof MountEquipment equipment) {
                equipment.tickEquip(stack, this);
            }
            if (stack.is(Items.TURTLE_HELMET)) {
                LivingEntity rider = getControllingPassenger();
                if (rider != null && !rider.isEyeInFluid(FluidTags.WATER)) {
                    rider.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
                }
            }
        }
    }

    public int staminaCount = 0;

    public float SWIM_COST = 0.1f;

    public float SPRINT_COST = 0.15f;

    public float RECOVER = 0.075f;

    public boolean WATER_ANIMAL = false;

    public boolean RECOVER_WHEN_WALK = true;

    public int healInterval = 400;

    public void executeDefaultAttackType() {}

    public void executeSpecialAttackType() {}

    public void executeJudgementAttackType() {}

    public void executeTurnAttackType() {}

    public void executeJumpAttackType() {}

    public void tickStamina(boolean waterAnimal, boolean recoverWhenWalk) {
        if (this.getControllingPassenger() instanceof Player) {
            if (this.isSprinting()) {
                staminaCount = 0;
                if (isInWater()) {
                    this.setStamina(this.getStamina() - SWIM_COST);
                } else {
                    this.setStamina(this.getStamina() - SPRINT_COST);
                }
            } else {
                if (!waterAnimal && isInWater()) return;
                if (!recoverWhenWalk && rideSpeed != 0) return;

                staminaCount++;
                if (staminaCount > 40) this.setStamina(this.getStamina() + getStaminaRecovery(RECOVER));
            }
        } else {
            staminaCount++;
            if (staminaCount > 40) {
                this.setStamina(this.getStamina() + getStaminaRecovery(RECOVER));
                if (getCommand() == 1) this.setStamina(this.getStamina() + getStaminaRecovery(0.4f));
            }
        }

        if (getStamina() <= 0) {
            setStamina(0);
        }
    }

    protected float getStaminaRecovery(float recovery) {
        return recovery;
    }

    /**
     * Common server-side tick logic for healing, hunger, auto-feeding, and age updates. Subclasses
     * should call this in their tick() method on the server side.
     */
    protected void tickCommonServer() {
        if (tickCount % 20 == 0) {
            if (tickCount % healInterval == 0) {
                this.heal(1);
            }
            if (doHunger) {
                tickHunger();
            }
            if (doAgeTick) {
                tickAgeUpdate();
            }
        }
    }

    protected void tickHunger() {
        float hunger = getHunger();
        if (tickCount % 100 == 0) {
            if (isElite()) hunger -= 0.1f;
            if (isMature()) hunger -= 0.1f;
            setHunger(hunger - 0.1f);
        }
        if ((hunger < 50 || this.getHealth() < this.getMaxHealth()) && tickCount % 200 == 0) {
            tickAutoFeed();
        }
    }

    protected void tickAutoFeed() {
        if (this.getInventory() == null) return;
        for (int slot = 5; slot <= 7; slot++) {
            if (!this.getInventory().getItem(slot).isEmpty()) {
                this.getInventory().removeItem(slot, 1);
                this.feed(10);
                this.heal(10);
                break;
            }
        }
    }

    protected void tickAgeUpdate() {
        if (this.getAgeInTicks() % 24000 == 0) {
            this.updateAgeFromServer();
        }
    }

    protected float getBaseHealthValue() {
        return 0;
    }

    protected float getBaseArmorValue() {
        return 0;
    }

    protected float getBoostedArmorValue() {
        return 10;
    }

    @Override
    public void containerChanged(@NotNull Container container) {
        if (this.inventory == null) return;
        this.setSaddled(!this.inventory.getItem(0).isEmpty());
        if (this.inventory.getContainerSize() > 4) {
            setArmored(!getInventory().getItem(4).isEmpty() && isElite());
        }

        boolean healthBoost = false;
        boolean armorBoost = false;
        for (int i = 1; i <= 3; i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                    healthBoost = true;
                }
                if (itemStack.is(Items.SHIELD)) {
                    armorBoost = true;
                }
            }
        }

        applyEquipmentBoosts(healthBoost, armorBoost);
    }

    protected void applyEquipmentBoosts(boolean healthBoost, boolean armorBoost) {
        double baseHealth = getBaseHealthValue();
        if (baseHealth <= 0) return;

        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(healthBoost ? baseHealth + 20 : baseHealth);
        this.getAttribute(Attributes.ARMOR).setBaseValue(armorBoost ? getBoostedArmorValue() : getBaseArmorValue());
    }

    @Override
    public void startAttack(ErsAttackType type) {
        if (type.getStaminaCost() > this.getStamina()) return;

        if (type.getStaminaCost() != 0) this.setStamina(getStamina() - type.getStaminaCost());

        super.startAttack(type);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", getVariantId());
        compound.putFloat("Stamina", getStamina());
        if (doAgeTick()) {
            compound.putBoolean("Elite", this.isElite());
            compound.putBoolean("CanBeElite", this.canBeElite());
            compound.putBoolean("Mature", this.isMature());
            compound.putFloat("RenderSize", this.getRenderSize());
        }

        saveMountInventory(compound);
    }

    public void saveMountInventory(CompoundTag compound) {
        compound.putBoolean("saddled", isSaddled());
        compound.putBoolean("Armored", isArmored());
        if (this.inventory != null) {
            ListTag itemsList = new ListTag();
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) {
                    CompoundTag itemTag = (CompoundTag) stack.save(registryAccess());
                    itemTag.putInt("Slot", i);
                    itemsList.add(itemTag);
                }
            }
            compound.put("Items", itemsList);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.setVariantId(compoundTag.getInt("Variant"));
        this.setStamina(compoundTag.getFloat("Stamina"));
        this.setSaddled(compoundTag.getBoolean("saddled"));
        this.setArmored(compoundTag.getBoolean("Armored"));
        if (doAgeTick()) {
            this.setElite(compoundTag.getBoolean("Elite"));
            this.setCanBeElite(compoundTag.getBoolean("CanBeElite"));
            this.setMature(compoundTag.getBoolean("Mature"));
            this.setRenderSize(compoundTag.getFloat("RenderSize"));
        }
        loadMountInventory(compoundTag);
    }

    public void loadMountInventory(CompoundTag compoundTag) {
        if (this.inventory != null) {
            this.inventory.clearContent();
            ListTag itemsList = compoundTag.getList("Items", 10);
            for (int i = 0; i < itemsList.size(); i++) {
                CompoundTag itemTag = itemsList.getCompound(i);
                int slot = itemTag.getInt("Slot");
                ItemStack stack = ItemStack.parseOptional(registryAccess(), itemTag);
                if (!stack.isEmpty() && slot >= 0 && slot < this.inventory.getContainerSize()) {
                    this.inventory.setItem(slot, stack);
                }
            }
        }
    }

    public int getVariantId() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariantId(int i) {
        this.entityData.set(DATA_VARIANT, i);
    }

    /** Trigger when mount move */
    public abstract void updateMount();

    public void updateLeader() {
        double followDistance = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB followArea = AABB.unitCubeFromLowerCorner(this.position()).inflate(followDistance, 10.0, followDistance);

        List<? extends Mob> nearbyMobs =
                this.level().getEntitiesOfClass(this.getClass(), followArea, EntitySelector.NO_SPECTATORS);

        ErsTamableVehicle<?> currentLeader = null;
        float largestScale = -1.0f;

        for (Mob candidate : nearbyMobs) {
            if (candidate instanceof ErsTamableVehicle<?> tamable && tamable.getType() == this.getType()) {
                if (!tamable.isAlive() || tamable.isBaby()) continue;
                if (this.isTame() && !tamable.isTame()) continue;
                float scale = tamable.getScale();
                if (scale > largestScale) {
                    largestScale = scale;
                    currentLeader = tamable;
                }
            }
        }

        if (currentLeader != null) {
            this.leader = currentLeader;
        }
    }

    @Override
    public boolean isSprinting() {
        return (super.isSprinting()
                        || (this.getControllingPassenger() instanceof Player player && player.isSprinting()))
                && getStamina() > 0;
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    public int getInventorySize() {
        return 7;
    }

    protected void createInventory() {
        this.inventory = new SimpleContainer(this.getInventorySize());
        this.inventory.addListener(this);
    }

    public @Nullable SimpleContainer getInventory() {
        return inventory;
    }

    public boolean isSaddled() {
        return entityData.get(DATA_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        entityData.set(DATA_SADDLED, saddled);
    }

    public abstract void equipSaddle();

    public boolean isSaddleable() {
        return isAlive() && isTame();
    }

    @Override
    protected void addPassenger(@NotNull Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof Player player
                && player.isLocalPlayer()
                && !EcologicalReplenishmentStation.leawindLoaded) {
            MountCameraManager.onDragonMount();
        }
    }

    @Override
    protected void removePassenger(@NotNull Entity passenger) {
        super.removePassenger(passenger);
        lastSentTurn = null;

        if (!this.level().isClientSide)
            TickHelper.tickLater(
                    this.level(),
                    2,
                    () -> {
                        if (getControllingPassenger() == null) {
                            setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                        }
                    });

        this.setSprinting(false);
        if (passenger instanceof Player player
                && player.isLocalPlayer()
                && !EcologicalReplenishmentStation.leawindLoaded) {
            MountCameraManager.onDragonDismount();
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = getFirstPassenger();
        return passenger instanceof Player ? (LivingEntity) passenger : null;
    }

    @Override
    public boolean isMoving() {
        if (this.level().isClientSide
                && this.getControllingPassenger() instanceof Player
                && !this.isControlledByLocalInstance()) {
            return isMovingFlag();
        }
        return super.isMoving();
    }

    @Override
    protected void positionRider(@NotNull Entity pPassenger, @NotNull MoveFunction pCallback) {
        if (level().isClientSide) {
            Vector3d vector3d = this.getAnimData(ErsDataTickets.SADDLE_POS);
            if (vector3d != null) {
                pCallback.accept(
                        pPassenger,
                        this.getX() + vector3d.x,
                        this.getY() + vector3d.y - 0.5f,
                        this.getZ() + vector3d.z);
                PacketDistributor.sendToServer(new MobPositionRiderPacket(
                        getId(), new Vector3f((float) vector3d.x, (float) vector3d.y, (float) vector3d.z)));
            }
        } else {
            pCallback.accept(
                    pPassenger,
                    this.getX() + getRiderPos().getX(),
                    this.getY() + getRiderPos().getY() + 0.5f,
                    this.getZ() + getRiderPos().getZ());
        }
    }

    @Nullable
    public Vec3 getDismountLocationInDirection(Vec3 pDirection, LivingEntity pPassenger) {
        double d0 = this.getX() + pDirection.x;
        double d1 = this.getBoundingBox().minY;
        double d2 = this.getZ() + pDirection.z;
        BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

        for (Pose pose : pPassenger.getDismountPoses()) {
            blockpos$mutableblockpos.set(d0, d1, d2);
            double d3 = this.getBoundingBox().maxY + 0.75D;

            while (true) {
                double d4 = this.level().getBlockFloorHeight(blockpos$mutableblockpos);
                if ((double) blockpos$mutableblockpos.getY() + d4 > d3) {
                    break;
                }

                if (DismountHelper.isBlockFloorValid(d4)) {
                    AABB aabb = pPassenger.getLocalBoundsForPose(pose);
                    Vec3 vec3 = new Vec3(d0, (double) blockpos$mutableblockpos.getY() + d4, d2);
                    if (DismountHelper.canDismountTo(this.level(), pPassenger, aabb.move(vec3))) {
                        pPassenger.setPose(pose);
                        return vec3;
                    }
                }

                blockpos$mutableblockpos.move(Direction.UP);
                if (!((double) blockpos$mutableblockpos.getY() < d3)) {
                    break;
                }
            }
        }

        return null;
    }

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(LivingEntity pLivingEntity) {
        Vec3 vec3 = getCollisionHorizontalEscapeVector(
                this.getBbWidth(),
                pLivingEntity.getBbWidth(),
                this.getYRot() + (pLivingEntity.getMainArm() == HumanoidArm.RIGHT ? 90.0F : -90.0F));
        Vec3 vec31 = this.getDismountLocationInDirection(vec3, pLivingEntity);
        if (vec31 != null) {
            return vec31;
        } else {
            Vec3 vec32 = getCollisionHorizontalEscapeVector(
                    this.getBbWidth(),
                    pLivingEntity.getBbWidth(),
                    this.getYRot() + (pLivingEntity.getMainArm() == HumanoidArm.LEFT ? 90.0F : -90.0F));
            Vec3 vec33 = this.getDismountLocationInDirection(vec32, pLivingEntity);
            return vec33 != null ? vec33 : this.position();
        }
    }

    private int calculateDownY() {
        if (this.getNavigation().getPath() != null) {
            Path path = this.getNavigation().getPath();
            Vec3 p = path.getEntityPosAtNode(this, Math.min(path.getNodeCount() - 1, path.getNextNodeIndex() + 1));
            if (p.y < this.getY() - 1) {
                return -1;
            }
        }
        return 1;
    }

    private static final ResourceLocation NELUMBO_STEM =
            ResourceLocation.fromNamespaceAndPath("prehistoricfauna", "nelumbo_stem");

    protected void breakBlock() {
        if (isSprinting() && EventHooks.canEntityGrief(this.level(), this)) {
            var stem = EcologicalReplenishmentStation.PrehistoricFaunaLoaded
                    ? net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(NELUMBO_STEM).orElse(null)
                    : null;
            final int bounds = 1;
            final int yMinus = calculateDownY();
            BlockPos.betweenClosedStream(
                            (int) Math.floor(this.getBoundingBox().minX) - bounds,
                            (int) Math.floor(this.getBoundingBox().minY) + yMinus,
                            (int) Math.floor(this.getBoundingBox().minZ) - bounds,
                            (int) Math.floor(this.getBoundingBox().maxX) + bounds,
                            (int) Math.floor(this.getBoundingBox().maxY) + bounds,
                            (int) Math.floor(this.getBoundingBox().maxZ) + bounds)
                    .forEach(pos -> {
                        final BlockState state = level().getBlockState(pos);
                        if (state.is(Blocks.LILY_PAD)
                                || state.is(BlockTags.LEAVES)
                                || state.is(Blocks.MANGROVE_ROOTS)
                                || state.is(Blocks.COBWEB)
                                || (stem != null && state.is(stem))) {
                            this.setDeltaMovement(this.getDeltaMovement().multiply(0.8F, 1, 0.8F));
                            if (!level().isClientSide) {
                                level().destroyBlock(pos, false);
                            }
                        }
                    });
        }
    }

    public void breakWood() {
        if (EventHooks.canEntityGrief(this.level(), this)) {
            final int bounds = 2;
            final int yMinus = calculateDownY();
            BlockPos.betweenClosedStream(
                            (int) Math.floor(this.getBoundingBox().minX) - bounds,
                            (int) Math.floor(this.getBoundingBox().minY) + yMinus,
                            (int) Math.floor(this.getBoundingBox().minZ) - bounds,
                            (int) Math.floor(this.getBoundingBox().maxX) + bounds,
                            (int) Math.floor(this.getBoundingBox().maxY) + bounds,
                            (int) Math.floor(this.getBoundingBox().maxZ) + bounds)
                    .forEach(pos -> {
                        final BlockState state = level().getBlockState(pos);
                        if (state.is(BlockTags.LOGS) || state.is(Blocks.BAMBOO)) {
                            if (!level().isClientSide) {
                                level().destroyBlock(pos, false);
                            }
                        }
                    });
        }
    }

    protected void stompEffect(float hurtSize, float forwards, float damage) {
        Vec3 center = this.position().add(new Vec3(0, 0, forwards).yRot(-this.yBodyRot * ((float) Math.PI / 180F)));

        AABB aabb = new AABB(center.subtract(hurtSize, 1, hurtSize), center.add(hurtSize, 1, hurtSize));

        for (AttackHit hit : AttackHit.findWithinRadius(this, aabb, center, hurtSize,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            LivingEntity living = hit.target();
            if (living.getVehicle() != this
                    && !this.isAlliedTo(living)
                    && living.getType() != this.getType()) {
                if (hit.hitbox() == living) {
                    stompDamage(damage, living);
                } else if (hit.hurt(damageSources().mobAttack(this), damage)) {
                    onStompDamage(living);
                }
            }
        }
    }

    protected void stompDamage(float damage, LivingEntity living) {
        if (living.hurt(damageSources().mobAttack(this), damage)) onStompDamage(living);
    }

    protected void onStompDamage(LivingEntity living) {
        Vec3 vec31 = (new Vec3(this.getX() - living.getX(), 0.0D, this.getZ() - living.getZ()))
                .normalize()
                .scale(0.5F);

        living.setDeltaMovement(
                living.getDeltaMovement().x / 2.0D - vec31.x,
                living.onGround()
                        ? Math.min(0.4D, living.getDeltaMovement().y / 2.0D + (double) 0.5F)
                        : living.getDeltaMovement().y,
                living.getDeltaMovement().z / 2.0D - vec31.z);
    }

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, @NotNull DamageSource pSource) {
        float[] ret = CommonHooks.onLivingFall(this, pFallDistance, pMultiplier);
        if (ret == null) {
            return false;
        } else {
            pFallDistance = ret[0];
            pMultiplier = ret[1];
            int i = this.calculateFallDamage(pFallDistance, pMultiplier);
            if (i > 0) {
                this.playSound(this.getFallSounds().big(), 1.0F, 1.0F);
                this.playBlockFallSound();
                this.hurt(pSource, (float) i);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource pSource, boolean pRecentlyHit) {
        if (isSoul()) return;

        super.dropCustomDeathLoot(level, pSource, pRecentlyHit);

        if (this.inventory != null) {
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                this.spawnAtLocation(stack);
                this.inventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void move(@NotNull MoverType type, @NotNull Vec3 movement) {
        if (!level().isClientSide
                && type == MoverType.PLAYER
                && getControllingPassenger() instanceof Player
                && !onGround()
                && canRecoverRiddenStepSupport()
                && movement.horizontalDistanceSqr() > 0.0
                && movement.y > 0.0
                && movement.y <= maxUpStep()) {
            // Stepping can clear onGround. Vehicle packet validation subtracts
            // 1e-6 from Y, leaving an uphill packet just below the next step top.
            // Restore step eligibility only with collision support at the feet;
            // super.move still resolves the entire movement against collisions.
            AABB bounds = getBoundingBox();
            AABB support = new AABB(
                    bounds.minX + 0.001, bounds.minY - 1.0E-5, bounds.minZ + 0.001,
                    bounds.maxX - 0.001, bounds.minY, bounds.maxZ - 0.001);
            if (level().getBlockCollisions(this, support).iterator().hasNext()) {
                setOnGround(true);
            }
        }
        if (type == MoverType.SELF && isControlledByLocalInstance()) {
            movement = getShoreClimbMovement(movement);
        }
        super.move(type, movement);
    }

    private Vec3 getShoreClimbMovement(Vec3 movement) {
        if (!horizontalCollision || !(getControllingPassenger() instanceof Player rider)
                || rider.zza <= 0 || rideSpeed <= 0 || isDiving()
                || (!getAttackState().isEmpty() && !getAttackState().getType().canMove())) {
            shoreClimbUntil = 0;
            return movement;
        }

        // Keep climbing briefly after the feet leave the water, up to a one-block bank.
        if (isInWater()) {
            shoreClimbLimit = getY() + getFluidTypeHeight(NeoForgeMod.WATER_TYPE.value()) + 1.25D;
            shoreClimbUntil = tickCount + 5;
        } else if (tickCount >= shoreClimbUntil || onGround()) {
            return movement;
        }

        double lift = Math.min(0.36D, shoreClimbLimit - getY());
        if (lift <= 0 || !level().noCollision(this, getBoundingBox().expandTowards(0, lift, 0))) {
            shoreClimbUntil = 0;
            return movement;
        }

        // A wall cancels horizontal velocity. Move onto the lip in the same step that clears it.
        Vec3 forward = Vec3.directionFromRotation(0, getYRot());
        double push = Math.max(0.0D, 0.16D - movement.dot(forward));
        return new Vec3(movement.x + forward.x * push, Math.max(movement.y, lift),
                movement.z + forward.z * push);
    }

    protected boolean canRecoverRiddenStepSupport() {
        return !isInFluidType() && !isNoGravity() && getAttackState().isEmpty();
    }

    public void tickStableHead() {
        float pitch = this.getAnimator().getModelPitch(this.getAnimator().getPartialTick());
        if (this.isInWater()) {
            setStableHead(pitch < 20);
        } else if (this.onGround()) {
            setStableHead(true);
        } else if (isFalling()) {
            setStableHead(false);
        }
    }

    @Override
    protected boolean isAffectedByFluids() {
        // Walking on the bottom uses land acceleration and block friction,
        // including the normal ridden walking/sprinting speed and braking.
        if (isInWater() && onGround()) return false;
        return super.isAffectedByFluids();
    }

    @Override
    protected void waterAiStep(float waterHeight) {
        if (isInWater()) {
            // Stepping up can clear onGround even while the feet are supported.
            // Check collision shapes so partial blocks also count as the bottom.
            boolean touchingBottom = isTouchingWaterBottom();
            this.setNoGravity(!touchingBottom);

            // Depth control would pull the mount back down before its feet clear the bank.
            if (tickCount < shoreClimbUntil) return;

            if (this.getControllingPassenger() != null && touchingBottom && getSwimState() != 3 && !isDiving()) {
                setSwimState(0);
                Vec3 delta = this.getDeltaMovement();
                if (delta.y > 0) {
                    this.setDeltaMovement(delta.x, 0, delta.z);
                }
                return;
            }

            if (!touchingBottom && getSwimState() == 0) {
                if (wasEyeInWater) setSwimState(2);
                else setSwimState(1);
            }

            if (wasEyeInWater && getSwimState() == 1 && !touchingBottom) {
                this.setDeltaMovement(this.getDeltaMovement().add(0, 0.01, 0));
            } else if (getSwimState() != 3) {
                this.adjustWaterDepth(waterHeight);
            }
        } else {
            this.setNoGravity(false);
            if (getSwimState() != 3) {
                this.setSwimState(0);
            } else {
                if (this.level().isClientSide) return;
                TickHelper.tickLater(this.level(), 40, () -> setSwimState(0));
            }
        }
    }

    protected float calculateScale() {
        int age = getAgeInDays();
        if (this.isMature()) {
            age -= 20;
        }
        return ErsUtils.calculateRenderSize(age);
    }

    public boolean checkEquipment(Item equipment) {
        for (int i = 1; i <= 3; i++) {
            ItemStack itemStack = getInventory().getItem(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.is(equipment)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isFalling() {
        return !this.onGround() && !this.isInWater() && !this.isInLava() && this.getDeltaMovement().y < -0.8;
    }

    // 疾跑不上浮
    @Override
    public @NotNull Vec3 getFluidFallingAdjustedMovement(
            double pGravity, boolean pIsFalling, @NotNull Vec3 pDeltaMovement) {
        if (!this.isNoGravity()) {
            double d0;
            if (pIsFalling
                    && java.lang.Math.abs(pDeltaMovement.y - 0.005) >= 0.003
                    && java.lang.Math.abs(pDeltaMovement.y - pGravity / 16.0) < 0.003) {
                d0 = -0.003;
            } else {
                d0 = pDeltaMovement.y - pGravity / 16.0;
            }

            return new Vec3(pDeltaMovement.x, d0, pDeltaMovement.z);
        } else {
            return pDeltaMovement;
        }
    }
}
