package cn.aurorian.oasis.entity.ungulacristocornus;

import cn.aurorian.ers.entity.Breedable;
import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.HasGender;
import cn.aurorian.ers.entity.MobRotDirection;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.oasis.client.animator.UngulaCristocornusAnimator;
import cn.aurorian.oasis.entity.ai.OasisBreedGoal;
import cn.aurorian.oasis.entity.ungulacristocornus.inventory.UngulaCristocornusMenuProvider;
import cn.aurorian.oasis.init.OasisEntities;
import cn.aurorian.oasis.init.OasisItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;

public class UngulaCristocornusEntity extends ErsTamableVehicle<UngulaCristocornusEntity>
        implements HasGender, HasCustomInventoryScreen, Feedable, Breedable {
    private static final double BABY_MAX_HEALTH = 15;
    private static final double ADULT_MAX_HEALTH = 45;
    private static final double BABY_MOVEMENT_SPEED = 0.1;
    private static final double ADULT_MOVEMENT_SPEED = 0.32;
    private static final int AI_TURN_DIRECTION_HOLD_TICKS = 3;
    private static final EntityDataAccessor<Boolean> SECOND_GEN =
            SynchedEntityData.defineId(UngulaCristocornusEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GENDER =
            SynchedEntityData.defineId(UngulaCristocornusEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RIDDEN_JUMP_ACTIVE =
            SynchedEntityData.defineId(UngulaCristocornusEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> NEXT_CHANGE_TIME =
            SynchedEntityData.defineId(UngulaCristocornusEntity.class, EntityDataSerializers.INT);
    private final GeneralAnimator<UngulaCristocornusEntity> animator = new UngulaCristocornusAnimator(this);
    private boolean wasJumping;
    private int jumpCharge;
    private int jumpDelayTicks;
    private double pendingJumpVelocity;
    private boolean riddenJumpWasAirborne;
    private MobRotDirection.RotDirection aiTurnAnimationDirection = MobRotDirection.RotDirection.NONE;
    private int aiTurnDirectionHoldTicks;

    public UngulaCristocornusEntity(EntityType<? extends UngulaCristocornusEntity> type, Level level) {
        super(type, level);
        createInventory();
        this.doAgeTick = false;
        this.doHunger = false;
        this.SPRINT_COST = 0.075f;
    }

    @Override
    public int getInventorySize() {
        return 9;
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new UngulaCristocornusBodyControl(this);
    }

    @Override
    public void openCustomInventoryScreen(@NotNull Player player) {
        if (!level().isClientSide && !isBaby() && isOwnedBy(player) && isTame()) {
            ((ServerPlayer) player).openMenu(new UngulaCristocornusMenuProvider(this), b -> b.writeInt(getId()));
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, ADULT_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, ADULT_MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 1)
                .add(Attributes.STEP_HEIGHT,1.2)
                .add(NeoForgeMod.SWIM_SPEED, 4);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NEXT_CHANGE_TIME, this.tickCount + random.nextIntBetweenInclusive(200, 400));
        builder.define(SECOND_GEN, false);
        builder.define(GENDER, false);
        builder.define(RIDDEN_JUMP_ACTIVE, false);
    }

    public boolean isSecondGeneration() {
        return entityData.get(SECOND_GEN);
    }

    public void setSecondGeneration(boolean value) {
        entityData.set(SECOND_GEN, value);
    }

    @Override
    public void setGender(boolean gender) {
        entityData.set(GENDER, gender);
    }

    @Override
    public boolean getGender() {
        return entityData.get(GENDER);
    }

    private boolean isRiddenJumpActive() {
        return entityData.get(RIDDEN_JUMP_ACTIVE);
    }

    private void setRiddenJumpActive(boolean active) {
        entityData.set(RIDDEN_JUMP_ACTIVE, active);
    }

    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.FLOWERS) && !stack.is(Items.WITHER_ROSE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this) {
            @Override
            public boolean canUse() {
                // Adults use waterAiStep for water buoyancy; random jump impulses fight its depth control.
                return (isBaby() || !isInWater()) && super.canUse();
            }
        });
        goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 2.2) {
            @Override
            public void start() {
                super.start();
                mob.setSprinting(true);
            }

            @Override
            public void stop() {
                super.stop();
                mob.setSprinting(false);
            }
        });
        goalSelector.addGoal(2, new OasisBreedGoal(this, 1));
        goalSelector.addGoal(3, new TemptGoal(this, 1.15, Ingredient.of(ItemTags.FLOWERS), false));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 1));
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (tryFeed(player, hand)) return InteractionResult.sidedSuccess(level().isClientSide);
        if (stack.is(OasisItems.CRISTOCORNUS_SADDLE.get())) {
            InteractionResult saddleResult = stack.interactLivingEntity(player, this, hand);
            if (saddleResult.consumesAction()) {
                return saddleResult;
            }
        }
        if (!isBaby() && isTame() && isOwnedBy(player) && player.isCrouching() && hand == InteractionHand.MAIN_HAND) {
            if (stack.isEmpty() && player.getOffhandItem().isEmpty() && !isVehicle()) {
                if (!level().isClientSide && (isOrderedToSit() || (onGround() && !isInWaterOrBubble()))) {
                    setOrderedToSit(!isOrderedToSit());
                    getNavigation().stop();
                }
            } else {
                openCustomInventoryScreen(player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame()
                && !isVehicle()
                && !isOrderedToSit()
                && !isInSittingPose()
                && this.isOwnedBy(player)
                && !isBaby()
                && !player.isCrouching()
                && !player.getMainHandItem().is(ErsItems.GILDED_HORN.get())) {
            player.setYRot(getYRot());
            player.setXRot(getXRot());
            player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return isFood(stack) || (isBaby() && stack.is(OasisItems.CUDMILK.get()));
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        if (stack.is(OasisItems.CUDMILK.get())) {
            ageUp(getSpeedUpSecondsWhenFeeding(-getAge()), true);
        } else if (isSecondGeneration() && !isTame() && random.nextInt(3) == 0
                && !EventHooks.onAnimalTame(this, player)) {
            tame(player);
            level().broadcastEntityEvent(this, (byte) 7);
        } else if (isTame()) {
            feed(8);
            heal(2);
        } else {
            setInLove(player);
        }
    }

    @Override
    public ItemStack feedRemainder(ItemStack stack) {
        return stack.is(OasisItems.CUDMILK.get()) ? new ItemStack(OasisItems.EMPTY_MILK_BOTTLE.get()) : ItemStack.EMPTY;
    }

    @Override
    public void equipSaddle() {
        inventory.setItem(0, new ItemStack(OasisItems.CRISTOCORNUS_SADDLE.get()));
        setSaddled(true);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.HORSE_SADDLE, getSoundSource(), 1, 1);
    }

    @Override
    public boolean isSaddleable() {
        return !isBaby() && isTame() && isSecondGeneration() && super.isSaddleable();
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return !isBaby() && super.canAddPassenger(passenger);
    }

    @Override
    public void updateMount() {
        this.getEntityData()
                .set(NEXT_CHANGE_TIME, this.tickCount + RandomSource.create().nextIntBetweenInclusive(200, 400));
        stopTriggeredAnim("extra", "idle2");
    }

    @Override
    protected @NotNull Vec3 getRiddenInput(Player player, @NotNull Vec3 travelVector) {
        updateMount();
        if (this.isInFluidType() && !this.onGround()) {
            float y = 0;

            if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player) && getSwimState() == 2) {
                y = 0.4f;
                if (!wasEyeInWater) setSwimState(1);
            }

            return new Vec3(0, y, this.rideSpeed);
        } else {
            return new Vec3(0, 0, this.rideSpeed);
        }
    }

    @Override
    protected void tickRidden(@NotNull Player driver, @NotNull Vec3 travelVector) {
        tickStableHead();

        if (jumpDelayTicks > 0) {
            jumpDelayTicks--;
            if (jumpDelayTicks == 0) {
                if (isAlive() && isVehicle() && isSaddled() && onGround()) {
                    setDeltaMovement(getDeltaMovement().add(0, pendingJumpVelocity, 0));
                    hasImpulse = true;
                    CommonHooks.onLivingJump(this);
                }
                pendingJumpVelocity = 0;
            }
        } else if (isSaddled()) {
            if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(driver)) {
                jumpCharge = Math.min(20, jumpCharge + 1);
            } else if (wasJumping && onGround()) {
                pendingJumpVelocity = (.35 + jumpCharge * .035) * 1.3;
                jumpDelayTicks = 11;
                setRiddenJumpActive(true);
                riddenJumpWasAirborne = false;
                triggerAnim("attack", "jump");
                jumpCharge = 0;
            }
            wasJumping = cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(driver);
        } else {
            jumpCharge = 0;
            wasJumping = false;
        }

        boolean hasMovementInput = Math.abs(driver.zza) > 0 || Math.abs(driver.xxa) > 0;
        if (isSaddled() && ((!getRotDirection().isLargeTurn() && hasMovementInput) || isSprinting())) {
            float baseSpeed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
            rideSpeed = Mth.approach(rideSpeed, isSprinting() ? baseSpeed * 1.9f : baseSpeed, 0.08f);
        } else {
            rideSpeed = Mth.approach(rideSpeed, 0, 0.16f);
        }
    }

    @Override
    protected float getRiddenSpeed(@NotNull Player player) {
        return rideSpeed;
    }

    @Override
    protected boolean canRecoverRiddenStepSupport() {
        return !isRiddenJumpActive() && super.canRecoverRiddenStepSupport();
    }

    @Override
    public boolean isSprinting() {
        return !isInWater() && super.isSprinting();
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(isBaby() ? BABY_MAX_HEALTH : ADULT_MAX_HEALTH);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(isBaby() ? BABY_MOVEMENT_SPEED : ADULT_MOVEMENT_SPEED);
        setHealth(getMaxHealth());
    }

    @Override
    public UngulaCristocornusEntity getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob otherParent) {
        UngulaCristocornusEntity child = OasisEntities.UNGULA_CRISTOCORNUS.get().create(level);
        if (child != null) {
            child.setSecondGeneration(true);
            child.setGender(random.nextBoolean());
        }
        return child;
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull DifficultyInstance difficulty,
            @NotNull MobSpawnType reason,
            @Nullable SpawnGroupData spawnData) {
        setGender(random.nextFloat() < 0.5f);
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(isBaby() ? BABY_MAX_HEALTH : ADULT_MAX_HEALTH);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(isBaby() ? BABY_MOVEMENT_SPEED : ADULT_MOVEMENT_SPEED);
        setHealth(getMaxHealth());
        return result;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("SecondGeneration", isSecondGeneration());
        tag.putBoolean("Gender", getGender());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSecondGeneration(tag.getBoolean("SecondGeneration"));
        setGender(tag.getBoolean("Gender"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, state -> {
            boolean moving = isMoving();
            MobRotDirection.RotDirection turnDirection =
                    isVehicle() ? getRotDirection().getDirection() : aiTurnAnimationDirection;
            RawAnimation animation = RawAnimation.begin();
            if (shouldPlaySwimAnimation()) {
                animation.thenLoop(moving ? "animation.swim" : "animation.swim_idle");
            } else if (isFalling() || (isRiddenJumpActive() && !onGround() && !isInWater() && !isInLava())) {
                animation.thenLoop("animation.fall");
            } else if (!isBaby() && isInSittingPose()) {
                animation.thenLoop("animation.sit");
            } else if (!isBaby() && !moving && turnDirection != MobRotDirection.RotDirection.NONE) {
                animation.thenLoop(
                        turnDirection == MobRotDirection.RotDirection.LEFT ? "animation.-left" : "animation.+right");
            } else if (moving) {
                animation.thenLoop(isSprinting() ? "animation.run" : "animation.walk");
            } else {
                animation.thenLoop("animation.idle");
            }
            return state.setAndContinue(animation);
        }));
        controllers.add(new AnimationController<>(this, "extra", 2, state -> PlayState.STOP)
                .triggerableAnim("idle2", RawAnimation.begin().thenPlay("animation.idle_2")));

        controllers.add(new AnimationController<>(this, "attack", 2, state -> PlayState.STOP)
                .triggerableAnim("jump", RawAnimation.begin().thenPlay("animation.jump"))
                .triggerableAnim("knockdown_left", RawAnimation.begin().thenPlay("animation.knockdown_left"))
                .triggerableAnim("knockdown_right", RawAnimation.begin().thenPlay("animation.knockdown_right")));
    }

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, @NotNull DamageSource pSource) {
        if (pFallDistance < 15) {
            return false;
        }
        return super.causeFallDamage(pFallDistance, pMultiplier, pSource);
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return this.getType().getDimensions().scale(isBaby() ? 0.55f : 1.0f);
    }

    @Override
    public GeneralAnimator<UngulaCristocornusEntity> getAnimator() {
        return animator;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!isBaby()) {
            waterAiStep(2.0f);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isRiddenJumpActive()) {
            if (!isVehicle()) {
                setRiddenJumpActive(false);
                riddenJumpWasAirborne = false;
            } else if (!onGround()) {
                riddenJumpWasAirborne = true;
            } else if (riddenJumpWasAirborne) {
                setRiddenJumpActive(false);
                riddenJumpWasAirborne = false;
            }
        }
        if (level().isClientSide) {
            //            tickAiTurnAnimationDirection();

            if (isInSittingPose()) {
                stopTriggeredAnim("extra", "idle2");
            } else if (!isBaby() && this.tickCount > this.entityData.get(NEXT_CHANGE_TIME)) {
                this.entityData.set(
                        NEXT_CHANGE_TIME, this.tickCount + RandomSource.create().nextIntBetweenInclusive(200, 400));
                int newState = RandomSource.create().nextInt(3);
                if (newState != 0 && !ErsUtils.isMoving(this) && !isInWater()) {
                    if (newState == 1) {
                        triggerAnim("extra", "idle2");
                    }
                }
            }
        } else {
            tickCommonServer();
        }
    }

    //    private void tickAiTurnAnimationDirection() {
    //        if (isVehicle()) {
    //            aiTurnAnimationDirection = MobRotDirection.RotDirection.NONE;
    //            aiTurnDirectionHoldTicks = 0;
    //            return;
    //        }
    //
    //        MobRotDirection.RotDirection currentDirection = getRotDirection().getDirection();
    //        if (currentDirection == aiTurnAnimationDirection && currentDirection != MobRotDirection.RotDirection.NONE)
    // {
    //            aiTurnDirectionHoldTicks = AI_TURN_DIRECTION_HOLD_TICKS;
    //        } else if (aiTurnAnimationDirection == MobRotDirection.RotDirection.NONE) {
    //            aiTurnAnimationDirection = currentDirection;
    //            aiTurnDirectionHoldTicks = AI_TURN_DIRECTION_HOLD_TICKS;
    //        } else if (aiTurnDirectionHoldTicks > 0) {
    //            aiTurnDirectionHoldTicks--;
    //        } else {
    //            aiTurnAnimationDirection = currentDirection;
    //            aiTurnDirectionHoldTicks = AI_TURN_DIRECTION_HOLD_TICKS;
    //        }
    //    }
}
