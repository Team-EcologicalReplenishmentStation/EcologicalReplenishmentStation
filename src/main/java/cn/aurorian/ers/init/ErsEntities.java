package cn.aurorian.ers.init;

import cn.aurorian.ers.api.guide.GuideModels;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.entity.creatures.acanthodeschlamydoselachoides.AcanthodesChlamydoselachoidesEntity;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.entity.creatures.argentumniscusaciculabular.ArgentumniscusAciculabularEntity;
import cn.aurorian.ers.entity.creatures.benthosuchusplanidens.BenthosuchusPlanidensPlanidensEntity;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import cn.aurorian.ers.entity.creatures.echinomorphusconvergens.EchinomorphusConvergensEntity;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.EosuchosaurusAntiquusEntity;
import cn.aurorian.ers.entity.creatures.latimeriapercoides.LatimeriaPercoidesEntity;
import cn.aurorian.ers.entity.creatures.latimeriasuchomimus.LatimeriaSuchomimusEntity;
import cn.aurorian.ers.entity.creatures.magnidiscumyzonsarcopterus.MagnidiscumyzonSarcopterusEntity;
import cn.aurorian.ers.entity.creatures.mandgemarelabium.MandgemareLabiumEntity;
import cn.aurorian.ers.entity.creatures.plesiochelyslongicollis.PlesiochelysLongicollisEntity;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import cn.aurorian.ers.entity.creatures.remipessicarius.RemipesSicariusEntity;
import cn.aurorian.ers.entity.creatures.tachycarisgustatus.TachycarisGustatusEntity;
import cn.aurorian.ers.entity.creatures.tachypleusgladius.TachypleusGladiusEntity;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import cn.aurorian.ers.entity.projectile.DragonClawHarpoonEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, EcologicalReplenishmentStation.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SubHitboxEntity>> SUB_HITBOX =
            ENTITIES.register("sub_hitbox", () -> EntityType.Builder.<SubHitboxEntity>of(
                            SubHitboxEntity::new, MobCategory.MISC)
                    .sized(1F, 1F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .noSave()
                    .build(EcologicalReplenishmentStation.prefix("sub_hitbox").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<DentisaurusLongirostrisEntity>> DENTISAURUS_LONGIROSTRIS =
            ErsEntityRegistry.register(ENTITIES, "dentisaurus_longirostris", DentisaurusLongirostrisEntity.class,
                    GuideModels.growthWithElite(), 15,
                    () -> EntityType.Builder.of(DentisaurusLongirostrisEntity::new, MobCategory.CREATURE)
                    .sized(2.8f, 3.4f)
                    .build(EcologicalReplenishmentStation.prefix("dentisaurus_longirostris")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<AquicornisDinosauriformisEntity>> AQUICORNIS_DINOSAURIFORMIS =
            ErsEntityRegistry.register(ENTITIES, "aquicornis_dinosauriformis", AquicornisDinosauriformisEntity.class,
                    GuideModels.growth(), 2,
                    () -> EntityType.Builder.of(AquicornisDinosauriformisEntity::new, MobCategory.CREATURE)
                    .sized(1.5f, 1.6f)
                    .build(EcologicalReplenishmentStation.prefix("aquicornis_dinosauriformis")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<LatimeriaPercoidesEntity>> LATIMERIA_PERCOIDES =
            ErsEntityRegistry.register(ENTITIES, "latimeria_percoides", LatimeriaPercoidesEntity.class,
                    () -> EntityType.Builder.of(LatimeriaPercoidesEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1F, 0.9F)
                    .build(EcologicalReplenishmentStation.prefix("latimeria_percoides")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<LatimeriaSuchomimusEntity>> LATIMERIA_SUCHOMIMUS =
            ErsEntityRegistry.register(ENTITIES, "latimeria_suchomimus", LatimeriaSuchomimusEntity.class, 2,
                    () -> EntityType.Builder.of(LatimeriaSuchomimusEntity::new, MobCategory.WATER_CREATURE)
                    .sized(2F, 0.95F)
                    .build(EcologicalReplenishmentStation.prefix("latimeria_suchomimus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TachypleusGladiusEntity>> TACHYPLEUS_GLADIUS =
            ErsEntityRegistry.register(ENTITIES, "tachypleus_gladius", TachypleusGladiusEntity.class,
                    () -> EntityType.Builder.of(TachypleusGladiusEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.2F, 0.8F)
                    .build(EcologicalReplenishmentStation.prefix("tachypleus_gladius")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TachycarisGustatusEntity>> TACHYCARIS_GUSTATUS =
            ErsEntityRegistry.register(ENTITIES, "tachycaris_gustatus", TachycarisGustatusEntity.class,
                    () -> EntityType.Builder.of(TachycarisGustatusEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.6F, 0.3F)
                    .build(EcologicalReplenishmentStation.prefix("tachycaris_gustatus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<RemipesSicariusEntity>> REMIPES_SICARIUS =
            ErsEntityRegistry.register(ENTITIES, "remipes_sicarius", RemipesSicariusEntity.class, 2,
                    () -> EntityType.Builder.of(RemipesSicariusEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.0F, 0.3F)
                    .build(EcologicalReplenishmentStation.prefix("remipes_sicarius")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<AcanthodesChlamydoselachoidesEntity>> ACANTHODES_CHLAMYDOSELACHOIDES =
            ErsEntityRegistry.register(ENTITIES, "acanthodes_chlamydoselachoides", AcanthodesChlamydoselachoidesEntity.class,
                    () -> EntityType.Builder.of(AcanthodesChlamydoselachoidesEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.6F, 0.9F)
                    .build(EcologicalReplenishmentStation.prefix("acanthodes_chlamydoselachoides")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TerridensaurusSaevusEntity>> TERRIDENSAURUS_SAEVUS =
            ErsEntityRegistry.register(ENTITIES, "terridensaurus_saevus", TerridensaurusSaevusEntity.class,
                    GuideModels.growthWithElite(), 15,
                    () -> EntityType.Builder.of(TerridensaurusSaevusEntity::new, MobCategory.CREATURE)
                    .sized(2.75F, 4.35F)
                    .build(EcologicalReplenishmentStation.prefix("terridensaurus_saevus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<DragonClawHarpoonEntity>> DRAGON_CLAW_HARPOON =
            ENTITIES.register("dragon_claw_harpoon", () -> EntityType.Builder.<DragonClawHarpoonEntity>of(
                            DragonClawHarpoonEntity::new, MobCategory.MISC)
                    .sized(0.85F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(EcologicalReplenishmentStation.prefix("dragon_claw_harpoon")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<MagnidiscumyzonSarcopterusEntity>> MAGNIDISCUMYZON_SARCOPTERUS =
            ErsEntityRegistry.register(ENTITIES, "magnidiscumyzon_sarcopterus", MagnidiscumyzonSarcopterusEntity.class,
                    () -> EntityType.Builder.of(MagnidiscumyzonSarcopterusEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.4F, 0.4F)
                    .build(EcologicalReplenishmentStation.prefix("magnidiscumyzon_sarcopterus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<ArgentumniscusAciculabularEntity>> ARGENTUMNISCUS_ACICULAULAR =
            ErsEntityRegistry.register(ENTITIES, "argentumniscus_aciculabular", ArgentumniscusAciculabularEntity.class,
                    () -> EntityType.Builder.of(ArgentumniscusAciculabularEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1F, 0.65F)
                    .build(EcologicalReplenishmentStation.prefix("argentumniscus_aciculabular")
                            .toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<MandgemareLabiumEntity>> MANDGEMARE_LABIUM =
            ErsEntityRegistry.register(ENTITIES, "mandgemare_labium", MandgemareLabiumEntity.class,
                    GuideModels.sexes(MandgemareLabiumEntity::setGender),
                    () -> EntityType.Builder.of(MandgemareLabiumEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.6F, 0.6F)
                    .build(EcologicalReplenishmentStation.prefix("mandgemare_labium")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<BenthosuchusPlanidensPlanidensEntity>> BENTHOSUCHUS_PLANIDENS =
            ErsEntityRegistry.register(ENTITIES, "benthosuchus_planidens", BenthosuchusPlanidensPlanidensEntity.class,
                    () -> EntityType.Builder.of(BenthosuchusPlanidensPlanidensEntity::new, MobCategory.WATER_CREATURE)
                    .sized(2.2F, 0.85F)
                    .build(EcologicalReplenishmentStation.prefix("benthosuchus_planidens")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<EosuchosaurusAntiquusEntity>> EOSUCHOSAURUS_ANTIQUUS =
            ErsEntityRegistry.register(ENTITIES, "eosuchosaurus_antiquus", EosuchosaurusAntiquusEntity.class,
                    GuideModels.growth(), 3,
                    () -> EntityType.Builder.of(EosuchosaurusAntiquusEntity::new, MobCategory.CREATURE)
                    .sized(2F, 2.6F)
                    .build(EcologicalReplenishmentStation.prefix("eosuchosaurus_antiquus")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<EchinomorphusConvergensEntity>> ECHINOMORPHUS_CONVERGENS =
            ErsEntityRegistry.register(ENTITIES, "echinomorphus_convergens", EchinomorphusConvergensEntity.class,
                    () -> EntityType.Builder.of(EchinomorphusConvergensEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.6F, 0.6F)
                    .build(EcologicalReplenishmentStation.prefix("echinomorphus_convergens")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PterochirusDuxEntity>> PTEROCHIRUS_DUX =
            ErsEntityRegistry.register(ENTITIES, "pterochirus_dux", PterochirusDuxEntity.class,
                    GuideModels.growthWithElite(), 10,
                    () -> EntityType.Builder.of(PterochirusDuxEntity::new, MobCategory.CREATURE)
                    .sized(2.2F, 6F)
                    .build(EcologicalReplenishmentStation.prefix("pterochirus_dux")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PlesiochelysLongicollisEntity>> PLESIOCHELYS_LONGICOLLIS =
            ErsEntityRegistry.register(ENTITIES, "plesiochelys_longicollis", PlesiochelysLongicollisEntity.class, 2,
                    () -> EntityType.Builder.of(PlesiochelysLongicollisEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.2F, 0.6F)
                    .build(EcologicalReplenishmentStation.prefix("plesiochelys_longicollis")
                            .toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<CristatodromeusBrachypterusEntity>> CRISTATODROMEUS_BRACHYPTERUS =
            ErsEntityRegistry.register(ENTITIES, "cristatodromeus_brachypterus", CristatodromeusBrachypterusEntity.class,
                    GuideModels.growth(), 2,
                    () -> EntityType.Builder.of(CristatodromeusBrachypterusEntity::new, MobCategory.CREATURE)
                    .sized(1.5F, 2.45F)
                    .build(EcologicalReplenishmentStation.prefix("cristatodromeus_brachypterus")
                            .toString()));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
