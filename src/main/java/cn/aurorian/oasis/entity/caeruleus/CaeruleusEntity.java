package cn.aurorian.oasis.entity.caeruleus;

import cn.aurorian.ers.entity.Breedable;
import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.entity.ErsEntity;
import cn.aurorian.ers.entity.SpawnVariant;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import cn.aurorian.oasis.client.animator.CaeruleusAnimator;
import cn.aurorian.oasis.init.OasisEntities;
import cn.aurorian.oasis.init.OasisItems;
import cn.aurorian.oasis.item.CaeruleusItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CaeruleusEntity extends TamableAnimal implements GeoEntity, ErsEntity<CaeruleusEntity>,
        VariantHolder<CaeruleusEntity.Variant>, Feedable, Breedable {
    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(CaeruleusEntity.class, EntityDataSerializers.INT);
    public static final int DISTRACTION_TICKS = 30 * 20;
    public static final double DISTRACTION_RANGE = 16;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final CaeruleusAnimator animator = new CaeruleusAnimator(this);
    private int distractionTicks;

    public CaeruleusEntity(EntityType<? extends CaeruleusEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.ORIGINAL.getId());
    }

    @Override
    public Variant getVariant() {
        return Variant.byId(entityData.get(DATA_VARIANT));
    }

    @Override
    public void setVariant(Variant variant) {
        entityData.set(DATA_VARIANT, variant.getId());
    }

    @Override
    public CaeruleusAnimator getAnimator() {
        return animator;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) animator.tick();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 24);
    }

    public static boolean checkSpawnRules(EntityType<CaeruleusEntity> type, ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        var ground = level.getBlockState(pos.below());
        // Badlands have red sand and terracotta rather than the grass required by Animal's default rule.
        return (ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.RED_SAND)
                || ground.is(BlockTags.TERRACOTTA)) && level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                       MobSpawnType reason, SpawnGroupData group) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
        setVariant(level.getRandom().nextFloat() < 0.3f ? Variant.BLACK_FACE : Variant.ORIGINAL);
        // Wild groups contain adults; kits are carried as items rather than rendered as small adults.
        setAge(0);
        return result;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.8));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Mob.class, 16, 1.6, 1.9,
                mob -> isDistracting() && mob instanceof Mob attacker
                        && (attacker instanceof Enemy || attacker.getTarget() == this)) {
            @Override public boolean canContinueToUse() {
                return isDistracting() && super.canContinueToUse() && toAvoid != null && toAvoid.isAlive()
                        && distanceToSqr(toAvoid) <= DISTRACTION_RANGE * DISTRACTION_RANGE
                        && (toAvoid instanceof Enemy || toAvoid.getTarget() == CaeruleusEntity.this);
            }
        });
        goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 8, 1.4, 1.7,
                entity -> entity instanceof Player player && !player.isSpectator() && !player.isCreative()
                        && !isOwnedBy(player)
                        && !isFood(player.getMainHandItem()) && !isFood(player.getOffhandItem())) {
            @Override public boolean canContinueToUse() {
                return super.canContinueToUse() && toAvoid != null && !isOwnedBy(toAvoid)
                        && !isFood(toAvoid.getMainHandItem()) && !isFood(toAvoid.getOffhandItem());
            }
        });
        goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        goalSelector.addGoal(5, new TemptGoal(this, 1.0, Ingredient.of(Items.CARROT, Items.BEETROOT), false) {
            @Override public boolean canUse() { return !isDistracting() && super.canUse(); }
            @Override public boolean canContinueToUse() { return !isDistracting() && super.canContinueToUse(); }
        });
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override public boolean isFood(ItemStack stack) { return stack.is(Items.CARROT) || stack.is(Items.BEETROOT); }
    @Override public int getMaxSpawnClusterSize() { return 5; }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack food = player.getItemInHand(hand);
        if (isTame() && isOwnedBy(player) && player.isShiftKeyDown()) {
            if (!level().isClientSide) {
                ItemStack captured = CaeruleusItem.capture(this);
                if (!player.getInventory().add(captured)) player.drop(captured, false);
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (tryFeed(player, hand)) return InteractionResult.sidedSuccess(level().isClientSide);
        if (isTame() && isFood(food)) return super.mobInteract(player, hand);
        return InteractionResult.PASS;
    }

    @Override
    public boolean canFeed(Player player, ItemStack stack) {
        return !isTame() && isFood(stack);
    }

    @Override
    public void onFeed(Player player, ItemStack stack) {
        tame(player);
        setPersistenceRequired();
        getNavigation().stop();
        level().broadcastEntityEvent(this, (byte) 7);
    }

    @Override
    public boolean canMate(Animal other) {
        return isTame() && !isDistracting() && other instanceof CaeruleusEntity rabbit
                && rabbit.isTame() && !rabbit.isDistracting() && super.canMate(other);
    }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
        CaeruleusEntity child = OasisEntities.CAERULEUS.get().create(level);
        if (child != null) {
            child.setVariant(mate instanceof CaeruleusEntity rabbit && random.nextBoolean()
                    ? rabbit.getVariant() : getVariant());
        }
        return child;
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        CaeruleusEntity child = (CaeruleusEntity) getBreedOffspring(level, mate);
        if (child == null) return;
        child.setTame(true, true);
        child.setOwnerUUID(getOwnerUUID());
        child.setBaby(true);
        // Keep vanilla breeding credit, cooldowns, hearts and experience, but produce an inventory baby.
        finalizeSpawnChildFromBreeding(level, mate, child);
        ItemStack baby = new ItemStack(OasisItems.CAERULEUS_BABY.get());
        CaeruleusItem.storeEntity(baby, child);
        spawnAtLocation(baby);
    }

    public boolean isDistracting() { return distractionTicks > 0; }

    public void releaseAsDecoy(Player player) {
        tame(player);
        setPersistenceRequired();
        distractionTicks = DISTRACTION_TICKS;
        getNavigation().stop();
        redirectThreats();
    }

    private void redirectThreats() {
        Player owner = getOwner() instanceof Player player ? player : null;
        if (owner == null) return;
        for (Mob mob : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(DISTRACTION_RANGE),
                mob -> mob != this && mob.isAlive() && !(mob instanceof CaeruleusEntity))) {
            boolean brainTargetsOwner = mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    && mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                    .map(target -> target == owner).orElse(false);
            if (mob.getTarget() == owner || brainTargetsOwner) {
                mob.setTarget(this);
                if (brainTargetsOwner) mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, this);
                if (mob.getLastHurtByMob() == owner) mob.setLastHurtByMob(null);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isBaby()) {
            ItemStack baby = new ItemStack(OasisItems.CAERULEUS_BABY.get());
            CaeruleusItem.storeEntity(baby, this);
            spawnAtLocation(baby);
            discard();
            return;
        }
        if (!level().isClientSide && distractionTicks > 0) {
            --distractionTicks;
            if (tickCount % 5 == 0) redirectThreats();
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DistractionTicks", distractionTicks);
        tag.putInt("Variant", getVariant().getId());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        distractionTicks = tag.getInt("DistractionTicks");
        setVariant(Variant.byId(tag.getInt("Variant")));
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, state -> state.setAndContinue(
                RawAnimation.begin().thenLoop(state.isMoving() ? "animation.walk" : "animation.idle"))));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    public enum Variant implements StringRepresentable, SpawnVariant {
        ORIGINAL(0, "original"),
        BLACK_FACE(1, "black_face");

        private static final IntFunction<Variant> BY_ID =
                ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        private final int id;
        private final String name;

        Variant(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        @Override public String getSerializedName() { return name; }
        @Override public boolean isCommon() { return true; }
        public static Variant byId(int id) { return BY_ID.apply(id); }
    }
}
