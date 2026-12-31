package cn.aurorian.oasis.init;

import cn.aurorian.ers.api.guide.GuideModels;
import cn.aurorian.ers.init.ErsEntityRegistry;
import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import cn.aurorian.oasis.entity.kuiyusichthyoides.KuiyusIchthyoidesEntity;
import cn.aurorian.oasis.entity.imperiovenatorregius.ImperiovenatorRegiusEntity;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import cn.aurorian.oasis.entity.pygopodusannulatum.PygopodusAnnulatumEntity;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.TubunasusClyderotundaEntity;
import cn.aurorian.oasis.entity.tubunasusdurovela.TubunasusDurovelaEntity;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Oasis.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<CaeruleusEntity>> CAERULEUS =
            ErsEntityRegistry.register(ENTITIES, "caeruleus", CaeruleusEntity.class,
                    () -> EntityType.Builder.of(CaeruleusEntity::new, MobCategory.CREATURE)
                    .sized(0.5f, 0.65f).build(Oasis.prefix("caeruleus").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PterocursorXianluoEntity>> PTEROCURSOR_XIANLUO =
            ErsEntityRegistry.register(ENTITIES, "pterocursor_xianluo", PterocursorXianluoEntity.class, 1,
                    () -> EntityType.Builder.of(PterocursorXianluoEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.7F).build(Oasis.prefix("pterocursor_xianluo").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TubunasusDurovelaEntity>> TUBUNASUS_DUROVELA =
            ErsEntityRegistry.register(ENTITIES, "tubunasus_durovela", TubunasusDurovelaEntity.class,
                    GuideModels.growthWithSexes((mob, male) -> {
                        mob.setGender(male);
                        mob.setScale(male ? 1.05F : 0.90F);
                    }), 7,
                    () -> EntityType.Builder.of(TubunasusDurovelaEntity::new, MobCategory.CREATURE)
                    .sized(3, 3.2f)
                    .build(ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "tubunasus_durovela")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TubunasusClyderotundaEntity>> TUBUNASUS_CLYDEROTUNDA =
            ErsEntityRegistry.register(ENTITIES, "tubunasus_clyderotunda", TubunasusClyderotundaEntity.class,
                    GuideModels.growthWithSexes((mob, male) -> {
                        mob.setGender(male);
                        mob.setScale(male ? 1.05F : 0.90F);
                    }), 5,
                    () -> EntityType.Builder.of(TubunasusClyderotundaEntity::new, MobCategory.CREATURE)
                    .sized(2.85f, 2.9f)
                    .build(ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "tubunasus_clyderotunda")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PygopodusAnnulatumEntity>> PYGOPODUS_ANNULATUM =
            ErsEntityRegistry.register(ENTITIES, "pygopodus_annulatum", PygopodusAnnulatumEntity.class,
                    GuideModels.growth(),
                    () -> EntityType.Builder.of(PygopodusAnnulatumEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.3f)
                    .build(ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "pygopodus_annulatum")
                            .toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<ImperiovenatorRegiusEntity>> IMPERIOVENATOR_REGIUS =
            ErsEntityRegistry.register(ENTITIES, "imperiovenator_regius", ImperiovenatorRegiusEntity.class,
                    GuideModels.growthWithSexes((mob, male) -> {
                        mob.setGender(male);
                        mob.setScale(male ? 1.05F : 0.95F);
                    }), 10,
                    () -> EntityType.Builder.of(ImperiovenatorRegiusEntity::new, MobCategory.CREATURE)
                    .sized(2.5f, 3f)
                    .build(ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "imperiovenator_regius")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<UngulaCristocornusEntity>> UNGULA_CRISTOCORNUS =
            ErsEntityRegistry.register(ENTITIES, "ungula_cristocornus", UngulaCristocornusEntity.class,
                    GuideModels.growthWithSexes(UngulaCristocornusEntity::setGender), 1,
                    () -> EntityType.Builder.of(UngulaCristocornusEntity::new, MobCategory.CREATURE)
                    .sized(1.9f, 3f)
                    .build(ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "ungula_cristocornus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<KuiyusIchthyoidesEntity>> KUIYUS_ICHTHYOIDES =
            ErsEntityRegistry.register(ENTITIES, "kuiyus_ichthyoides", KuiyusIchthyoidesEntity.class,
                    () -> EntityType.Builder.of(KuiyusIchthyoidesEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.6F, 0.9F)
                    .build(Oasis.prefix("kuiyus_ichthyoides").toString()));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
