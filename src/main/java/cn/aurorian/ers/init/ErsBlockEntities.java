package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.block.be.ArtificialNestBlockEntity;
import cn.aurorian.ers.block.be.FecesBlockEntity;
import cn.aurorian.ers.block.be.NestBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, EcologicalReplenishmentStation.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FecesBlockEntity>> BONE_FECES_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("bone_feces_block_entity", () -> BlockEntityType.Builder.of(
                            FecesBlockEntity::new, ErsBlocks.BONE_FECES.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FecesBlockEntity>> SMALL_FECES_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("small_feces_block_entity", () -> BlockEntityType.Builder.of(
                            FecesBlockEntity::new, ErsBlocks.SMALL_FECES.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FecesBlockEntity>> LARGE_FECES_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("large_feces_block_entity", () -> BlockEntityType.Builder.of(
                            FecesBlockEntity::new, ErsBlocks.LARGE_FECES.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FecesBlockEntity>> GLASSES_FECES_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("glasses_feces_block_entity", () -> BlockEntityType.Builder.of(
                            FecesBlockEntity::new, ErsBlocks.GLASSES_FECES.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FecesBlockEntity>> TEL_FECES_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tel_feces_block_entity", () -> BlockEntityType.Builder.of(
                            FecesBlockEntity::new, ErsBlocks.TEL_FECES.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> SWAMP_DRAGON_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("swamp_dragon_nest", () -> BlockEntityType.Builder.of(
                            NestBlockEntity::new, ErsBlocks.SWAMP_DRAGON_NEST.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> SAEVUS_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register(
                    "saevus_nest", () -> BlockEntityType.Builder.of(NestBlockEntity::new, ErsBlocks.SAEVUS_NEST.get())
                            .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> DINOSAURIFORMIS_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("dinosauriformis_nest", () -> BlockEntityType.Builder.of(
                            NestBlockEntity::new, ErsBlocks.DINOSAURIFORMIS_NEST.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> ANTIQUUS_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("antiquus_nest", () -> BlockEntityType.Builder.of(
                            NestBlockEntity::new, ErsBlocks.ANTIQUUS_NEST.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> BRACHYPTERUS_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("brachypterus_nest", () -> BlockEntityType.Builder.of(
                            NestBlockEntity::new, ErsBlocks.BRACHYPTERUS_NEST.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBlockEntity>> DUX_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register(
                    "dux_nest", () -> BlockEntityType.Builder.of(NestBlockEntity::new, ErsBlocks.DUX_NEST.get())
                            .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArtificialNestBlockEntity>> ARTIFICIAL_NEST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("artificial_nest", () -> BlockEntityType.Builder.of(
                            ArtificialNestBlockEntity::new, ErsBlocks.ARTIFICIAL_NEST.get())
                    .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
