package cn.aurorian.ers.packet;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.SoulFluteScreen;
import cn.aurorian.ers.item.soul.SoulFlute;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class SoulFlutePackets {
    private SoulFlutePackets() {}

    public enum Action { FAVORITE, UPGRADE, INVENTORY, QUICK, RELEASE, CANCEL_RELEASE }

    public record Open(CompoundTag menu) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("soul_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.of(
                (buf, packet) -> buf.writeNbt(packet.menu), buf -> new Open(buf.readNbt()));

        @Override
        public Type<Open> type() {
            return TYPE;
        }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> SoulFluteScreen.open(menu));
        }
    }

    public record LevelUpdate(UUID id, int level, int balance) implements CustomPacketPayload {
        public static final Type<LevelUpdate> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("soul_level"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LevelUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> {
                    buf.writeUUID(packet.id);
                    buf.writeVarInt(packet.level);
                    buf.writeVarInt(packet.balance);
                }, buf -> new LevelUpdate(buf.readUUID(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<LevelUpdate> type() {
            return TYPE;
        }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> SoulFluteScreen.updateLevel(id, level, balance));
        }
    }

    // Positive seconds count down, zero cancels, -1 removes the entry.
    public record ReleaseUpdate(UUID id, int seconds) implements CustomPacketPayload {
        public static final Type<ReleaseUpdate> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("soul_release"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ReleaseUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> {
                    buf.writeUUID(packet.id);
                    buf.writeVarInt(packet.seconds);
                }, buf -> new ReleaseUpdate(buf.readUUID(), buf.readVarInt()));

        @Override
        public Type<ReleaseUpdate> type() {
            return TYPE;
        }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> SoulFluteScreen.updateRelease(id, seconds));
        }
    }

    public record Rename(UUID id, String name) implements CustomPacketPayload {
        public static final int MAX_LENGTH = 32;
        public static final Type<Rename> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("soul_rename"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Rename> CODEC = StreamCodec.of(
                (buf, packet) -> {
                    buf.writeUUID(packet.id);
                    buf.writeUtf(packet.name, MAX_LENGTH);
                }, buf -> new Rename(buf.readUUID(), buf.readUtf(MAX_LENGTH)));

        @Override
        public Type<Rename> type() {
            return TYPE;
        }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) SoulFlute.rename(player, id, name);
            });
        }
    }

    public record Select(UUID id, Action action) implements CustomPacketPayload {
        public static final Type<Select> TYPE = new Type<>(EcologicalReplenishmentStation.prefix("soul_select"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Select> CODEC = StreamCodec.of(
                (buf, packet) -> {
                    buf.writeUUID(packet.id);
                    buf.writeEnum(packet.action);
                }, buf -> new Select(buf.readUUID(), buf.readEnum(Action.class)));

        @Override
        public Type<Select> type() {
            return TYPE;
        }

        public void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) SoulFlute.act(player, id, action);
            });
        }
    }
}
