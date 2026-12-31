package cn.aurorian.oasis.entity.ungulacristocornus;

import cn.aurorian.ers.entity.GeneralVehicleBodyControl;

/**
 * Body rotation control for Ungula Cristocornus.
 *
 * <p>When ridden by its owner, the vehicle follows the driver's heading and
 * movement input. Otherwise it falls back to the normal AI body rotation.
 */
public class UngulaCristocornusBodyControl extends GeneralVehicleBodyControl {
    private final UngulaCristocornusEntity entity;

    public UngulaCristocornusBodyControl(UngulaCristocornusEntity entity) {
        super(entity);
        this.entity = entity;
    }

    @Override
    public void clientTick() {
        if (entity.isTame() && entity.getOwner() == entity.getControllingPassenger()) {
            vehicleTick(6f, 4f, 9, 5f, 9f, 20f, 25f, 80f, 15f);
        } else {
            aiTick(35f, 2f, entity.isInWater() ? 2.3f : 10f);
        }
    }
}
