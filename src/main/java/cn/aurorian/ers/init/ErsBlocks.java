package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.block.*;
import cn.aurorian.ers.block.plant.EquisetumBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class ErsBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, EcologicalReplenishmentStation.MODID);

    private static BlockBehaviour.Properties fecesProperties() {
        return Block.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .sound(SoundType.SLIME_BLOCK)
                .strength(0.5F)
                .noOcclusion();
    }

    public static final DeferredHolder<Block, Block> BONE_FECES =
            BLOCKS.register("bone_feces", () -> new SwampDragonFecesBlock(fecesProperties()));
    public static final DeferredHolder<Block, Block> SMALL_FECES =
            BLOCKS.register("small_feces", () -> new SwampDragonFecesBlock(fecesProperties()));
    public static final DeferredHolder<Block, Block> LARGE_FECES =
            BLOCKS.register("large_feces", () -> new SwampDragonFecesBlock(fecesProperties()));
    public static final DeferredHolder<Block, Block> GLASSES_FECES =
            BLOCKS.register("glasses_feces", () -> new SwampDragonFecesBlock(fecesProperties()));
    public static final DeferredHolder<Block, Block> TEL_FECES =
            BLOCKS.register("tel_feces", () -> new SwampDragonFecesBlock(fecesProperties()));
    public static final DeferredHolder<Block, Block> SOUL_CUBE = BLOCKS.register(
            "soul_cube",
            () -> new SoulCubeBlock(BlockBehaviour.Properties.of()
                    .requiresCorrectToolForDrops()
                    .mapColor(MapColor.GOLD)
                    .sound(SoundType.STONE)
                    .strength(5F)
                    .explosionResistance(6000)
                    .noOcclusion()));
    public static final DeferredHolder<Block, Block> SWAMP_DRAGON_NEST = BLOCKS.register(
            "swamp_dragon_nest",
            () ->
                    new NestBlock(
                            Block.Properties.of()
                                    .mapColor(MapColor.COLOR_BROWN)
                                    .sound(SoundType.GRASS)
                                    .strength(1F)
                                    .noOcclusion(),
                            ErsBlockEntities.SWAMP_DRAGON_NEST_BLOCK_ENTITY) {
                        @Override
                        public @NotNull VoxelShape getShape(
                                @NotNull BlockState pState,
                                @NotNull BlockGetter pLevel,
                                @NotNull BlockPos pPos,
                                @NotNull CollisionContext pContext) {
                            return AABB;
                        }
                    });
    public static final DeferredHolder<Block, Block> SAEVUS_NEST = BLOCKS.register(
            "saevus_nest",
            () -> new NestBlock(
                    Block.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .sound(SoundType.GRASS)
                            .strength(1F)
                            .noOcclusion(),
                    ErsBlockEntities.SAEVUS_NEST_BLOCK_ENTITY));
    public static final DeferredHolder<Block, Block> DINOSAURIFORMIS_NEST = BLOCKS.register(
            "dinosauriformis_nest",
            () -> new NestBlock(
                    Block.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .sound(SoundType.GRASS)
                            .strength(1F)
                            .noOcclusion(),
                    ErsBlockEntities.DINOSAURIFORMIS_NEST_BLOCK_ENTITY));
    public static final DeferredHolder<Block, Block> ANTIQUUS_NEST = BLOCKS.register(
            "antiquus_nest",
            () -> new NestBlock(
                    Block.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .sound(SoundType.GRASS)
                            .strength(1F)
                            .noOcclusion(),
                    ErsBlockEntities.ANTIQUUS_NEST_BLOCK_ENTITY));
    public static final DeferredHolder<Block, Block> BRACHYPTERUS_NEST = BLOCKS.register(
            "brachypterus_nest",
            () -> new NestBlock(
                    Block.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .sound(SoundType.GRASS)
                            .strength(1F)
                            .noOcclusion(),
                    ErsBlockEntities.BRACHYPTERUS_NEST_BLOCK_ENTITY));
    public static final DeferredHolder<Block, Block> DUX_NEST = BLOCKS.register(
            "dux_nest",
            () -> new NestBlock(
                    Block.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .sound(SoundType.GRASS)
                            .strength(1F)
                            .noOcclusion(),
                    ErsBlockEntities.DUX_NEST_BLOCK_ENTITY));
    public static final DeferredHolder<Block, Block> ARTIFICIAL_NEST = BLOCKS.register(
            "artificial_nest",
            () -> new ArtificialNestBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .sound(SoundType.GRASS)
                    .strength(1F)
                    .noOcclusion()));

    public static final DeferredHolder<Block, Block> EQUISETUM = BLOCKS.register(
            "equisetum",
            () -> new EquisetumBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .sound(SoundType.GRASS)
                    .strength(0.2F)
                    .noOcclusion()
                    .randomTicks()));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
