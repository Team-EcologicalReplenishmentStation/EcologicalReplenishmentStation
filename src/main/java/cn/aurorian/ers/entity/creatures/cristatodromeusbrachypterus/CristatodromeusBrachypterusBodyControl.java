package cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus;

import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

public class CristatodromeusBrachypterusBodyControl extends GeneralVehicleBodyControl {
    private static final RiderLook RIDER_LOOK = new RiderLook(14, 10, 25, 80, 70);

    public CristatodromeusBrachypterusBodyControl(CristatodromeusBrachypterusEntity entity) {
        super(entity);
    }

    @Override
    public void clientTick() {
        if (vehicleTick(6.0f, 5.0f, 8, RIDER_LOOK)) return;

        if (vehicle.getCommand() == 1) {
            tickWaitingPose(2, 60);
        } else if (vehicle.getAttackState().getType().canMove()) {
            aiTick(60f, 7.0f, 13.0f);
        }
    }
}
