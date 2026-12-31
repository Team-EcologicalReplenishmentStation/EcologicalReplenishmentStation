package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.block.SpecimenBlock;
import cn.aurorian.oasis.block.UmbrellaLeavesBlock;
import cn.aurorian.oasis.block.UmbrellaTreeBlock;
import cn.aurorian.oasis.block.be.ClyderotundaSpecimenBlockEntity;
import cn.aurorian.oasis.block.be.DurovelaSpecimenBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class OasisBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, Oasis.MODID);
    public static final DeferredHolder<Block, Block> UMBRELLA_TREE = BLOCKS.register(
            "umbrella_tree", () -> new UmbrellaTreeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_WOOD)));
    public static final DeferredHolder<Block, Block> UMBRELLA_TREE_WOOD = BLOCKS.register(
            "umbrella_tree_wood", () -> new UmbrellaTreeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_WOOD)));
    public static final DeferredHolder<Block, Block> UMBRELLA_TREE_LEAVES = BLOCKS.register(
            "umbrella_tree_leaves", () -> new UmbrellaLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_LEAVES)));

    public static final DeferredHolder<Block, Block> DUROVELA_SPECIMEN = BLOCKS.register(
            "durovela_specimen",
            () ->
                    new SpecimenBlock(Block.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_WHITE)
                            .sound(SoundType.STONE)
                            .strength(1F)
                            .noOcclusion()) {
                        @Override
                        public @NotNull BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
                            return new DurovelaSpecimenBlockEntity(pos, state);
                        }
                    });

    public static final DeferredHolder<Block, Block> CLYDEROTUNDA_SPECIMEN = BLOCKS.register(
            "clyderotunda_specimen",
            () ->
                    new SpecimenBlock(Block.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_WHITE)
                            .sound(SoundType.STONE)
                            .strength(1F)
                            .noOcclusion()) {
                        @Override
                        public @NotNull BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
                            return new ClyderotundaSpecimenBlockEntity(pos, state);
                        }
                    });

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
