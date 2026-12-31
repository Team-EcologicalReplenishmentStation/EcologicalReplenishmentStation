package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class VehicleFlightControlPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<VehicleFlightControlPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("vehicle_flight_control_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, VehicleFlightControlPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(VehicleFlightControlPacket::encode, VehicleFlightControlPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;
    private final int verticalInput;

    public VehicleFlightControlPacket(int entityId, int verticalInput) {
        this.entityId = entityId;
        this.verticalInput = Mth.clamp(verticalInput, -1, 1);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(verticalInput);
    }

    public static VehicleFlightControlPacket decode(FriendlyByteBuf buf) {
        return new VehicleFlightControlPacket(buf.readInt(), buf.readInt());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) ctx.player();
                if (player != null) {
                    Entity entity = player.level().getEntity(entityId);
                    if (entity instanceof ErsFlyableVehicle<?> vehicle) {
                        vehicle.onFlightKeyUpdate(verticalInput);
                    }
                }
            }

        });
    }
}
