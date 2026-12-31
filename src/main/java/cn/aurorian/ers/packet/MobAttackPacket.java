package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class MobAttackPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<MobAttackPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("mob_attack_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, MobAttackPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(MobAttackPacket::encode, MobAttackPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;
    private final int attackId;

    public MobAttackPacket(int entityId, int attackId) {
        this.entityId = entityId;
        this.attackId = attackId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(attackId);
    }

    public static MobAttackPacket decode(FriendlyByteBuf buf) {
        return new MobAttackPacket(buf.readInt(), buf.readInt());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player
                    && player.level().getEntity(entityId) instanceof ErsTamableVehicle<?> tamable) {

                switch (this.attackId) {
                    case 1:
                        tamable.executeDefaultAttackType();
                        break;
                    case 2:
                        tamable.executeSpecialAttackType();
                        break;
                    case 3:
                        tamable.executeJudgementAttackType();
                        break;
                    case 4:
                        tamable.executeTurnAttackType();
                        break;
                    case 5:
                        tamable.executeJumpAttackType();
                        break;
                    default:
                        break;
                }
            }
        });

    }
}
