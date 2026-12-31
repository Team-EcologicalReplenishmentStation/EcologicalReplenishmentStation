package cn.aurorian.oasis.entity.pterocursorxianluo;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.client.animator.OverlayAnimatedEntity;
import cn.aurorian.ers.client.animator.OverlayAnimationTrigger;
import cn.aurorian.ers.effect.ErsBleedingEffect;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.ai.goal.ErsHurtByTargetGoal;
import cn.aurorian.ers.init.ErsMobEffects;
import cn.aurorian.oasis.client.animator.PterocursorXianluoAnimator;
import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import cn.aurorian.oasis.entity.pterocursorxianluo.ai.XianluoAttackGoal;
import cn.aurorian.oasis.entity.pterocursorxianluo.ai.XianluoPounceGoal;
import cn.aurorian.oasis.entity.pterocursorxianluo.ai.XianluoPreyTargetGoal;
import cn.aurorian.oasis.entity.pterocursorxianluo.ai.XianluoRetreatGoal;
import cn.aurorian.oasis.init.OasisItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

public class PterocursorXianluoEntity extends ErsTamable<PterocursorXianluoEntity> implements OverlayAnimatedEntity, Feedable {
    private static final double SPRINT_BOOST = 0.20;
    private static final AttributeModifier SPRINTING_SPEED_MODIFIER = new AttributeModifier(
            ResourceLocation.withDefaultNamespace("sprinting"), SPRINT_BOOST,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final int FOLLOW_RANGE = 16;
    private static final double POUNCE_RANGE = 3.5;
    private static final double POUNCE_JUMP_SPEED = 0.65;
    private static final int POUNCE_WINDUP = 4;
    private static final int POUNCE_TIMEOUT = 24;
    private static final int POUNCE_COOLDOWN = 120;
    private static final int HOLD_DURATION = 60;
    private static final int HOLD_DAMAGE_INTERVAL = 20;
    private static final float HOLD_DAMAGE = 5.0F;
    private static final int MAX_BLEED_AMPLIFIER = 2; // Amplifier 0 is the first stack.
    private static final EntityDataAccessor<Byte> SPECIAL_POSE =
            SynchedEntityData.defineId(PterocursorXianluoEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> OVERLAY_ANIM_TRIGGER_ID =
            SynchedEntityData.defineId(PterocursorXianluoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> OVERLAY_ANIM_KEY =
            SynchedEntityData.defineId(PterocursorXianluoEntity.class, EntityDataSerializers.STRING);
    private static final byte NORMAL = 0;
    private static final byte ASCENDING = 1;
    private static final byte HOLDING = 2;
    private static final byte FALLING = 3;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.run");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.swim");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.sit");
    private static final RawAnimation UP = RawAnimation.begin().thenPlayAndHold("animation.up");
    private static final RawAnimation HOLD_ATTACK = RawAnimation.begin().thenLoop("animation.hold_attack");
    private static final RawAnimation DOWN = RawAnimation.begin().thenPlayAndHold("animation.down");

    private final PterocursorXianluoAnimator animator = new PterocursorXianluoAnimator(this);
    private final OverlayAnimationTrigger overlayAnimationTrigger =
            new OverlayAnimationTrigger(this, OVERLAY_ANIM_TRIGGER_ID, OVERLAY_ANIM_KEY);
    @Nullable
    private LivingEntity pounceTarget;
    private int nextPounceTick;
    private int pounceTicks;
    private int holdTicks;

    public PterocursorXianluoEntity(EntityType<? extends PterocursorXianluoEntity> type, Level level) {
        super(type, level);
        this.getNavigation().setCanFloat(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPECIAL_POSE, NORMAL);
        builder.define(OVERLAY_ANIM_TRIGGER_ID, 0);
        builder.define(OVERLAY_ANIM_KEY, "");
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (OVERLAY_ANIM_TRIGGER_ID.equals(key) && this.level().isClientSide) {
            this.overlayAnimationTrigger.onTriggerSynced(this.entityData.get(OVERLAY_ANIM_TRIGGER_ID));
        }
    }

    @Override
    public EntityDataAccessor<Integer> getOverlayAnimTriggerId() {
        return OVERLAY_ANIM_TRIGGER_ID;
    }

    @Override
    public OverlayAnimationTrigger getOverlayAnimationTrigger() {
        return this.overlayAnimationTrigger;
    }

    @Override
    public void triggerOverlayAnimation() {
        this.overlayAnimationTrigger.trigger("pterocursor_xianluo.attack");
    }

    @Override
    public PterocursorXianluoAnimator getOverlayAnimator() {
        return this.animator;
    }

    public void stopAttackAnimation() {
        this.overlayAnimationTrigger.trigger();
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE);
    }

    public static boolean checkSpawnRules(EntityType<PterocursorXianluoEntity> type, ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        var ground = level.getBlockState(pos.below());
        return (ground.is(BlockTags.SAND) || ground.is(BlockTags.TERRACOTTA)
                || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON)) && level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 5;
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull DifficultyInstance difficulty,
            @NotNull MobSpawnType reason,
            @Nullable SpawnGroupData group) {
        return super.finalizeSpawn(level, difficulty, reason, group == null ? new AgeableMobGroupData(false) : group);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new XianluoPounceGoal(this));
        this.goalSelector.addGoal(3, new XianluoRetreatGoal(this));
        this.goalSelector.addGoal(4, new XianluoAttackGoal(this, 1.5, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0395, 8.0F, 3.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.945));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new ErsHurtByTargetGoal(this));
//        this.targetSelector.addGoal(4, new XianluoPreyTargetGoal<>(this, Player.class));
        this.targetSelector.addGoal(5, new XianluoPreyTargetGoal<>(this, CaeruleusEntity.class));
    }

    @Override
    public void setSprinting(boolean sprinting) {
        super.setSprinting(sprinting);
        if (this.isSprinting()) {
            var movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            movementSpeed.removeModifier(SPRINTING_SPEED_MODIFIER.id());
            movementSpeed.addTransientModifier(SPRINTING_SPEED_MODIFIER);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.waterAiStep(this.getBbHeight() * 0.65f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            this.animator.tick();
            return;
        }

        if (holdTicks != 0) {
            tickHoldAttack();
        } else if (pounceTarget != null) {
            tickPounce();
        }

        byte pose = NORMAL;
        if (holdTicks != 0) {
            pose = HOLDING;
        } else if (pounceTarget != null && (pounceTicks <= POUNCE_WINDUP || getDeltaMovement().y >= 0)) {
            pose = ASCENDING;
        } else if (!onGround() && !isInWaterOrBubble() && !isPassenger()) {
            if (getDeltaMovement().y < 0) pose = FALLING;
        }
        entityData.set(SPECIAL_POSE, pose);
    }

    public boolean canStartPounce() {
        if (holdTicks != 0) return isPassenger();
        LivingEntity target = getTarget();
        return tickCount >= nextPounceTick && onGround() && !isInWaterOrBubble() && !isPassenger()
                && !isOrderedToSit() && target != null && distanceToSqr(target) <= POUNCE_RANGE * POUNCE_RANGE
                && canPounceOn(target) && getSensing().hasLineOfSight(target);
    }

    public void startPounce() {
        if (holdTicks != 0) return;
        LivingEntity target = getTarget();
        if (target == null) return;
        pounceTarget = target;
        pounceTicks = 0;
        nextPounceTick = tickCount + POUNCE_COOLDOWN;
        getNavigation().stop();
        this.stopAttackAnimation();
    }

    public boolean isPouncing() {
        return pounceTarget != null || holdTicks != 0;
    }

    public void stopPounce() {
        pounceTarget = null;
        if (holdTicks != 0) releaseHold();
    }

    private boolean canPounceOn(LivingEntity target) {
        return target.level() == level() && target.isAlive() && canAttack(target) && !isAlliedTo(target)
                && !(target instanceof PterocursorXianluoEntity) && !target.isInWaterOrBubble()
                && !target.hasEffect(ErsMobEffects.BLEEDING)
                && isAtLeastPlayerSized(target)
                && target.getPassengers().stream().noneMatch(PterocursorXianluoEntity.class::isInstance);
    }

    private static boolean isAtLeastPlayerSized(LivingEntity target) {
        var bounds = target.getBoundingBox();
        var player = EntityType.PLAYER.getDimensions();
        return bounds.getXsize() + Mth.EPSILON >= player.width()
                && bounds.getYsize() + Mth.EPSILON >= player.height()
                && bounds.getZsize() + Mth.EPSILON >= player.width();
    }

    private void tickPounce() {
        LivingEntity target = pounceTarget;
        if (target == null) return;
        if (++pounceTicks > POUNCE_TIMEOUT || isInWaterOrBubble() || isOrderedToSit() || isNoAi() || !canPounceOn(target)) {
            pounceTarget = null;
            return;
        }
        if (pounceTicks <= POUNCE_WINDUP) {
            getLookControl().setLookAt(target);
            if (pounceTicks == POUNCE_WINDUP) {
                if (!onGround() || distanceToSqr(target) > POUNCE_RANGE * POUNCE_RANGE || !hasLineOfSight(target)) {
                    pounceTarget = null;
                    return;
                }
                Vec3 direction = target.position().subtract(position());
                setDeltaMovement(direction.x * 0.18, POUNCE_JUMP_SPEED, direction.z * 0.18);
                setOnGround(false);
                hasImpulse = true;
            }
            return;
        }
        if (getBoundingBox().inflate(0.2, 0.45, 0.2).intersects(target.getBoundingBox())
                && hasLineOfSight(target) && startRiding(target, true)) {
            pounceTarget = null;
            holdTicks = HOLD_DURATION;
            setDeltaMovement(Vec3.ZERO);
            if (target instanceof Mob) target.setLastHurtByMob(this);
            ErsBleedingEffect.giveBleedingEffect(target, MAX_BLEED_AMPLIFIER);
        } else if (onGround()) {
            pounceTarget = null;
        }
    }

    private void tickHoldAttack() {
        if (holdTicks < 0 || !(getVehicle() instanceof LivingEntity target) || !target.isAlive() || !canAttack(target)
                || isAlliedTo(target) || target.isInWaterOrBubble() || isOrderedToSit() || isNoAi()) {
            releaseHold();
            return;
        }
        --holdTicks;
        if (holdTicks % HOLD_DAMAGE_INTERVAL == 0) {
            target.hurt(this.damageSources().mobAttack(this), HOLD_DAMAGE);
        }
        if (holdTicks == 0 || !target.isAlive()) {
            releaseHold();
        } else if (holdTicks % HOLD_DAMAGE_INTERVAL == 0) {
            ErsBleedingEffect.giveBleedingEffect(target, MAX_BLEED_AMPLIFIER);
        }
    }

    private void releaseHold() {
        if (isPassenger()) {
            stopRiding();
            if (!isPassenger()) setOnGround(false);
        }
        // If a dismount hook canceled the release, retry without applying further bleeding.
        holdTicks = isPassenger() ? -1 : 0;
    }

    @Override
    public boolean startRiding(@NotNull Entity vehicle, boolean force) {
        boolean mounted = super.startRiding(vehicle, force);
        if (mounted && vehicle instanceof ServerPlayer player) {
            // The vanilla passenger broadcast excludes the player acting as the vehicle.
            player.connection.send(new ClientboundSetPassengersPacket(player));
        }
        return mounted;
    }

    @Override
    public void removeVehicle() {
        Entity vehicle = this.getVehicle();
        super.removeVehicle();
        if (vehicle instanceof ServerPlayer player && this.getVehicle() != vehicle) {
            player.connection.send(new ClientboundSetPassengersPacket(player));
        }
    }

    @Override
    public boolean canControlVehicle() {
        return false;
    }

    @Nullable
    public LivingEntity getHeldTarget() {
        return entityData.get(SPECIAL_POSE) == HOLDING && getVehicle() instanceof LivingEntity target ? target : null;
    }

    @Override
    public void rideTick() {
        super.rideTick();
        LivingEntity target = getHeldTarget();
        if (target != null) {
            // Custom mounts can skip the vanilla passenger placement or use a saddle or mouth position.
            double sideDistance = (target.getBbWidth() + getBbWidth()) * 0.5;
            Vec3 sideOffset = new Vec3(-sideDistance, target.getBbHeight() * 0.72 - 1.5, 0)
                    .yRot(-target.getVisualRotationYInDegrees() * Mth.DEG_TO_RAD);
            setPos(target.getX() + sideOffset.x, target.getY() + sideOffset.y, target.getZ() + sideOffset.z);
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (holdTicks != 0) tag.putInt("HoldAttackTicks", holdTicks);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        holdTicks = Mth.clamp(tag.getInt("HoldAttackTicks"), -1, HOLD_DURATION);
        if (holdTicks != 0) nextPounceTick = tickCount + POUNCE_COOLDOWN;
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        LivingEntity target = this.getHeldTarget();
        return super.isInvulnerableTo(source) || (target != null && source.getEntity() == target);
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide && !isTame()
                && source.getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof PterocursorXianluoEntity) && canAttack(attacker) && !isAlliedTo(attacker)) {
            for (PterocursorXianluoEntity packmate : level().getEntitiesOfClass(PterocursorXianluoEntity.class,
                    getBoundingBox().inflate(FOLLOW_RANGE, 10, FOLLOW_RANGE),
                    mob -> mob != this && mob.isAlive() && !mob.isTame())) {
                // Use the same retaliation goal for packmates and direct victims.
                packmate.setLastHurtByMob(attacker);
            }
        }
        return damaged;
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        if (target instanceof LivingEntity living && living.hasEffect(ErsMobEffects.BLEEDING)) return false;
        this.triggerOverlayAnimation();
        return super.doHurtTarget(target);
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return stack.is(OasisItems.CAERULEUS.get());
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (tryFeed(player, hand)) return InteractionResult.sidedSuccess(level().isClientSide);
        if (isOwnedBy(player) && stack.isEmpty()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                setTarget(null);
                getNavigation().stop();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return isFood(stack) ? InteractionResult.PASS : super.mobInteract(player, hand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return !isTame() && isFood(stack);
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        boolean success = random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player);
        if (success) {
            tame(player);
            setPersistenceRequired();
            stopPounce();
            setLastHurtByMob(null);
            setTarget(null);
            getNavigation().stop();
        }
        level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
    }

    @Override
    public PterocursorXianluoAnimator getAnimator() {
        return animator;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        AnimationController<PterocursorXianluoEntity> main = new AnimationController<>(this, "main", 4, state -> {
            byte pose = this.entityData.get(SPECIAL_POSE);
            RawAnimation animation = switch (pose) {
                case HOLDING -> HOLD_ATTACK;
                case ASCENDING -> UP;
                case FALLING -> DOWN;
                default -> {
                    if (isInSittingPose()) yield SIT;
                    if (isInWater()) yield SWIM;
                    if (state.isMoving()) yield isSprinting() ? RUN : WALK;
                    yield IDLE;
                }
            };
            state.getController().setAnimationSpeed(animation == RUN ? 1.0 + SPRINT_BOOST : 1.0);
            return state.setAndContinue(animation);
        });
        controllerRegistrar.add(main);
    }
}
