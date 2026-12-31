package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3f;

public class ErsTamableTrackFoodPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<ErsTamableTrackFoodPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("ers_tamable_track_food_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ErsTamableTrackFoodPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(ErsTamableTrackFoodPacket::encode, ErsTamableTrackFoodPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;
    private final Vector3f foodPosition;

    public ErsTamableTrackFoodPacket(int entityId, Vector3f foodPosition) {
        this.entityId = entityId;
        this.foodPosition = foodPosition;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeVector3f(foodPosition);
    }

    public static ErsTamableTrackFoodPacket decode(FriendlyByteBuf buf) {
        return new ErsTamableTrackFoodPacket(buf.readInt(), buf.readVector3f());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player
                    && player.level().getEntity(entityId) instanceof ErsTamable<?> entity) {
                entity.setFoodPosition(foodPosition);
            }
        });

    }
}
