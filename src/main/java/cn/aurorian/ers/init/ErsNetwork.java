package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.packet.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public final class ErsNetwork {
    private ErsNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(GuidePackets.Toggle.TYPE, GuidePackets.Toggle.CODEC, GuidePackets.Toggle::handle);
        registrar.playToClient(GuidePackets.Update.TYPE, GuidePackets.Update.CODEC, GuidePackets.Update::handle);
        // Quest attachment updates now carry a row index. Reject peers using the old list format.
        registrar.versioned("2").playToServer(QuestClickPacket.TYPE, QuestClickPacket.CODEC, QuestClickPacket::handle);
        registrar.playToClient(SoulFlutePackets.ReleaseUpdate.TYPE, SoulFlutePackets.ReleaseUpdate.CODEC,
                SoulFlutePackets.ReleaseUpdate::handle);
        registrar.playToClient(SoulFlutePackets.LevelUpdate.TYPE, SoulFlutePackets.LevelUpdate.CODEC,
                SoulFlutePackets.LevelUpdate::handle);
        registrar.playToClient(SoulFlutePackets.Open.TYPE, SoulFlutePackets.Open.CODEC, SoulFlutePackets.Open::handle);
        registrar.playToServer(SoulFlutePackets.Rename.TYPE, SoulFlutePackets.Rename.CODEC, SoulFlutePackets.Rename::handle);
        registrar.playToServer(SoulFlutePackets.Select.TYPE, SoulFlutePackets.Select.CODEC, SoulFlutePackets.Select::handle);
        registrar.playToServer(MobAttackPacket.TYPE, MobAttackPacket.STREAM_CODEC, MobAttackPacket::handle);
        registrar.playToServer(ErsTamableTrackFoodPacket.TYPE, ErsTamableTrackFoodPacket.STREAM_CODEC, ErsTamableTrackFoodPacket::handle);
        registrar.playToServer(VehicleDivePacket.TYPE, VehicleDivePacket.STREAM_CODEC, VehicleDivePacket::handle);
        registrar.playToServer(VehicleSprintPacket.TYPE, VehicleSprintPacket.STREAM_CODEC, VehicleSprintPacket::handle);
        registrar.playToServer(VehicleJumpInWaterPacket.TYPE, VehicleJumpInWaterPacket.STREAM_CODEC, VehicleJumpInWaterPacket::handle);
        registrar.playToServer(VehicleFlightControlPacket.TYPE, VehicleFlightControlPacket.STREAM_CODEC, VehicleFlightControlPacket::handle);
        registrar.playToServer(DuxDiveLandingPacket.TYPE, DuxDiveLandingPacket.STREAM_CODEC, DuxDiveLandingPacket::handle);
        registrar.playToServer(MobPositionRiderPacket.TYPE, MobPositionRiderPacket.STREAM_CODEC, MobPositionRiderPacket::handle);
        registrar.playBidirectional(MobTurnPacket.TYPE, MobTurnPacket.STREAM_CODEC, MobTurnPacket::handle);
    }
}
