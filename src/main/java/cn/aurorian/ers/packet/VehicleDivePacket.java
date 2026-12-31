package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class VehicleDivePacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<VehicleDivePacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("vehicle_dive_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, VehicleDivePacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(VehicleDivePacket::encode, VehicleDivePacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final boolean diving;
    private final int entityId;

    public VehicleDivePacket(int entityId, boolean diving) {
        this.entityId = entityId;
        this.diving = diving;
    }

    public VehicleDivePacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.diving = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(diving);
    }

    public static VehicleDivePacket decode(FriendlyByteBuf buf) {
        return new VehicleDivePacket(buf.readInt(), buf.readBoolean());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) ctx.player();
                if (player != null) {
                    Entity entity = player.level().getEntity(entityId);
                    if (entity instanceof ErsTamableVehicle<?> tamable) {
                        tamable.onDiveKeyUpdate(diving);
                        if (diving) tamable.setSwimState(2);
                    }
                }

            }
        });
    }
}
