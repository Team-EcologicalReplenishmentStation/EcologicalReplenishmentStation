package cn.aurorian.ers.guide;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.guide.RegisterRidingGuideEvent;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.packet.GuidePackets.State;
import cn.aurorian.ers.packet.GuidePackets.Update;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public final class GuideTracking {
    private static final Map<ServerPlayer, GuideTracking> ACTIVE = new HashMap<>();
    private static final Map<ServerPlayer, Integer> LAST_SEARCH = new HashMap<>();
    private static Map<ResourceLocation, RegisterRidingGuideEvent.Entry<?>> entries;

    private final ResourceLocation species;
    private final EntityType<?> type;
    private final ServerLevel level;
    private HabitatSearch search;
    private UUID target;
    private BlockPos position;
    private int missingTicks;

    private GuideTracking(ServerPlayer player, ResourceLocation species, EntityType<?> type) {
        this.species = species;
        this.type = type;
        level = player.serverLevel();
    }

    public static void toggle(ServerPlayer player, ResourceLocation species) {
        if (!player.isAlive() || player.isSpectator() || !player.isHolding(ErsItems.RIDING_GUIDE.get())) return;
        var current = ACTIVE.get(player);
        if (current != null && current.species.equals(species)) {
            current.finish(player, State.CANCELLED);
            return;
        }
        int now = player.server.getTickCount();
        if (now - LAST_SEARCH.getOrDefault(player, now - 5) < 5) return;
        LAST_SEARCH.put(player, now);
        if (entries == null) entries = RegisterRidingGuideEvent.collect();
        var entry = entries.get(species);
        if (entry == null) {
            ACTIVE.remove(player);
            PacketDistributor.sendToPlayer(player, new Update(species, player.level().dimension().location(),
                    State.UNAVAILABLE, BlockPos.ZERO));
            return;
        }
        int peak = ErsAttachments.peakTamingLevel(player);
        if (peak < entry.requiredLevel()) {
            player.displayClientMessage(Component.translatable("gui.ers.riding_guide.track.locked",
                    entry.requiredLevel(), peak), true);
            return;
        }
        int balance = player.getData(ErsAttachments.TAMING_LEVEL);
        if (balance < 1) {
            player.displayClientMessage(Component.translatable("gui.ers.riding_guide.track.insufficient"), true);
            return;
        }
        // Reserve one level. Only the active request can refund it in finish().
        ErsAttachments.setTamingLevel(player, balance - 1);
        var track = new GuideTracking(player, species, entry.type());
        ACTIVE.put(player, track);
        var nearest = track.level.getEntities(entry.type(), GuideTracking::wild).stream()
                .min(Comparator.comparingDouble(entity -> player.distanceToSqr(entity)));
        if (nearest.isPresent()) {
            track.follow(player, nearest.get());
        } else {
            if (!track.level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                track.finish(player, State.DISABLED);
                return;
            }
            track.search = new HabitatSearch(track.level, track.type, player.blockPosition());
            if (track.search.hasHabitat()) track.send(player, State.SEARCHING);
            else track.finish(player, State.NO_HABITAT);
        }
    }

    private static boolean wild(Entity entity) {
        return entity instanceof Mob mob && mob.isAlive() && !mob.isRemoved()
                && !(mob instanceof ErsTamable<?> ers && ers.isSoul())
                && !(mob instanceof TamableAnimal animal && animal.isTame())
                && !(mob instanceof OwnableEntity owned && owned.getOwnerUUID() != null);
    }

    private void follow(ServerPlayer player, Entity entity) {
        search = null;
        target = entity.getUUID();
        position = entity.blockPosition();
        send(player, State.WILD);
    }

    private void send(ServerPlayer player, State state) {
        PacketDistributor.sendToPlayer(player, new Update(species, level.dimension().location(), state,
                position == null ? BlockPos.ZERO : position));
    }

    private void finish(ServerPlayer player, State state) {
        if (!ACTIVE.remove(player, this)) return;
        if (state == State.DISABLED || state == State.NO_HABITAT || state == State.NOT_FOUND
                || state == State.SPAWN_FAILED || state == State.LOST) {
            int balance = player.getData(ErsAttachments.TAMING_LEVEL);
            if (balance < Integer.MAX_VALUE) ErsAttachments.setTamingLevel(player, balance + 1);
        }
        send(player, state);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var track = ACTIVE.get(player);
        if (track == null) return;
        if (player.level() != track.level || !player.isAlive() || player.isSpectator()) {
            track.finish(player, State.CANCELLED);
        } else if (track.target != null) {
            if (player.tickCount % 5 == 0) track.updateTarget(player);
        } else if (track.position == null) {
            track.position = track.search.next();
            if (track.position != null) track.send(player, State.HABITAT);
            else if (track.search.exhausted()) track.finish(player, State.NOT_FOUND);
        } else {
            track.approach(player);
        }
    }

    private void updateTarget(ServerPlayer player) {
        var entity = level.getEntity(target);
        if (entity == null) {
            // An unloaded animal remains a last-known position, never a request to spawn another one.
            if (level.isPositionEntityTicking(position) && (missingTicks += 5) >= 60) finish(player, State.LOST);
            return;
        }
        missingTicks = 0;
        if (entity.getType() != type || !wild(entity)) {
            finish(player, State.LOST);
        } else if (player.distanceToSqr(entity) <= 12 * 12) {
            finish(player, State.ARRIVED);
        } else if (!position.equals(entity.blockPosition())) {
            position = entity.blockPosition();
            send(player, State.WILD);
        }
    }

    private void approach(ServerPlayer player) {
        double dx = player.getX() - position.getX(), dz = player.getZ() - position.getZ();
        int range = Math.min(128, type.getCategory().getDespawnDistance()) - 8;
        if (dx * dx + dz * dz > range * range || !level.isPositionEntityTicking(position)) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            finish(player, State.DISABLED);
            return;
        }
        if (!search.spawningGroup() && (!search.started() || player.tickCount % 20 == 0)) {
            var nearby = level.getEntitiesOfClass(Mob.class, new AABB(position).inflate(48, 128, 48),
                    mob -> mob.getType() == type && wild(mob));
            if (!nearby.isEmpty()) {
                follow(player, nearby.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElseThrow());
                return;
            }
        }
        var mob = search.trySpawn(player, position);
        if (mob != null) follow(player, mob);
        else if (search.failed()) finish(player, State.SPAWN_FAILED);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ACTIVE.remove(player);
            LAST_SEARCH.remove(player);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer player) {
            var track = ACTIVE.remove(player);
            LAST_SEARCH.remove(player);
            if (track != null && event.getEntity() instanceof ServerPlayer next) track.send(next, State.CANCELLED);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        ACTIVE.clear();
        LAST_SEARCH.clear();
        entries = null;
    }
}
