package cn.aurorian.ers.entity;

import cn.aurorian.ers.util.ErsUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;

public class GeneralVehicleBodyControl extends BodyRotationControl {
    protected final ErsTamableVehicle<?> vehicle;
    private float initialTurnAngle = 0; // 记录开始转弯时的角度
    private boolean isTurning = false; // 是否正在转弯
    private boolean wasLargeTurn = false; // 添加这个变量来记录是否是大转弯状态
    private float targetYRot = 0; // 目标Y旋转角度
    private int attackTurnTicks;
    public boolean rideBefore;

    public GeneralVehicleBodyControl(ErsTamableVehicle<?> pMob) {
        super(pMob);
        this.vehicle = pMob;
    }

    public record RiderLook(float yawSpeed, float pitchSpeed, float pitchLimit, float yawLimit, float largeTurnThreshold) {}

    private static final RiderLook DEFAULT_LOOK = new RiderLook(11, 9, 25, 75, 80);
    private static final float ATTACK_TURN_SPEED = 15;
    private static final float TURN_EPSILON = 0.1f;

    protected boolean vehicleTick(float walkRotSpeed, float sprintRotSpeed, int startAttackTurningTick) {
        return vehicleTick(walkRotSpeed, sprintRotSpeed, startAttackTurningTick, DEFAULT_LOOK);
    }

    protected boolean vehicleTick(
            float walkRotSpeed, float sprintRotSpeed, int startAttackTurningTick, RiderLook look) {
        return vehicleTick(walkRotSpeed, sprintRotSpeed, startAttackTurningTick, look.yawSpeed(),
                look.pitchSpeed(), look.pitchLimit(), look.yawLimit(), look.largeTurnThreshold(), ATTACK_TURN_SPEED);
    }

    // Some vehicles vary head speeds during a charge. Keep their per-tick inputs allocation-free.
    protected boolean vehicleTick(
            float walkRotSpeed, float sprintRotSpeed, int startAttackTurningTick,
            float yawSpeed, float pitchSpeed, float pitchLimit, float yawLimit,
            float largeTurnThreshold, float attackTurnSpeed) {
        var attack = vehicle.getAttackState().getType();
        if (!(vehicle.getControllingPassenger() instanceof Player driver)) {
            attackTurnTicks = 0;
            // 转向攻击期间 aiTick 暂停，不能沿用追击时的踏步动画。
            if (attack.isTurning() && !attack.canMove() && !vehicle.getRotDirection().isNone()) {
                vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
            }
            return false;
        }
        if (!vehicle.level().isClientSide) {
            // Vehicle packets omit head yaw. Keep it current for existing and new trackers.
            vehicle.yBodyRot = vehicle.getYRot();
            updateRiddenHead(driver, yawSpeed, yawLimit);
            return true;
        }
        if (!vehicle.isControlledByLocalInstance()) {
            vehicle.yBodyRot = vehicle.getYRot();
            return true;
        }

        if (!attack.isTurning()) attackTurnTicks = 0;
        rideBefore = true;
        if (attack.canMove() && (Math.abs(driver.xxa) > 0 || Math.abs(driver.zza) > 0)
                && (vehicle.onGround() || vehicle.isInWater())) {
            tickMovementTurn(driver, walkRotSpeed, sprintRotSpeed, largeTurnThreshold);
        } else if (attack.isTurning()) {
            if (!tickAttackTurn(driver, startAttackTurningTick, attackTurnSpeed)) return true;
        } else {
            vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false), true);
            isTurning = false;
            wasLargeTurn = false;
        }

        vehicle.yBodyRot = vehicle.getYRot();
        updateRiddenHead(driver, yawSpeed, yawLimit);
        float targetRot = Mth.clamp(driver.getXRot(), -pitchLimit, pitchLimit);
        vehicle.setXRot(Mth.approachDegrees(vehicle.getXRot(), targetRot, pitchSpeed));
        return true;
    }

    private void tickMovementTurn(Player driver, float walkRotSpeed, float sprintRotSpeed, float largeTurnThreshold) {
        float targetYaw =
                driver.yHeadRot - ErsUtils.getDirectionAngle(Math.signum(driver.xxa), Math.signum(driver.zza));
        // 如果是新的转弯（之前没有在转弯）
        if (!isTurning) {
            initialTurnAngle = vehicle.getYRot();
            isTurning = true;
            // 计算初始的大转弯状态
            float initialDifference = Math.abs(Mth.degreesDifference(targetYaw, initialTurnAngle));
            wasLargeTurn = initialDifference > largeTurnThreshold;
        }
        // 如果正在转弯且只按W/S
        else if (Math.abs(driver.zza) > 0 && driver.xxa == 0) {
            // 更新初始角度，但保持大转弯状态
            initialTurnAngle = vehicle.getYRot();
        }

        // 计算当前的角度差
        float totalAngleDifference = Math.abs(Mth.degreesDifference(targetYaw, initialTurnAngle));
        // 如果之前是大转弯，就保持大转弯状态，直到完全回正
        boolean isLargeTurn = wasLargeTurn || totalAngleDifference > 80;

        float difference = Mth.degreesDifference(targetYaw, vehicle.getYRot());
        float rotSpeed = vehicle.isSprinting() ? sprintRotSpeed : walkRotSpeed;
        vehicle.setYRot(Mth.rotateIfNecessary(targetYaw, vehicle.getYRot(), rotSpeed));
        if (Mth.degreesDifference(targetYaw, vehicle.getYRot()) == 0) {
            vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false), true);
            isTurning = false;
            wasLargeTurn = false;
        } else {
            var direction = difference > 0 ? MobRotDirection.RotDirection.LEFT : MobRotDirection.RotDirection.RIGHT;
            vehicle.setRotDirection(MobRotDirection.of(direction, isLargeTurn), true);
        }
    }

    /** Keep the original head pose during the attack windup. */
    private boolean tickAttackTurn(Player driver, int startTick, float attackTurnSpeed) {
        if (attackTurnTicks == 0) targetYRot = driver.yHeadRot;
        if (++attackTurnTicks < startTick) {
            vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false), true);
            return false;
        }

        vehicle.setYRot(Mth.rotateIfNecessary(targetYRot, vehicle.getYRot(), attackTurnSpeed));
        vehicle.setRotDirection(turnForRemainingYaw(Mth.degreesDifference(targetYRot, vehicle.getYRot())), true);
        vehicle.yHeadRot = Mth.approachDegrees(vehicle.yHeadRot, driver.yHeadRot, 20);
        return true;
    }

    private static MobRotDirection turnForRemainingYaw(float remaining) {
        if (Math.abs(remaining) <= TURN_EPSILON) {
            return MobRotDirection.of(MobRotDirection.RotDirection.NONE, false);
        }
        return MobRotDirection.of(remaining > 0 ? MobRotDirection.RotDirection.LEFT : MobRotDirection.RotDirection.RIGHT, true);
    }

    private void updateRiddenHead(Player driver, float headRotSpeed, float maxHeadYRotDegree) {
        // Clamp the target before smoothing so an unreachable look direction
        // cannot pull the head past the limit or switch its shortest turn path.
        float targetYaw = Mth.clamp(
                Mth.wrapDegrees(driver.getYHeadRot() - vehicle.yBodyRot),
                -maxHeadYRotDegree, maxHeadYRotDegree);
        float currentYaw = Mth.clamp(
                Mth.wrapDegrees(vehicle.yHeadRot - vehicle.yBodyRot),
                -maxHeadYRotDegree, maxHeadYRotDegree);
        vehicle.yHeadRot = vehicle.yBodyRot + Mth.approach(currentYaw, targetYaw, headRotSpeed);
    }

    protected void tickWaitingPose() {
        tickWaitingPose(1, 55);
    }

    protected void tickWaitingPose(float bodySpeed, float headLimit) {
        if (!vehicle.getRotDirection().isNone()) {
            vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
        }
        if (!vehicle.getLookControl().isLookingAtTarget()) {
            vehicle.yBodyRot = Mth.approachDegrees(vehicle.yBodyRot, vehicle.getYRot(), bodySpeed);
        }
        vehicle.yHeadRot = Mth.rotateIfNecessary(vehicle.yHeadRot, vehicle.yBodyRot, headLimit);
    }

    /** Align the head while standing in daylight without changing the sleep state. */
    protected void tickAmphibiousPose(float swimTurnSpeed) {
        boolean inWater = vehicle.isInWater();
        if (!inWater && vehicle.getCommand() == 0 && vehicle.getControllingPassenger() == null
                && !vehicle.isMoving() && vehicle.updateSkyBrightness() < 4) {
            vehicle.yHeadRot = vehicle.yBodyRot = vehicle.getYRot();
            vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
        } else if (!inWater && vehicle.getCommand() == 1) {
            tickWaitingPose();
        } else if (vehicle.getAttackState().getType().canMove()) {
            aiTick(vehicle.getMaxHeadYRot(), 2.5f, inWater ? swimTurnSpeed : 10f);
        }
    }

    protected void aiTick(float maxHeadYRotDegree, float stillRotSpeed, float movingRotSpeed) {
        if (vehicle.getControllingPassenger() == null) {
            if (vehicle.isRestingForSleep()) {
                vehicle.yBodyRot = vehicle.getYRot();
                vehicle.yHeadRot = vehicle.yBodyRot;
                vehicle.setXRot(0);
                if (!vehicle.getRotDirection().isNone()) {
                    vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                }
                return;
            }
            if (rideBefore) {
                this.vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                rideBefore = false;
            }

            boolean moving = vehicle.isMoving();
            if (moving) this.vehicle.yHeadRot = this.vehicle.getYRot();

            float pitchResetSpeed = 2.0f;
            float targetPitch = Mth.approachDegrees(this.vehicle.getXRot(), 0, pitchResetSpeed);
            this.vehicle.setXRot(targetPitch);

            // 回正当帧就结束转向，避免跨越 360° 后的浮点残差持续触发动画。
            float yaw = vehicle.getYRot();
            vehicle.yBodyRot = Mth.approachDegrees(vehicle.yBodyRot, yaw, moving ? movingRotSpeed : stillRotSpeed);
            var turn = turnForRemainingYaw(Mth.degreesDifference(yaw, vehicle.yBodyRot));
            vehicle.setRotDirection(turn);
            if (!turn.isNone()) vehicle.updateMount();

            this.vehicle.yHeadRot =
                    Mth.rotateIfNecessary(this.vehicle.yHeadRot, this.vehicle.yBodyRot, maxHeadYRotDegree);
        }
    }
}
