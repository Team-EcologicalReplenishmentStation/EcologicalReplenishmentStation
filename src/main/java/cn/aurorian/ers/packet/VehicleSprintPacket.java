package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.init.ErsMobEffects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class VehicleSprintPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<VehicleSprintPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("vehicle_sprint_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, VehicleSprintPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(VehicleSprintPacket::encode, VehicleSprintPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final boolean sprint;
    private final int entityId;

    public VehicleSprintPacket(int entityId, boolean diving) {
        this.entityId = entityId;
        this.sprint = diving;
    }

    public VehicleSprintPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.sprint = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(sprint);
    }

    public static VehicleSprintPacket decode(FriendlyByteBuf buf) {
        return new VehicleSprintPacket(buf.readInt(), buf.readBoolean());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) ctx.player();
                if (player != null) {
                    Entity entity = player.level().getEntity(entityId);
                    if (entity instanceof ErsTamableVehicle<?> vehicle) {
                        if (vehicle.hasEffect(ErsMobEffects.FRACTURE)) return;
                        // Store the riding sprint state on the vehicle itself. The rider may have
                        // fracture, which intentionally prevents the player's own sprint state.
                        entity.setSprinting(sprint);
                        player.setSprinting(false);
                    }
                }

            }
        });
    }
}
