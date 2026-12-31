package cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis;

import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

public class AquicornisDinosauriformisBodyControl extends GeneralVehicleBodyControl {
    public AquicornisDinosauriformisBodyControl(AquicornisDinosauriformisEntity entity) {
        super(entity);
    }

    @Override
    public void clientTick() {
        if (vehicleTick(4.5f, 5f, 13)) return;
        tickAmphibiousPose(2.7f);
    }
}
