package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.quest.CreatureQuest;
import cn.aurorian.ers.quest.QuestBoard;
import cn.aurorian.ers.quest.QuestClock;
import java.util.List;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ErsAttachments {
    private ErsAttachments() {}

    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EcologicalReplenishmentStation.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TAMING_LEVEL = TYPES.register(
            "taming_level", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.intRange(0, Integer.MAX_VALUE))
                    .copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PEAK_TAMING_LEVEL = TYPES.register(
            "peak_taming_level", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.intRange(0, Integer.MAX_VALUE))
                    .copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.VAR_INT)
                    .build());

    public static int peakTamingLevel(Player player) {
        return Math.max(player.getData(PEAK_TAMING_LEVEL), player.getData(TAMING_LEVEL));
    }

    public static void setTamingLevel(ServerPlayer player, int level) {
        // Include the pre-spend balance for saves created before peak levels were recorded.
        int peak = Math.max(peakTamingLevel(player), level);
        if (peak > player.getData(PEAK_TAMING_LEVEL)) player.setData(PEAK_TAMING_LEVEL, peak);
        if (level != player.getData(TAMING_LEVEL)) player.setData(TAMING_LEVEL, level);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<QuestBoard>> QUESTS =
            TYPES.register("creature_quests", () -> AttachmentType.builder(() -> new QuestBoard(List.of()))
                    .serialize(CreatureQuest.CODEC.xmap(QuestBoard::new, QuestBoard::rows))
                    .copyOnDeath()
                    .sync(QuestBoard.SYNC)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<QuestClock>> QUEST_CLOCK =
            TYPES.register("quest_clock", () -> AttachmentType.builder(() -> new QuestClock(0))
                    .serialize(Codec.LONG.xmap(QuestClock::new, QuestClock::ticks))
                    .copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient,
                            ByteBufCodecs.VAR_LONG.map(QuestClock::new, QuestClock::ticks))
                    .build());

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
