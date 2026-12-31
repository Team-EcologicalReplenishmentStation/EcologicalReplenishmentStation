package cn.aurorian.ers.entity;

import cn.aurorian.ers.entity.ai.navigation.ErsFlyableFlightController;
import cn.aurorian.ers.entity.ai.navigation.ErsFlyableFlightMoveControl;
import cn.aurorian.ers.entity.ai.navigation.ErsFlyableFlyingPathNavigation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 可飞行坐骑基类。
 *
 * <p>飞行方向由玩家视角决定，速度基于实体属性。
 * 支持俯冲、上升、滑翔、悬停（Dive Key）等飞行机制。
 * 同时支持无骑乘时的 AI 自主飞行。
 */
public abstract class ErsFlyableVehicle<T extends ErsFlyableVehicle<T>> extends ErsTamableVehicle<T> {
    private static final EntityDataAccessor<Integer> FLIGHT_VERTICAL_INPUT =
            SynchedEntityData.defineId(ErsFlyableVehicle.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> IS_FLYING =
            SynchedEntityData.defineId(ErsFlyableVehicle.class, EntityDataSerializers.BOOLEAN);

    protected static final EntityDataAccessor<Boolean> AI_FLYING =
            SynchedEntityData.defineId(ErsFlyableVehicle.class, EntityDataSerializers.BOOLEAN);

    // 用于跟踪转向状态
    protected float currentRoll = 0;
    protected float targetRoll = 0;

    protected float glideForwardSpeed;
    private int forwardFlightDownwardRampTick;

    // 防止刚起飞时被 travel() 的落地检测逻辑重置
    protected int takeoffGraceTicks = 0;
    private int aiTakeoffDelayTicks;

    protected final PathNavigation airNavigation;
    protected final MoveControl airMoveControl;
    protected final ErsFlyableFlightController<T> aiFlightController;
    protected boolean usingAiAirNavigation;
    protected boolean aiLanding;

    // 阻止父类 travel 在特殊流程中自动起飞
    protected boolean blockParentAutoFlightStart;

    protected ErsFlyableVehicle(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        @SuppressWarnings("unchecked")
        T self = (T) this;
        this.aiFlightController = new ErsFlyableFlightController<>(self);
        this.airNavigation = new ErsFlyableFlyingPathNavigation(this, pLevel, this.aiFlightController);
        this.airMoveControl = new ErsFlyableFlightMoveControl(this, this.aiFlightController);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FLIGHT_VERTICAL_INPUT, 0);
        builder.define(IS_FLYING, false);
        builder.define(AI_FLYING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.takeoffGraceTicks > 0) {
            this.takeoffGraceTicks--;
        }
        if (!this.level().isClientSide) {
            tickAiTakeoff();
            tickAiFlightNavigation();
        }
    }

    public void onFlightKeyUpdate(int verticalInput) {
        if (!level().isClientSide) {
            setFlightVerticalInput(verticalInput);
            if (verticalInput > 0) {
                setFlying(true);
            }
        }
    }

    public int getFlightVerticalInput() {
        return entityData.get(FLIGHT_VERTICAL_INPUT);
    }

    public void setFlightVerticalInput(int verticalInput) {
        entityData.set(FLIGHT_VERTICAL_INPUT, Mth.clamp(verticalInput, -1, 1));
    }

    public boolean isFlying() {
        return entityData.get(IS_FLYING);
    }

    public void setFlying(boolean flying) {
        entityData.set(IS_FLYING, flying);
        if (!flying && this.usingAiAirNavigation) {
            switchToGroundNavigation();
        }
    }

    @Override
    protected void removePassenger(@NotNull Entity passenger) {
        super.removePassenger(passenger);
        this.setFlightVerticalInput(0);
        this.setFlying(false);
        this.glideForwardSpeed = 0;
        this.aiLanding = false;
        this.entityData.set(AI_FLYING, false);
    }

    @Override
    protected boolean canRecoverRiddenStepSupport() {
        return !isFlying() && !isAiFlying() && super.canRecoverRiddenStepSupport();
    }

    @Override
    public void travel(@NotNull Vec3 travelVector) {
        // 在水中时禁用飞行，走正常物理
        if (this.isInWaterOrBubble() || this.isInLava()) {
            if (this.isFlying()) {
                this.setFlying(false);
                this.setNoGravity(false);
                this.glideForwardSpeed = 0;
                this.aiLanding = false;
                this.entityData.set(AI_FLYING, false);
            }
            super.travel(travelVector);
            return;
        }

        // 服务端同步：客户端起飞后实体位置同步过来，服务端自动进入飞行模式
        if (canAutoEnterFlightWhileRiding()
                && !level().isClientSide
                && !this.onGround()
                && !this.isFlying()
                && !this.blockParentAutoFlightStart
                && this.getDeltaMovement().y > 0) {
            this.setFlying(true);
            this.setNoGravity(true);
        }

        if (this.getControllingPassenger() instanceof Player rider) {
            boolean isMovingForward = rider.zza > 0;

            // 不在地面 + 前进 → 保持飞行模式（蓄力起飞子类禁用此逻辑）
            if (canAutoEnterFlightWhileRiding() && isMovingForward && !this.onGround() && !this.isFlying()) {
                this.setFlying(true);
            }

            // 飞行模式
            if (this.isFlying() && !this.onGround()) {
                tickFlightSpeed(rider);
                applyFlightPhysics(rider);
                return;
            }
        }

        // AI 自主飞行物理由控制器驱动
        if (this.usingAiAirNavigation
                && (this.isFlying() || this.aiLanding)
                && (!this.onGround() || this.takeoffGraceTicks > 0)) {
            this.setNoGravity(true);
            this.fallDistance = 0.0F;
            return;
        }

        if (this.usingAiAirNavigation && this.onGround() && this.takeoffGraceTicks <= 0) {
            finishAiLanding();
        }

        // 落地时重置飞行状态（刚起飞的几 tick 内不重置）
        if (this.isFlying() && this.onGround() && this.takeoffGraceTicks <= 0) {
            this.setFlying(false);
            this.setNoGravity(false);
            this.setDeltaMovement(Vec3.ZERO);
            this.glideForwardSpeed = 0;
            this.aiLanding = false;
            this.entityData.set(AI_FLYING, false);
        }

        // 非飞行状态：恢复正常物理
        if (this.isNoGravity() && !isInWaterOrBubble() && !isInLava()) {
            this.setNoGravity(false);
            this.setFlying(false);
            this.glideForwardSpeed = 0;
        }

        super.travel(travelVector);
    }

    /**
     * 应用飞行物理计算：垂直/水平速度、惯性、旋转。
     */
    protected void applyFlightPhysics(Player rider) {
        this.setNoGravity(true);
        this.fallDistance = 0;

        if (this.isDiving() && diveKeyCausesHover()) {
            // 悬停：平滑衰减到停止
            Vec3 current = this.getDeltaMovement();
            Vec3 stopped = current.multiply(0.95, 0, 0.95);
            this.setDeltaMovement(stopped);
            this.move(MoverType.SELF, stopped);
            applyFlightRotation(rider);
            return;
        }

        float speed = this.rideSpeed;
        boolean isMovingBackward = rider.zza < 0;
        float pitch = rider.getXRot();

        // 计算垂直速度
        double yDir = calculateVerticalSpeed(rider, speed, pitch, isMovingBackward)
                * getRiddenFlightVerticalSpeedMultiplier();

        // 水平方向：使用实体自身朝向（而非玩家朝向）和 rideSpeed
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double xDir = -Mth.sin(yawRad) * speed;
        double zDir = Mth.cos(yawRad) * speed;

        Vec3 targetVelocity = new Vec3(xDir, yDir, zDir);

        // 应用惯性和阻力平滑过渡
        Vec3 currentVelocity = this.getDeltaMovement();
        float inertiaFactor = getInertiaFactor();
        Vec3 newVelocity = currentVelocity
                .multiply(inertiaFactor, 1.0, inertiaFactor)
                .add(targetVelocity.multiply(1.0 - inertiaFactor, 1.0 - inertiaFactor, 1.0 - inertiaFactor));

        double verticalDrag = this.isDiving() ? 0.5D : getVerticalDrag();
        double verticalVelocity = newVelocity.y * verticalDrag;
        // Scale the change per tick while preserving the original equilibrium speed.
        verticalVelocity = Mth.lerp(getFlightVerticalAccelerationMultiplier(), currentVelocity.y, verticalVelocity);
        newVelocity = new Vec3(newVelocity.x, verticalVelocity, newVelocity.z);

        this.setDeltaMovement(newVelocity);
        this.move(MoverType.SELF, newVelocity);

        // 旋转控制
        applyFlightRotation(rider);
    }

    /**
     * 根据玩家输入和视角计算垂直速度。
     */
    protected double calculateVerticalSpeed(Player rider, float speed, float pitch, boolean isMovingBackward) {
        if (this.isDiving()) {
            resetForwardFlightDownwardRamp();
            if (diveKeyCausesHover()) {
                // 按下 Dive Key：悬停，保持当前高度
                return getHoverVerticalSpeed(speed);
            }
            return getDiveKeyVerticalSpeed(speed);
        } else if (isMovingBackward) {
            resetForwardFlightDownwardRamp();
            // 后退：只减速，不下降
            return getBackwardVerticalSpeed(speed);
        } else if (rider.zza > 0 && this.getStamina() > 0) {
            // 有前进输入时：看向哪里飞向哪里
            // 俯冲区间：龙自身身体朝向（getXRot）达到阈值才触发，避免身体还未朝下就进入俯冲
            if (this.getXRot() >= getBodyDiveAngleThreshold()) {
                return getDiveVerticalSpeed(speed, pitch) * updateForwardFlightDownwardRamp();
            }
            // 抬头（负pitch）上升，低头（正pitch）下降，平视保持水平
            float pitchRad = pitch * ((float) Math.PI / 180F);
            double vertical = -Mth.sin(pitchRad) * speed * 0.0875f;
            if (vertical < 0) {
                return vertical * getForwardFlightDownwardMultiplier() * updateForwardFlightDownwardRamp();
            }
            resetForwardFlightDownwardRamp();
            return vertical * getForwardFlightUpwardMultiplier();
        } else {
            resetForwardFlightDownwardRamp();
            // 无输入：滑翔，固定缓慢下降，不随视角变化
            return getGlideVerticalSpeed(speed);
        }
    }

    private double updateForwardFlightDownwardRamp() {
        int rampTicks = getForwardFlightDownwardRampTicks();
        if (rampTicks <= 0) {
            return 1.0D;
        }
        this.forwardFlightDownwardRampTick = Math.min(this.forwardFlightDownwardRampTick + 1, rampTicks);
        return (double) this.forwardFlightDownwardRampTick / rampTicks;
    }

    private void resetForwardFlightDownwardRamp() {
        this.forwardFlightDownwardRampTick = 0;
    }

    /**
     * 应用飞行旋转控制：Yaw、Pitch、Roll。
     */
    protected void applyFlightRotation(Player rider) {
        float targetYaw = rider.getYRot();
        float turnSpeed = getFlightTurnSpeed();
        float oldYaw = this.getYRot();
        float smoothedYaw = Mth.rotateIfNecessary(targetYaw, oldYaw, turnSpeed);
        this.setYRot(smoothedYaw);
        this.yBodyRot = smoothedYaw;
        this.yHeadRot = smoothedYaw;
        this.setXRot(Mth.clamp(rider.getXRot() * 0.6f, -45f, 45f));

        // Roll
        float yawDiff = Mth.degreesDifference(smoothedYaw, oldYaw);
        this.targetRoll = -yawDiff * getFlightRollFactor();
        this.currentRoll = Mth.lerp(0.1f, this.currentRoll, this.targetRoll);
        this.yHeadRot = Mth.rotateIfNecessary(smoothedYaw + this.currentRoll, smoothedYaw, 30f);
    }

    /**
     * 通用起飞方法。子类调用并传入跳跃力度。
     */
    protected void executeTakeoff(double jumpPower) {
        this.setFlying(true);
        this.setNoGravity(true);
        this.setOnGround(false);
        this.fallDistance = 0;
        Vec3 current = this.getDeltaMovement();
        this.setDeltaMovement(current.x, jumpPower, current.z);
        this.hasImpulse = true;
        this.takeoffGraceTicks = 5;
    }

    /**
     * 飞行状态下的速度控制。由子类 tickRidden() 在飞行时调用。
     */
    protected void tickFlightSpeed(Player driver) {
        float baseSpeed = (float) this.getAttribute(Attributes.MOVEMENT_SPEED).getValue();
        boolean isMovingForward = driver.zza > 0 && this.getStamina() > 0;
        boolean isMovingBackward = driver.zza < 0;
        float pitch = driver.getXRot();
        float approachRate = 0.08f;

        // 悬停（Dive Key）：屏蔽所有俯冲逻辑，rideSpeed 平滑归零
        if (this.isDiving()) {
            float targetSpeed =
                    diveKeyCausesHover() ? 0 : baseSpeed * getCruiseSpeedMultiplier() * getBackwardSpeedMultiplier();
            this.rideSpeed = Mth.approach(this.rideSpeed, targetSpeed, approachRate * 2);
            return;
        }

        boolean isDivingPitch = pitch > getDiveAngleThreshold();

        // 飞行体力：有向前输入时消耗，滑翔（无输入）时不消耗
        if (isMovingForward && !level().isClientSide && getFlightStaminaCost() > 0) {
            this.setStamina(this.getStamina() - getFlightStaminaCost());
        }

        if (isMovingForward) {
            if (isDivingPitch) {
                // 俯冲：大幅加速，水平速度增加
                float pitchRad = pitch * ((float) Math.PI / 180F);
                float diveBonus = Mth.sin(pitchRad) * baseSpeed * getCruiseSpeedMultiplier() * getDiveForwardBonus();
                float targetSpeed = baseSpeed * getCruiseSpeedMultiplier() + diveBonus;
                this.rideSpeed =
                        Mth.approach(this.rideSpeed, targetSpeed, approachRate * getDiveApproachRateMultiplier());
            } else {
                float targetSpeed = this.isSprinting()
                        ? baseSpeed * getSprintSpeedMultiplier()
                        : baseSpeed * getCruiseSpeedMultiplier();
                this.rideSpeed = Mth.approach(this.rideSpeed, targetSpeed, approachRate);
            }
        } else if (isMovingBackward) {
            float targetSpeed = baseSpeed * getCruiseSpeedMultiplier() * getBackwardSpeedMultiplier();
            this.rideSpeed = Mth.approach(this.rideSpeed, targetSpeed, approachRate);
        } else {
            // 无输入：滑翔，缓慢减速
            float glideSpeed = baseSpeed * getCruiseSpeedMultiplier() * getGlideSpeedMultiplier();
            this.rideSpeed = Mth.approach(this.rideSpeed, glideSpeed, approachRate * getGlideApproachRateMultiplier());
        }
    }

    // ========== 可调参数（子类覆写）==========

    /** 俯冲角度阈值（度），朝下超过此值才算俯冲。基于玩家视角。 */
    protected float getDiveAngleThreshold() {
        return 45f;
    }

    /**
     * 俯冲触发阈值（度），基于龙自身身体朝向（getXRot）。
     * 只有龙身体 pitch 达到此值才触发俯冲物理和动画。
     */
    protected float getBodyDiveAngleThreshold() {
        return 45f;
    }

    /** 爬升角度阈值（度），抬头超过此值（更负）才算爬升。 */
    protected float getClimbAngleThreshold() {
        return -45f;
    }

    /** 悬停时的垂直速度（按下 Dive Key）。 */
    protected double getHoverVerticalSpeed(float speed) {
        return 0;
    }

    protected boolean diveKeyCausesHover() {
        return true;
    }

    /** 按下 Dive Key 时的垂直速度。 */
    protected double getDiveKeyVerticalSpeed(float speed) {
        return getBackwardVerticalSpeed(speed);
    }

    /** 俯冲时的垂直速度。 */
    protected double getDiveVerticalSpeed(float speed, float pitch) {
        float diveFactor = (pitch - getDiveAngleThreshold()) / (90f - getDiveAngleThreshold());
        return -speed * (0.04f + 0.12f * diveFactor);
    }

    /** 爬升时的垂直速度。 */
    protected double getClimbVerticalSpeed(float speed, float pitch) {
        float climbFactor = (-pitch - Math.abs(getClimbAngleThreshold())) / (90f - Math.abs(getClimbAngleThreshold()));
        return speed * (0.06f + 0.1f * climbFactor);
    }

    /** 后退时的垂直速度。 */
    protected double getBackwardVerticalSpeed(float speed) {
        return 0;
    }

    /** 滑翔时的垂直速度。 */
    protected double getGlideVerticalSpeed(float speed) {
        return -speed * 0.005f;
    }

    /** 前进飞行时抬头产生的垂直速度倍率。 */
    protected float getForwardFlightUpwardMultiplier() {
        return 1.0f;
    }

    /** 前进飞行时低头产生的垂直速度倍率。 */
    protected float getForwardFlightDownwardMultiplier() {
        return 1.0f;
    }

    /** 向前低头飞行达到完整向下速度所需的 tick 数。 */
    protected int getForwardFlightDownwardRampTicks() {
        return 100;
    }

    /** 俯冲时额外向前速度倍率。 */
    protected float getDiveForwardBonus() {
        return 1.2f;
    }

    /** 俯冲时速度逼近倍率。 */
    protected float getDiveApproachRateMultiplier() {
        return 0.8f;
    }

    /** 后退时速度倍率（相对于巡航速度）。 */
    protected float getBackwardSpeedMultiplier() {
        return 0.3f;
    }

    /** 滑翔时速度倍率（相对于巡航速度）。 */
    protected float getGlideSpeedMultiplier() {
        return 1.1f;
    }

    /** 滑翔时速度逼近倍率。 */
    protected float getGlideApproachRateMultiplier() {
        return 0.3f;
    }

    /** 飞行体力消耗（每 tick，有向前输入时）。0 表示不消耗。 */
    protected float getFlightStaminaCost() {
        return 0.05F;
    }

    /** 飞行转向速度（度/tick），越小转向越平滑。 */
    protected float getFlightTurnSpeed() {
        return 1.5f;
    }

    /** 飞行转向时的身体倾斜系数。 */
    protected float getFlightRollFactor() {
        return 1.5f;
    }

    /** 垂直方向空气阻力（0-1，越小阻力越大）。 */
    protected double getVerticalDrag() {
        return 0.98D;
    }

    /** 骑乘飞行的垂直速度倍率，不影响水平速度。 */
    protected double getRiddenFlightVerticalSpeedMultiplier() {
        return 1.0D;
    }

    public double getFlightVerticalAccelerationMultiplier() {
        return 1.0D;
    }

    /** 疾跑时的速度倍率。 */
    protected float getSprintSpeedMultiplier() {
        return 5.0f;
    }

    /** 正常飞行时的速度倍率。 */
    protected float getCruiseSpeedMultiplier() {
        return 3.0f;
    }

    /** 惯性因子（0-1），越小加速越慢但停止也越慢。 */
    protected float getInertiaFactor() {
        return 0.2f;
    }

    /**
     * 是否允许在骑乘时自动进入飞行模式（离地+前进 或 服务端同步）。
     * 使用蓄力起飞机制的子类应覆写返回 false，避免下坡等情况误触发飞行。
     */
    protected boolean canAutoEnterFlightWhileRiding() {
        return true;
    }

    // ========== AI 自主飞行 ==========

    protected void tickAiFlightNavigation() {
        if (this.isVehicle() || this.isInWaterOrBubble() || this.isInLava()) {
            if (this.usingAiAirNavigation) {
                switchToGroundNavigation();
            }
            this.aiLanding = false;
            this.entityData.set(AI_FLYING, false);
            return;
        }

        if (this.usingAiAirNavigation
                && (this.isFlying() || this.aiLanding)
                && (!this.onGround() || this.takeoffGraceTicks > 0)) {
            this.setNoGravity(true);
            this.fallDistance = 0.0F;
            this.aiFlightController.serverTick();
            return;
        }

        if (this.usingAiAirNavigation && this.onGround() && this.takeoffGraceTicks <= 0) {
            finishAiLanding();
        }
    }

    protected void switchToAirNavigation() {
        if (this.usingAiAirNavigation) {
            return;
        }
        this.navigation.stop();
        this.navigation = this.airNavigation;
        this.moveControl = this.airMoveControl;
        this.usingAiAirNavigation = true;
    }

    protected void switchToGroundNavigation() {
        if (!this.usingAiAirNavigation) {
            return;
        }
        this.airNavigation.stop();
        switchNavigator(!this.isInWater());
    }

    /** 子类必须实现：在地面/水面导航之间切换。 */
    protected abstract void switchNavigator(boolean onLand);

    public void beginAiTakeoff() {
        if (this.level().isClientSide
                || this.isVehicle()
                || this.isPassenger()
                || this.isAiTakingOff()
                || this.isFlying()
                || this.isInWaterOrBubble()
                || this.isInLava()) {
            return;
        }
        this.aiTakeoffDelayTicks = getAiTakeoffDelayTicks();
        if (this.isAiTakingOff()) {
            this.navigation.stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            return;
        }
        executeAiTakeoff();
    }

    protected int getAiTakeoffDelayTicks() {
        return 0;
    }

    public boolean isAiTakingOff() {
        return this.aiTakeoffDelayTicks > 0;
    }

    public void cancelAiTakeoff() {
        this.aiTakeoffDelayTicks = 0;
    }

    private void tickAiTakeoff() {
        if (!this.isAiTakingOff()) {
            return;
        }
        if (!this.isAlive()
                || this.isVehicle()
                || this.isPassenger()
                || this.isFlying()
                || !this.onGround()
                || this.isInWaterOrBubble()
                || this.isInLava()) {
            cancelAiTakeoff();
            return;
        }
        this.navigation.stop();
        // Preserve gravity so ground contact remains valid throughout the wind-up.
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (--this.aiTakeoffDelayTicks == 0) {
            executeAiTakeoff();
        }
    }

    private void executeAiTakeoff() {
        this.aiLanding = false;
        this.entityData.set(AI_FLYING, true);
        this.setFlying(true);
        this.setNoGravity(true);
        switchToAirNavigation();
        Vec3 current = this.getDeltaMovement();
        Vec3 takeoffVelocity = new Vec3(current.x, Math.max(current.y, 0.65D), current.z);
        this.setDeltaMovement(takeoffVelocity);
        this.move(MoverType.SELF, takeoffVelocity);
        this.setOnGround(false);
        this.fallDistance = 0.0F;
        this.hasImpulse = true;
        this.takeoffGraceTicks = 8;
    }

    public void beginAiFlight() {
        if (this.level().isClientSide || this.isVehicle() || this.isInWaterOrBubble() || this.isInLava()) {
            return;
        }
        this.aiLanding = false;
        this.entityData.set(AI_FLYING, true);
        this.setFlying(true);
        this.setNoGravity(true);
        switchToAirNavigation();
        this.fallDistance = 0.0F;
    }

    public void beginAiLanding() {
        if (this.level().isClientSide || this.isVehicle()) {
            return;
        }
        this.aiLanding = true;
        this.entityData.set(AI_FLYING, true);
        this.setFlying(true);
        this.setNoGravity(true);
        switchToAirNavigation();
    }

    public boolean isAiLanding() {
        return this.aiLanding;
    }

    public boolean isAiFlying() {
        return this.entityData.get(AI_FLYING);
    }

    public void finishAiLanding() {
        this.aiLanding = false;
        this.entityData.set(AI_FLYING, false);
        this.setFlying(false);
        this.setNoGravity(false);
        this.setFlightVerticalInput(0);
        this.setDeltaMovement(Vec3.ZERO);
        switchToGroundNavigation();
    }

    public boolean isAiFlightControllerStuck() {
        return this.usingAiAirNavigation && this.aiFlightController.isStuck();
    }

    public double getAiFlightSpeed() {
        return 1.05D;
    }

    public void setAiFlightPitch(float pitch) {
        this.setXRot(pitch);
    }

    public void moveAiFlightTo(@Nullable Vec3 target, double speed) {
        if (target != null && !this.isAiTakingOff()) {
            this.getNavigation().moveTo(target.x, target.y, target.z, speed);
        }
    }

    public @Nullable Vec3 findAiFlightTarget(
            double maxTurnDegrees,
            double minRange,
            double extraRange,
            double maxHeightAboveGround,
            boolean widerSearch) {
        Vec3 vehiclePos = this.position();
        for (int attempt = 0; attempt < 16; attempt++) {
            Vec3 candidate = generateAiFlightCandidate(
                    vehiclePos, attempt, maxTurnDegrees, minRange, extraRange, maxHeightAboveGround, widerSearch);
            if (isValidAiFlightTarget(candidate)) {
                return candidate;
            }
        }
        return new Vec3(
                vehiclePos.x, findAiSafeFlightHeight(vehiclePos.x, vehiclePos.z, maxHeightAboveGround), vehiclePos.z);
    }

    private @Nullable Vec3 generateAiFlightCandidate(
            Vec3 vehiclePos,
            int attempt,
            double maxTurnDegrees,
            double minRange,
            double extraRange,
            double maxHeightAboveGround,
            boolean widerSearch) {
        boolean stuck = this.horizontalCollision || isAiFlightControllerStuck();
        float maxRot = (float) (stuck || widerSearch ? 360.0D : maxTurnDegrees);
        float range = (float)
                (stuck
                        ? 25.0D + this.getRandom().nextDouble() * 35.0D
                        : minRange + this.getRandom().nextDouble() * extraRange);
        float yRotOffset = stuck && attempt < 8
                ? (float) Math.toRadians(180.0D + this.getRandom().nextDouble() * 120.0D - 60.0D)
                : (float) Math.toRadians(this.getRandom().nextDouble() * maxRot - maxRot * 0.5D);
        float xRotOffset = (float) Math.toRadians((this.getRandom().nextDouble() - 0.5D) * 20.0D);
        Vec3 targetVec = this.getLookAngle().scale(range).yRot(yRotOffset).xRot(xRotOffset);
        Vec3 candidate = vehiclePos.add(targetVec);
        if (!level().hasChunkAt(BlockPos.containing(candidate))) return null;
        return new Vec3(
                candidate.x, findAiSafeFlightHeight(candidate.x, candidate.z, maxHeightAboveGround), candidate.z);
    }

    private double findAiSafeFlightHeight(double x, double z, double maxHeightAboveGround) {
        int ix = Mth.floor(x);
        int iz = Mth.floor(z);
        int groundY = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz);
        double base = 12.0D + this.getRandom().nextDouble() * 18.0D;
        double cap = groundY + maxHeightAboveGround;
        double worldCap = this.level().getMaxBuildHeight() - 10.0D;
        return Math.min(Math.min(groundY + base, cap), worldCap);
    }

    public boolean isValidAiFlightTarget(@Nullable Vec3 target) {
        if (target == null) {
            return false;
        }
        BlockHitResult result = this.level()
                .clip(new ClipContext(
                        this.getEyePosition(), target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (result.getType() == HitResult.Type.MISS) {
            return true;
        }
        double hitDistance = result.getLocation().distanceTo(this.position());
        double targetDistance = target.distanceTo(this.position());
        return hitDistance > targetDistance * 0.95D;
    }

    public @Nullable Vec3 findAiLandingTarget() {
        BlockPos origin = this.blockPosition();
        double currentAltitude = Math.max(
                0.0D,
                this.getY()
                        - this.level()
                                .getHeight(
                                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getBlockX(), this.getBlockZ()));
        double minHorizontalDistance = currentAltitude > 6.0D ? 6.0D : 0.0D;

        for (int radius = 8; radius <= 40; radius += 8) {
            Vec3 landing = findRandomAiLandingTargetAround(origin, radius, minHorizontalDistance, 16);
            if (landing != null) {
                return landing;
            }
        }
        for (int radius = 8; radius <= 40; radius += 8) {
            Vec3 landing = findRandomAiLandingTargetAround(origin, radius, 0.0D, 12);
            if (landing != null) {
                return landing;
            }
        }
        return null;
    }

    private @Nullable Vec3 findRandomAiLandingTargetAround(
            BlockPos origin, int radius, double minHorizontalDistance, int attempts) {
        double minHorizontalDistanceSqr = minHorizontalDistance * minHorizontalDistance;
        for (int attempt = 0; attempt < attempts; attempt++) {
            int dx = this.getRandom().nextInt(radius * 2 + 1) - radius;
            int dz = this.getRandom().nextInt(radius * 2 + 1) - radius;
            if (dx * dx + dz * dz < minHorizontalDistanceSqr) {
                continue;
            }
            Vec3 landing = aiLandingTargetAt(origin.offset(dx, 0, dz), origin.getY());
            if (landing != null) {
                return landing;
            }
        }
        return null;
    }

    private @Nullable Vec3 aiLandingTargetAt(BlockPos column, int originY) {
        if (!this.level().hasChunkAt(column)) {
            return null;
        }
        BlockPos ground = findAiLandingGround(column, originY);
        if (ground == null || !isValidAiLandingSurface(ground)) {
            return null;
        }
        return new Vec3(column.getX() + 0.5D, ground.getY() + 1.0D, column.getZ() + 0.5D);
    }

    private @Nullable BlockPos findAiLandingGround(BlockPos column, int originY) {
        if (!this.level().dimensionType().hasCeiling()) {
            int surfaceY =
                    this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
            return new BlockPos(column.getX(), surfaceY - 1, column.getZ());
        }
        int minY = this.level().getMinBuildHeight();
        int maxY = this.level().getMaxBuildHeight() - 1;
        int startY = Math.min(maxY, Math.max(minY, originY + 8));
        for (int y = startY; y >= minY; y--) {
            BlockPos ground = new BlockPos(column.getX(), y, column.getZ());
            if (isValidAiLandingSurface(ground)) {
                return ground;
            }
        }
        return null;
    }

    public boolean isValidAiLandingSurface(BlockPos ground) {
        if (!this.level().hasChunkAt(ground)) {
            return false;
        }
        BlockState state = this.level().getBlockState(ground);
        if (state.isAir()
                || !state.getFluidState().isEmpty()
                || !state.isFaceSturdy(this.level(), ground, Direction.UP)) {
            return false;
        }
        BlockPos above = ground.above();
        BlockPos aboveTwo = above.above();
        BlockState aboveState = this.level().getBlockState(above);
        BlockState aboveTwoState = this.level().getBlockState(aboveTwo);
        return aboveState.getCollisionShape(this.level(), above).isEmpty()
                && aboveState.getFluidState().isEmpty()
                && aboveTwoState.getCollisionShape(this.level(), aboveTwo).isEmpty()
                && aboveTwoState.getFluidState().isEmpty();
    }

    public boolean hasAiTakeoffClearance(int checkHeight) {
        BlockPos vehiclePos = this.blockPosition();
        int checkRadius = (int) Math.ceil(this.getBbWidth() / 2.0D);
        for (int dy = 1; dy <= checkHeight; dy++) {
            for (int dx = -checkRadius; dx <= checkRadius; dx++) {
                for (int dz = -checkRadius; dz <= checkRadius; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > checkRadius + 1) {
                        continue;
                    }
                    BlockPos checkPos = vehiclePos.offset(dx, dy, dz);
                    BlockState state = this.level().getBlockState(checkPos);
                    if (!state.isAir()
                            && !state.getCollisionShape(this.level(), checkPos).isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean isOverAiFlightDanger() {
        BlockPos vehiclePos = this.blockPosition();
        boolean foundSolid = false;
        boolean nearFluid = false;
        for (int i = 1; i <= 25; i++) {
            BlockPos checkPos = vehiclePos.below(i);
            BlockState state = this.level().getBlockState(checkPos);
            if (!state.getCollisionShape(this.level(), checkPos).isEmpty()
                    || state.isFaceSturdy(this.level(), checkPos, Direction.UP)) {
                foundSolid = true;
                break;
            }
            if (i <= 10 && !this.level().getFluidState(checkPos).isEmpty()) {
                nearFluid = true;
            }
        }
        return nearFluid || (!foundSolid && vehiclePos.getY() < this.level().getMinBuildHeight() + 20);
    }
}
