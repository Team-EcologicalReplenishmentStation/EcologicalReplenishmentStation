package cn.aurorian.ers.client.sound;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.ErsFlyableVehicle;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(
        modid = EcologicalReplenishmentStation.MODID,
        value = Dist.CLIENT)
public final class FlyableVehicleWindSoundHandler {
    private static FlyableVehicleWindSound activeSound;

    private FlyableVehicleWindSoundHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.getVehicle() instanceof ErsFlyableVehicle<?> vehicle
                && vehicle.isFlying()
                && (activeSound == null || activeSound.isStopped())) {
            activeSound = new FlyableVehicleWindSound(vehicle);
            minecraft.getSoundManager().play(activeSound);
        }
    }
}
