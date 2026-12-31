package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3f;

public class MobPositionRiderPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<MobPositionRiderPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("mob_position_rider_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, MobPositionRiderPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(MobPositionRiderPacket::encode, MobPositionRiderPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;
    private final Vector3f riderPosition;

    public MobPositionRiderPacket(int entityId, Vector3f riderPosition) {
        this.entityId = entityId;
        this.riderPosition = riderPosition;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeVector3f(riderPosition);
    }

    public static MobPositionRiderPacket decode(FriendlyByteBuf buf) {
        return new MobPositionRiderPacket(buf.readInt(), buf.readVector3f());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player
                    && player.level().getEntity(entityId) instanceof ErsTamableVehicle<?> entity) {
                entity.setRiderPos(new BlockPos((int) riderPosition.x, (int) riderPosition.y, (int) riderPosition.z));
            }
        });

    }
}
