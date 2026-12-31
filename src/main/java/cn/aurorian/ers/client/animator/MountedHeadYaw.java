package cn.aurorian.ers.client.animator;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class MountedHeadYaw {
    private final float limit;
    private final float speed;
    private float currentYaw;
    private float previousYaw;
    private boolean initialized;

    public MountedHeadYaw(float limit, float speed) {
        this.limit = limit;
        this.speed = speed;
    }

    public void tick(Mob entity) {
        tick(entity, speed);
    }

    public void tick(Mob entity, float turnSpeed) {
        if (!(entity.getControllingPassenger() instanceof Player rider)) {
            initialized = false;
            return;
        }
        if (!initialized) {
            currentYaw = Mth.clamp(Mth.wrapDegrees(entity.yHeadRot - entity.yBodyRot), -limit, limit);
            initialized = true;
        }
        previousYaw = currentYaw;
        float riderYaw = Mth.wrapDegrees(rider.getYHeadRot() - entity.yBodyRot);
        // Preserve the turn side when the rider looks across the rear +/-180 boundary.
        float targetYaw = Mth.clamp(currentYaw + Mth.wrapDegrees(riderYaw - currentYaw), -limit, limit);
        currentYaw = Mth.approach(currentYaw, targetYaw, turnSpeed);
    }

    public float getModelYaw(Mob entity, float partialTick, float fallbackYaw) {
        if (initialized && entity.getControllingPassenger() instanceof Player) {
            return -Mth.lerp(partialTick, previousYaw, currentYaw);
        }
        return Mth.wrapDegrees(fallbackYaw);
    }
}
