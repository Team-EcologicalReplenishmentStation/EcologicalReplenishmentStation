package cn.aurorian.ers.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.joml.Vector3d;
import software.bernie.geckolib.constant.dataticket.SerializableDataTicket;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ErsDataTickets {
    public static final SerializableDataTicket<Vector3d> SADDLE_POS =
            GeckoLibUtil.addDataTicket(new SerializableDataTicket<>("ers:saddle_pos", Vector3d.class) {
                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, Vector3d> streamCodec() {
                    return StreamCodec.composite(
                            ByteBufCodecs.DOUBLE, Vector3d::x,
                            ByteBufCodecs.DOUBLE, Vector3d::y,
                            ByteBufCodecs.DOUBLE, Vector3d::z,
                            Vector3d::new);
                }
            });

    public static void register() {}
}
