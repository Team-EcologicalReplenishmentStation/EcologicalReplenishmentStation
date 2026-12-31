package cn.aurorian.ers.packet;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.GuideWaypoint;
import cn.aurorian.ers.guide.GuideTracking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class GuidePackets {
    private GuidePackets() {}

    public enum State { SEARCHING, HABITAT, WILD, CANCELLED, ARRIVED, LOST, NO_HABITAT, NOT_FOUND, DISABLED, UNAVAILABLE, SPAWN_FAILED }

    public record Toggle(ResourceLocation species) implements CustomPacketPayload {
        public static final Type<Toggle> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("guide_toggle"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Toggle> CODEC = StreamCodec.of(
                (buf, msg) -> buf.writeResourceLocation(msg.species), buf -> new Toggle(buf.readResourceLocation()));

        @Override public Type<Toggle> type() { return TYPE; }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) GuideTracking.toggle(player, species);
            });
        }
    }

    public record Update(ResourceLocation species, ResourceLocation dimension, State state, BlockPos pos)
            implements CustomPacketPayload {
        public static final Type<Update> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("guide_update"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Update> CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeResourceLocation(msg.species);
                    buf.writeResourceLocation(msg.dimension);
                    buf.writeEnum(msg.state);
                    buf.writeBlockPos(msg.pos);
                }, buf -> new Update(buf.readResourceLocation(), buf.readResourceLocation(),
                        buf.readEnum(State.class), buf.readBlockPos()));

        @Override public Type<Update> type() { return TYPE; }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> GuideWaypoint.update(this));
        }
    }
}
