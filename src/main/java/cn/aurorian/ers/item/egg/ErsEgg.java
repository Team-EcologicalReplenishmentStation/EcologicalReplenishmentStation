package cn.aurorian.ers.item.egg;

import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.SpawnVariant;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ErsEgg<T extends ErsTamable<?>> extends Item {
    private final Supplier<EntityType<T>> hatchling;
    private final int hatchTime;
    private final BiConsumer<T, RandomSource> initialize;

    public ErsEgg(Properties properties, Supplier<EntityType<T>> hatchling, int hatchTime,
                  BiConsumer<T, RandomSource> initialize) {
        super(properties.stacksTo(1));
        this.hatchling = hatchling;
        this.hatchTime = hatchTime;
        this.initialize = initialize;
    }

    public EntityType<T> getHatchlingType() {
        return hatchling.get();
    }

    public int getHatchTime() {
        return hatchTime;
    }

    @Nullable
    public T born(Level level) {
        T baby = getHatchlingType().create(level);
        if (baby != null) initialize.accept(baby, level.random);
        return baby;
    }

    public static <V extends Enum<V> & SpawnVariant> V rollVariant(V[] variants, RandomSource random, float rareChance) {
        return rareChance > 0 && random.nextFloat() < rareChance
                ? SpawnVariant.getRareSpawnVariant(variants, random)
                : SpawnVariant.getCommonSpawnVariant(variants, random);
    }
}
