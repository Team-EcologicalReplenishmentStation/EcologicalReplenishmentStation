package cn.aurorian.ers.entity.ai.navigation;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

public class ErsFlyableFlightMoveControl extends MoveControl {
    private final ErsFlyableFlightController<?> controller;

    public ErsFlyableFlightMoveControl(Mob mob, ErsFlyableFlightController<?> controller) {
        super(mob);
        this.controller = controller;
    }

    @Override
    public void setWantedPosition(double x, double y, double z, double speedModifier) {
        super.setWantedPosition(x, y, z, speedModifier);
        this.controller.setWaypoint(new Vec3(x, y, z), speedModifier);
    }

    @Override
    public void tick() {}
}
