package cn.aurorian.ers.client.sound;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class FlyableVehicleWindSound extends AbstractTickableSoundInstance {
    private static final double MIN_AUDIBLE_SPEED = 0.8D;
    private static final double FULL_VOLUME_SPEED = 2.5D;
    private final ErsFlyableVehicle<?> vehicle;

    public FlyableVehicleWindSound(ErsFlyableVehicle<?> vehicle) {
        super(SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, RandomSource.create());
        this.vehicle = vehicle;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.pitch = 0.8F;
        this.attenuation = Attenuation.LINEAR;
        updatePosition();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.vehicle.isRemoved() || !this.vehicle.isFlying() || !this.vehicle.isVehicle()) {
            stop();
            return;
        }

        updatePosition();
        double speed = this.vehicle.getDeltaMovement().length();
        float speedFactor =
                Mth.clamp((float) ((speed - MIN_AUDIBLE_SPEED) / (FULL_VOLUME_SPEED - MIN_AUDIBLE_SPEED)), 0.0F, 0.6F);
        this.volume = Mth.lerp(0.2F, this.volume, speedFactor * 0.8F);
        this.pitch = 0.8F + speedFactor * 0.4F;
    }

    private void updatePosition() {
        this.x = this.vehicle.getX();
        this.y = this.vehicle.getY();
        this.z = this.vehicle.getZ();
    }
}
