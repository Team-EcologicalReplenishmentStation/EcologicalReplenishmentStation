package cn.aurorian.oasis.world;

import cn.aurorian.oasis.Oasis;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class OasisTreeWorldgen {
    private static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, Oasis.MODID);
    private static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, Oasis.MODID);
    public static final DeferredHolder<StructureType<?>, StructureType<UmbrellaTreeStructure>> UMBRELLA_TREE =
            TYPES.register("umbrella_tree", () -> () -> UmbrellaTreeStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> UMBRELLA_TREE_PIECE =
            PIECES.register("umbrella_tree", () -> UmbrellaTreePiece::new);

    private OasisTreeWorldgen() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
    }
}
