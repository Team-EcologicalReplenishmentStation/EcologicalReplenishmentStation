package cn.aurorian.ers.entity;

import cn.aurorian.ers.api.hitbox.GeckoHitboxProfile;
import cn.aurorian.ers.api.hitbox.GeckoHitboxRig;
import cn.aurorian.ers.api.hitbox.SubHitboxManager;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import cn.aurorian.ers.client.animator.CircularBuffer;
import cn.aurorian.ers.entity.ai.ErsSleepController;
import cn.aurorian.ers.entity.ai.ErsSleepController.Phase;
import cn.aurorian.ers.entity.ai.ErsSleepController.Schedule;
import cn.aurorian.ers.mixin.geckolib.AnimationControllerAccessor;
import java.util.Objects;
import java.util.Map;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.data.EntityModelData;

/** Adult ERS mounts with animated hitboxes. Profiles must include a region named torso. */
public abstract class ErsGeckoHitboxVehicle<T extends ErsTamableVehicle<?>> extends ErsTamableVehicle<T>
        implements SubHitboxProvider {
    private static final EntityDataAccessor<Boolean> USE_PART_HITBOXES =
            SynchedEntityData.defineId(ErsGeckoHitboxVehicle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> SLEEP_PHASE =
            SynchedEntityData.defineId(ErsGeckoHitboxVehicle.class, EntityDataSerializers.BYTE);
    private final ErsSleepController sleep = new ErsSleepController();

    private final GeckoHitboxProfile hitboxProfile;
    private final ModelOrientation modelOrientation;
    private final SubHitboxManager subHitboxes;
    private final CircularBuffer heightHistory = new CircularBuffer(8);
    private AnimationController<?> movementController;
    private RawAnimation movementAnimation;
    private boolean heightInitialized;
    private double movementTicks;
    private int previousMoveTurn;
    private int moveTurn;
    private TriggeredClip attackClip;
    private TriggeredClip extraClip;

    protected ErsGeckoHitboxVehicle(EntityType<? extends TamableAnimal> type, Level level,
            GeckoHitboxProfile hitboxProfile) {
        this(type, level, hitboxProfile, new ModelOrientation(0, 0, 0, 10, 0, 0));
    }

    protected ErsGeckoHitboxVehicle(EntityType<? extends TamableAnimal> type, Level level,
            GeckoHitboxProfile hitboxProfile, ModelOrientation modelOrientation) {
        super(type, level);
        this.hitboxProfile = hitboxProfile;
        this.modelOrientation = modelOrientation;
        this.subHitboxes = hitboxProfile.createManager(this, 2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(USE_PART_HITBOXES, false);
        builder.define(SLEEP_PHASE, (byte) Phase.AWAKE.ordinal());
    }

    @Override
    public final SubHitboxManager getSubHitboxes() {
        return subHitboxes;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !usesOnlySubHitboxesForAttacks();
    }

    @Override
    public final boolean usesOnlySubHitboxesForAttacks() {
        return entityData.get(USE_PART_HITBOXES);
    }

    @Override
    public final void updateSubHitboxes(SubHitboxManager hitboxes) {
        GeckoHitboxRig rig = isMature() ? hitboxProfile.rig(isElite()) : null;
        GeckoHitboxRig.Pose pose = rig == null ? null : sampleHitboxPose(rig);
        hitboxProfile.apply(hitboxes, pose, pose != null && isArmored());
        entityData.set(USE_PART_HITBOXES, hitboxes.get("torso").enabled());
    }

    public final ModelPose modelPose(float partialTick) {
        int turn = turnDirection();
        float pitch = Mth.clamp(heightHistory.get(partialTick, 5, 0) * modelOrientation.pitchScale(), -90F, 90F);
        return new ModelPose(turn * (isMature() ? modelOrientation.adultTurn() : modelOrientation.babyTurn()),
                turn * modelOrientation.waterTurn(), isVehicle() ? Mth.lerp(partialTick, previousMoveTurn, moveTurn) : 0,
                pitch, modelOrientation.pitchPivotY(), modelOrientation.pitchPivotZ());
    }

    private Map<String, AnimationController<GeoAnimatable>> animationControllers() {
        return getAnimatableInstanceCache().getManagerForId(getId()).getAnimationControllers();
    }

    @Override
    public void tick() {
        if (!level().isClientSide) tickSleep();
        super.tick();
        if (level().isClientSide) tickModelPoseInputs();
        else if (isRestingForSleep() && (isInWaterOrBubble() || isInLava() || !onGround())) interruptSleep();
    }

    protected abstract Schedule sleepSchedule();

    @Override
    public final boolean mightBeSleeping() {
        return entityData.get(SLEEP_PHASE) == Phase.SLEEPING.ordinal();
    }

    @Override
    public final boolean isRestingForSleep() {
        return entityData.get(SLEEP_PHASE) != Phase.AWAKE.ordinal();
    }

    private void tickSleep() {
        if (tickCount == 0 || (tickCount + getId()) % 20 == 0) {
            sleep.updateSchedule(sleepSchedule().matches(updateSkyBrightness()));
        }
        boolean eligible = isAlive() && !isNoAi() && getCommand() == 0 && !isVehicle() && !isPassenger()
                && onGround() && !isInWaterOrBubble() && !isInLava() && !isBloody();
        sleep.tick(tickCount, eligible && getAttackState().isEmpty(), isMoving(),
                getTarget() != null || isRetreatingFromHighGround() || isCombatAction(), alertDuration());
        if (sleep.phase().ordinal() == entityData.get(SLEEP_PHASE)) return;
        if (sleep.phase() == Phase.DROWSY) {
            getNavigation().stop();
            setSprinting(false);
            setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
            stopExtraAnimation();
        }
        entityData.set(SLEEP_PHASE, (byte) sleep.phase().ordinal());
    }

    protected boolean isCombatAction() {
        return !getAttackState().isEmpty();
    }

    private int alertDuration() {
        // Spread the recovery of a group without consuming random numbers each tick.
        return 600 + Math.floorMod(getId() * 137, 601);
    }

    public final void alertToDanger() {
        if (level().isClientSide) return;
        sleep.alert(tickCount, alertDuration());
        if (isRestingForSleep()) entityData.set(SLEEP_PHASE, (byte) Phase.AWAKE.ordinal());
    }

    private void interruptSleep() {
        if (level().isClientSide || !isRestingForSleep()) return;
        sleep.interrupt();
        entityData.set(SLEEP_PHASE, (byte) Phase.AWAKE.ordinal());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt) alertToDanger();
        return hurt;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target);
        if (getTarget() != null) interruptSleep();
    }

    @Override
    public void setAttackState(MobAttack attack) {
        super.setAttackState(attack);
        if (!attack.isEmpty()) interruptSleep();
    }

    @Override
    public void setCommand(int command) {
        if (command != getCommand()) interruptSleep();
        super.setCommand(command);
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        interruptSleep();
    }

    private void tickModelPoseInputs() {
        if (!heightInitialized) {
            heightHistory.fill((float) getY());
            heightInitialized = true;
        }
        heightHistory.update((float) getY());
        previousMoveTurn = moveTurn;
        moveTurn += Integer.compare(turnDirection() * 30, moveTurn);
    }

    @Override
    public final void tickSubHitboxState() {
        if (!isMature()) return;
        tickModelPoseInputs();
        Map<String, AnimationController<GeoAnimatable>> controllers = animationControllers();
        AnimationController<GeoAnimatable> controller = controllers.get("main");
        RawAnimation selected = controller == null ? null : selectAnimation(controller);
        if (selected == null) {
            for (AnimationController<GeoAnimatable> candidate : controllers.values()) {
                if (candidate == controller) continue;
                selected = selectAnimation(candidate);
                if (selected != null) {
                    controller = candidate;
                    break;
                }
            }
        }
        if (selected == null) controller = null;
        movementTicks = controller != null && controller == movementController && selected.equals(movementAnimation)
                ? movementTicks + controller.getAnimationSpeed() : 0;
        movementController = controller;
        movementAnimation = selected;
        long now = level().getGameTime();
        if (attackClip != null) attackClip.tick(now);
        if (extraClip != null) extraClip.tick(now);
    }

    private RawAnimation selectAnimation(AnimationController<GeoAnimatable> controller) {
        ServerAnimationState state = new ServerAnimationState(this, controller == movementController ? movementAnimation : null);
        state.withController(controller);
        state.setData(DataTickets.ENTITY, this);
        state.setData(DataTickets.TICK, (double) tickCount);
        state.setData(DataTickets.ENTITY_MODEL_DATA, new EntityModelData(isPassenger(), isBaby(),
                Mth.wrapDegrees(yBodyRot - yHeadRot), -getXRot()));
        return controller.getStateHandler().handle(state) == PlayState.CONTINUE ? state.selected : null;
    }

    private static AnimationControllerAccessor controllerData(AnimationController<?> controller) {
        return (AnimationControllerAccessor) controller;
    }

    @Override
    public final void triggerAnim(@Nullable String controllerName, String name) {
        super.triggerAnim(controllerName, name);
        if (level().isClientSide || !isMature() || name == null) return;
        Map<String, AnimationController<GeoAnimatable>> controllers = animationControllers();
        if (controllerName != null) {
            AnimationController<?> controller = controllers.get(controllerName);
            if (controller != null) recordTrigger(controller, name);
            return;
        }
        for (AnimationController<?> controller : controllers.values()) {
            if (recordTrigger(controller, name)) return;
        }
    }

    private boolean recordTrigger(AnimationController<?> controller, String trigger) {
        RawAnimation animation = controllerData(controller).ers$getTriggerableAnimations().get(trigger);
        if (animation == null || animation.getAnimationStages().isEmpty()) return false;
        TriggeredClip clip = new TriggeredClip(trigger, animation, controller, level().getGameTime());
        if (controller.getName().equals("extra")) {
            extraClip = clip;
        } else {
            attackClip = clip;
        }
        return true;
    }

    @Override
    public final void stopTriggeredAnim(@Nullable String controller, @Nullable String name) {
        super.stopTriggeredAnim(controller, name);
        if (level().isClientSide) return;
        if (matches(attackClip, controller, name)) {
            attackClip = null;
        } else if (matches(extraClip, controller, name)) {
            extraClip = null;
        }
    }

    protected final void stopExtraAnimation() {
        if (level().isClientSide) {
            stopTriggeredAnim("extra", null);
        } else if (extraClip != null) {
            stopTriggeredAnim("extra", extraClip.trigger);
        }
    }

    private static boolean matches(@Nullable TriggeredClip clip, @Nullable String controller, @Nullable String trigger) {
        return clip != null && (controller == null || clip.controller.getName().equals(controller))
                && (trigger == null || clip.trigger.equals(trigger));
    }

    private int turnDirection() {
        return getRotDirection().isLeft() ? 1 : getRotDirection().isRight() ? -1 : 0;
    }

    private GeckoHitboxRig.Pose sampleHitboxPose(GeckoHitboxRig rig) {
        if (attackClip != null && attackClip.finished(rig)) attackClip = null;
        if (extraClip != null && extraClip.finished(rig)) extraClip = null;
        TriggeredClip clip = attackClip == null ? extraClip : attackClip;
        double transition = clip == null ? 0 : controllerData(clip.controller).ers$getTransitionLength();
        double movementTransition = movementController == null ? 0 : controllerData(movementController).ers$getTransitionLength();
        double elapsed = clip == null ? 0 : clip.elapsed;
        ModelPose transform = modelPose(1F);
        return rig.sample(firstClip(movementAnimation), Math.max(0, movementTicks - movementTransition),
                clip == null ? null : firstClip(clip.animation), elapsed - transition,
                transition == 0 ? 1F : (float) Math.min(1, elapsed / transition),
                transform.turn(), transform.waterTurn(), transform.moveTurn(), getRenderSize() * getScale(),
                yBodyRot, transform.pitch(), transform.pitchPivotY(), transform.pitchPivotZ());
    }

    @Nullable
    private static String firstClip(@Nullable RawAnimation animation) {
        return animation == null || animation.getAnimationStages().isEmpty()
                ? null : animation.getAnimationStages().getFirst().animationName();
    }

    private static final class ServerAnimationState extends AnimationState<GeoAnimatable> {
        private RawAnimation selected;

        private ServerAnimationState(ErsGeckoHitboxVehicle<?> entity, @Nullable RawAnimation previous) {
            super(entity, entity.walkAnimation.position(), entity.walkAnimation.speed(), 0, entity.isMoving());
            selected = previous;
        }

        @Override
        public void setAnimation(RawAnimation animation) {
            selected = animation;
        }

        @Override
        public PlayState setAndContinue(RawAnimation animation) {
            setAnimation(animation);
            return PlayState.CONTINUE;
        }

        @Override
        public boolean isCurrentAnimation(RawAnimation animation) {
            return Objects.equals(selected, animation);
        }
    }

    /** Model-facing tuning shared by rendering and server collision sampling. */
    public record ModelOrientation(float adultTurn, float babyTurn, float waterTurn, float pitchScale,
            float pitchPivotY, float pitchPivotZ) {}

    public record ModelPose(float turn, float waterTurn, float moveTurn, float pitch,
            float pitchPivotY, float pitchPivotZ) {}

    private static final class TriggeredClip {
        private final String trigger;
        private final RawAnimation animation;
        private final AnimationController<?> controller;
        private final long startTick;
        private double elapsed;

        private TriggeredClip(String trigger, RawAnimation animation, AnimationController<?> controller, long startTick) {
            this.trigger = trigger;
            this.animation = animation;
            this.controller = controller;
            this.startTick = startTick;
        }

        private void tick(long now) {
            if (now > startTick) elapsed += controller.getAnimationSpeed();
        }

        private boolean finished(GeckoHitboxRig rig) {
            return elapsed >= rig.duration(firstClip(animation)) + controllerData(controller).ers$getTransitionLength();
        }
    }
}
