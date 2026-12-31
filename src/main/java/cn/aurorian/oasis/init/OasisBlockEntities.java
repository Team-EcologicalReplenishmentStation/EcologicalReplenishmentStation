package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.block.be.ClyderotundaSpecimenBlockEntity;
import cn.aurorian.oasis.block.be.DurovelaSpecimenBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, Oasis.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DurovelaSpecimenBlockEntity>> DUROVELA_SPECIMEN_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("durovela_specimen", () -> BlockEntityType.Builder.of(
                            DurovelaSpecimenBlockEntity::new, OasisBlocks.DUROVELA_SPECIMEN.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClyderotundaSpecimenBlockEntity>>
            CLYDEROTUNDA_SPECIMEN_BLOCK_ENTITY =
                    BLOCK_ENTITIES.register("clyderotunda_specimen", () -> BlockEntityType.Builder.of(
                                    ClyderotundaSpecimenBlockEntity::new, OasisBlocks.CLYDEROTUNDA_SPECIMEN.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
