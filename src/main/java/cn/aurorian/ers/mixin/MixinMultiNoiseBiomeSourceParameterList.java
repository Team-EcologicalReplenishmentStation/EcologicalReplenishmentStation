package cn.aurorian.ers.mixin;

import cn.aurorian.oasis.world.UmbrellaForestWorldgen;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extend the loaded Overworld preset; leave Nether, fixed biomes and explicit datapack lists alone. */
@Mixin(MultiNoiseBiomeSourceParameterList.class)
public abstract class MixinMultiNoiseBiomeSourceParameterList {
    @Shadow
    @Final
    @Mutable
    private Climate.ParameterList<Holder<Biome>> parameters;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ers$addUmbrellaForest(
            MultiNoiseBiomeSourceParameterList.Preset preset, HolderGetter<Biome> biomes, CallbackInfo ci) {
        if (!preset.equals(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD)) return;
        // Bootstrap lookups hold unbound vanilla biomes. Do not request a mod key there:
        // doing so creates an unresolved reference in vanilla's own datagen registries.
        if (parameters.values().stream().noneMatch(pair -> pair.getSecond().isBound())) return;
        biomes.get(UmbrellaForestWorldgen.GIANT_UMBRELLA_TREE_FOREST)
                .filter(Holder.Reference::isBound)
                .ifPresent(forest -> {
                    parameters = new Climate.ParameterList<>(parameters.values().stream()
                            .map(pair -> {
                                Climate.ParameterPoint climate = pair.getFirst();
                                Holder<Biome> biome = pair.getSecond();
                                boolean forestClimate = biome.is(Biomes.FOREST) || biome.is(Biomes.DARK_FOREST);
                                // Choose the gentler, negative-ridge half of forest climates. The remaining
                                // vanilla forest entries keep their exact parameters and distribution.
                                if (forestClimate
                                        && climate.erosion().min() >= Climate.quantizeCoord(0.05F)
                                        && climate.weirdness().max() < 0) {
                                    return Pair.of(climate, (Holder<Biome>) forest);
                                }
                                return pair;
                            })
                            .toList());
                });
    }
}
