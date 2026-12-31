package cn.aurorian.ers.entity.creatures.pterochirusdux;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.GeneralVehicleBodyControl;
import cn.aurorian.ers.entity.MobRotDirection;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class PterochirusDuxBodyControl extends GeneralVehicleBodyControl {

    public PterochirusDuxBodyControl(ErsTamableVehicle<?> pMob) {
        super(pMob);
    }

    @Override
    public void clientTick() {
        if (vehicle.level().isClientSide
                && vehicle.getControllingPassenger() instanceof Player
                && !vehicle.isControlledByLocalInstance()) {
            vehicle.yBodyRot = vehicle.getYRot();
            return;
        }
        // 飞行时：限制转向速度，平滑跟随玩家朝向
        if (vehicle instanceof ErsFlyableVehicle<?> flyable && flyable.isFlying() && !vehicle.onGround()) {
            if (vehicle.level().isClientSide && vehicle.getControllingPassenger() instanceof Player driver) {
                float targetYaw = driver.getYHeadRot();
                float turnSpeed = 1.5f;
                float smoothedYaw = Mth.rotateIfNecessary(targetYaw, vehicle.getYRot(), turnSpeed);
                vehicle.setYRot(smoothedYaw);
                vehicle.yBodyRot = smoothedYaw;
                vehicle.yHeadRot = Mth.approachDegrees(vehicle.yHeadRot, driver.getYHeadRot(), 6f);

                // 转向方向标记
                float diff = Mth.degreesDifference(smoothedYaw, targetYaw);
                if (Math.abs(diff) > 2f) {
                    if (diff > 0) {
                        setClientRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.LEFT, false));
                    } else {
                        setClientRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.RIGHT, false));
                    }
                } else {
                    setClientRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                }
            }
            return;
        }

        // 水中没有前后输入时不允许原地旋转实体，头部朝向由 Animator 单独处理
        if (vehicle.isInWater() && !vehicle.onGround() && vehicle.isVehicle()) {
            if (vehicle.getControllingPassenger() instanceof Player driver && Math.abs(driver.zza) <= 0.01F) {
                if (!vehicle.getRotDirection().isNone()) {
                    setClientRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                }
                return;
            }
        }

        // 地面和水中：正常身体旋转控制
        if (vehicleTick(2.4f, 3.5f, 6)) return;

        if (vehicle.getCommand() == 1) {
            tickWaitingPose();
        } else if (vehicle.getAttackState().getType().canMove()) {
            aiTick(35f, 2.4f, 10f);
        }
    }

    private void setClientRotDirection(MobRotDirection direction) {
        if (vehicle.level().isClientSide) {
            vehicle.setRotDirection(direction, true);
        } else {
            vehicle.setRotDirection(direction);
        }
    }
}
