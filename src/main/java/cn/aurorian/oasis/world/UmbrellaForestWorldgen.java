package cn.aurorian.oasis.world;

import cn.aurorian.oasis.Oasis;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

/** All biome/structure JSON is produced by runData from these bootstraps. */
public final class UmbrellaForestWorldgen {
    public static final ResourceKey<Biome> GIANT_UMBRELLA_TREE_FOREST =
            ResourceKey.create(Registries.BIOME, Oasis.prefix("giant_umbrella_tree_forest"));
    public static final ResourceKey<StructureSet> TREES =
            ResourceKey.create(Registries.STRUCTURE_SET, Oasis.prefix("giant_umbrella_trees"));

    private UmbrellaForestWorldgen() {}

    public static ResourceKey<Structure> treeKey(UmbrellaTreeKind kind) {
        return ResourceKey.create(Registries.STRUCTURE, Oasis.prefix(kind.getSerializedName()));
    }

    public static void biomes(BootstrapContext<Biome> context) {
        var generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CONFIGURED_CARVER));
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE_EXTRA_UNDERGROUND);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CANYON);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addDefaultSoftDisks(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addForestFlowers(generation);
        BiomeDefaultFeatures.addFerns(generation);
        BiomeDefaultFeatures.addDefaultFlowers(generation);
        BiomeDefaultFeatures.addDefaultGrass(generation);
        BiomeDefaultFeatures.addDefaultMushrooms(generation);
        BiomeDefaultFeatures.addDefaultExtraVegetation(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        // No vanilla tree feature or surface lava lake: giant authored crowns need clear room.
        var spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.farmAnimals(spawns);
        BiomeDefaultFeatures.commonSpawns(spawns);
        context.register(
                GIANT_UMBRELLA_TREE_FOREST,
                new Biome.BiomeBuilder()
                        .hasPrecipitation(true)
                        .temperature(0.7F)
                        .downfall(0.8F)
                        .specialEffects(new BiomeSpecialEffects.Builder()
                                .waterColor(0x3F76E4)
                                .waterFogColor(0x050533)
                                .fogColor(0xC0D8FF)
                                .skyColor(0x78A7FF)
                                .grassColorOverride(0x79A64A)
                                .foliageColorOverride(0x000000)
                                .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                                .build())
                        .mobSpawnSettings(spawns.build())
                        .generationSettings(generation.build())
                        .build());
    }

    public static void structures(BootstrapContext<Structure> context) {
        var biome = context.lookup(Registries.BIOME).getOrThrow(GIANT_UMBRELLA_TREE_FOREST);
        for (UmbrellaTreeKind kind : UmbrellaTreeKind.values()) {
            context.register(
                    treeKey(kind),
                    new UmbrellaTreeStructure(
                            new Structure.StructureSettings(
                                    HolderSet.direct(biome),
                                    Map.of(),
                                    GenerationStep.Decoration.SURFACE_STRUCTURES,
                                    TerrainAdjustment.NONE),
                            kind));
        }
    }

    public static void structureSets(BootstrapContext<StructureSet> context) {
        var structures = context.lookup(Registries.STRUCTURE);
        context.register(
                TREES,
                new StructureSet(
                        List.of(
                                StructureSet.entry(structures.getOrThrow(treeKey(UmbrellaTreeKind.LEANING)), 1),
                                StructureSet.entry(structures.getOrThrow(treeKey(UmbrellaTreeKind.HOLLOW)), 6),
                                StructureSet.entry(structures.getOrThrow(treeKey(UmbrellaTreeKind.MAIN)), 13)),
                        new RandomSpreadStructurePlacement(3, 2, RandomSpreadType.LINEAR, 92741583)));
    }
}
