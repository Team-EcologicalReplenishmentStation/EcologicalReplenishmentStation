package cn.aurorian.ers.entity.ai.navigation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ErsFlyableFlyingPathNavigation extends FlyingPathNavigation {
    private final ErsFlyableFlightController<?> controller;

    public ErsFlyableFlyingPathNavigation(Mob mob, Level level, ErsFlyableFlightController<?> controller) {
        super(mob, level);
        this.controller = controller;
        this.setCanOpenDoors(false);
        this.setCanFloat(false);
        this.setCanPassDoors(false);
    }

    @Override
    public boolean moveTo(double x, double y, double z, double speedModifier) {
        this.controller.setWaypoint(new Vec3(x, y, z), speedModifier);
        return true;
    }

    @Override
    public boolean moveTo(Entity entity, double speedModifier) {
        Vec3 target = entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        this.controller.setWaypoint(target, speedModifier);
        return true;
    }

    @Override
    public void stop() {
        this.path = null;
        this.controller.clear();
    }

    @Override
    public boolean isDone() {
        return this.controller.isIdle();
    }

    @Override
    public boolean isInProgress() {
        return !this.controller.isIdle();
    }

    @Override
    public void tick() {}
}
