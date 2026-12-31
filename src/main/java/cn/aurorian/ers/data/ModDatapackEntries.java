package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.oasis.world.UmbrellaForestWorldgen;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

public class ModDatapackEntries extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.BIOME, UmbrellaForestWorldgen::biomes)
            .add(Registries.STRUCTURE, UmbrellaForestWorldgen::structures)
            .add(Registries.STRUCTURE_SET, UmbrellaForestWorldgen::structureSets)
            .add(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS, ErsBiomeModifier::register);

    public ModDatapackEntries(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(EcologicalReplenishmentStation.MODID, cn.aurorian.oasis.Oasis.MODID));
    }
}
