package cn.aurorian.ers.packet;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.quest.CreatureQuests;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record QuestClickPacket(int row, boolean refresh) implements CustomPacketPayload {
    public static final Type<QuestClickPacket> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("quest_click"));
    public static final StreamCodec<RegistryFriendlyByteBuf, QuestClickPacket> CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.row);
                buf.writeBoolean(packet.refresh);
            }, buf -> new QuestClickPacket(buf.readVarInt(), buf.readBoolean()));

    @Override
    public Type<QuestClickPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) CreatureQuests.click(player, row, refresh);
        });
    }
}
