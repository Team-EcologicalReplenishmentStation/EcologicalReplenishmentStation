package cn.aurorian.ers.entity.creatures.pterochirusdux;

import cn.aurorian.ers.entity.Feedable;
import net.neoforged.neoforge.network.PacketDistributor;

import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.client.animator.TriggeredOverlayAnimator;
import cn.aurorian.ers.client.animator.instance.PterochirusDuxAnimator;
import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.ErsFlyableVehicle;
import cn.aurorian.ers.entity.ErsGroupData;
import cn.aurorian.ers.entity.MobRotDirection;
import cn.aurorian.ers.entity.SpawnVariant;
import cn.aurorian.ers.entity.ai.goal.ErsTamableHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtTargetGoal;
import cn.aurorian.ers.entity.ai.movecontrol.LimitedMoveControl;
import cn.aurorian.ers.entity.ai.navigation.MMGroundPathNavigation;
import cn.aurorian.ers.entity.creatures.pterochirusdux.ai.PterochirusDuxBrain;
import cn.aurorian.ers.entity.creatures.pterochirusdux.inventory.PterochirusDuxMenuProvider;
import cn.aurorian.ers.block.NestBlock;
import cn.aurorian.ers.init.ErsBlocks;
import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.init.ErsSounds;
import cn.aurorian.ers.packet.DuxDiveLandingPacket;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.ers.util.SimpleAnimationSpeedHandler;
import cn.aurorian.ers.util.SimpleAutoPlayingSoundKeyFrameHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;

public class PterochirusDuxEntity extends ErsFlyableVehicle<PterochirusDuxEntity>
        implements PlayerRideableJumping,
                ContainerListener,
                HasCustomInventoryScreen,
                VariantHolder<PterochirusDuxEntity.Variant>, Feedable {
    private static final float BASE_MOVE_SPEED = 0.22f;
    private static final float GROUND_SPRINT_SPEED_MULTIPLIER = 0.7f;
    private static final float BASE_HEALTH = 65.0f;
    private static final float BASE_ATTACK_DAMAGE = 8.0f;
    private static final float ELITE_HEALTH_BONUS = 30.0f;
    private static final float ELITE_ATTACK_DAMAGE_BONUS = 5.0f;
    private static final float ELITE_STAMINA_RECOVERY_MULTIPLIER = 0.8f;
    private static final double WATER_GROUND_SNAP_DISTANCE = 0.75D;
    private static final double WATER_GROUND_SNAP_SPEED = -0.18D;
    private static final double HUNGER_ANIMATION_DETECTION_RANGE = 16.0D;

    private final TriggeredOverlayAnimator<PterochirusDuxEntity> animator;
    private float baseHealth = BASE_HEALTH;
    private int pendingWildBabyCount;

    // 蓄力起飞相关（PlayerRideableJumping）
    // 由 LocalPlayer.rideTick() 驱动，蓄满后松开空格才起飞
    private float playerJumpPendingScale = 0.0f;
    // 用于 tickRidden 中检测空格松开
    private boolean ers$wasJumping = false;
    // 起飞延迟计时
    private static final int TAKEOFF_DELAY_TICKS = 14;
    private int takeoffDelayTicks = 0;
    private float pendingTakeoffScale = 0.0f;
    private double diveLandingSpeed = 0.0D;
    private boolean diveLandingArmed = false;
    private Vec3 previousFlightSyncPosition;
    private Vec3 flightSyncMovement = Vec3.ZERO;
    private Vec3 previousFlightSamplePosition;
    private boolean flightAscending;
    private float flightDescentAngle;
    private float previousWingFoldAngle;
    private float wingFoldAngle;
    private int wingUnfoldTicks;

    private final PathNavigation groundNavigation;
    private final PathNavigation waterNavigation;
    private final MoveControl groundMoveControl;
    private final MoveControl waterMoveControl;

    public static final EntityDataAccessor<Integer> NEXT_CHANGE_TIME =
            SynchedEntityData.defineId(PterochirusDuxEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RENDER_FLYING =
            SynchedEntityData.defineId(PterochirusDuxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> RENDER_RIDER_FORWARD =
            SynchedEntityData.defineId(PterochirusDuxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RENDER_RIDER_STRAFE =
            SynchedEntityData.defineId(PterochirusDuxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> RENDER_FLIGHT_ANIMATION =
            SynchedEntityData.defineId(PterochirusDuxEntity.class, EntityDataSerializers.BYTE);
    private static final byte FLIGHT_ANIMATION_SLOW_DOWN = 0;
    private static final byte FLIGHT_ANIMATION_FLY = 1;
    private static final byte FLIGHT_ANIMATION_FORWARD_DIVE = 2;
    private static final byte FLIGHT_ANIMATION_IDLE_FLY = 3;
    private static final int WING_UNFOLD_DURATION_TICKS = 15;

    public PterochirusDuxEntity(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.animator = new PterochirusDuxAnimator(this);
        this.groundNavigation = new MMGroundPathNavigation(this, pLevel);
        this.groundMoveControl = new LimitedMoveControl(this);
        this.waterNavigation = createWaterNavigation(pLevel);
        this.waterMoveControl =
                new cn.aurorian.ers.entity.ai.movecontrol.AquaticMoveControl(this, 1.2F).applyGravity(false);
        switchNavigator(true);
        this.createInventory();
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.2f);
        this.SPRINT_COST = 0.12f;
        this.SWIM_COST = 0.1f;
        this.RECOVER = 0.2f;
        this.RECOVER_WHEN_WALK = false;
        this.doAgeTick = true;
        this.doHunger = true;
        this.healInterval = 240;
        // Wild individuals must be free to wander and start autonomous flight.
        this.setCommand(0);
    }

    @Override
    protected Brain.Provider<PterochirusDuxEntity> brainProvider() {
        return PterochirusDuxBrain.provider();
    }

    @Override
    protected Brain<PterochirusDuxEntity> makeBrain(Dynamic<?> data) {
        return PterochirusDuxBrain.create(this, data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<PterochirusDuxEntity> getBrain() {
        return (Brain<PterochirusDuxEntity>) super.getBrain();
    }

    @Override
    protected void registerGoals() {
        registerHighGroundRetreat();
        targetSelector.addGoal(1, new ErsTamableHurtByTargetGoal(this));
        targetSelector.addGoal(2, new ErsTamableOwnerHurtByTargetGoal(this));
        targetSelector.addGoal(3, new ErsTamableOwnerHurtTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        tickFlightLanding();
        if (level().isClientSide) {
            updateFlightAnimationMotion();
        } else {
            if (pendingWildBabyCount > 0 && this.isAlive()) {
                int babyCount = pendingWildBabyCount;
                pendingWildBabyCount = 0;
                spawnWildBabies(babyCount);
            }
            updateSyncedFlightPose();
            updateSyncedFlightAnimation();
            if (!this.isMature()) {
                this.setSprinting(false);
                if (this.isFlying() || this.isAiFlying()) {
                    this.finishAiLanding();
                }
            }
            if (this.onGround() && !this.isFlying() && this.isDiving()) {
                this.setIsDiving(false);
            }
            tickCommonServer();

            //            if (!isMature() && this.tickCount > this.entityData.get(NEXT_CHANGE_TIME)) {
            //                this.entityData.set(
            //                        NEXT_CHANGE_TIME, this.tickCount +
            // RandomSource.create().nextIntBetweenInclusive(200, 400));
            //                int newState = RandomSource.create().nextInt(4);
            //                if (newState != 0) {
            //                    triggerAnim("extra", "idle2");
            //                }
            //            }
        }
    }

    private void updateFlightAnimationMotion() {
        Vec3 position = this.position();
        // Position samples also capture remote movement applied by the network.
        Vec3 displacement = this.previousFlightSamplePosition == null
                ? Vec3.ZERO
                : position.subtract(this.previousFlightSamplePosition);
        this.previousFlightSamplePosition = position;
        this.flightDescentAngle = 0.0F;

        boolean flying = shouldPlayFlightAnimation();
        this.flightAscending = flying && displacement.y > 0.0D;
        if (flying && displacement.y < 0.0D) {
            double angle = Math.toDegrees(Math.atan2(-displacement.y, displacement.horizontalDistance()));
            this.flightDescentAngle = (float) Math.min(angle, 45.0D);
        }

        this.previousWingFoldAngle = this.wingFoldAngle;
        byte animation = flying ? getRenderFlightAnimation() : FLIGHT_ANIMATION_SLOW_DOWN;
        if (animation == FLIGHT_ANIMATION_FORWARD_DIVE) {
            this.wingFoldAngle = this.flightDescentAngle;
            this.wingUnfoldTicks = WING_UNFOLD_DURATION_TICKS;
        } else if (animation != FLIGHT_ANIMATION_SLOW_DOWN && this.wingUnfoldTicks > 0) {
            this.wingFoldAngle *= (this.wingUnfoldTicks - 1.0F) / this.wingUnfoldTicks;
            this.wingUnfoldTicks--;
        } else {
            this.previousWingFoldAngle = 0.0F;
            this.wingFoldAngle = 0.0F;
            this.wingUnfoldTicks = 0;
        }
    }

    public float getWingFoldAngle(float partialTick) {
        return shouldPlayFlightAnimation()
                ? Mth.lerp(partialTick, this.previousWingFoldAngle, this.wingFoldAngle)
                : 0.0F;
    }

    private void tickFlightLanding() {
        // Remote riders move through vehicle packets, which do not run server travel().
        if (this.level().isClientSide && !this.isControlledByLocalInstance()) {
            return;
        }
        if (!this.onGround() || this.takeoffGraceTicks > 0 || (!this.isFlying() && !this.isAiFlying())) {
            return;
        }

        // Preserve the impact before clearing the flight state and velocity.
        if (!this.level().isClientSide && this.diveLandingArmed) {
            this.triggerDiveLanding(this.damageSources().fall());
        }
        this.finishAiLanding();
        this.glideForwardSpeed = 0.0F;
        this.rideSpeed = 0.0F;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isInWater()
                && !(this.moveControl instanceof cn.aurorian.ers.entity.ai.movecontrol.AquaticMoveControl)
                && !this.usingAiAirNavigation) {
            switchNavigator(false);
        } else if (!this.isInWater()
                && this.moveControl instanceof cn.aurorian.ers.entity.ai.movecontrol.AquaticMoveControl) {
            switchNavigator(true);
        }
        PterochirusDuxBrain.tick((ServerLevel) level(), this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NEXT_CHANGE_TIME, this.tickCount + random.nextIntBetweenInclusive(200, 400));
        builder.define(RENDER_FLYING, false);
        builder.define(RENDER_RIDER_FORWARD, 0.0F);
        builder.define(RENDER_RIDER_STRAFE, 0.0F);
        builder.define(RENDER_FLIGHT_ANIMATION, FLIGHT_ANIMATION_SLOW_DOWN);
    }

    @Override
    public void setFlying(boolean flying) {
        super.setFlying(flying);
        if (!level().isClientSide) {
            entityData.set(RENDER_FLYING, flying);
            if (!flying) {
                resetSyncedFlightPose();
                entityData.set(RENDER_FLIGHT_ANIMATION, FLIGHT_ANIMATION_SLOW_DOWN);
            }
        }
    }

    private void updateSyncedFlightPose() {
        // Vehicle movement packets update position, not necessarily deltaMovement.
        Vec3 position = this.position();
        this.flightSyncMovement = this.previousFlightSyncPosition == null
                ? Vec3.ZERO
                : position.subtract(this.previousFlightSyncPosition);
        this.previousFlightSyncPosition = position;
        boolean flying = !this.isInFluidType() && (this.isFlying() || this.isAiFlying());
        float forward = 0.0F;
        float strafe = 0.0F;

        if (flying && this.getControllingPassenger() instanceof Player rider) {
            forward = Math.abs(rider.zza) > 0.02F ? Mth.clamp(rider.zza, -1.0F, 1.0F) : 0.0F;
            strafe = Math.abs(rider.xxa) > 0.02F ? Mth.clamp(rider.xxa, -1.0F, 1.0F) : 0.0F;
        }

        this.entityData.set(RENDER_FLYING, flying);
        this.entityData.set(RENDER_RIDER_FORWARD, forward);
        this.entityData.set(RENDER_RIDER_STRAFE, strafe);
    }

    private void resetSyncedFlightPose() {
        this.entityData.set(RENDER_RIDER_FORWARD, 0.0F);
        this.entityData.set(RENDER_RIDER_STRAFE, 0.0F);
    }

    //    @Override
    //    public void executeDefaultAttackType() {
    //        startAttack(AttackType.DINOSAURIFORMIS_ATTACK);
    //    }
    //
    //    @Override
    //    public void executeTurnAttackType() {
    //        if (onGround()) {
    //            startAttack(AttackType.DINOSAURIFORMIS_ATTACK);
    //        }
    //    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new PterochirusDuxBodyControl(this);
    }

    private PathNavigation createWaterNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level) {
            @Override
            public boolean isStableDestination(@NotNull BlockPos pos) {
                return true;
            }
        };
    }

    @Override
    protected void switchNavigator(boolean onLand) {
        if (onLand) {
            this.moveControl = this.groundMoveControl;
            this.navigation = this.groundNavigation;
        } else {
            this.moveControl = this.waterMoveControl;
            this.navigation = this.waterNavigation;
        }
        this.usingAiAirNavigation = false;
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack handItem = player.getItemInHand(hand);

        if (isMature()
                && isTame()
                && this.isOwnedBy(player)
                && !isVehicle()
                && !player.isCrouching()
                && !isFood(handItem)
                && hand == InteractionHand.MAIN_HAND) {
            player.setYRot(getYRot());
            player.setXRot(getXRot());
            player.startRiding(this);
        }

        if (hand == InteractionHand.MAIN_HAND
                && player.isCrouching()
                && this.isTame()
                && this.isOwnedBy(player)
                && !isFood(handItem)) {
            navigation.stop();
            if (!level().isClientSide) {
                this.setCommand(this.getCommand() + 1);
                if (this.getCommand() > 2) {
                    this.setCommand(0);
                }
            }
            String commandText = "stand";
            if (this.getCommand() == 1) {
                commandText = "sit";
                this.setTarget(null);
                setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
            } else if (this.getCommand() == 2) {
                commandText = "follow";
                this.setTarget(null);
            }
            player.displayClientMessage(Component.translatable("ers.command." + commandText), true);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (hand == InteractionHand.MAIN_HAND && tryFeed(player, hand)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isFood(player.getItemInHand(hand))) return InteractionResult.PASS;
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return isFood(stack);
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        if (!isTame() && !isMature()) {
            boolean success = !EventHooks.onAnimalTame(this, player);
            if (success) {
                tame(player);
                setCommand(2);
            }
            level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
        } else {
            feed(10);
            heal(10);
        }
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return stack.is(ErsItems.MEAT_FEED.get()) || stack.is(ErsItems.FISH_FEED.get());
    }

    @Override
    public void updateAgeFromServer() {
        if (getAgeInDays() >= 20 && !this.isMature()) {
            this.setMature(true);
            getAnimatableInstanceCache()
                    .getManagerForId(getId())
                    .getAnimationControllers()
                    .get("main")
                    .stop();
        }
        if (getAgeInDays() >= 38 && this.canBeElite()) {
            this.setElite(true);
        }

        float scale = calculateScale();
        if (isMature()) {
            this.setRenderSize(scale);
        } else {
            this.setRenderSize(ErsUtils.calculateBabyRenderSize(getAgeInDays()));
        }

        this.refreshDimensions();

        if (!this.isMature()) {
            scale *= 0.45f;
        }
        float maxHealth = BASE_HEALTH * scale + (this.isElite() ? ELITE_HEALTH_BONUS : 0.0f);
        float attackDamage = BASE_ATTACK_DAMAGE * scale + (this.isElite() ? ELITE_ATTACK_DAMAGE_BONUS : 0.0f);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        setBaseHealth(maxHealth);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(attackDamage);
        if (!this.isMature()) {
            scale *= 1.35f;
        }
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BASE_MOVE_SPEED * scale);
        containerChanged(this.getInventory());
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        int age = getAgeInDays();
        if (this.isMature()) {
            age -= 20;
        }
        float scale = ErsUtils.calculateRenderSize(age);
        if (!this.isMature()) {
            scale *= 0.45f;
        }
        float height = isMature() ? 1f : 0.5f;
        return this.getType().getDimensions().scale(scale, scale * height);
    }

    @Override
    public void updateMount() {
        if (this.getAttackState().isEmpty()) {
            stopTriggeredAnim("attack", "knockdown_left");
            stopTriggeredAnim("attack", "knockdown_right");
        }
    }

    @Override
    public void equipSaddle() {
        this.inventory.setItem(0, new ItemStack(ErsItems.DUX_SADDLE.get()));
        setSaddled(true);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.HORSE_SADDLE, getSoundSource(), 1, 1);
    }

    @Override
    public void openCustomInventoryScreen(@NotNull Player player) {
        if (!level().isClientSide() && !isSoul()) {
            player.openMenu(new PterochirusDuxMenuProvider(this), buf -> buf.writeInt(this.getId()));
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource pSource, boolean pRecentlyHit) {
        if (isSoul()) return;

        super.dropCustomDeathLoot(level, pSource, pRecentlyHit);
        if (isMature() && random.nextFloat() < 0.5f) {
            ItemStack stack = new ItemStack(ErsItems.DUX_EGG.get());
            this.spawnAtLocation(stack);
        }
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return ErsSounds.DUX_HURT.get();
    }

    @Override
    public int getInventorySize() {
        return 8;
    }

    @Override
    public boolean isSaddleable() {
        return super.isSaddleable() && isMature();
    }

    @Override
    protected float getBaseHealthValue() {
        return baseHealth;
    }

    protected void setBaseHealth(float value) {
        this.baseHealth = value;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Command", this.getCommand());
        compound.putInt("PendingWildBabyCount", pendingWildBabyCount);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        // Older wild individuals were saved in owner-follow mode without an owner.
        this.setCommand(this.isTame() ? compoundTag.getInt("Command") : 0);
        pendingWildBabyCount = Mth.clamp(compoundTag.getInt("PendingWildBabyCount"), 0, 2);
        updateAgeFromServer();
    }

    @Override
    protected float getBaseArmorValue() {
        return 5;
    }

    @Override
    protected float getBoostedArmorValue() {
        return 8;
    }

    @Override
    public void executeJumpAttackType() {
        if (!onGround() && !isInFluidType()) {
            setFlying(true);
        }
    }

    @Override
    public void executeDefaultAttackType() {
        startAttack(AttackType.DUX_ATTACK);
    }

    @Override
    public void registerControllers(ControllerRegistrar controllers) {
        AnimationController<PterochirusDuxEntity> main = new AnimationController<>(this, "main", 5, state -> {
                    RawAnimation builder = RawAnimation.begin();
                    if (shouldPlayFlightAnimation()) {
                        builder.thenLoop(getFlightAnimationName(getRenderFlightAnimation()));
                    } else {
                        if (shouldPlaySwimAnimation() && !isNearWaterGround()) {
                            if (isMoving()) {
                                builder.thenLoop("animation.swim");
                            } else {
                                builder.thenLoop("animation.swim_idle");
                            }
                        } else if (getCommand() == 1) {
                            builder.thenLoop("animation.sit");
                        } else if (isFalling()) {
                            builder.thenLoop("animation.fall");
                        } else if (isMoving()) {
                            if (isSprinting() && isMature()) {
                                builder.thenLoop("animation.run");
                            } else {
                                builder.thenLoop("animation.walk");
                            }
                        } else if (isMature() && !getRotDirection().isNone()) {
                            if (getRotDirection().isLeft()) {
                                builder.thenLoop("animation.-left");
                            } else {
                                builder.thenLoop("animation.+right");
                            }
                        } else {
                            builder.thenLoop("animation.idle");
                        }
                    }

                    return state.setAndContinue(builder);
                })
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>())
                .setAnimationSpeedHandler(SimpleAnimationSpeedHandler::getMovementSlowdownSpeed);

        AnimationController<PterochirusDuxEntity> attack = new AnimationController<>(
                        this, "attack", 5, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"))
                .triggerableAnim("jump", RawAnimation.begin().thenPlay("animation.jump"))
                .triggerableAnim("fall_on_ground", RawAnimation.begin().thenPlay("animation.fall_on_ground"))
                .triggerableAnim("knockdown_left", RawAnimation.begin().thenPlay("animation.knockdown_left"))
                .triggerableAnim("knockdown_right", RawAnimation.begin().thenPlay("animation.knockdown_right"))
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>());

        AnimationController<PterochirusDuxEntity> extra = new AnimationController<>(this, "extra", 5, state -> {
                    if (shouldPlayHungerAnimation()) {
                        return state.setAndContinue(RawAnimation.begin().thenLoop("animation.hunger"));
                    }
                    return PlayState.STOP;
                })
                .triggerableAnim("idle2", RawAnimation.begin().thenPlay("animation.idle2"));

        controllers.add(main, attack, extra);
    }

    private boolean isFlyingForAnimation() {
        if (this.isInFluidType()) {
            return false;
        }
        if (this.level().isClientSide
                && this.getControllingPassenger() instanceof Player rider
                && rider.isLocalPlayer()) {
            return this.isFlying() || this.isAiFlying();
        }
        return this.entityData.get(RENDER_FLYING);
    }

    private boolean shouldPlayFlightAnimation() {
        return this.isMature() && !this.onGround() && isFlyingForAnimation();
    }

    private byte getRenderFlightAnimation() {
        return this.getControllingPassenger() instanceof Player rider && rider.isLocalPlayer()
                ? selectFlightAnimation(rider.zza)
                : this.entityData.get(RENDER_FLIGHT_ANIMATION);
    }

    private String getFlightAnimationName(byte animation) {
        if (animation == FLIGHT_ANIMATION_SLOW_DOWN) {
            return "animation.slow_down";
        }
        if (animation == FLIGHT_ANIMATION_FORWARD_DIVE || this.previousWingFoldAngle > 0.0F
                || this.wingFoldAngle > 0.0F) {
            return "animation.idle_fly";
        }
        if (this.flightAscending || (animation == FLIGHT_ANIMATION_FLY && this.flightDescentAngle == 0.0F)) {
            return "animation.fly";
        }
        return "animation.idle_fly";
    }

    private void updateSyncedFlightAnimation() {
        this.entityData.set(RENDER_FLIGHT_ANIMATION, selectFlightAnimation(this.entityData.get(RENDER_RIDER_FORWARD)));
    }

    private byte selectFlightAnimation(float forward) {
        if (!isFlyingForAnimation()) {
            return FLIGHT_ANIMATION_SLOW_DOWN;
        }
        Vec3 movement = this.level().isClientSide ? this.getDeltaMovement() : this.flightSyncMovement;
        boolean moving = movement.horizontalDistanceSqr() > 1.0E-4D;
        if (this.getControllingPassenger() instanceof Player rider) {
            boolean isBacking = forward < -0.02F;
            boolean isForwarding = forward > 0.02F;
            if (!this.isDiving() && !isBacking && !this.horizontalCollision) {
                if (isForwarding) {
                    float bodyPitch = Mth.clamp(rider.getXRot() * 0.6F, -45.0F, 45.0F);
                    if (this.getStamina() > 0 && bodyPitch >= getBodyDiveAngleThreshold()) {
                        return FLIGHT_ANIMATION_FORWARD_DIVE;
                    }
                    return FLIGHT_ANIMATION_FLY;
                }
                return moving ? FLIGHT_ANIMATION_IDLE_FLY : FLIGHT_ANIMATION_SLOW_DOWN;
            }
        } else if (this.isAiFlying() && !this.isAiLanding() && moving) {
            return FLIGHT_ANIMATION_FLY;
        }
        return FLIGHT_ANIMATION_SLOW_DOWN;
    }

    private boolean shouldPlayHungerAnimation() {
        if (this.isMature() || this.getHunger() >= 80.0F) {
            return false;
        }

        var detectionArea = this.getBoundingBox().inflate(HUNGER_ANIMATION_DETECTION_RANGE);
        boolean hasNearbyPlayer = !this.level()
                .getEntitiesOfClass(Player.class, detectionArea, player -> player.isAlive() && !player.isSpectator())
                .isEmpty();
        if (hasNearbyPlayer) {
            return true;
        }

        return !this.level()
                .getEntitiesOfClass(
                        PterochirusDuxEntity.class,
                        detectionArea,
                        dux -> dux != this && dux.isAlive() && dux.isMature())
                .isEmpty();
    }

    @Override
    public void beginAiTakeoff() {
        if (!this.isMature() || this.isAiTakingOff()) {
            return;
        }
        super.beginAiTakeoff();
        if (!this.level().isClientSide() && this.isAiTakingOff()) {
            this.triggerAnim("attack", "jump");
        }
    }

    @Override
    protected int getAiTakeoffDelayTicks() {
        return TAKEOFF_DELAY_TICKS;
    }

    @Override
    public void beginAiFlight() {
        if (!this.isMature()) {
            return;
        }
        super.beginAiFlight();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, @NotNull DamageSource source) {
        if (!this.level().isClientSide && this.diveLandingArmed) {
            return triggerDiveLanding(source);
        }
        return false;
    }

    private boolean triggerDiveLanding(@NotNull DamageSource source) {
        diveLandingSpeed = 0.0D;
        diveLandingArmed = false;

        this.rideSpeed = 0.0F;
        this.setDeltaMovement(Vec3.ZERO);
        this.setFlying(false);
        this.setNoGravity(false);
        this.startAttack(AttackType.DUX_FALL_ON_GROUND);
        return this.hurt(source, 10.0F);
    }

    public void handleDiveLandingImpact(@NotNull Player rider) {
        if (this.level().isClientSide
                || this.getControllingPassenger() != rider
                || this.getAttackState().getType() == AttackType.DUX_FALL_ON_GROUND) {
            return;
        }
        this.triggerDiveLanding(this.damageSources().fall());
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && player.getVehicle() == this) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull net.minecraft.world.DifficultyInstance difficulty,
            @NotNull net.minecraft.world.entity.MobSpawnType reason,
            @Nullable SpawnGroupData spawnData) {
        RandomSource random = level.getRandom();
        if (spawnData == null) {
            Variant variant = random.nextFloat() < 0.1F
                    ? SpawnVariant.getRareSpawnVariant(Variant.values(), random)
                    : SpawnVariant.getCommonSpawnVariant(Variant.values(), random);
            spawnData = new ErsGroupData<>(false, variant);
        }
        this.setVariant(((ErsGroupData<Variant>) spawnData).getVariant(random));
        this.setCanBeElite(this.random.nextFloat() < 0.25f);
        boolean wildSpawn = reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION;
        this.setAgeInDays(Mth.randomBetweenInclusive(this.random, wildSpawn ? 20 : 16, 45));
        updateAgeFromServer();
        this.setHealth(this.getMaxHealth());
        if (wildSpawn && this.random.nextFloat() < 0.3F) {
            // Wait until the parent has actually joined the world before adding its young.
            pendingWildBabyCount = this.random.nextInt(2) + 1;
        }
        // Container/horn spawning restores saved age after finalizeSpawn.
        NestBlock.tryScheduleNest(this, reason, ErsBlocks.DUX_NEST.get(), 1.5);
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    private void spawnWildBabies(int count) {
        for (int i = 0; i < count; i++) {
            PterochirusDuxEntity baby = ErsEntities.PTEROCHIRUS_DUX.get().create(level());
            if (baby == null) continue;

            // Initialize directly, like egg hatching, to avoid adult age and recursive family spawning.
            baby.setVariant(this.getVariant());
            baby.setCanBeElite(this.random.nextFloat() < 0.25F);
            baby.setAgeInDays(Mth.randomBetweenInclusive(this.random, 1, 5));
            baby.updateAgeFromServer();
            baby.setHealth(baby.getMaxHealth());

            for (int attempt = 0; attempt < 16; attempt++) {
                BlockPos candidate =
                        this.blockPosition().offset(this.random.nextInt(13) - 6, 0, this.random.nextInt(13) - 6);
                if (!level().hasChunkAt(candidate)) continue;
                BlockPos pos = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, candidate);
                if (Math.abs(pos.getY() - this.getY()) > 4.0D
                        || !level().getFluidState(pos).isEmpty()
                        || !level().getBlockState(pos.below()).isSolidRender(level(), pos.below())) {
                    continue;
                }
                baby.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, this.getYRot(), 0.0F);
                if (baby.getBoundingBox().intersects(this.getBoundingBox())
                        || !level().noCollision(baby)
                        || level().containsAnyLiquid(baby.getBoundingBox())) {
                    continue;
                }
                if (level().addFreshEntity(baby)) break;
            }
        }
    }

    @Override
    public GeneralAnimator<PterochirusDuxEntity> getAnimator() {
        return animator;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, BASE_MOVE_SPEED)
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE)
                .add(Attributes.ARMOR, 5)
                .add(NeoForgeMod.SWIM_SPEED, 6);
    }

    @Override
    public @NotNull Variant getVariant() {
        return Variant.byId(getVariantId());
    }

    @Override
    public void setVariant(Variant variant) {
        setVariantId(variant.getId());
    }

    @Override
    protected @NotNull Vec3 getRiddenInput(@NotNull Player player, @NotNull Vec3 pTravelVector) {
        if (this.rideSpeed != 0 || cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player)) {
            updateMount();
            if (getCommand() == 1) this.setCommand(2);
        }

        if (this.isInFluidType() && !this.onGround()) {
            float verticalSpeed = 0;

            if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player) && getSwimState() == 2) {
                verticalSpeed = 0.4F;
                if (!wasEyeInWater) setSwimState(1);
            }

            return new Vec3(0, verticalSpeed, this.rideSpeed);
        }

        return new Vec3(0, 0, this.rideSpeed);
    }

    @Override
    protected float getRiddenSpeed(@NotNull Player pPlayer) {
        return this.rideSpeed + 0.1f;
    }

    @Override
    public float getSpeed() {
        float speed = super.getSpeed();
        return this.isSprinting() && this.onGround() && !this.isInFluidType()
                ? speed * GROUND_SPRINT_SPEED_MULTIPLIER
                : speed;
    }

    @Override
    protected void tickRidden(@NotNull Player driver, @NotNull Vec3 move) {
        // 起飞延迟倒计时
        if (this.takeoffDelayTicks > 0) {
            this.takeoffDelayTicks--;
            if (this.takeoffDelayTicks == 0) {
                this.executeTakeoff(this.pendingTakeoffScale);
                this.pendingTakeoffScale = 0.0f;
            }
            return;
        }

        if (this.onGround()
                && !this.isFlying()
                && this.isControlledByLocalInstance()
                && this.playerJumpPendingScale >= 1.0f
                && !cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(driver)
                && this.ers$wasJumping) {
            this.pendingTakeoffScale = this.playerJumpPendingScale;
            this.playerJumpPendingScale = 0.0f;
            this.ers$wasJumping = false;
            triggerAnim("attack", "jump");
            this.takeoffDelayTicks = TAKEOFF_DELAY_TICKS;
            return;
        }
        this.ers$wasJumping = cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(driver);

        if (this.isFlying() && !this.onGround()) {
            return;
        }

        if (this.isInWater() && !this.onGround() && isNearWaterGround() && move.z > 0.01D && move.y <= 0.0D) {
            Vec3 movement = this.getDeltaMovement();
            this.setDeltaMovement(movement.x, Math.min(movement.y, WATER_GROUND_SNAP_SPEED), movement.z);
        }

        //        float pitch = this.getAnimator().getModelPitch(this.getAnimator().getPartialTick());
        //        tickStableHead();

        if (this.getAttackState().getType().canMove() && this.isSaddled()) {
            if ((!this.getRotDirection().isLargeTurn() || this.isSprinting())
                    && (org.joml.Math.abs(driver.zza) > 0 || Math.abs(driver.xxa) > 0)) {
                float baseSpeed =
                        (float) this.getAttribute(Attributes.MOVEMENT_SPEED).getValue();
                this.rideSpeed = Mth.approach(
                        this.rideSpeed,
                        isSprinting() ? baseSpeed * 2f : baseSpeed,
                        0.08f);
            } else {
                this.rideSpeed = Mth.approach(this.rideSpeed, 0, 0.08f * 2);
            }
        } else {
            this.rideSpeed = Mth.approach(this.rideSpeed, 0, 0.08f * 3);
        }
    }

    private boolean isNearWaterGround() {
        return this.onGround()
                || !this.level().noCollision(this, this.getBoundingBox().move(0.0D, -WATER_GROUND_SNAP_DISTANCE, 0.0D));
    }

    private void executeTakeoff(float scale) {
        double jumpPower = 0.8 + 0.4 * scale;
        super.executeTakeoff(jumpPower);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        // jumpPower < 0 是原版松开空格时的回调，忽略它
        // 否则蓄力条每 tick 增长，jumpPower = jumpRidingScale * 100
        if (jumpPower < 0) return;
        if (this.isSaddled() && this.onGround() && !this.isFlying()) {
            this.playerJumpPendingScale = Math.min((float) jumpPower / 100.0f, 1.0f);
        }
    }

    @Override
    public float getJumpPower() {
        return 0.5f;
    }

    @Override
    public boolean canJump() {
        return this.isSaddled() && this.onGround() && !this.isFlying();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        // START_RIDING_JUMP carries the released charge to the server. onPlayerJump
        // and the release-edge check in tickRidden only run for the local rider.
        if (!this.level().isClientSide
                && jumpPower >= 100
                && this.isMature()
                && this.canJump()
                && !this.isInFluidType()
                && this.getControllingPassenger() instanceof Player
                && this.takeoffDelayTicks == 0) {
            this.pendingTakeoffScale = 1.0F;
            this.takeoffDelayTicks = TAKEOFF_DELAY_TICKS;
            triggerAnim("attack", "jump");
        }
    }

    @Override
    public void handleStopJump() {}

    @Override
    protected float getSprintSpeedMultiplier() {
        return 6.5f;
    }

    @Override
    protected float getCruiseSpeedMultiplier() {
        return 3.9f;
    }

    @Override
    protected float getFlightStaminaCost() {
        return 0.08f;
    }

    @Override
    protected float getStaminaRecovery(float recovery) {
        return recovery * (this.isElite() ? ELITE_STAMINA_RECOVERY_MULTIPLIER : 1.0f);
    }

    @Override
    protected double getRiddenFlightVerticalSpeedMultiplier() {
        return 0.5D;
    }

    @Override
    public double getFlightVerticalAccelerationMultiplier() {
        return 2.0D;
    }

    @Override
    protected double getBackwardVerticalSpeed(float speed) {
        return -speed * 0.03D;
    }

    @Override
    protected double getDiveKeyVerticalSpeed(float speed) {
        return -this.getAttributeValue(Attributes.MOVEMENT_SPEED) * getCruiseSpeedMultiplier();
    }

    @Override
    protected double getGlideVerticalSpeed(float speed) {
        return -speed * 0.015D;
    }

    @Override
    protected boolean diveKeyCausesHover() {
        return false;
    }

    @Override
    protected double getDiveVerticalSpeed(float speed, float pitch) {
        float pitchRad = pitch * ((float) Math.PI / 180F);
        return super.getDiveVerticalSpeed(speed, pitch) * (1.0F + Mth.sin(pitchRad) * 1.2F);
    }

    @Override
    protected float getDiveForwardBonus() {
        return 0;
    }

    @Override
    protected float getForwardFlightDownwardMultiplier() {
        return 0.5f;
    }

    // 禁用 FLIGHT_VERTICAL_INPUT 的自动起飞机制
    // 避免 ClientForgeListener.onFlightControl 发送的 VehicleFlightControlPacket 导致一按空格就起飞
    @Override
    public int getFlightVerticalInput() {
        return 0;
    }

    @Override
    public void onFlightKeyUpdate(int verticalInput) {
        // 地面仍使用蓄力起飞；成年个体离地下坠时按空格可以直接展开翅膀进入飞行。
        if (this.isMature()
                && verticalInput > 0
                && !this.isFlying()
                && !this.onGround()
                && this.getDeltaMovement().y < 0.0D
                && !this.isInWaterOrBubble()
                && !this.isInLava()) {
            this.setFlying(true);
            this.setNoGravity(true);
            this.fallDistance = 0.0F;
            this.takeoffGraceTicks = 5;
        }
    }

    // 禁用离地+前进自动进入飞行模式，避免下坡时误触发
    @Override
    protected boolean canAutoEnterFlightWhileRiding() {
        return false;
    }

    @Override
    public void travel(@NotNull Vec3 travelVector) {
        boolean wasAirborne = !this.onGround();
        if (wasAirborne && this.isFlying()) {
            this.updateDiveLandingState();
        } else if (!this.isFlying()) {
            this.diveLandingSpeed = 0.0D;
            this.diveLandingArmed = false;
        }

        super.travel(travelVector);

        if (wasAirborne && (!this.onGround() || this.getDeltaMovement().y < 0.0D)) {
            this.updateDiveLandingState();
        }

        // Custom flight resets fallDistance every tick, so retain a direct landing fallback.
        if (wasAirborne && this.onGround() && this.diveLandingArmed) {
            if (this.level().isClientSide) {
                PacketDistributor.sendToServer(new DuxDiveLandingPacket(this.getId()));
                this.diveLandingSpeed = 0.0D;
                this.diveLandingArmed = false;
            } else {
                this.triggerDiveLanding(this.damageSources().fall());
            }
        }
    }

    private void updateDiveLandingState() {
        if (this.getDeltaMovement().y >= 0.0D || this.getXRot() < getBodyDiveAngleThreshold()) {
            this.diveLandingSpeed = 0.0D;
            this.diveLandingArmed = false;
            return;
        }

        this.diveLandingSpeed = this.getDeltaMovement().length();
        double maximumDiveSpeed = this.getAttributeValue(Attributes.MOVEMENT_SPEED) * getCruiseSpeedMultiplier();
        this.diveLandingArmed = this.diveLandingSpeed >= maximumDiveSpeed * 0.8D;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.isFlying()) {
            if (isMature()) {
                waterAiStep(this.getBbHeight() * 0.22f);
            } else {
                waterAiStep(this.getBbHeight() * 0.14f);
            }
        }
    }

    public enum Variant implements StringRepresentable, SpawnVariant {
        ORIGINAL(0, "original", true),
        WHITE(1, "white", false),
        BLACK(2, "black", false);

        private static final IntFunction<Variant> BY_ID =
                ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        private final int id;
        private final String name;
        private final boolean common;

        Variant(int id, String name, boolean common) {
            this.id = id;
            this.name = name;
            this.common = common;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public boolean isCommon() {
            return common;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }

        public static Variant byId(int id) {
            return BY_ID.apply(id);
        }
    }
}
