package cn.aurorian.ers.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Server-thread search. Sample generator biomes without requesting any remote chunks. */
final class HabitatSearch {
    private static final int MIN_RADIUS = 2001; // Allow for rounding to block coordinates.
    private static final int MAX_RADIUS = 16384;
    private static final int COLUMNS = 2048;
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
    private final ServerLevel level;
    private final EntityType<?> type;
    private final BlockPos origin;
    private final Map<Holder<Biome>, List<SpawnerData>> biomes = new HashMap<>();
    private final double startAngle;
    private final boolean water;
    private int radius = MIN_RADIUS;
    private int point;
    private int ringSize = ringSize(MIN_RADIUS);
    private int column;
    private final List<Mob> group = new ArrayList<>();
    private SpawnGroupData groupData;
    private BlockPos groupCenter;
    private int groupSize;
    private int groupColumn;

    HabitatSearch(ServerLevel level, EntityType<?> type, BlockPos origin) {
        this.level = level;
        this.type = type;
        this.origin = origin;
        water = SpawnPlacements.getPlacementType(type) == SpawnPlacementTypes.IN_WATER;
        startAngle = level.random.nextDouble() * Math.PI * 2;
        for (var biome : level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes()) {
            var entries = biome.value().getMobSettings().getMobs(type.getCategory()).unwrap().stream()
                    .filter(spawn -> spawn.type == type && spawn.getWeight().asInt() > 0).toList();
            if (!entries.isEmpty()) biomes.put(biome, entries);
        }
    }

    boolean hasHabitat() { return !biomes.isEmpty(); }
    boolean exhausted() { return radius > MAX_RADIUS; }
    boolean started() { return column > 0; }
    boolean spawningGroup() { return !group.isEmpty(); }
    boolean failed() { return !spawningGroup() && column >= COLUMNS; }

    // Search nearby rings more densely. Bound the work even when a biome is very rare.
    private static int spacing(int radius) {
        return radius < 4096 ? 64 : radius < 8192 ? 128 : 192;
    }

    private static int ringSize(int radius) {
        return (int) Math.ceil(Math.TAU * radius / spacing(radius));
    }

    BlockPos next() {
        long deadline = System.nanoTime() + 750_000;
        int y = level.getSeaLevel();
        for (int i = 0; i < 256 && !exhausted(); i++) {
            double angle = startAngle + Math.TAU * point / ringSize;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * radius);
            if (++point == ringSize) {
                point = 0;
                radius += spacing(radius);
                ringSize = ringSize(radius);
            }
            var pos = new BlockPos(x, y, z);
            if (level.getWorldBorder().isWithinBounds(pos)
                    && biomes.containsKey(level.getUncachedNoiseBiome(QuartPos.fromBlock(x),
                            QuartPos.fromBlock(y), QuartPos.fromBlock(z)))) return pos;
            if (System.nanoTime() >= deadline) break;
        }
        return null;
    }

    Mob trySpawn(ServerPlayer player, BlockPos marker) {
        // Inspect the marker first, then nearby columns for a shore, open water or clear ground.
        long deadline = System.nanoTime() + 1_000_000;
        for (int i = 0; i < 12 && !failed() && (i == 0 || System.nanoTime() < deadline); i++) {
            // Once the first animal spawns, search a compact area around it across ticks.
            if (spawningGroup() && groupColumn >= 256) return group.getFirst();
            int index = spawningGroup() ? ++groupColumn : column++;
            BlockPos center = spawningGroup() ? groupCenter : marker;
            double angle = index * GOLDEN_ANGLE;
            double radius = Math.sqrt(index) * 0.7;
            int x = center.getX() + (int) Math.round(radius * Math.cos(angle));
            int z = center.getZ() + (int) Math.round(radius * Math.sin(angle));
            int pad = 2 + (int) Math.ceil(type.getWidth() / 2);
            if (!level.hasChunksAt(x - pad, z - pad, x + pad, z + pad)) continue;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int bottom = water ? level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) : top;
            int start = water ? top - 1 : top;
            if (spawningGroup()) {
                start = Math.min(start, center.getY() + 4);
                bottom = Math.max(bottom, center.getY() - 4);
            }
            for (int y = start; y >= bottom; y--) {
                var pos = new BlockPos(x, y, z);
                if (water && !level.getFluidState(pos).is(FluidTags.WATER)) continue;
                if (!water && SpawnPlacements.getPlacementType(type) == SpawnPlacementTypes.NO_RESTRICTIONS
                        && !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
                if (!level.isPositionEntityTicking(pos) || !level.getWorldBorder().isWithinBounds(pos)
                        || !biomes.containsKey(level.getBiome(pos)) || player.distanceToSqr(pos.getCenter()) < 16
                        || !SpawnPlacements.isSpawnPositionOk(type, level, pos)
                        || !SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.random)) continue;
                var box = type.getSpawnAABB(x + 0.5, y, z + 0.5);
                if (!level.noCollision(box) || group.stream().anyMatch(member -> member.getBoundingBox().intersects(box))) continue;
                if (!(type.create(level) instanceof Mob mob)) {
                    column = COLUMNS;
                    return null;
                }
                mob.moveTo(x + 0.5, y, z + 0.5, level.random.nextFloat() * 360, 0);
                double distance = player.distanceToSqr(mob);
                int despawn = type.getCategory().getDespawnDistance();
                if (distance > despawn * despawn && mob.removeWhenFarAway(distance)) {
                    mob.discard();
                    if (spawningGroup()) break;
                    column--;
                    return null;
                }
                if (canSpawn(mob)) {
                    var data = EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos),
                            MobSpawnType.NATURAL, groupData);
                    if (!mob.isSpawnCancelled() && level.noCollision(mob) && level.tryAddFreshEntityWithPassengers(mob)
                            && mob.isAddedToLevel()) {
                        if (recordSpawn(mob, pos, data)) return group.getFirst();
                        break;
                    }
                }
                mob.discard();
                break;
            }
        }
        return null;
    }

    private boolean recordSpawn(Mob mob, BlockPos pos, SpawnGroupData data) {
        if (group.isEmpty()) {
            var entries = biomes.get(level.getBiome(pos));
            var entry = WeightedRandom.getRandomItem(level.random, entries).orElseThrow();
            groupSize = level.random.nextIntBetweenInclusive(entry.minCount, entry.maxCount);
            groupCenter = pos;
        }
        groupData = data;
        group.add(mob);
        return group.size() >= groupSize || group.size() >= EventHooks.getMaxSpawnClusterSize(mob)
                || mob.isMaxGroupSizeReached(group.size());
    }

    private boolean canSpawn(Mob mob) {
        if (!water) return EventHooks.checkSpawnPosition(mob, level, MobSpawnType.NATURAL);
        // Water mounts can inherit Mob's land-only obstruction check. Validate liquid placement above
        // and use the same unobstructed-space test as WaterAnimal, respecting NeoForge vetoes.
        var event = new MobSpawnEvent.PositionCheck(mob, level, MobSpawnType.NATURAL, null);
        NeoForge.EVENT_BUS.post(event);
        return switch (event.getResult()) {
            case SUCCEED -> true;
            case FAIL -> false;
            case DEFAULT -> mob.checkSpawnRules(level, MobSpawnType.NATURAL) && level.isUnobstructed(mob);
        };
    }
}
