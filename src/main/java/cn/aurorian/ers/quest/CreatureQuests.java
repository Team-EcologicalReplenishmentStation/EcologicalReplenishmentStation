package cn.aurorian.ers.quest;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.entity.Breedable;
import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.init.ErsEntityRegistry;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.item.egg.ErsEgg;
import cn.aurorian.ers.quest.CreatureQuest.Kind;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import java.util.stream.Collectors;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public final class CreatureQuests {
    private CreatureQuests() {}

    // Resolve holders only after both mods have registered their items and entities.
    private static final class Targets {
        static final Set<ResourceLocation> HATCHABLE = ErsItems.ITEMS.getEntries().stream()
                .map(holder -> holder.get())
                .filter(item -> item instanceof ErsEgg<?>)
                .map(item -> ((ErsEgg<?>) item).getHatchlingType())
                .map(BuiltInRegistries.ENTITY_TYPE::getKey)
                .collect(Collectors.toUnmodifiableSet());
        static final Set<ResourceLocation> ALL = ErsEntityRegistry.mobIds();

        static boolean accepts(Kind kind, ResourceLocation id) {
            return switch (kind) {
                case HUNT, OBSERVE -> true;
                case REPRODUCE -> HATCHABLE.contains(id) || ErsEntityRegistry.supports(id, Breedable.class);
                case FEED -> ErsEntityRegistry.supports(id, Feedable.class);
            };
        }
    }

    public static int refreshAll(ServerPlayer player) {
        var current = player.getData(ErsAttachments.QUESTS).rows();
        List<CreatureQuest> quests = new ArrayList<>(current);
        Set<Kind> missing = EnumSet.allOf(Kind.class);
        List<Integer> rows = new ArrayList<>();
        for (int i = 0; i < CreatureQuest.ROWS; i++) {
            if (i < current.size() && current.get(i).canClaim()) {
                missing.remove(current.get(i).kind());
            } else {
                rows.add(i);
                if (i < quests.size()) quests.set(i, null);
                else quests.add(null);
            }
        }
        if (rows.isEmpty()) return 0;
        FOCUS.remove(player);
        Kind[] kinds = Kind.values();
        int refreshed = rows.size();
        for (int i = refreshed; i > 0; i--) {
            int row = rows.remove(player.getRandom().nextInt(i));
            Kind kind = missing.isEmpty() ? kinds[player.getRandom().nextInt(kinds.length)] : missing.iterator().next();
            missing.remove(kind);
            quests.set(row, draw(player, kind, quests));
        }
        player.setData(ErsAttachments.QUESTS, new QuestBoard(quests));
        return refreshed;
    }

    private static CreatureQuest draw(ServerPlayer player, Kind kind, List<CreatureQuest> existing) {
        var choices = Targets.ALL.stream().filter(id -> Targets.accepts(kind, id))
                .filter(id -> existing.stream().noneMatch(q -> q != null && q.kind() == kind && id.equals(q.target())))
                .toList();
        return new CreatureQuest(kind, choices.get(player.getRandom().nextInt(choices.size())),
                player.getData(ErsAttachments.QUEST_CLOCK).nextDeadline(), false, false);
    }

    private static final ResourceKey<LootTable> REWARD = ResourceKey.create(
            Registries.LOOT_TABLE, EcologicalReplenishmentStation.prefix("gameplay/creature_quest"));

    public static void click(ServerPlayer player, int row, boolean refresh) {
        var board = player.getData(ErsAttachments.QUESTS);
        var quests = board.rows();
        if (player.isSpectator() || !player.isAlive() || row < 0 || row >= quests.size()) return;
        var quest = quests.get(row);
        if (refresh) {
            if (!quest.canRefresh(player.getData(ErsAttachments.QUEST_CLOCK))) return;
            Kind[] kinds = Kind.values();
            Kind next = quests.stream().filter(q -> q.kind() == quest.kind()).count() == 1
                    ? quest.kind() : kinds[player.getRandom().nextInt(kinds.length)];
            var updated = board.replace(row, draw(player, next, quests));
            player.setData(ErsAttachments.QUESTS, updated);
            return;
        }
        if (!quest.canClaim()) return;
        var table = player.serverLevel().getServer().reloadableRegistries().getLootTable(REWARD);
        var rewards = table.getRandomItems(new LootParams.Builder(player.serverLevel()).create(LootContextParamSets.EMPTY));
        player.setData(ErsAttachments.QUESTS, board.replace(row, quest.claim()));
        int level = player.getData(ErsAttachments.TAMING_LEVEL);
        if (level < Integer.MAX_VALUE) ErsAttachments.setTamingLevel(player, level + 1);
        for (var stack : rewards) {
            if (!player.addItem(stack)) player.drop(stack, false);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ErsAttachments.setTamingLevel(player, player.getData(ErsAttachments.TAMING_LEVEL));
        if (player.getData(ErsAttachments.QUESTS).rows().isEmpty()) refreshAll(player);
    }

    private static void complete(Player actor, Kind kind, EntityType<?> type) {
        if (!(actor instanceof ServerPlayer player) || player.isSpectator()) return;
        var board = player.getData(ErsAttachments.QUESTS);
        var quests = board.rows();
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        for (int i = 0; i < quests.size(); i++) {
            var quest = quests.get(i);
            if (quest.completed() || quest.kind() != kind || !quest.target().equals(id)) continue;
            player.setData(ErsAttachments.QUESTS, board.replace(i, quest.finish()));
            player.displayClientMessage(Component.translatable("gui.ers.quests.done",
                    Component.translatable("gui.ers.quests." + quest.action()), type.getDescription()), true);
            return;
        }
    }

    public static void fed(Player player, EntityType<?> type) {
        complete(player, Kind.FEED, type);
    }

    public static void placedEgg(Player player, ErsEgg<?> egg) {
        complete(player, Kind.REPRODUCE, egg.getHatchlingType());
    }

    public static void bred(ServerPlayer player, EntityType<?> type) {
        if (player != null && ErsEntityRegistry.supports(BuiltInRegistries.ENTITY_TYPE.getKey(type), Breedable.class)) {
            complete(player, Kind.REPRODUCE, type);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void killed(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            complete(player, Kind.HUNT, event.getEntity().getType());
        }
    }

    private static final Map<ServerPlayer, Observation> FOCUS = new WeakHashMap<>();
    private static final int OBSERVE_RANGE = 32;

    @SubscribeEvent
    public static void tickCooldown(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(ErsAttachments.QUESTS)) return;
        var clock = player.getData(ErsAttachments.QUEST_CLOCK);
        long soonest = Long.MAX_VALUE;
        for (var quest : player.getData(ErsAttachments.QUESTS).rows()) {
            long left = clock.remaining(quest.refreshAt());
            if (left > 0) soonest = Math.min(soonest, left);
        }
        if (soonest == Long.MAX_VALUE) return;
        clock.advance();
        if (soonest == 1 || clock.ticks() % 20 == 0) player.syncData(ErsAttachments.QUEST_CLOCK);
    }

    @SubscribeEvent
    public static void observe(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator() || !player.hasData(ErsAttachments.QUESTS)) {
            FOCUS.remove(player);
            return;
        }
        var quests = player.getData(ErsAttachments.QUESTS).rows();
        if (quests.stream().noneMatch(q -> q.kind() == Kind.OBSERVE && !q.completed())) {
            FOCUS.remove(player);
            return;
        }
        LivingEntity target = aimedAt(player);
        if (target == null) {
            FOCUS.remove(player);
            return;
        }
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        if (quests.stream().noneMatch(q -> q.kind() == Kind.OBSERVE && !q.completed() && q.target().equals(id))) {
            FOCUS.remove(player);
            return;
        }
        if (FOCUS.computeIfAbsent(player, unused -> new Observation()).lookAt(target.getUUID())) {
            FOCUS.remove(player);
            complete(player, Kind.OBSERVE, target.getType());
        }
    }

    private static LivingEntity aimedAt(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = player.pick(OBSERVE_RANGE, 1, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(player, start, end,
                player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                e -> !e.isSpectator() && e.isPickable(), start.distanceToSqr(end));
        if (hit == null) return null;
        Entity target = hit.getEntity();
        if (target instanceof SubHitboxEntity part) target = part.getParent();
        return target instanceof LivingEntity living && living.isAlive() ? living : null;
    }
}
