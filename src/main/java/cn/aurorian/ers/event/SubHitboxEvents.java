package cn.aurorian.ers.event;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public final class SubHitboxEvents {
    private SubHitboxEvents() {}

    @SubscribeEvent
    public static void afterEntityTick(EntityTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide && event.getEntity() instanceof SubHitboxProvider provider) {
            if (provider.getSubHitboxes().getParent() != event.getEntity()) {
                throw new IllegalStateException("Sub-hitbox manager belongs to another entity");
            }
            provider.getSubHitboxes().tick();
        }
    }
}
