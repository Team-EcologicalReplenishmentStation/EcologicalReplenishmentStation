package cn.aurorian.ers.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * 直升机式飞行坐骑基类。
 *
 * <p>保留原版 {@link ErsFlyableVehicle} 的 AI 自主飞行能力，
 * 但骑乘飞行时使用直升机风格的移动/旋转物理。
 */
public abstract class ErsAdvancedFlyableVehicle<T extends ErsAdvancedFlyableVehicle<T>> extends ErsFlyableVehicle<T> {
    protected static final double HELICOPTER_SPEED = 1.1D;
    protected static final float FLIGHT_DOWN_PITCH = 0.0F;
    protected static final float FLIGHT_SWOOP_PITCH = 70.0F;
    protected static final double HELICOPTER_VERTICAL_SPEED = 0.9D;
    protected static final double HELICOPTER_HOVER_STRAFE_MULTIPLIER = 0.5D;
    protected static final double HELICOPTER_FORWARD_SPEED_MULTIPLIER = 1.3D;
    protected static final double HELICOPTER_DIVE_SPEED_MULTIPLIER = 1.7D;
    protected static final double HELICOPTER_DIVE_SPEED_MULTIPLIER_STEP = 0.005D;
    protected static final double HELICOPTER_INERTIA = 0.35D;
    protected static final double HELICOPTER_DIVE_INERTIA = 0.12D;
    protected static final double HELICOPTER_IDLE_DRAG = 0.96D;
    protected static final float FLIGHT_FORWARD_TURN_SPEED = 1.2F;
    protected static final float FLIGHT_BACKWARD_TURN_SPEED = 3.0F;
    protected static final float FLIGHT_MOVE_PITCH_SPEED = 1.5F;
    protected static final float FLIGHT_DIVE_PITCH_SPEED = 6.0F;
    protected static final float FLIGHT_MOVE_PITCH_LIMIT = 90.0F;

    protected boolean hasJumpedBeforeFlight;
    protected boolean wasJumping;
    protected boolean mustReleaseJumpBeforeFlight;
    protected boolean pendingMountedJump;
    protected int mountedJumpDelayTicks;
    protected int lastFlightYawUpdateTick = -1;
    protected float flightMovePitch;
    protected double currentForwardFlightSpeedMultiplier = HELICOPTER_FORWARD_SPEED_MULTIPLIER;
    protected int riddenFlightLandingTicks;

    protected ErsAdvancedFlyableVehicle(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mountedJumpDelayTicks > 0) {
            this.mountedJumpDelayTicks--;
            if (this.mountedJumpDelayTicks == 0) {
                this.pendingMountedJump = false;
                if (this.isAlive()
                        && !this.isFlying()
                        && this.isVehicle()
                        && this.hasJumpedBeforeFlight
                        && this.onGround()) {
                    performMountedJump();
                }
            }
        }
        if (this.onGround()
                && !this.isFlying()
                && !this.pendingMountedJump
                && this.getFlightVerticalInput() == 0
                && !this.wasJumping) {
            this.hasJumpedBeforeFlight = false;
        }
        if (!this.isFlying()) {
            this.flightMovePitch = Mth.approachDegrees(this.flightMovePitch, 0.0F, FLIGHT_MOVE_PITCH_SPEED);
            this.currentForwardFlightSpeedMultiplier = getFlightForwardSpeedMultiplier();
        }
    }

    @Override
    public void onFlightKeyUpdate(int verticalInput) {
        if (!level().isClientSide) {
            if (this.isInFlightBlockedFluid()) {
                return;
            }
            setFlightVerticalInput(verticalInput);
            if (verticalInput <= 0) {
                this.wasJumping = false;
                this.mustReleaseJumpBeforeFlight = false;
                return;
            }

            if (!this.wasJumping) {
                handleFlightKeyPress();
            }
            this.wasJumping = true;
        }
    }

    @Override
    public void setFlying(boolean flying) {
        if (flying && this.blockParentAutoFlightStart) {
            return;
        }
        boolean wasFlying = this.isFlying();
        super.setFlying(flying);
        if (flying) {
            this.setSprinting(false);
            if (!wasFlying) {
                this.currentForwardFlightSpeedMultiplier = getFlightForwardSpeedMultiplier();
            }
        }
        if (wasFlying && !flying) {
            this.riddenFlightLandingTicks = 0;
        }
    }

    @Override
    public void setSprinting(boolean sprinting) {
        if (sprinting && this.isFlying()) {
            sprinting = false;
        }
        this.setSharedFlag(3, sprinting);
    }

    protected void handleFlightKeyPress() {
        if (this.onGround() && !this.isFlying() && !this.hasJumpedBeforeFlight) {
            executeMountedJump();
        } else if (!this.onGround() && !this.isFlying() && !this.mustReleaseJumpBeforeFlight) {
            setFlying(true);
            setNoGravity(true);
        }
    }

    @Override
    public void travel(@NotNull Vec3 travelVector) {
        if (this.isInFlightBlockedFluid()) {
            if (this.isFlying()) {
                this.entityData.set(AI_FLYING, false);
                this.setFlying(false);
                this.setNoGravity(false);
                this.aiLanding = false;
            }
            clearRiddenFlightStateInFluid();
            travelWithoutParentAutoFlight(travelVector);
            return;
        }

        if (this.getControllingPassenger() instanceof Player rider && this.isFlying() && !this.onGround()) {
            if (this.usingAiAirNavigation) {
                switchToGroundNavigation();
            }
            this.entityData.set(AI_FLYING, false);
            this.aiLanding = false;
            tickFlightSpeed(rider);
            applyFlightPhysics(rider);
            return;
        }

        if (this.isFlying() && this.onGround() && this.takeoffGraceTicks <= 0) {
            this.riddenFlightLandingTicks++;
        } else {
            this.riddenFlightLandingTicks = 0;
        }

        if (this.isFlying() && this.riddenFlightLandingTicks >= 2) {
            onRiddenFlightLand();
            this.setFlying(false);
            this.setNoGravity(false);
            this.setFlightVerticalInput(0);
            this.setDeltaMovement(Vec3.ZERO);
            this.aiLanding = false;
            this.entityData.set(AI_FLYING, false);
            this.riddenFlightLandingTicks = 0;
        }

        if (this.isNoGravity() && !this.isFlying()) {
            this.setNoGravity(false);
        }

        travelWithoutParentAutoFlight(travelVector);
    }

    protected void travelWithoutParentAutoFlight(@NotNull Vec3 travelVector) {
        this.blockParentAutoFlightStart = true;
        try {
            super.travel(travelVector);
        } finally {
            this.blockParentAutoFlightStart = false;
        }
    }

    protected void clearRiddenFlightStateInFluid() {
        this.entityData.set(AI_FLYING, false);
        this.setFlightVerticalInput(0);
        this.wasJumping = false;
        this.mustReleaseJumpBeforeFlight = false;
        this.hasJumpedBeforeFlight = false;
        this.riddenFlightLandingTicks = 0;
        this.flightMovePitch = Mth.approachDegrees(this.flightMovePitch, 0.0F, FLIGHT_MOVE_PITCH_SPEED);
        this.currentForwardFlightSpeedMultiplier = getFlightForwardSpeedMultiplier();
    }

    protected boolean isInFlightBlockedFluid() {
        return this.isInFluidType() || this.isInWaterOrBubble() || this.isInLava();
    }

    private void executeMountedJump() {
        this.setFlying(false);
        this.setNoGravity(false);
        this.fallDistance = 0.0F;
        this.hasJumpedBeforeFlight = true;
        this.mustReleaseJumpBeforeFlight = true;
        if (this.pendingMountedJump) {
            return;
        }

        this.pendingMountedJump = true;
        this.mountedJumpDelayTicks = 4;
    }

    private void performMountedJump() {
        this.setFlying(false);
        this.setNoGravity(false);
        this.fallDistance = 0.0F;
        Vec3 currentVelocity = this.getDeltaMovement();
        this.setDeltaMovement(currentVelocity.x, Math.max(currentVelocity.y, 2D), currentVelocity.z);
        this.setOnGround(false);
        this.hasImpulse = true;
    }

    @Override
    public void tickStamina(boolean waterAnimal, boolean recoverWhenWalk) {
        boolean hovering = this.isFlying()
                && this.getControllingPassenger() instanceof Player rider
                && Math.abs(rider.zza) <= 0.01F
                && Math.abs(rider.xxa) <= 0.01F
                && this.getFlightVerticalInput() == 0
                && !this.isDiving();
        super.tickStamina(waterAnimal, recoverWhenWalk || hovering);
    }

    @Override
    protected void applyFlightPhysics(Player rider) {
        this.setNoGravity(true);
        this.fallDistance = 0.0F;
        updateFlightRotationFromRider(rider);

        boolean hasStamina = this.getStamina() > 0.0F;
        boolean climbing = this.flightMovePitch < FLIGHT_DOWN_PITCH;
        double forward = hasStamina || !climbing ? Math.max(0.0D, rider.zza) : 0.0D;
        double strafe = rider.xxa;
        if (forward > 0.01D) {
            strafe = 0.0D;
        }
        double vertical = getFlightVerticalInput();
        if (!hasStamina && vertical > 0.0D) {
            vertical = 0.0D;
        }
        if (vertical > 0.0D && forward > 0.01D) {
            vertical = 0.0D;
        }

        double movementInput = Math.sqrt(forward * forward + strafe * strafe);
        if (movementInput > 1.0D) {
            forward /= movementInput;
            strafe /= movementInput;
        }

        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        float pitchRad = this.flightMovePitch * ((float) Math.PI / 180F);
        double flightSpeed = getFlightSpeed();
        if (forward > 0.01D) {
            double targetMultiplier = this.flightMovePitch > FLIGHT_SWOOP_PITCH
                    ? getFlightDiveSpeedMultiplier()
                    : getFlightForwardSpeedMultiplier();
            this.currentForwardFlightSpeedMultiplier = approachDouble(
                    this.currentForwardFlightSpeedMultiplier, targetMultiplier, getFlightDiveSpeedMultiplierStep());
            flightSpeed *= this.currentForwardFlightSpeedMultiplier;
        } else {
            this.currentForwardFlightSpeedMultiplier = getFlightForwardSpeedMultiplier();
        }
        double strafeSpeed = forward > 0.01D ? flightSpeed : flightSpeed * getFlightHoverStrafeMultiplier();
        double forwardHorizontalSpeed = Mth.cos(pitchRad) * forward * flightSpeed;
        Vec3 forwardVelocity = new Vec3(
                -Mth.sin(yawRad) * forwardHorizontalSpeed,
                -Mth.sin(pitchRad) * forward * flightSpeed,
                Mth.cos(yawRad) * forwardHorizontalSpeed);
        Vec3 strafeVelocity =
                new Vec3(Mth.cos(yawRad) * strafe * strafeSpeed, 0.0D, Mth.sin(yawRad) * strafe * strafeSpeed);
        double y = vertical * getFlightVerticalSpeed();

        Vec3 targetVelocity = forwardVelocity.add(strafeVelocity).add(0.0D, y, 0.0D);
        Vec3 currentVelocity = getDeltaMovement();
        double inertia = forward > 0.01D && this.flightMovePitch > FLIGHT_DOWN_PITCH
                ? getFlightDiveInertia()
                : getFlightInertia();
        Vec3 newVelocity = currentVelocity.scale(inertia).add(targetVelocity.scale(1.0D - inertia));
        if (Math.abs(forward) < 0.01D && Math.abs(strafe) < 0.01D && Math.abs(vertical) < 0.01D) {
            newVelocity = currentVelocity.scale(getFlightIdleDrag());
        }

        this.rideSpeed = (float) Math.sqrt(newVelocity.x * newVelocity.x + newVelocity.z * newVelocity.z);
        this.setDeltaMovement(newVelocity);
        this.move(MoverType.SELF, newVelocity);
    }

    private static double approachDouble(double value, double target, double step) {
        if (value < target) {
            return Math.min(value + step, target);
        }
        return Math.max(value - step, target);
    }

    protected double getFlightSpeed() {
        return HELICOPTER_SPEED;
    }

    protected double getFlightVerticalSpeed() {
        return HELICOPTER_VERTICAL_SPEED;
    }

    protected double getFlightHoverStrafeMultiplier() {
        return HELICOPTER_HOVER_STRAFE_MULTIPLIER;
    }

    protected double getFlightForwardSpeedMultiplier() {
        return HELICOPTER_FORWARD_SPEED_MULTIPLIER;
    }

    protected double getFlightDiveSpeedMultiplier() {
        return HELICOPTER_DIVE_SPEED_MULTIPLIER;
    }

    protected double getFlightDiveSpeedMultiplierStep() {
        return HELICOPTER_DIVE_SPEED_MULTIPLIER_STEP;
    }

    protected double getFlightInertia() {
        return HELICOPTER_INERTIA;
    }

    protected double getFlightDiveInertia() {
        return HELICOPTER_DIVE_INERTIA;
    }

    protected double getFlightIdleDrag() {
        return HELICOPTER_IDLE_DRAG;
    }

    public void updateFlightRotationFromRider(Player rider) {
        if (this.lastFlightYawUpdateTick == this.tickCount) {
            return;
        }
        this.lastFlightYawUpdateTick = this.tickCount;

        if (!this.isFlying() || this.onGround()) {
            return;
        }

        float targetPitch = Mth.clamp(rider.getXRot(), -FLIGHT_MOVE_PITCH_LIMIT, FLIGHT_MOVE_PITCH_LIMIT);
        float pitchSpeed = targetPitch > this.flightMovePitch && targetPitch > FLIGHT_DOWN_PITCH
                ? FLIGHT_DIVE_PITCH_SPEED
                : FLIGHT_MOVE_PITCH_SPEED;
        this.flightMovePitch = Mth.approachDegrees(this.flightMovePitch, targetPitch, pitchSpeed);

        float turnSpeed;
        if (rider.zza > 0.01F) {
            turnSpeed = FLIGHT_FORWARD_TURN_SPEED;
        } else if (rider.zza < -0.01F) {
            turnSpeed = FLIGHT_BACKWARD_TURN_SPEED;
        } else {
            float currentYaw = Mth.wrapDegrees(this.getYRot());
            this.setYRot(currentYaw);
            this.yBodyRot = currentYaw;
            this.yHeadRot = currentYaw;
            this.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false), true);
            return;
        }

        float targetYaw = Mth.wrapDegrees(rider.getYHeadRot());
        float oldYaw = Mth.wrapDegrees(this.getYRot());
        float smoothedYaw = Mth.wrapDegrees(Mth.rotateIfNecessary(targetYaw, oldYaw, turnSpeed));
        this.setYRot(smoothedYaw);
        this.yBodyRot = smoothedYaw;
        this.yHeadRot = rider.zza < -0.01F
                ? smoothedYaw
                : Mth.wrapDegrees(Mth.approachDegrees(Mth.wrapDegrees(this.yHeadRot), targetYaw, 6.0F));

        float diff = Mth.degreesDifference(smoothedYaw, targetYaw);
        if (Math.abs(diff) > 2.0F) {
            if (diff > 0.0F) {
                this.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.LEFT, false), true);
            } else {
                this.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.RIGHT, false), true);
            }
        } else {
            this.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false), true);
        }
    }

    @Override
    protected void tickFlightSpeed(Player driver) {
        boolean moving = driver.zza > 0.01F || Math.abs(driver.xxa) > 0.01F || getFlightVerticalInput() != 0;
        float targetSpeed = moving ? (float) getFlightSpeed() : 0.0F;
        this.rideSpeed = Mth.approach(this.rideSpeed, targetSpeed, 0.08F);
    }

    public boolean isFlightSwooping() {
        return this.flightMovePitch > FLIGHT_SWOOP_PITCH
                && this.currentForwardFlightSpeedMultiplier >= getFlightDiveSpeedMultiplier();
    }

    public boolean isMountedJumping() {
        return this.hasJumpedBeforeFlight
                && (this.pendingMountedJump || (!this.onGround() && this.getDeltaMovement().y >= 0.0D))
                && !this.isFlying();
    }

    protected void onRiddenFlightLand() {}
}
