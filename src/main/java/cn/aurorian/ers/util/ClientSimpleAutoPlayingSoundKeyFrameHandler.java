package cn.aurorian.ers.util;

import cn.aurorian.ers.entity.ErsEntity;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.keyframe.event.SoundKeyframeEvent;

final class ClientSimpleAutoPlayingSoundKeyFrameHandler {
    private ClientSimpleAutoPlayingSoundKeyFrameHandler() {}

    static void handle(SoundKeyframeEvent<?> event, String namespace) {
        var sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath(
                namespace, event.getKeyframeData().getSound()));
        if (sound == null
                || !(event.getAnimatable() instanceof LivingEntity entity)
                || !(event.getAnimatable() instanceof ErsEntity<?> ers)) return;

        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null) return;

        var soundRange = ers.getSoundRange();
        if (!Float.isFinite(soundRange) || soundRange <= 0) return;
        var distance = Math.sqrt(
                player.getEyePosition().distanceToSqr(entity.position().add(0, 1, 0)));
        if (distance > soundRange) return;

        var volume = ers.getVolume();
        if (player.getVehicle() instanceof ErsTamableVehicle<?>
                && minecraft.options.getCameraType() == CameraType.THIRD_PERSON_BACK) volume *= 2f;

        Vec3 soundPos = entity == player.getVehicle() && minecraft.options.getCameraType() != CameraType.FIRST_PERSON
                ? minecraft.gameRenderer.getMainCamera().getPosition()
                : entity.position();
        minecraft
                .getSoundManager()
                .play(new SimpleSoundInstance(
                        sound.getLocation(),
                        entity.getSoundSource(),
                        volume,
                        1.0f,
                        RandomSource.create(),
                        false,
                        Math.max(1, Math.round(soundRange)),
                        SoundInstance.Attenuation.LINEAR,
                        soundPos.x,
                        soundPos.y,
                        soundPos.z,
                        false));
    }
}
