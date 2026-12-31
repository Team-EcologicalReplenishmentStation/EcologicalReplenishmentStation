package cn.aurorian.ers.entity.creatures.dentisauruslongirostris;

import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

public class DentisaurusLongirostrisBodyControl extends GeneralVehicleBodyControl {
    public DentisaurusLongirostrisBodyControl(DentisaurusLongirostrisEntity entity) {
        super(entity);
    }

    @Override
    public void clientTick() {
        if (vehicleTick(4f, 4.5f, 13)) return;
        tickAmphibiousPose(3.5f);
    }
}
