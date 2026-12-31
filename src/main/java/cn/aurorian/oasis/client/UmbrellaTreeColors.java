package cn.aurorian.oasis.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.oasis.init.OasisBlocks;
import cn.aurorian.oasis.init.OasisItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(
        modid = EcologicalReplenishmentStation.MODID,
        value = Dist.CLIENT)
public final class UmbrellaTreeColors {
    @SubscribeEvent
    public static void blocks(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> 0x80A755, OasisBlocks.UMBRELLA_TREE_LEAVES.get());
    }

    @SubscribeEvent
    public static void items(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> 0x80A755, OasisItems.UMBRELLA_TREE_LEAVES.get());
    }
}
