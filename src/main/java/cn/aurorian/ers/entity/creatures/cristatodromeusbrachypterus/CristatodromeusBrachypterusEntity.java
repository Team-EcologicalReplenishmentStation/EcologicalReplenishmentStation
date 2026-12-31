package cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.hitbox.GeckoHitboxProfile;
import cn.aurorian.ers.api.hitbox.GeckoHitboxProfile.Region;
import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.client.animator.instance.CristatodromeusBrachypterusAnimator;
import cn.aurorian.ers.entity.*;
import cn.aurorian.ers.entity.ai.ErsSleepController.Schedule;
import cn.aurorian.ers.entity.ai.goal.ErsTamableHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtTargetGoal;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai.CristatodromeusBrain;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.ai.CristatodromeusPredatorSensor;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.inventory.CristatodromeusBrachypterusMenuProvider;
import cn.aurorian.ers.block.NestBlock;
import cn.aurorian.ers.init.ErsBlocks;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.init.ErsSounds;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.ers.util.SimpleAnimationSpeedHandler;
import cn.aurorian.ers.util.SimpleAutoPlayingSoundKeyFrameHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;

public class CristatodromeusBrachypterusEntity extends ErsGeckoHitboxVehicle<CristatodromeusBrachypterusEntity>
        implements HasCustomInventoryScreen, VariantHolder<CristatodromeusBrachypterusEntity.Variant>, Feedable {
    private static final GeckoHitboxProfile HITBOX_PROFILE = GeckoHitboxProfile.forEntityModels(
            CristatodromeusBrachypterusEntity.class, EcologicalReplenishmentStation.prefix("cristatodromeus_brachypterus"),
            false, List.of(
                    new Region("head", "neck", "neck4", "neck2", "neck3", "head", "jaw"),
                    new Region("torso", "body_up", "chest", "left_arm", "left_arm2", "right_arm", "right_arm2"),
                    new Region("hind_legs",
                            "left_leg", "Left_leg2", "Left_leg3", "Left_foot", "Left_toe1", "Left_toe2", "Left_toe3",
                            "right_leg", "Right_leg2", "Right_leg3", "Right_foot", "Right_toe1", "Right_toe2", "Right_toe3"),
                    new Region("tail_base", 0.05F, "tail_1", "tail_2", "tail_3"),
                    new Region("tail_tip", 0.05F, "tail_4", "tail_5", "tail_6")));

    private static final float BASE_MOVE_SPEED = 0.22f;
    private static final float BASE_HEALTH = 35.0f;
    private static final float BASE_ATTACK_DAMAGE = 6.0f;

    private final GeneralAnimator<CristatodromeusBrachypterusEntity> animator;
    // client-only: counts jump-key hold ticks before triggering the ride jump
    private int riderJumpChargeTicks;

    public CristatodromeusBrachypterusEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, HITBOX_PROFILE);
        this.animator = new CristatodromeusBrachypterusAnimator(this);
        this.createInventory();
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.2f);
        this.SPRINT_COST = 0.08f;
        this.RECOVER = 0.2f;
        this.healInterval = 300;
        this.doHunger = true;
        this.doAgeTick = true;
    }

    @Override
    protected Brain.Provider<CristatodromeusBrachypterusEntity> brainProvider() {
        return CristatodromeusBrain.provider();
    }

    @Override
    protected Brain<CristatodromeusBrachypterusEntity> makeBrain(Dynamic<?> data) {
        return CristatodromeusBrain.create(this, data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<CristatodromeusBrachypterusEntity> getBrain() {
        return (Brain<CristatodromeusBrachypterusEntity>) super.getBrain();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        CristatodromeusBrain.tick((ServerLevel) level(), this);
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
        if (!level().isClientSide) {
            tickCommonServer();
        }
    }

    @Override
    protected void tickAutoFeed() {
        if (this.getInventory() == null) {
            return;
        }
        for (int slot = 5; slot <= 6; slot++) {
            if (!this.getInventory().getItem(slot).isEmpty()) {
                this.getInventory().removeItem(slot, 1);
                this.feed(10);
                this.heal(10);
                break;
            }
        }
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return stack.is(ErsItems.VEGETABLE_FEED.get()) || stack.is(ErsItems.HAY_FEED.get());
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack handItem = player.getItemInHand(hand);

        if (isTame()
                && !isVehicle()
                && this.isOwnedBy(player)
                && isMature()
                && !player.isCrouching()
                && !isFood(player.getMainHandItem())
                && !player.getMainHandItem().is(ErsItems.GILDED_HORN.get())) {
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
        if (!isTame()) {
            boolean success = random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player);
            if (success) tame(player);
            level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
        } else {
            feed(10);
            heal(10);
        }
    }

    @Override
    public void executeTurnAttackType() {
        startAttack(AttackType.BRACHYPTERUS_KICK);
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new CristatodromeusBrachypterusBodyControl(this);
    }

    @Override
    public void updateMount() {
        if (this.getCommand() == 1) {
            this.setCommand(0);
        }
        if (this.getAttackState().isEmpty()) {
            stopTriggeredAnim("attack", "knockdown_left");
            stopTriggeredAnim("attack", "knockdown_right");
        }
    }

    @Override
    public void tickStamina(boolean waterAnimal, boolean recoverWhenWalk) {
        if (getControllingPassenger() instanceof Player && isSprinting() && hasNearbyPredator()) {
            staminaCount = 0;
            return;
        }
        super.tickStamina(waterAnimal, recoverWhenWalk);
    }

    public boolean hasNearbyPredator() {
        AABB area = getBoundingBox().inflate(CristatodromeusPredatorSensor.RANGE);
        return !level().getEntitiesOfClass(LivingEntity.class, area, CristatodromeusPredatorSensor::isPredator).isEmpty();
    }

    public void performKickDamage() {
        Vec3 center = this.position().add(new Vec3(0, 1, 0));
        AABB area = new AABB(center.subtract(2.0D, 1.0D, 2.0D), center.add(2.0D, 2D, 2.0D));
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

        for (AttackHit hit : AttackHit.find(this, area, EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            LivingEntity living = hit.target();
            if (living.is(this)
                    || living.getVehicle() == this
                    || living.getType() == this.getType()
                    || this.isAlliedTo(living)) {
                continue;
            }

            hit.hurt(this.damageSources().mobAttack(this), damage);
        }
    }

    @Override
    public void equipSaddle() {
        this.inventory.setItem(0, new ItemStack(ErsItems.CRISTATODROMEUS_BRACHYPTERUS_SADDLE.get()));
        setSaddled(true);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.HORSE_SADDLE, getSoundSource(), 1, 1);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ErsSounds.BRACHYPTERUS_AMBIENT.get();
    }

    @Override
    public void openCustomInventoryScreen(@NotNull Player player) {
        if (!level().isClientSide() && !isSoul()) {
            player.openMenu(new CristatodromeusBrachypterusMenuProvider(this),
                    buf -> buf.writeInt(this.getId()));
        }
    }

    @Override
    protected float getBaseHealthValue() {
        return BASE_HEALTH;
    }

    @Override
    protected float getBaseArmorValue() {
        return 2;
    }

    @Override
    protected float getBoostedArmorValue() {
        return 5;
    }

    protected void setBaseHealth(float baseHealth) {
        this.baseHealth = baseHealth;
    }

    private float baseHealth = 35;

    @Override
    protected @NotNull Vec3 getRiddenInput(@NotNull Player player, @NotNull Vec3 travelVector) {
        if (this.rideSpeed != 0 || cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player)) {
            updateMount();
            if (getCommand() == 1) this.setCommand(0);
        }
        if (this.isInFluidType()) {
            float y = 0;

            if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player) && (getSwimState() != 1 || wasEyeInWater)) {
                y = 0.4f;
                if (!wasEyeInWater) setSwimState(1);
            }

            return new Vec3(0, y, this.rideSpeed);
        } else {
            if (onGround()) {
                if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(player)
                        && riderJumpChargeTicks == 0
                        && getAttackState().isEmpty()) {
                    riderJumpChargeTicks = 5;
                    startAttack(AttackType.BRACHYPTERUS_JUMP);
                }
                if (riderJumpChargeTicks > 0) {
                    riderJumpChargeTicks--;
                    if (riderJumpChargeTicks == 0) {
                        setDeltaMovement(getDeltaMovement().add(0, 1, 0));
                    }
                }
            } else {
                riderJumpChargeTicks = 0;
            }
            return new Vec3(0, 0, this.rideSpeed);
        }
    }

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, @NotNull DamageSource pSource) {
        if (pFallDistance < 6) {
            return false;
        }
        return super.causeFallDamage(pFallDistance, pMultiplier, pSource);
    }

    @Override
    protected Schedule sleepSchedule() {
        return Schedule.NIGHT;
    }

    @Override
    protected void tickRidden(@NotNull Player driver, @NotNull Vec3 travelVector) {
        tickStableHead();
        if (this.getAttackState().getType().canMove() && this.isSaddled()) {
            if (Math.abs(driver.zza) > 0 || Math.abs(driver.xxa) > 0 || this.isSprinting()) {
                float baseSpeed =
                        (float) this.getAttribute(Attributes.MOVEMENT_SPEED).getValue();
                this.rideSpeed = Mth.approach(this.rideSpeed, isSprinting() ? baseSpeed * 2.55f : baseSpeed, 0.08f);
            } else {
                this.rideSpeed = Mth.approach(this.rideSpeed, 0, 0.16f);
            }
        } else {
            this.rideSpeed = Mth.approach(this.rideSpeed, 0, 0.24f);
        }
    }

    @Override
    protected float getRiddenSpeed(@NotNull Player player) {
        return this.rideSpeed + 0.1f;
    }

    public void tickStableHead() {
        float pitch = this.getAnimator().getModelPitch(this.getAnimator().getPartialTick());
        if (this.onGround()) {
            setStableHead(true);
        } else if (isFalling()) {
            setStableHead(false);
        } else {
            setStableHead(pitch < 20);
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Command", this.getCommand());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setCommand(compound.getInt("Command"));
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource pSource, boolean pRecentlyHit) {
        if (isSoul()) return;

        super.dropCustomDeathLoot(level, pSource, pRecentlyHit);
        if (isMature() && random.nextFloat() < 0.3f) {
            ItemStack stack = new ItemStack(ErsItems.BRACHYPTERUS_EGG.get());
            this.spawnAtLocation(stack);
        }
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull net.minecraft.world.DifficultyInstance difficulty,
            @NotNull MobSpawnType reason,
            @Nullable SpawnGroupData spawnData) {
        RandomSource random = level.getRandom();
        if (spawnData == null) {
            Variant variant = random.nextFloat() < 0.7f ? Variant.YELLOW : Variant.ORIGINAL;
            spawnData = new ErsGroupData<>(false, variant);
        }

        this.setVariant(((ErsGroupData<Variant>) spawnData).getVariant(random));

        this.setAgeInDays(this.random.nextIntBetweenInclusive(5, 20));
        updateAgeFromServer();
        this.setHealth(this.getMaxHealth());
        NestBlock.tryScheduleNest(this, reason, ErsBlocks.BRACHYPTERUS_NEST.get(), 0);
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void updateAgeFromServer() {
        if (getAgeInDays() >= 10 && !this.isMature()) {
            this.setMature(true);
            getAnimatableInstanceCache()
                    .getManagerForId(getId())
                    .getAnimationControllers()
                    .get("main")
                    .stop();
        }

        float scale = calculateScale();
        if (isMature()) this.setRenderSize(scale);
        else {
            this.setRenderSize(ErsUtils.calculateBabyRenderSize(getAgeInDays()));
        }

        this.refreshDimensions();

        if (!this.isMature()) scale *= 0.5f;
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(BASE_HEALTH * scale);
        setBaseHealth(BASE_HEALTH * scale);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK_DAMAGE * scale);

        if (!this.isMature()) scale *= 1.2f;
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BASE_MOVE_SPEED * scale);
        containerChanged(this.getInventory());
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pPose) {
        int age = getAgeInDays();
        float scale;
        if (this.isMature()) {
            age -= 10;
        }
        scale = ErsUtils.calculateRenderSize(age);
        if (!this.isMature()) {
            scale *= 0.4F;
        }

        return this.getType().getDimensions().scale(scale);
    }

    @Override
    protected float calculateScale() {
        int age = getAgeInDays();
        if (!this.isMature()) {
            age *= 2;
        } else {
            age += 10;
        }
        return ErsUtils.calculateRenderSize(age);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<CristatodromeusBrachypterusEntity> main = new AnimationController<>(
                        this, "main", 5, state -> {
                            RawAnimation animation = RawAnimation.begin();
                            if (isFalling()) {
                                animation.thenLoop("animation.fall");
                            } else if (shouldPlaySwimAnimation()) {
                                if (isMoving()) {
                                    animation.thenLoop("animation.swim");
                                } else {
                                    animation.thenLoop("animation.idle_swim");
                                }
                            } else if (getCommand() == 1) {
                                animation.thenLoop("animation.idle_sit");
                            } else if (isMoving() && isSprinting()) {
                                animation.thenLoop("animation.run");
                            } else if (isMoving()) {
                                animation.thenLoop("animation.walk");
                            } else if (!this.getRotDirection().isNone()) {
                                animation.thenLoop(
                                        this.getRotDirection().isLeft()
                                                ? "animation.turn_left"
                                                : "animation.turn_right");
                            } else if (mightBeSleeping()) {
                                animation.thenLoop("animation.sleep");
                            } else {
                                animation.thenLoop("animation.idle");
                            }
                            return state.setAndContinue(animation);
                        })
                .setAnimationSpeedHandler(SimpleAnimationSpeedHandler::getMovementSlowdownSpeed)
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>());

        AnimationController<CristatodromeusBrachypterusEntity> attack = new AnimationController<>(
                        this, "attack", 5, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"))
                .triggerableAnim("jump", RawAnimation.begin().thenPlay("animation.jump"))
                .triggerableAnim("knockdown_left", RawAnimation.begin().thenPlay("animation.knockdown_left"))
                .triggerableAnim("knockdown_right", RawAnimation.begin().thenPlay("animation.knockdown_right"))
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>());

        controllers.add(main, attack);
    }

    @Override
    public GeneralAnimator<CristatodromeusBrachypterusEntity> getAnimator() {
        return animator;
    }

    @Override
    public @NotNull Variant getVariant() {
        return Variant.byId(getVariantId());
    }

    @Override
    public void setVariant(Variant variant) {
        setVariantId(variant.getId());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, BASE_MOVE_SPEED)
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE)
                .add(Attributes.ARMOR, 2)
                .add(NeoForgeMod.SWIM_SPEED, 2.5);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        waterAiStep(this.getBbHeight() * 0.65f);
    }

    public enum Variant implements StringRepresentable, SpawnVariant {
        ORIGINAL(0, "original"),
        YELLOW(1, "yellow");

        private static final IntFunction<Variant> BY_ID =
                ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        private final int id;
        private final String name;

        Variant(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }

        public static Variant byId(int id) {
            return BY_ID.apply(id);
        }

        @Override
        public boolean isCommon() {
            return true;
        }
    }
}
