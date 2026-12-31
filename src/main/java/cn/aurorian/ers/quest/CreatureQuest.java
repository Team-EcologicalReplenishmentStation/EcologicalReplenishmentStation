package cn.aurorian.ers.quest;

import cn.aurorian.ers.entity.Breedable;
import cn.aurorian.ers.init.ErsEntityRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public record CreatureQuest(Kind kind, ResourceLocation target, long refreshAt, boolean completed, boolean claimed) {
    public static final int ROWS = 6;

    public CreatureQuest(Kind kind, ResourceLocation target) {
        this(kind, target, 0, false, false);
    }

    public CreatureQuest finish() {
        return new CreatureQuest(kind, target, refreshAt, true, claimed);
    }

    public CreatureQuest claim() {
        return new CreatureQuest(kind, target, refreshAt, completed, true);
    }

    public boolean canClaim() {
        return completed() && !claimed;
    }

    public boolean canRefresh(QuestClock clock) {
        return !canClaim() && clock.remaining(refreshAt) == 0;
    }

    public enum Kind implements StringRepresentable {
        HUNT("hunt"), OBSERVE("observe"), FEED("feed"), REPRODUCE("reproduce");

        private final String key;

        Kind(String key) {
            this.key = key;
        }

        @Override
        public String getSerializedName() {
            return key;
        }
    }

    public String action() {
        if (kind == Kind.REPRODUCE) return ErsEntityRegistry.supports(target, Breedable.class) ? "breed" : "hatch";
        return kind.getSerializedName();
    }

    private static final Codec<CreatureQuest> CURRENT = RecordCodecBuilder.create(instance ->
            instance.group(
                    StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(CreatureQuest::kind),
                    ResourceLocation.CODEC.fieldOf("target").forGetter(CreatureQuest::target),
                    Codec.LONG.optionalFieldOf("online_refresh_at", 0L).forGetter(CreatureQuest::refreshAt),
                    Codec.BOOL.fieldOf("completed").forGetter(CreatureQuest::completed),
                    Codec.BOOL.fieldOf("claimed").forGetter(CreatureQuest::claimed)
            ).apply(instance, CreatureQuest::new));

    // Old saves only recorded the world time after completion. Start a fresh online cooldown once.
    private static final Codec<CreatureQuest> LEGACY = RecordCodecBuilder.create(instance ->
            instance.group(
                    StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(CreatureQuest::kind),
                    ResourceLocation.CODEC.fieldOf("target").forGetter(CreatureQuest::target),
                    Codec.LONG.fieldOf("refresh_at").forGetter(CreatureQuest::refreshAt),
                    Codec.BOOL.fieldOf("claimed").forGetter(CreatureQuest::claimed)
            ).apply(instance, (kind, target, oldTime, claimed) ->
                    new CreatureQuest(kind, target, 0, oldTime > 0, claimed)));

    public static final Codec<List<CreatureQuest>> CODEC = Codec.withAlternative(CURRENT, LEGACY).listOf();

    static final StreamCodec<RegistryFriendlyByteBuf, CreatureQuest> ROW_CODEC =
            StreamCodec.<RegistryFriendlyByteBuf, CreatureQuest>of((buf, quest) -> {
                buf.writeEnum(quest.kind);
                buf.writeResourceLocation(quest.target);
                buf.writeVarLong(quest.refreshAt);
                buf.writeBoolean(quest.completed);
                buf.writeBoolean(quest.claimed);
            }, buf -> new CreatureQuest(buf.readEnum(Kind.class), buf.readResourceLocation(), buf.readVarLong(),
                    buf.readBoolean(), buf.readBoolean()));

    public static final StreamCodec<RegistryFriendlyByteBuf, List<CreatureQuest>> STREAM_CODEC =
            ROW_CODEC.apply(ByteBufCodecs.list(ROWS));
}
