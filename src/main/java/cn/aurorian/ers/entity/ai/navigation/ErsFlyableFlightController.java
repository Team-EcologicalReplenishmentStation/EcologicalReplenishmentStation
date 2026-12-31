package cn.aurorian.ers.entity.ai.navigation;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

public class ErsFlyableFlightController<T extends ErsFlyableVehicle<?>> {
    private static final double BASE_ARRIVAL_DISTANCE = 6.0D;
    private static final double HORIZONTAL_VELOCITY_LERP = 0.18D;
    private static final double VERTICAL_VELOCITY_LERP = 0.10D;
    private static final double LANDING_VERTICAL_VELOCITY_LERP = 0.18D;
    private static final float MAX_YAW_STEP = 4.0F;
    private static final float MAX_PITCH_STEP = 2.5F;
    private static final float PITCH_DEADZONE = 3.5F;

    private final T flyable;
    private Vec3 waypoint;
    private Vec3 smoothedVelocity = Vec3.ZERO;
    private Vec3 smoothedDirection = Vec3.ZERO;
    private double speedModifier = 1.0D;
    private int stuckTicks;
    private Vec3 lastStuckCheckPos = Vec3.ZERO;

    public ErsFlyableFlightController(T flyable) {
        this.flyable = flyable;
    }

    public void setWaypoint(Vec3 waypoint, double speedModifier) {
        this.waypoint = waypoint;
        this.speedModifier = speedModifier;
        this.stuckTicks = 0;
        this.lastStuckCheckPos = flyable.position();
    }

    public void clear() {
        this.waypoint = null;
        this.speedModifier = 1.0D;
        this.stuckTicks = 0;
        this.smoothedVelocity = Vec3.ZERO;
        this.smoothedDirection = Vec3.ZERO;
        this.flyable.setDeltaMovement(Vec3.ZERO);
    }

    public boolean isIdle() {
        return this.waypoint == null;
    }

    public boolean isStuck() {
        return this.stuckTicks >= 20;
    }

    public void serverTick() {
        if (this.flyable.isVehicle()) {
            return;
        }
        if (this.waypoint == null) {
            applyIdleFriction();
            return;
        }

        boolean landingTarget = isLandingTarget(this.waypoint);
        double arrivalDistance = calculateArrivalDistance(landingTarget);
        if (hasReachedWaypoint(arrivalDistance, landingTarget)) {
            if (landingTarget || this.flyable.isAiLanding()) {
                this.flyable.finishAiLanding();
            }
            clear();
            return;
        }

        executeMovement(this.waypoint, arrivalDistance, landingTarget);
        tickStuckDetection();
    }

    private boolean hasReachedWaypoint(double arrivalDistance, boolean landingTarget) {
        if (landingTarget || this.flyable.isAiLanding()) {
            return this.flyable.onGround() || hasTouchedLandingTarget(arrivalDistance);
        }
        return this.flyable.position().distanceToSqr(this.waypoint) <= arrivalDistance * arrivalDistance;
    }

    private boolean hasTouchedLandingTarget(double arrivalDistance) {
        if (this.waypoint == null) {
            return false;
        }

        Vec3 position = this.flyable.position();
        double horizontalDistanceSqr = this.flyable.distanceToSqr(this.waypoint.x, position.y, this.waypoint.z);
        double horizontalLimit = Math.max(arrivalDistance, this.flyable.getBbWidth() + 0.75D);
        if (horizontalDistanceSqr > horizontalLimit * horizontalLimit) {
            return false;
        }

        double verticalDistance = Math.abs(position.y - this.waypoint.y);
        if (verticalDistance > Math.max(0.75D, this.flyable.getBbHeight() * 0.5D)) {
            return false;
        }

        BlockPos feet = this.flyable.blockPosition();
        for (int depth = 0; depth <= 1; depth++) {
            BlockPos ground = feet.below(depth);
            if (!this.flyable.level().hasChunkAt(ground)) {
                continue;
            }
            var state = this.flyable.level().getBlockState(ground);
            if (!state.getFluidState().isEmpty()) {
                continue;
            }
            if (!state.getCollisionShape((BlockGetter) this.flyable.level(), ground)
                    .isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private double calculateArrivalDistance(boolean landingTarget) {
        if (landingTarget) {
            return 1.0D;
        }
        return Math.max(BASE_ARRIVAL_DISTANCE, this.flyable.getBbWidth() * 2.0D);
    }

    private void executeMovement(Vec3 target, double arrivalDistance, boolean landingTarget) {
        Vec3 position = this.flyable.position();
        Vec3 toTarget = target.subtract(position);
        double distance = toTarget.length();
        if (distance < 0.1D) {
            return;
        }

        double desiredSpeed = this.flyable.getAiFlightSpeed() * this.speedModifier;
        double decelStartDistance = arrivalDistance * 2.0D;
        if (distance < decelStartDistance) {
            desiredSpeed *= Math.max(0.3D, distance / decelStartDistance);
        }

        Vec3 desiredDirection = toTarget.normalize();
        double desiredVertical = Math.abs(toTarget.y) < 0.1D && !landingTarget ? 0.0D : desiredDirection.y;
        if (!landingTarget && toTarget.y > 1.0D) {
            desiredVertical = Math.max(desiredVertical, Math.min(0.35D, Math.max(0.12D, toTarget.y * 0.08D)));
        }
        if (landingTarget && target.y <= position.y && distance < arrivalDistance * 3.0D) {
            desiredVertical = Math.min(desiredVertical, -0.15D);
        }

        Vec3 targetVelocity = new Vec3(
                desiredDirection.x * desiredSpeed, desiredVertical * desiredSpeed, desiredDirection.z * desiredSpeed);
        Vec3 baseline =
                this.smoothedVelocity.lengthSqr() > 1.0E-4D ? this.smoothedVelocity : this.flyable.getDeltaMovement();
        double verticalLerp = landingTarget ? LANDING_VERTICAL_VELOCITY_LERP : VERTICAL_VELOCITY_LERP;
        verticalLerp = Math.min(1.0D, verticalLerp * this.flyable.getFlightVerticalAccelerationMultiplier());
        this.smoothedVelocity = new Vec3(
                Mth.lerp(HORIZONTAL_VELOCITY_LERP, baseline.x, targetVelocity.x),
                Mth.lerp(verticalLerp, baseline.y, targetVelocity.y),
                Mth.lerp(HORIZONTAL_VELOCITY_LERP, baseline.z, targetVelocity.z));
        if (!landingTarget && Math.abs(toTarget.y) <= 1.0D && Math.abs(this.smoothedVelocity.y) < 0.04D) {
            this.smoothedVelocity = new Vec3(this.smoothedVelocity.x, 0.0D, this.smoothedVelocity.z);
        }

        this.flyable.setDeltaMovement(this.smoothedVelocity);
        this.flyable.move(MoverType.SELF, this.smoothedVelocity);
        this.flyable.hasImpulse = true;
        updateRotation();
    }

    private void updateRotation() {
        Vec3 velocity = this.smoothedVelocity;
        Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z);
        if (horizontal.lengthSqr() < 1.0E-4D) {
            return;
        }

        horizontal = horizontal.normalize();
        if (this.smoothedDirection.lengthSqr() < 0.001D) {
            this.smoothedDirection = horizontal;
        } else {
            this.smoothedDirection =
                    this.smoothedDirection.lerp(horizontal, 0.08D).normalize();
        }

        float targetYaw = -(float) Math.toDegrees(Mth.atan2(this.smoothedDirection.x, this.smoothedDirection.z));
        float yawDiff = Mth.wrapDegrees(targetYaw - this.flyable.getYRot());
        float newYaw = this.flyable.getYRot() + Mth.clamp(yawDiff, -MAX_YAW_STEP, MAX_YAW_STEP);
        this.flyable.setYRot(newYaw);
        this.flyable.yBodyRot = newYaw;

        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        float targetPitch = (float) -Math.toDegrees(Mth.atan2(velocity.y, horizontalSpeed));
        float pitchDiff = Mth.wrapDegrees(targetPitch - this.flyable.getXRot());
        if (Math.abs(pitchDiff) < PITCH_DEADZONE) {
            pitchDiff = 0.0F;
        }
        float newPitch = this.flyable.getXRot() + Mth.clamp(pitchDiff, -MAX_PITCH_STEP, MAX_PITCH_STEP);
        this.flyable.setXRot(newPitch);
        this.flyable.setAiFlightPitch(newPitch);
    }

    private void applyIdleFriction() {
        if (this.smoothedVelocity.lengthSqr() > 1.0E-4D) {
            this.smoothedVelocity = this.smoothedVelocity.scale(0.85D);
            this.flyable.setDeltaMovement(this.smoothedVelocity);
            this.flyable.move(MoverType.SELF, this.smoothedVelocity);
            this.flyable.hasImpulse = true;
        } else {
            this.smoothedVelocity = Vec3.ZERO;
        }
    }

    private void tickStuckDetection() {
        if (this.flyable.tickCount % 10 != 0) {
            return;
        }
        double moved = this.flyable.position().distanceToSqr(this.lastStuckCheckPos);
        if (moved < 0.25D) {
            this.stuckTicks += 10;
        } else {
            this.stuckTicks = 0;
        }
        this.lastStuckCheckPos = this.flyable.position();
    }

    private boolean isLandingTarget(Vec3 waypoint) {
        BlockPos groundCheck = BlockPos.containing(waypoint.x, waypoint.y, waypoint.z);
        for (int depth = 0; depth < 3; depth++) {
            BlockPos checkPos = groundCheck.below(depth);
            if (!this.flyable.level().hasChunkAt(checkPos)) {
                continue;
            }
            var state = this.flyable.level().getBlockState(checkPos);
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }
            if (!state.getCollisionShape((BlockGetter) this.flyable.level(), checkPos)
                    .isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
