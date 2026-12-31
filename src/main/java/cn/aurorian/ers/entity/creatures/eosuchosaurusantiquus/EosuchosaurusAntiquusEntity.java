package cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.ProjectileDeflector;
import cn.aurorian.ers.api.hitbox.GeckoHitboxProfile;
import cn.aurorian.ers.api.hitbox.GeckoHitboxProfile.Region;
import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.client.animator.instance.EosuchosaurusAntiquusAnimator;
import cn.aurorian.ers.entity.*;
import cn.aurorian.ers.entity.ai.ErsSleepController.Schedule;
import cn.aurorian.ers.entity.ai.ErsTamableLookAtPlayerGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtTargetGoal;
import cn.aurorian.ers.entity.ai.goal.MobFollowOwnerGoal;
import cn.aurorian.ers.entity.ai.goal.MobWaterAvoidingRandomStrollGoal;
import cn.aurorian.ers.entity.ai.movecontrol.AquaticMoveControl;
import cn.aurorian.ers.entity.ai.movecontrol.LimitedMoveControl;
import cn.aurorian.ers.entity.ai.navigation.MMGroundPathNavigation;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.ai.EosuchosaurusAntiquusAttackGoal;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.inventory.EosuchosaurusAntiquusMenuProvider;
import cn.aurorian.ers.block.NestBlock;
import cn.aurorian.ers.init.ErsBlocks;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.ers.util.SimpleAnimationSpeedHandler;
import cn.aurorian.ers.util.SimpleAutoPlayingSoundKeyFrameHandler;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;

public class EosuchosaurusAntiquusEntity extends ErsGeckoHitboxVehicle<EosuchosaurusAntiquusEntity>
        implements ContainerListener,
                HasCustomInventoryScreen,
                ProjectileDeflector,
                VariantHolder<EosuchosaurusAntiquusEntity.Variant>, Feedable {
    private static final GeckoHitboxProfile HITBOX_PROFILE = GeckoHitboxProfile.forEntityModels(
            EosuchosaurusAntiquusEntity.class, EcologicalReplenishmentStation.prefix("eosuchosaurus_antiquus"),
            false, List.of(
                    new Region("head", "neck", "neck2", "throat", "head", "jaw"),
                    new Region("torso", "body_up", "chest", "left_fin", "left_fin3", "left_fin4",
                            "right_fin", "right_fin3", "right_fin4",
                            "left_hand", "left_handB", "left_hand2", "left_finger", "left_finger2", "left_finger3",
                            "right_hand", "right_handB", "right_hand2", "right_finger", "right_finger2", "right_finger3"),
                    new Region("hind_legs",
                            "left_leg", "left_legB", "left_legC", "left_foot", "left_toe", "left_toe2", "left_toe3",
                            "right_leg", "right_legB", "right_legC", "right_foot", "right_toe", "right_toe2", "right_toe3"),
                    new Region("tail_base", 0.05F, "tail", "tail2", "tail3"),
                    new Region("tail_tip", 0.05F, "tail4", "tail5", "tail6")));

    private static final Set<Class<? extends Entity>> PREY_TYPES =
            Set.of(Pig.class, Cow.class, Sheep.class, Chicken.class, AquicornisDinosauriformisEntity.class);

    public EosuchosaurusAntiquusEntity(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel, HITBOX_PROFILE, new ModelOrientation(-60, -60, 0, 7, 0, 0));
        switchNavigator(true);
        animator = new EosuchosaurusAntiquusAnimator(this);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.5f);
        this.createInventory();
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.SWIM_COST = 0.1f;
        this.SPRINT_COST = 0.05f;
        this.RECOVER = 0.35f;

        this.doAgeTick = true;
        this.doHunger = true;
        this.healInterval = 200;
    }

    protected void switchNavigator(boolean onLand) {
        if (onLand) {
            moveControl = new LimitedMoveControl(this);
            navigation = new MMGroundPathNavigation(this, level());
        } else {
            moveControl = new AquaticMoveControl(this, 1).applyGravity(false);
            navigation = new AmphibiousPathNavigation(this, level());
        }
    }

    private final GeneralAnimator<EosuchosaurusAntiquusEntity> animator;
    private static final EntityDataAccessor<Integer> NEXT_POOP_TIME =
            SynchedEntityData.defineId(EosuchosaurusAntiquusEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> NEXT_CHANGE_TIME =
            SynchedEntityData.defineId(EosuchosaurusAntiquusEntity.class, EntityDataSerializers.INT);

    public int getNextPoopTime() {
        return this.entityData.get(NEXT_POOP_TIME);
    }

    public void setNextPoopTime(int time) {
        this.entityData.set(NEXT_POOP_TIME, time);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NEXT_POOP_TIME, RandomSource.create().nextInt(24000));
        builder.define(NEXT_CHANGE_TIME, this.tickCount + random.nextIntBetweenInclusive(200, 400));
    }

    @Override
    public boolean shouldDeflectProjectile(double incomingDamage) {
        return incomingDamage < 8.0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.MAX_HEALTH, 100)
                .add(Attributes.FOLLOW_RANGE, 36)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(NeoForgeMod.SWIM_SPEED, 4);
    }

    @Override
    public GeneralAnimator<EosuchosaurusAntiquusEntity> getAnimator() {
        return animator;
    }

    @Override
    public void updateMount() {
        this.getEntityData()
                .set(NEXT_CHANGE_TIME, this.tickCount + RandomSource.create().nextIntBetweenInclusive(200, 400));
        stopExtraAnimation();
        if (this.getAttackState().isEmpty()) {
            stopTriggeredAnim("attack", "knockdown_left");
            stopTriggeredAnim("attack", "knockdown_right");
        }
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public void executeDefaultAttackType() {
        startAttack(AttackType.ANTIQUUS_ATTACK);
    }

    @Override
    public void executeTurnAttackType() {
        startAttack(AttackType.ANTIQUUS_ATTACK_TURN);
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
    public boolean isFood(@NotNull ItemStack pStack) {
        return pStack.is(Items.CHICKEN)
                || pStack.is(Items.BEEF)
                || pStack.is(Items.PORKCHOP)
                || pStack.is(Items.MUTTON)
                || pStack.is(ErsItems.MEAT_FEED.get());
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand pHand) {
        if (pHand == InteractionHand.MAIN_HAND && tryFeed(player, pHand)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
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

        if (pHand == InteractionHand.MAIN_HAND
                && player.isCrouching()
                && this.isTame()
                && this.isOwnedBy(player)
                && !player.getMainHandItem().is(ErsItems.MEAT_FEED.get())) {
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
            if (isOrderedToSit()) setTarget(null);
        }

        if (isFood(player.getItemInHand(pHand))) return InteractionResult.PASS;
        return super.mobInteract(player, pHand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return isMeatFood(stack) || stack.is(Items.ROTTEN_FLESH)
                || (isFood(stack) && (isTame() || getHealth() / getMaxHealth() < 0.4F || getAgeInDays() < 1));
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        if (!isTame() && isFood(stack) && (getHealth() / getMaxHealth() < 0.4F || getAgeInDays() < 1)) {
            boolean success = random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player);
            if (success) tame(player);
            level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
        } else if (isTame() && stack.is(ErsItems.MEAT_FEED.get())) {
            feed(10);
            heal(10);
        }
        if (isMeatFood(stack) || stack.is(Items.ROTTEN_FLESH)) {
            feed(3);
            heal(3);
        }
    }

    @Override
    protected void registerGoals() {
        registerHighGroundRetreat();
        goalSelector.addGoal(1, new EosuchosaurusAntiquusAttackGoal(this, 2, false));
        goalSelector.addGoal(2, new MobFollowOwnerGoal(this, 2.4D, 7.0F, 4.0F, 64F, false, true));
        goalSelector.addGoal(5, new MobWaterAvoidingRandomStrollGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                if (!((EosuchosaurusAntiquusEntity) this.mob)
                        .getAttackState()
                        .getType()
                        .canMove()) {
                    return false;
                }
                if (isRestingForSleep() || updateSkyBrightness() > 8) return false;
                return super.canUse() && ((EosuchosaurusAntiquusEntity) this.mob).getCommand() != 1;
            }
        });
        goalSelector.addGoal(6, new ErsTamableLookAtPlayerGoal(this, Player.class, 6.0F));
        targetSelector.addGoal(1, new ErsTamableHurtByTargetGoal(this));
        targetSelector.addGoal(2, new ErsTamableOwnerHurtByTargetGoal(this));
        targetSelector.addGoal(3, new ErsTamableOwnerHurtTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Animal.class, Boolean.TRUE) {
            @Override
            public boolean canUse() {
                return !isRestingForSleep() && getHunger() < 70
                        && super.canUse()
                        && !target.isAlliedTo(mob)
                        && !target.isInWater()
                        && (target instanceof TamableAnimal ta && !ta.isTame() || !(target instanceof TamableAnimal))
                        && PREY_TYPES.contains(target.getClass());
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        AnimationController<EosuchosaurusAntiquusEntity> main = new AnimationController<>(this, "main", 2, state -> {
                    RawAnimation builder = RawAnimation.begin();
                    if (shouldPlaySwimAnimation()) {
                        if (isMoving() && isSprinting()) {
                            builder.thenLoop("animation.quickly_swim");
                        } else if (isMoving() && !isSprinting()) {
                            builder.thenLoop("animation.swim");
                        } else {
                            builder.thenLoop("animation.swim_idle");
                        }
                    } else {
                        if (getCommand() == 1) {
                            builder.thenLoop("animation.idle_sit");
                        } else if (isMoving() && isSprinting()) {
                            builder.thenLoop("animation.run");
                        } else if (isMoving()) {
                            builder.thenLoop("animation.walk");
                        } else if (!this.getRotDirection().isNone()) {
                            if (this.getRotDirection().isLeft()) {
                                builder.thenLoop("animation.-left");
                            } else {
                                builder.thenLoop("animation.+right");
                            }
                        } else {
                            if (mightBeSleeping()) {
                                builder.thenLoop("animation.sleep");
                            } else {
                                builder.thenLoop("animation.idle");
                            }
                        }
                    }

                    return state.setAndContinue(builder);
                })
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>())
                .setAnimationSpeedHandler(SimpleAnimationSpeedHandler::getMovementSlowdownSpeed);

        AnimationController<EosuchosaurusAntiquusEntity> extra = new AnimationController<>(
                        this, "extra", 10, state -> PlayState.STOP)
                .triggerableAnim("idle2", RawAnimation.begin().thenPlay("animation.idle2"))
                .triggerableAnim("idle_sit2", RawAnimation.begin().thenPlay("animation.idle_sit2"))
                .triggerableAnim("idle_sit3", RawAnimation.begin().thenPlay("animation.idle_sit3"))
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>());

        AnimationController<EosuchosaurusAntiquusEntity> attack = new AnimationController<>(
                        this, "attack", 10, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"))
                .triggerableAnim("knockdown_left", RawAnimation.begin().thenPlay("animation.knockdown_left"))
                .triggerableAnim("knockdown_right", RawAnimation.begin().thenPlay("animation.knockdown_right"))
                .triggerableAnim("left_attack", RawAnimation.begin().thenPlay("animation.left_attack"))
                .triggerableAnim("right_attack", RawAnimation.begin().thenPlay("animation.right_attack"))
                .setSoundKeyframeHandler(new SimpleAutoPlayingSoundKeyFrameHandler<>());

        controllerRegistrar.add(main, attack, extra);
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new EosuchosaurusAntiquusBodyControl(this);
    }

    @Override
    protected Schedule sleepSchedule() {
        return Schedule.NIGHT;
    }

    @Override
    protected @NotNull Vec3 getRiddenInput(@NotNull Player pPlayer, @NotNull Vec3 pTravelVector) {
        if (this.rideSpeed != 0 || cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(pPlayer)) {
            updateMount();
            if (getCommand() == 1) this.setCommand(0);
        }
        if (this.isInFluidType()) {
            float y = 0;

            if (cn.aurorian.ers.accessor.LivingEntityAccessorBridge.ers$isJumping(pPlayer) && (getSwimState() != 1 || wasEyeInWater)) {
                y = 0.4f;
                if (!wasEyeInWater) setSwimState(1);
            }

            return new Vec3(0, y, this.rideSpeed);
        } else {
            return new Vec3(0, 0, this.rideSpeed);
        }
    }

    @Override
    protected void tickRidden(@NotNull Player driver, @NotNull Vec3 move) {
        tickStableHead();
        if (this.getAttackState().getType().canMove() && this.isSaddled()) {
            if (((!this.getRotDirection().isLargeTurn() || isInWater())
                            && (Math.abs(driver.zza) > 0 || Math.abs(driver.xxa) > 0))
                    || this.isSprinting()) {
                float baseSpeed =
                        (float) this.getAttribute(Attributes.MOVEMENT_SPEED).getValue();
                this.rideSpeed = Mth.approach(this.rideSpeed, isSprinting() ? baseSpeed * 2.2f : baseSpeed, 0.08f);
            } else {
                this.rideSpeed = Mth.approach(this.rideSpeed, 0, 0.16f);
            }
        }
    }

    @Override
    protected float getRiddenSpeed(@NotNull Player pPlayer) {
        return this.rideSpeed + 0.1f;
    }

    public void setRiddenSpeed(float speed) {
        this.rideSpeed = speed;
    }

    public void tickStableHead() {
        float pitch = this.getAnimator().getModelPitch(this.getAnimator().getPartialTick());
        if (this.isInWater()) {
            setStableHead(pitch < 20);
        } else if (this.onGround()) {
            setStableHead(true);
        }
    }

    @Override
    public void equipSaddle() {
        this.inventory.setItem(0, new ItemStack(ErsItems.ANTIQUUS_SADDLE.get()));
        setSaddled(true);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.HORSE_SADDLE, getSoundSource(), 1, 1);
    }

    @Override
    protected float getBaseArmorValue() {
        return 8;
    }

    @Override
    protected float getBoostedArmorValue() {
        return 12;
    }

    @Override
    public void openCustomInventoryScreen(@NotNull Player player) {
        if (!level().isClientSide() && !isSoul()) {
            ((ServerPlayer) player).openMenu(new EosuchosaurusAntiquusMenuProvider(this),
                    buf -> buf.writeInt(this.getId()));
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Command", this.getCommand());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.setCommand(compoundTag.getInt("Command"));
        updateAgeFromServer();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            tickCommonServer();

            if (tickCount % 20 == 0) {
                int nextPoopTime = getNextPoopTime();
                if (nextPoopTime > 0) {
                    setNextPoopTime(nextPoopTime - 20);
                } else {
                    this.generateFeces();
                    setNextPoopTime(10000 + RandomSource.create().nextInt(14000));
                }
            }
        }
        // Adults select their idle animations on the server so the hitboxes can follow.
        if (level().isClientSide()) {
            if (!isMature()) tickIdleAnimation();
            if (isMoving()) updateMount();
        } else if (isMature()) {
            if (isMoving()) stopExtraAnimation();
            else tickIdleAnimation();
        }
    }

    private void tickIdleAnimation() {
        if (isRestingForSleep() || isMoving() || tickCount <= entityData.get(NEXT_CHANGE_TIME)) return;
        entityData.set(NEXT_CHANGE_TIME, tickCount + random.nextIntBetweenInclusive(200, 400));
        if (!onGround() || !getAttackState().isEmpty() || !random.nextBoolean()) return;
        if (getCommand() == 1) {
            triggerAnim("extra", "idle_sit2");
        } else if (updateSkyBrightness() < 8) {
            triggerAnim("extra", "idle2");
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isInWater() && !(this.moveControl instanceof AquaticMoveControl)) {
            switchNavigator(false);
        } else if (!isInWater() && this.moveControl instanceof AquaticMoveControl) {
            switchNavigator(true);
        }
        breakBlock();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        waterAiStep(getBbHeight() * 0.28F);

        if (isInWater()) {
            if (onGround()) {
                this.getAttribute(NeoForgeMod.SWIM_SPEED).setBaseValue(8f);
            } else this.getAttribute(NeoForgeMod.SWIM_SPEED).setBaseValue(4f);
        }
    }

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

        if (!isMature()) scale *= 0.4f;
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100 * scale);
        setBaseHealth(100 * scale);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12 * scale);
        if (!isMature()) scale *= 2.2f;
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2 * scale);
        containerChanged(this.getInventory());
    }

    @Override
    protected float calculateScale() {
        int age = getAgeInDays();
        if (!this.isMature()) {
            age *= 2;
        } else {
            age -= 10;
        }
        return ErsUtils.calculateRenderSize(age);
    }

    protected void setBaseHealth(float baseHealth) {
        this.baseHealth = baseHealth;
    }

    private float baseHealth = 100;

    @Override
    protected float getBaseHealthValue() {
        return baseHealth;
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor pLevel,
            @NotNull DifficultyInstance pDifficulty,
            @NotNull MobSpawnType pReason,
            @Nullable SpawnGroupData pSpawnData) {
        if (pReason == MobSpawnType.BUCKET) {
            return pSpawnData;
        } else {
            RandomSource random = pLevel.getRandom();
            if (pSpawnData == null) {
                if (random.nextFloat() < 0.1f) {
                    pSpawnData = new ErsGroupData<>(false, SpawnVariant.getRareSpawnVariant(Variant.values(), random));
                } else {
                    pSpawnData =
                            new ErsGroupData<>(false, SpawnVariant.getCommonSpawnVariant(Variant.values(), random));
                }
            }

            this.setVariant(((ErsGroupData<Variant>) pSpawnData).getVariant(random));

            this.setAgeInDays(this.random.nextIntBetweenInclusive(15, 50));

            updateAgeFromServer();
            this.setHealth(this.getMaxHealth());
            NestBlock.tryScheduleNest(this, pReason, ErsBlocks.ANTIQUUS_NEST.get(), 1.3);
            //            if (this.random.nextFloat() < 0.005f) {
            //                var customNameList =
            //                        new String[] {};
            //
            // this.setCustomName(Component.literal(customNameList[this.random.nextInt(customNameList.length)]));
            //            }

            return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
        }
    }

    public @NotNull Variant getVariant() {
        return Variant.byId(getVariantId());
    }

    public void setVariant(Variant pVariant) {
        setVariantId(pVariant.getId());
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource pSource, boolean pRecentlyHit) {
        if (isSoul()) return;

        super.dropCustomDeathLoot(level, pSource, pRecentlyHit);
        if (isMature() && random.nextFloat() < 0.3f) {
            ItemStack stack = new ItemStack(ErsItems.ANTIQUUS_EGG.get());
            this.spawnAtLocation(stack);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.type().msgId().equals("sweetBerryBush")) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean isPushable() {
        return !mightBeSleeping();
    }

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, @NotNull DamageSource pSource) {
        if (pFallDistance < 7) {
            return false;
        }
        return super.causeFallDamage(pFallDistance, pMultiplier, pSource);
    }

    @Override
    public void makeStuckInBlock(@NotNull BlockState pState, @NotNull Vec3 pMotionMultiplier) {
        if (!pState.is(Blocks.SWEET_BERRY_BUSH)) {
            super.makeStuckInBlock(pState, pMotionMultiplier);
        }
    }

    private void generateFeces() {
        if (this.level().isClientSide) return;
        List<BlockState> fecesBlocks = List.of(
                ErsBlocks.BONE_FECES.get().defaultBlockState(),
                ErsBlocks.SMALL_FECES.get().defaultBlockState());
        BlockPos pos = this.blockPosition();
        Level level = this.level();

        double yRot = Math.toRadians(this.getYRot());
        int offsetX = (int) (-Math.sin(yRot) * 1.5);
        int offsetZ = (int) (Math.cos(yRot) * 1.5);

        BlockPos targetPos = pos.offset(offsetX, 0, offsetZ);
        if (level.getBlockState(targetPos).isAir()
                && level.getBlockState(targetPos.below()).isSolidRender(level, targetPos.below())) {
            BlockState state = fecesBlocks.get(this.level().random.nextInt(fecesBlocks.size()));
            level.setBlock(targetPos, state, 3);
            level.playSound(
                    null,
                    targetPos.getX() + 0.5,
                    targetPos.getY() + 0.5,
                    targetPos.getZ() + 0.5,
                    SoundEvents.SLIME_BLOCK_PLACE,
                    SoundSource.BLOCKS,
                    0.5f,
                    1.0f);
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

        Variant(int pId, String pName, boolean pCommon) {
            this.id = pId;
            this.name = pName;
            this.common = pCommon;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public boolean isCommon() {
            return this.common;
        }

        public @NotNull String getSerializedName() {
            return this.name;
        }

        public static Variant byId(int pId) {
            return BY_ID.apply(pId);
        }
    }
}
