package cn.aurorian.ers.packet;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.MobRotDirection;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * 生物转向网络数据包。
 *
 * <p>用于同步坐骑生物的转向状态。当玩家控制坐骑转向时， 此数据包会在客户端和服务器之间传递，确保所有玩家看到一致的转向动画。
 *
 * <p>数据包包含：
 *
 * <ul>
 *   <li>实体ID
 *   <li>转向方向（向左/向右/无）
 *   <li>是否为大幅转向
 * </ul>
 *
 * @author mlus
 * @version 1.2.0-alpha
 * @see MobRotDirection
 * @see ErsTamableVehicle
 */
public class MobTurnPacket implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final Type<MobTurnPacket> TYPE = new Type<>(cn.aurorian.ers.EcologicalReplenishmentStation.prefix("mob_turn_packet"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, MobTurnPacket> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.ofMember(MobTurnPacket::encode, MobTurnPacket::decode);

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }

    /** 转向方向 */
    private final MobRotDirection direction;

    /** 实体ID */
    private final int entityId;

    /**
     * 构造转向数据包。
     *
     * @param entityId 实体ID
     * @param diving 转向方向
     */
    public MobTurnPacket(int entityId, MobRotDirection diving) {
        this.entityId = entityId;
        this.direction = diving;
    }

    /**
     * 从字节缓冲读取数据包。
     *
     * @param buf 字节缓冲区
     */
    public MobTurnPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.direction = MobRotDirection.of(MobRotDirection.RotDirection.values()[buf.readInt()], buf.readBoolean());
    }

    /**
     * 将数据包编码到字节缓冲。
     *
     * @param buf 字节缓冲区
     */
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(direction.getDirection().ordinal());
        buf.writeBoolean(direction.isLargeTurn());
    }

    /**
     * 从字节缓冲解码数据包。
     *
     * @param buf 字节缓冲区
     * @return 解码后的数据包
     */
    public static MobTurnPacket decode(FriendlyByteBuf buf) {
        return new MobTurnPacket(
                buf.readInt(),
                MobRotDirection.of(MobRotDirection.RotDirection.values()[buf.readInt()], buf.readBoolean()));
    }

    /**
     * 处理接收到的数据包。
     *
     * @param ctx 网络事件上下文提供者
     */
    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer)) {
                Entity entity = Minecraft.getInstance().level.getEntity(entityId);
                if (entity instanceof ErsTamableVehicle<?> rideable) {
                    rideable.setRotDirection(direction);
                }

            } else {
                Entity entity = ctx.player().level().getEntity(entityId);
                if (entity instanceof ErsTamableVehicle<?> rideable
                        && rideable.getControllingPassenger() == ctx.player()) {
                    rideable.setRotDirection(direction);
                }
            }
        });
    }
}
