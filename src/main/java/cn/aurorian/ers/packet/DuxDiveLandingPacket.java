package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class DuxDiveLandingPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<DuxDiveLandingPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("dux_dive_landing_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, DuxDiveLandingPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(DuxDiveLandingPacket::encode, DuxDiveLandingPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;

    public DuxDiveLandingPacket(int entityId) {
        this.entityId = entityId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }

    public static DuxDiveLandingPacket decode(FriendlyByteBuf buf) {
        return new DuxDiveLandingPacket(buf.readInt());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(entityId);
            if (entity instanceof PterochirusDuxEntity dux) {
                dux.handleDiveLandingImpact(player);
            }
        });

    }
}
