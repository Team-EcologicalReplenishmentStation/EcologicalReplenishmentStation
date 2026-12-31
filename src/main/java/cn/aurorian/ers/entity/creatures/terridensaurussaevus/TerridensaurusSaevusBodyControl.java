package cn.aurorian.ers.entity.creatures.terridensaurussaevus;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

public class TerridensaurusSaevusBodyControl extends GeneralVehicleBodyControl {

    public TerridensaurusSaevusBodyControl(ErsTamableVehicle<?> pMob) {
        super(pMob);
    }

    @Override
    public void clientTick() {
        if (vehicleTick(4.2f, vehicle.isInWater() ? 1.75f : 3.6f, 19)) return;

        if (vehicle.getCommand() == 1 && !vehicle.isInWater()) {
            tickWaitingPose();
        } else if (vehicle.getAttackState().getType().canMove()) {
            aiTick(35f, 4.3f, vehicle.isInWater() ? 2.3f : 10f);
        }
    }
}
