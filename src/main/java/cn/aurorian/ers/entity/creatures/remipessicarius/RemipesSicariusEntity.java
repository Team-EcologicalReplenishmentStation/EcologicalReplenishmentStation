package cn.aurorian.ers.entity.creatures.remipessicarius;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.GeneralBodyControl;
import cn.aurorian.ers.entity.ai.ConstantSwimGoal;
import cn.aurorian.ers.entity.ai.goal.ErsHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtByTargetGoal;
import cn.aurorian.ers.entity.ai.goal.ErsTamableOwnerHurtTargetGoal;
import cn.aurorian.ers.entity.ai.goal.MobFollowOwnerGoal;
import cn.aurorian.ers.entity.ai.navigation.MMGroundPathNavigation;
import cn.aurorian.ers.entity.creatures.remipessicarius.ai.RemipesSicariusMeleeAttackGoal;
import cn.aurorian.ers.init.ErsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RemipesSicariusEntity extends ErsTamable<RemipesSicariusEntity> implements GeoEntity, Bucketable, Feedable {
    private final RemipesSicariusAnimator animator;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<Boolean> FROM_BUCKET =
            SynchedEntityData.defineId(RemipesSicariusEntity.class, EntityDataSerializers.BOOLEAN);

    public RemipesSicariusEntity(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.0F);
        this.animator = new RemipesSicariusAnimator(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROM_BUCKET, false);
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
    protected void playStepSound(@NotNull net.minecraft.core.BlockPos pPos, @NotNull BlockState pState) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        AnimationController<RemipesSicariusEntity> main = new AnimationController<>(this, "main", 4, state -> {
            RawAnimation builder = RawAnimation.begin();
            if (this.isInWater()) {
                if (this.isSprinting()) {
                    builder.thenLoop("animation.quickly_swim");
                } else {
                    builder.thenLoop("animation.swim");
                }
            } else {
                builder.thenLoop("animation.flop");
            }
            return state.setAndContinue(builder);
        });

        AnimationController<RemipesSicariusEntity> attack = new AnimationController<>(
                        this, "attack", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"));

        controllerRegistrar.add(main, attack);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public GeneralAnimator<RemipesSicariusEntity> getAnimator() {
        return this.animator;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.156)
                .add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0)
                .add(NeoForgeMod.SWIM_SPEED, 2.6);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RemipesSicariusMeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(2, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(3, new ConstantSwimGoal(this, 1.0, 60));
        this.goalSelector.addGoal(4, new MobFollowOwnerGoal(this, 1.2, 10, 2, false));

        this.targetSelector.addGoal(1, new ErsTamableOwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new ErsTamableOwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new ErsHurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && !RemipesSicariusEntity.this.isTame() && !isRidingLargeDragon(this.target);
            }
        });
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, AbstractFish.class, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && !RemipesSicariusEntity.this.isTame();
            }
        });
    }

    private static boolean isRidingLargeDragon(@Nullable LivingEntity target) {
        if (target == null) return false;
        Entity vehicle = target.getVehicle();
        return vehicle instanceof ErsTamableVehicle<?>;
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new GeneralBodyControl(this, 6);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.animator.tick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isInWater() && !(this.moveControl instanceof SmoothSwimmingMoveControl)) {
            switchNavigator(false);
        } else if (!this.isInWater() && this.moveControl instanceof SmoothSwimmingMoveControl) {
            switchNavigator(true);
        }
    }

    protected void switchNavigator(boolean onLand) {
        if (onLand) {
            this.moveControl = new MoveControl(this) {
                @Override
                public void tick() {
                    this.mob.setSpeed(0.0F);
                    this.mob.setXxa(0.0F);
                    this.mob.setYya(0.0F);
                    this.mob.setZza(0.0F);
                }
            };
            this.navigation = new MMGroundPathNavigation(this, this.level());
        } else {
            this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
            this.navigation = this.createNavigation(this.level());
        }
    }

    @Override
    public boolean isFood(@NotNull ItemStack itemStack) {
        return itemStack.is(ItemTags.FISHES);
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (player.getMainHandItem().is(Items.WATER_BUCKET) && (!this.isTame() || this.isOwnedBy(player))) {
            return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
        }

        if (isFood(player.getItemInHand(hand)) && isTame() && !isOwnedBy(player)) return InteractionResult.PASS;
        if (tryFeed(player, hand)) return InteractionResult.sidedSuccess(level().isClientSide);
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return isFood(stack) && (!isTame() || isOwnedBy(player));
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        if (!isTame()) {
            boolean success = random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player);
            if (success) tame(player);
            level().broadcastEntityEvent(this, success ? (byte) 7 : (byte) 6);
        } else {
            feed(1);
            heal(1);
        }
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        if (target instanceof Player player && player.getVehicle() instanceof Boat) {
            player.stopRiding();
        }
        return super.doHurtTarget(target);
    }

    @Override
    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean pFromBucket) {
        this.entityData.set(FROM_BUCKET, pFromBucket);
    }

    @Override
    public void saveToBucketTag(@NotNull ItemStack pStack) {
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA, pStack, this::addAdditionalSaveData);
    }

    @Override
    public void loadFromBucketTag(@NotNull CompoundTag pTag) {
        this.readAdditionalSaveData(pTag);
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(ErsItems.REMIPES_SICARIUS_BUCKET.get());
    }

    @Override
    public @NotNull SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean removeWhenFarAway(double pDistanceToClosestPlayer) {
        return !this.fromBucket() && !this.hasCustomName() && !this.isTame();
    }
}
