package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class VehicleJumpInWaterPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<VehicleJumpInWaterPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("vehicle_jump_in_water_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, VehicleJumpInWaterPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(VehicleJumpInWaterPacket::encode, VehicleJumpInWaterPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;

    public VehicleJumpInWaterPacket(int entityId) {
        this.entityId = entityId;
    }

    public VehicleJumpInWaterPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }

    public static VehicleJumpInWaterPacket decode(FriendlyByteBuf buf) {
        return new VehicleJumpInWaterPacket(buf.readInt());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) ctx.player();
                if (player != null) {
                    Entity entity = player.level().getEntity(entityId);
                    if (entity instanceof ErsTamableVehicle<?> tamable) {
                        tamable.setSwimState(3);
                    }
                }

            }
        });
    }
}
