package cn.aurorian.ers.data;

import cn.aurorian.ers.config.ErsServerConfig;
import cn.aurorian.ers.init.ErsBiomeModifierSerializers;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public record ConfigurableAddSpawnsBiomeModifier(HolderSet<Biome> biomes, List<MobSpawnSettings.SpawnerData> spawners)
        implements BiomeModifier {
    public static final MapCodec<ConfigurableAddSpawnsBiomeModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                            Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigurableAddSpawnsBiomeModifier::biomes),
                            Codec.either(
                                            MobSpawnSettings.SpawnerData.CODEC.listOf(),
                                            MobSpawnSettings.SpawnerData.CODEC)
                                    .xmap(
                                            either -> either.map(Function.identity(), List::of),
                                            spawners -> spawners.size() == 1
                                                    ? Either.right(spawners.get(0))
                                                    : Either.left(spawners))
                                    .fieldOf("spawners")
                                    .forGetter(ConfigurableAddSpawnsBiomeModifier::spawners))
                    .apply(instance, ConfigurableAddSpawnsBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !biomes.contains(biome)) {
            return;
        }

        double multiplier = ErsServerConfig.MOB_SPAWN_WEIGHT_MULTIPLIER.get();
        if (multiplier <= 0.0) {
            return;
        }

        for (MobSpawnSettings.SpawnerData spawner : spawners) {
            int weight = (int)
                    Math.min(Integer.MAX_VALUE, Math.round(spawner.getWeight().asInt() * multiplier));
            if (weight > 0) {
                builder.getMobSpawnSettings()
                        .addSpawn(
                                spawner.type.getCategory(),
                                new MobSpawnSettings.SpawnerData(
                                        spawner.type, weight, spawner.minCount, spawner.maxCount));
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ErsBiomeModifierSerializers.CONFIGURABLE_ADD_SPAWNS.get();
    }
}
