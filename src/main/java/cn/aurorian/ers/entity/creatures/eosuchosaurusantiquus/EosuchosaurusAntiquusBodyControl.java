package cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

public class EosuchosaurusAntiquusBodyControl extends GeneralVehicleBodyControl {

    public EosuchosaurusAntiquusBodyControl(ErsTamableVehicle<?> pMob) {
        super(pMob);
    }

    @Override
    public void clientTick() {
        if (vehicleTick(4.8f, vehicle.isInWater() ? 2.6f : 4f, 6)) return;

        if (vehicle.getCommand() == 1 && !vehicle.isInWater()) {
            tickWaitingPose();
        } else if (vehicle.getAttackState().getType().canMove()) {
            aiTick(35f, 4.3f, vehicle.isInWater() ? 2.3f : 10f);
        }
    }
}
