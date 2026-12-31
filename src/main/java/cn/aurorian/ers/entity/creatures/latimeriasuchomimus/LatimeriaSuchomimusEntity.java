package cn.aurorian.ers.entity.creatures.latimeriasuchomimus;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.client.animator.instance.LatimeriaSuchomimusAnimator;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.GeneralBodyControl;
import cn.aurorian.ers.entity.ai.movecontrol.DemersalMoveControl;
import cn.aurorian.ers.entity.ai.movecontrol.LimitedMoveControl;
import cn.aurorian.ers.entity.ai.navigation.MMGroundPathNavigation;
import cn.aurorian.ers.entity.creatures.latimeriasuchomimus.ai.SuchomimusMeleeAttackGoal;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.item.ErsMobLargeBucket;
import cn.aurorian.ers.util.ErsUtils;
import cn.aurorian.ers.entity.ai.goal.ErsHurtByTargetGoal;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;

public class LatimeriaSuchomimusEntity extends ErsTamable<LatimeriaSuchomimusEntity> implements Bucketable, Feedable {
    public LatimeriaSuchomimusEntity(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new DemersalMoveControl(this);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.0F);
        animator = new LatimeriaSuchomimusAnimator(this);
    }

    private final GeneralAnimator<LatimeriaSuchomimusEntity> animator;
    private static final EntityDataAccessor<Boolean> FROM_BUCKET =
            SynchedEntityData.defineId(LatimeriaSuchomimusEntity.class, EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROM_BUCKET, false);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader pLevel) {
        return pLevel.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level pLevel) {
        return new AmphibiousPathNavigation(this, pLevel);
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pPos, @NotNull BlockState pState) {}

    @Override
    protected float getRiddenSpeed(@NotNull Player pPlayer) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        AnimationController<LatimeriaSuchomimusEntity> main = new AnimationController<>(this, "main", 4, state -> {
            RawAnimation builder = RawAnimation.begin();
            if (isInWater()) {
                if (state.isMoving() || yOld != getY()) {
                    if (isAggressive()) {
                        builder.thenLoop("animation.swim");
                    } else {
                        builder.thenLoop("animation.slow_swim");
                    }
                } else {
                    builder.thenLoop("animation.idle");
                }
            } else {
                if (ErsUtils.isMoving(this)) {
                    if (isAggressive()) {
                        builder.thenLoop("animation.run");
                    } else {
                        builder.thenLoop("animation.walk");
                    }
                } else {
                    builder.thenLoop("animation.idle");
                }
            }

            return state.setAndContinue(builder);
        });

        AnimationController<LatimeriaSuchomimusEntity> extra = new AnimationController<>(
                        this, "attack", 4, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"))
                .triggerableAnim("attack_land", RawAnimation.begin().thenPlay("animation.attack_land"))
                .triggerableAnim("hold", RawAnimation.begin().thenPlay("animation.hold"));

        controllerRegistrar.add(main, extra);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(NeoForgeMod.SWIM_SPEED, 6);
    }

    public GeneralAnimator<LatimeriaSuchomimusEntity> getAnimator() {
        return animator;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            animator.tick();
        } else {
            if (tickCount % 400 == 0) {
                this.heal(1);
            }
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    public TryFindWaterGoal tryFindWaterGoal;

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SuchomimusMeleeAttackGoal(this, 1f, false));
        this.goalSelector.addGoal(2, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 1, 100) {
            @Nullable
            @Override
            protected Vec3 getPosition() {
                return BehaviorUtils.getRandomSwimmablePos(this.mob, 35, 5);
            }
        });
        this.tryFindWaterGoal = new TryFindWaterGoal(this);
        this.goalSelector.addGoal(1, tryFindWaterGoal);
        this.targetSelector.addGoal(1, new ErsHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && !isTame();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && isTame();
            }
        });
        this.targetSelector.addGoal(
                3,
                new NearestAttackableTargetGoal<>(
                        this, Animal.class, true, entity -> entity.getType() != this.getType()) {
                    @Override
                    public boolean canUse() {
                        return super.canUse() && !isTame();
                    }
                });
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new GeneralBodyControl(this, 6);
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    protected @NotNull SoundEvent getSwimSound() {
        return SoundEvents.FISH_SWIM;
    }

    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean pFromBucket) {
        this.entityData.set(FROM_BUCKET, pFromBucket);
    }

    @NotNull
    public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand pHand) {
        if (player.getMainHandItem().getItem() == ErsItems.LARGE_WATER_BUCKET.get()
                && this.isTame()
                && this.isOwnedBy(player)) {
            return ErsMobLargeBucket.bucketMobPickup(player, pHand, this).orElse(InteractionResult.PASS);
        }
        if (pHand == InteractionHand.MAIN_HAND && tryFeed(player, pHand)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, pHand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return isMeatFood(stack) || stack.is(Items.MUTTON) || stack.is(Items.BEEF);
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        if (!isTame() && (stack.is(Items.MUTTON) || stack.is(Items.BEEF))) {
            boolean success = random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player);
            if (success) tame(player);
            level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
        }
        if (isMeatFood(stack)) {
            feed(1);
            heal(1);
        }
    }

    @Override
    protected void positionRider(@NotNull Entity pPassenger, @NotNull MoveFunction pCallback) {
        Vector3f vector3f = this.getFoodPosition();
        if (vector3f != null) {
            pCallback.accept(pPassenger, this.getX() + vector3f.x, this.getY() + vector3f.y, this.getZ() + vector3f.z);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isInWater() && !(this.moveControl instanceof DemersalMoveControl)) {
            switchNavigator(false);
        } else if (!isInWater() && this.moveControl instanceof DemersalMoveControl) {
            switchNavigator(true);
        }
    }

    protected void switchNavigator(boolean onLand) {
        if (onLand) {
            moveControl = new LimitedMoveControl(this);
            navigation = new MMGroundPathNavigation(this, level());
        } else {
            moveControl = new DemersalMoveControl(this);
            navigation = createNavigation(level());
        }
    }

    @Override
    public void saveToBucketTag(ItemStack pStack) {
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA, pStack, this::addAdditionalSaveData);
    }

    @Override
    public void loadFromBucketTag(@NotNull CompoundTag pTag) {
        this.readAdditionalSaveData(pTag);
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(ErsItems.SUCHOMIMUS_LARGE_BUCKET.get());
    }

    public @NotNull SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    private static final net.minecraft.resources.ResourceLocation SPEED_MODIFIER_SPRINTING_UUID =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ers", "sprinting_speed_boost");
    private static final AttributeModifier SPEED_MODIFIER_SPRINTING = new AttributeModifier(
            SPEED_MODIFIER_SPRINTING_UUID, 0.70D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @Override
    public void setSprinting(boolean pSprinting) {
        this.setSharedFlag(3, pSprinting);
        AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attributeinstance.getModifier(SPEED_MODIFIER_SPRINTING_UUID) != null) {
            attributeinstance.removeModifier(SPEED_MODIFIER_SPRINTING);
        }

        if (pSprinting) {
            attributeinstance.addTransientModifier(SPEED_MODIFIER_SPRINTING);
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor pLevel,
            @NotNull DifficultyInstance pDifficulty,
            @NotNull MobSpawnType pReason,
            @Nullable SpawnGroupData pSpawnData) {
        if (this.random.nextFloat() < 0.001f) {
            var customNameList = new String[] {"Fosforo", "Lemonade"};
            this.setCustomName(Component.literal(customNameList[this.random.nextInt(customNameList.length)]));
        }

        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
    }
}
