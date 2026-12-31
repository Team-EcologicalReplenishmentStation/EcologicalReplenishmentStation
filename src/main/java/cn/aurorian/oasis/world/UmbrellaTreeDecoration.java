package cn.aurorian.oasis.world;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

/** Tree-only decoration when vanilla structure generation is disabled. No distant chunk access. */
public final class UmbrellaTreeDecoration {
    // Vanilla structure references search eight chunks; authored trees fit inside that radius.
    private static final int RADIUS = 8;
    private static final Map<ServerLevel, Map<Long, StructureStart>> CACHES = new WeakHashMap<>();

    private UmbrellaTreeDecoration() {}

    public static void generate(
            WorldGenLevel region, ChunkAccess chunk, StructureManager manager, ChunkGenerator generator) {
        if (manager.shouldGenerateStructures()) return;
        if (generator.getBiomeSource().possibleBiomes().stream()
                .noneMatch(biome -> biome.is(UmbrellaForestWorldgen.GIANT_UMBRELLA_TREE_FOREST))) return;
        StructureSet set = region.registryAccess()
                .registryOrThrow(Registries.STRUCTURE_SET)
                .getOrThrow(UmbrellaForestWorldgen.TREES);
        if (!(set.placement() instanceof RandomSpreadStructurePlacement placement)) return;
        ChunkPos target = chunk.getPos();
        BoundingBox box = new BoundingBox(
                target.getMinBlockX(),
                region.getMinBuildHeight(),
                target.getMinBlockZ(),
                target.getMaxBlockX(),
                region.getMaxBuildHeight() - 1,
                target.getMaxBlockZ());
        int spacing = placement.spacing();
        for (int rx = Math.floorDiv(target.x - RADIUS, spacing);
                rx <= Math.floorDiv(target.x + RADIUS, spacing);
                rx++) {
            for (int rz = Math.floorDiv(target.z - RADIUS, spacing);
                    rz <= Math.floorDiv(target.z + RADIUS, spacing);
                    rz++) {
                ChunkPos candidate = placement.getPotentialStructureChunk(region.getSeed(), rx * spacing, rz * spacing);
                if (Math.abs(candidate.x - target.x) > RADIUS || Math.abs(candidate.z - target.z) > RADIUS) continue;
                StructureStart start = start(region, generator, set, candidate);
                if (start.isValid() && start.getBoundingBox().intersects(box)) {
                    WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0));
                    random.setLargeFeatureSeed(region.getSeed(), candidate.x, candidate.z);
                    start.placeInChunk(region, manager, generator, random, box, target);
                }
            }
        }
    }

    private static synchronized StructureStart start(
            WorldGenLevel region, ChunkGenerator generator, StructureSet set, ChunkPos candidate) {
        ServerLevel level = region.getLevel();
        Map<Long, StructureStart> cache =
                CACHES.computeIfAbsent(level, ignored -> new LinkedHashMap<>(128, 0.75F, true) {
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<Long, StructureStart> entry) {
                        return size() > 128;
                    }
                });
        return cache.computeIfAbsent(candidate.toLong(), ignored -> createStart(region, generator, set, candidate));
    }

    private static StructureStart createStart(
            WorldGenLevel region, ChunkGenerator generator, StructureSet set, ChunkPos candidate) {
        ServerLevel level = region.getLevel();
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0));
        random.setLargeFeatureSeed(region.getSeed(), candidate.x, candidate.z);
        var choices = new ArrayList<>(set.structures());
        int total = choices.stream()
                .mapToInt(StructureSet.StructureSelectionEntry::weight)
                .sum();
        while (!choices.isEmpty()) {
            int choice = random.nextInt(total);
            int index = 0;
            while ((choice -= choices.get(index).weight()) >= 0) index++;
            var entry = choices.remove(index);
            total -= entry.weight();
            var structure = entry.structure().value();
            // Use the existing terrain checks, shape, seed and palette. Only this tree set is evaluated.
            StructureStart start = structure.generate(
                    region.registryAccess(),
                    generator,
                    generator.getBiomeSource(),
                    level.getChunkSource().randomState(),
                    level.getStructureManager(),
                    region.getSeed(),
                    candidate,
                    0,
                    region,
                    biome -> structure.biomes().contains(biome));
            if (start.isValid()) return start;
        }
        return StructureStart.INVALID_START;
    }
}
