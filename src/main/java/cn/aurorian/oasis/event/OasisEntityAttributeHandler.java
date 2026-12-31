package cn.aurorian.oasis.event;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.oasis.entity.imperiovenatorregius.ImperiovenatorRegiusEntity;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import cn.aurorian.oasis.entity.pygopodusannulatum.PygopodusAnnulatumEntity;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.TubunasusClyderotundaEntity;
import cn.aurorian.oasis.entity.tubunasusdurovela.TubunasusDurovelaEntity;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import cn.aurorian.oasis.init.OasisEntities;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public class OasisEntityAttributeHandler {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(OasisEntities.KUIYUS_ICHTHYOIDES.get(),
                cn.aurorian.oasis.entity.kuiyusichthyoides.KuiyusIchthyoidesEntity.createAttributes().build());
        event.put(OasisEntities.CAERULEUS.get(),
                cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity.createAttributes().build());
        event.put(OasisEntities.PTEROCURSOR_XIANLUO.get(), PterocursorXianluoEntity.createAttributes().build());
        event.put(
                OasisEntities.TUBUNASUS_DUROVELA.get(),
                TubunasusDurovelaEntity.createAttributes().build());
        event.put(
                OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(),
                TubunasusClyderotundaEntity.createAttributes().build());
        event.put(
                OasisEntities.PYGOPODUS_ANNULATUM.get(),
                PygopodusAnnulatumEntity.createAttributes().build());
        event.put(
                OasisEntities.IMPERIOVENATOR_REGIUS.get(),
                ImperiovenatorRegiusEntity.createAttributes().build());
        event.put(
                OasisEntities.UNGULA_CRISTOCORNUS.get(),
                UngulaCristocornusEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(OasisEntities.KUIYUS_ICHTHYOIDES.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                cn.aurorian.ers.event.EntityAttributeHandler::checkCustomWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(OasisEntities.CAERULEUS.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(OasisEntities.PTEROCURSOR_XIANLUO.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PterocursorXianluoEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                OasisEntities.PYGOPODUS_ANNULATUM.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                OasisEntities.IMPERIOVENATOR_REGIUS.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> {
                    var ground = level.getBlockState(pos.below());
                    return (ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.RED_SAND)
                            || ground.is(BlockTags.TERRACOTTA)) && level.getRawBrightness(pos, 0) > 8;
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                OasisEntities.UNGULA_CRISTOCORNUS.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
