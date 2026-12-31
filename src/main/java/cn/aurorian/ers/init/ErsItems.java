package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.EosuchosaurusAntiquusEntity;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import cn.aurorian.ers.item.*;
import cn.aurorian.ers.item.egg.ErsEgg;
import cn.aurorian.ers.item.equipment.*;
import cn.aurorian.ers.item.soul.SoulFlute;
import cn.aurorian.ers.item.weapon.AcanthodiiToothKnife;
import cn.aurorian.ers.item.weapon.DragonClawHarpoon;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, EcologicalReplenishmentStation.MODID);

    public static final DeferredHolder<Item, Item> PERCH_BUCKET = ITEMS.register(
            "perch_bucket",
            () -> new MobBucketItem(
                    ErsEntities.LATIMERIA_PERCOIDES.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> TACHYPLEUS_GLADIUS_BUCKET = ITEMS.register(
            "horseshoe_crab_bucket",
            () -> new MobBucketItem(
                    ErsEntities.TACHYPLEUS_GLADIUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> TACHYCARIS_GUSTATUS_BUCKET = ITEMS.register(
            "tachycaris_gustatus_bucket",
            () -> new MobBucketItem(
                    ErsEntities.TACHYCARIS_GUSTATUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> DENTISARUS_LONGIROSTRIS_LARGE_BUCKET = ITEMS.register(
            "swamp_dragon_large_bucket",
            () -> new ErsMobLargeBucket(
                    ErsEntities.DENTISAURUS_LONGIROSTRIS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> AQUICORNIS_DINOSAURIFORMIS_LARGE_BUCKET = ITEMS.register(
            "aquicornis_dinosauriformis_large_bucket",
            () -> new ErsMobLargeBucket(
                    ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CHLAMYDOSELACHOIDES_LARGE_BUCKET = ITEMS.register(
            "chlamydoselachoides_large_bucket",
            () -> new ErsMobLargeBucket(
                    ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SUCHOMIMUS_LARGE_BUCKET = ITEMS.register(
            "suchomimus_large_bucket",
            () -> new ErsMobLargeBucket(
                    ErsEntities.LATIMERIA_SUCHOMIMUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BENTHOSUCHUS_PLANIDENS_LARGE_BUCKET = ITEMS.register(
            "benthosuchus_planidens_large_bucket",
            () -> new ErsMobLargeBucket(
                    ErsEntities.BENTHOSUCHUS_PLANIDENS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PLESIOCHELYS_LONGICOLLIS_BUCKET = ITEMS.register(
            "plesiochelys_longicollis_bucket",
            () -> new MobBucketItem(
                    ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SARCOPTERUS_BUCKET = ITEMS.register(
            "sarcopterus_bucket",
            () -> new MobBucketItem(
                    ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ACICULABULAR_BUCKET = ITEMS.register(
            "aciculabular_bucket",
            () -> new MobBucketItem(
                    ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LABIUM_BUCKET = ITEMS.register(
            "labium_bucket",
            () -> new MobBucketItem(
                    ErsEntities.MANDGEMARE_LABIUM.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ECHINOMORPHUS_CONVERGENS_BUCKET = ITEMS.register(
            "echinomorphus_convergens_bucket",
            () -> new MobBucketItem(
                    ErsEntities.ECHINOMORPHUS_CONVERGENS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> REMIPES_SICARIUS_BUCKET = ITEMS.register(
            "remipes_sicarius_bucket",
            () -> new MobBucketItem(
                    ErsEntities.REMIPES_SICARIUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> LARGE_BUCKET =
            ITEMS.register("large_bucket", () -> new LargeBucket(Fluids.EMPTY, new Item.Properties()));

    public static final DeferredHolder<Item, Item> LARGE_WATER_BUCKET = ITEMS.register(
            "large_water_bucket",
            () -> new WaterLargeBucket(
                    Fluids.WATER, new Item.Properties().stacksTo(1).craftRemainder(ErsItems.LARGE_BUCKET.get())));
    public static final DeferredHolder<Item, Item> GILDED_HORN =
            ITEMS.register("gilded_horn", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> FILLED_GILDED_HORN =
            ITEMS.register("filled_gilded_horn", () -> new FilledGildedHorn(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> SWAMP_DRAGON_SADDLE =
            ITEMS.register("swamp_dragon_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof DentisaurusLongirostrisEntity;
                }
            });
    public static final DeferredHolder<Item, Item> DINOSAURIFORMIS_SADDLE = ITEMS.register(
            "aquicornis_dinosauriformis_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof AquicornisDinosauriformisEntity;
                }
            });
    public static final DeferredHolder<Item, Item> SAEVUS_SADDLE =
            ITEMS.register("terridensaurus_saevus_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof TerridensaurusSaevusEntity;
                }
            });
    public static final DeferredHolder<Item, Item> ANTIQUUS_SADDLE =
            ITEMS.register("eosuchosaurus_antiquus_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof EosuchosaurusAntiquusEntity;
                }
            });
    public static final DeferredHolder<Item, Item> DUX_SADDLE =
            ITEMS.register("dux_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof PterochirusDuxEntity;
                }
            });
    public static final DeferredHolder<Item, Item> CRISTATODROMEUS_BRACHYPTERUS_SADDLE = ITEMS.register(
            "cristatodromeus_brachypterus_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(ErsTamableVehicle<?> entity) {
                    return entity instanceof CristatodromeusBrachypterusEntity;
                }
            });
    public static final DeferredHolder<Item, Item> FECES =
            ITEMS.register("feces", () -> new SwampDragonFecesItem(new Item.Properties()));
    // 装备
    public static final DeferredHolder<Item, Item> CLOVER = ITEMS.register("clover", () -> new Clover(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BAIT_BOX =
            ITEMS.register("bait_box", () -> new BaitBox(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BULLY_STICK =
            ITEMS.register("bully_stick", () -> new BullyStick(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SCRATCHING_BOARD =
            ITEMS.register("scratching_board", () -> new ScratchingBoard(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DRIED_FISH =
            ITEMS.register("dried_fish", () -> new DriedFish(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RIDING_GUIDE =
            ITEMS.register("riding_guide", () -> new RidingGuide(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FAST_GROWTH_FEED =
            ITEMS.register("fast_growth_feed", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> INSTANT_TAME_FEED =
            ITEMS.register("instant_tame_feed", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ELITE_POTION =
            ITEMS.register("elite_potion", () -> new Item(new Item.Properties()));

    // 刷怪蛋
    public static final DeferredHolder<Item, Item> DENTISAURUS_LONGIROSTRIS_SPAWN_EGG = ITEMS.register(
            "longirostris_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.DENTISAURUS_LONGIROSTRIS.get(), 0xFFFFFF, 0x00000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> AQUICORNIS_DINOSAURIFORMIS_SPAWN_EGG = ITEMS.register(
            "aquicornis_dinosauriformis_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(), 0xFFFFFF, 0x00000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LATIMERIA_PERCOIDES_SPAWN_EGG = ITEMS.register(
            "percoides_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.LATIMERIA_PERCOIDES.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TACHYPLEUS_GLADIUS_SPAWN_EGG = ITEMS.register(
            "gladius_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.TACHYPLEUS_GLADIUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TACHYCARIS_GUSTATUS_SPAWN_EGG = ITEMS.register(
            "tachycaris_gustatus_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.TACHYCARIS_GUSTATUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHLAMYDOSELACHOIDES_SPAWN_EGG = ITEMS.register(
            "chlamydoselachoides_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LATIMERIA_SUCHOMIMUS_SPAWN_EGG = ITEMS.register(
            "suchomimus_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.LATIMERIA_SUCHOMIMUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TERRIDENSAURUS_SAEVUS_SPAWN_EGG = ITEMS.register(
            "saevus_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.TERRIDENSAURUS_SAEVUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MAGNIDISCUMYZON_SARCOPTERUS_SPAWN_EGG = ITEMS.register(
            "sarcopterus_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ARGENTUMNISCUS_ACICULAULAR_SPAWN_EGG = ITEMS.register(
            "aciculabular_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MANDGEMARE_LABIUM_SPAWN_EGG = ITEMS.register(
            "labium_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.MANDGEMARE_LABIUM.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> BENTHOSUCHUS_PLANIDENS_SPAWN_EGG = ITEMS.register(
            "benthosuchus_planidens_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.BENTHOSUCHUS_PLANIDENS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> EOSUCHOSAURUS_ANTIQUUS_SPAWN_EGG = ITEMS.register(
            "eosuchosaurus_antiquus_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ECHINOMORPHUS_CONVERGENS_SPAWN_EGG = ITEMS.register(
            "echinomorphus_convergens_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.ECHINOMORPHUS_CONVERGENS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> REMIPES_SICARIUS_SPAWN_EGG = ITEMS.register(
            "remipes_sicarius_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.REMIPES_SICARIUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PTEROCHIRUS_DUX_SPAWN_EGG = ITEMS.register(
            "pterochirus_dux_spawn_egg",
            () -> new SpawnEggItem(ErsEntities.PTEROCHIRUS_DUX.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PLESIOCHELYS_LONGICOLLIS_SPAWN_EGG = ITEMS.register(
            "plesiochelys_longicollis_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CRISTATODROMEUS_BRACHYPTERUS_SPAWN_EGG = ITEMS.register(
            "cristatodromeus_brachypterus_spawn_egg",
            () -> new SpawnEggItem(
                    ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    // Feces
    public static final DeferredHolder<Item, Item> BONE_FECES =
            ITEMS.register("bone_feces", () -> new FecesBlockItem(ErsBlocks.BONE_FECES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SMALL_FECES =
            ITEMS.register("small_feces", () -> new FecesBlockItem(ErsBlocks.SMALL_FECES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> LARGE_FECES =
            ITEMS.register("large_feces", () -> new FecesBlockItem(ErsBlocks.LARGE_FECES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> GLASSES_FECES = ITEMS.register(
            "glasses_feces", () -> new FecesBlockItem(ErsBlocks.GLASSES_FECES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TEL_FECES =
            ITEMS.register("tel_feces", () -> new FecesBlockItem(ErsBlocks.TEL_FECES.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> SOUL_CUBE =
            ITEMS.register("soul_cube", () -> new BlockItem(ErsBlocks.SOUL_CUBE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SWAMP_DRAGON_NEST = ITEMS.register(
            "swamp_dragon_nest", () -> new BlockItem(ErsBlocks.SWAMP_DRAGON_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SAEVUS_NEST =
            ITEMS.register("saevus_nest", () -> new BlockItem(ErsBlocks.SAEVUS_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> DINOSAURIFORMIS_NEST = ITEMS.register(
            "dinosauriformis_nest", () -> new BlockItem(ErsBlocks.DINOSAURIFORMIS_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANTIQUUS_NEST =
            ITEMS.register("antiquus_nest", () -> new BlockItem(ErsBlocks.ANTIQUUS_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BRACHYPTERUS_NEST = ITEMS.register(
            "brachypterus_nest", () -> new BlockItem(ErsBlocks.BRACHYPTERUS_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUX_NEST =
            ITEMS.register("dux_nest", () -> new BlockItem(ErsBlocks.DUX_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> ARTIFICIAL_NEST = ITEMS.register(
            "artificial_nest", () -> new BlockItem(ErsBlocks.ARTIFICIAL_NEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> EQUISETUM =
            ITEMS.register("equisetum", () -> new BlockItem(ErsBlocks.EQUISETUM.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> SWAMP_DRAGON_EGG = ITEMS.register("swamp_dragon_egg",
            () -> new ErsEgg<>(new Item.Properties().rarity(Rarity.EPIC), ErsEntities.DENTISAURUS_LONGIROSTRIS,
                    48000, (baby, random) -> {
                        if (random.nextFloat() < 0.05F) baby.setCanBeElite(true);
                        baby.setVariant(ErsEgg.rollVariant(DentisaurusLongirostrisEntity.Variant.values(), random, 0.1F));
                    }));
    public static final DeferredHolder<Item, Item> DINOSAURIFORMIS_EGG = ITEMS.register("dinosauriformis_egg",
            () -> new ErsEgg<>(new Item.Properties().rarity(Rarity.UNCOMMON), ErsEntities.AQUICORNIS_DINOSAURIFORMIS,
                    24000, (baby, random) -> baby.setVariant(
                            ErsEgg.rollVariant(AquicornisDinosauriformisEntity.Variant.values(), random, 0))));
    public static final DeferredHolder<Item, Item> SAEVUS_EGG = ITEMS.register("saevus_egg",
            () -> new ErsEgg<>(new Item.Properties().rarity(Rarity.EPIC), ErsEntities.TERRIDENSAURUS_SAEVUS,
                    48000, (baby, random) -> {
                        if (random.nextFloat() < 0.3F) baby.setCanBeElite(true);
                        baby.setVariant(ErsEgg.rollVariant(TerridensaurusSaevusEntity.Variant.values(), random, 0.1F));
                    }));
    public static final DeferredHolder<Item, Item> ANTIQUUS_EGG = ITEMS.register("antiquus_egg",
            () -> new ErsEgg<>(new Item.Properties().rarity(Rarity.UNCOMMON), ErsEntities.EOSUCHOSAURUS_ANTIQUUS,
                    24000, (baby, random) -> baby.setVariant(
                            ErsEgg.rollVariant(EosuchosaurusAntiquusEntity.Variant.values(), random, 0))));
    public static final DeferredHolder<Item, Item> BRACHYPTERUS_EGG = ITEMS.register("brachypterus_egg",
            () -> new ErsEgg<>(new Item.Properties(), ErsEntities.CRISTATODROMEUS_BRACHYPTERUS,
                    18000, (baby, random) -> baby.setVariant(random.nextFloat() < 0.7F
                            ? CristatodromeusBrachypterusEntity.Variant.YELLOW
                            : CristatodromeusBrachypterusEntity.Variant.ORIGINAL)));
    public static final DeferredHolder<Item, Item> DUX_EGG = ITEMS.register("dux_egg",
            () -> new ErsEgg<>(new Item.Properties(), ErsEntities.PTEROCHIRUS_DUX,
                    28000, (baby, random) -> baby.setVariant(
                            ErsEgg.rollVariant(PterochirusDuxEntity.Variant.values(), random, 0.1F))));
    public static final DeferredHolder<Item, Item> SOUL_CUBE_GIFT = ITEMS.register(
            "soul_cube_gift",
            () -> new SoulCubeGift(new Item.Properties().stacksTo(1).fireResistant()));
    public static final DeferredHolder<Item, Item> FISH_FILLET = ITEMS.register(
            "fish_fillet",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.15f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_FISH_FILLET = ITEMS.register(
            "cooked_fish_fillet",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.3f)
                            .build())));
    public static final DeferredHolder<Item, Item> PERCH = ITEMS.register(
            "perch",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.3f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_PERCH = ITEMS.register(
            "cooked_perch",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationModifier(0.6f)
                            .build())));
    public static final DeferredHolder<Item, Item> SUCHOMIMUS = ITEMS.register(
            "suchomimus",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_SUCHOMIMUS = ITEMS.register(
            "cooked_suchomimus",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationModifier(1.0f)
                            .build())));
    public static final DeferredHolder<Item, Item> MEAT_FEED =
            ITEMS.register("meat_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> FISH_FEED =
            ITEMS.register("fish_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> FRUIT_FEED =
            ITEMS.register("fruit_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> HAY_FEED =
            ITEMS.register("hay_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> VEGETABLE_FEED =
            ITEMS.register("vegetable_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> WORM_FEED =
            ITEMS.register("worm_feed", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> SWAMP_DRAGON_CLAW =
            ITEMS.register("swamp_dragon_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FLUORESCENCE_LENS = ITEMS.register(
            "fluorescence_lens",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.1f)
                            .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, -1), 1)
                            .build())));
    public static final DeferredHolder<Item, Item> SWAMP_DRAGON_MEAT = ITEMS.register(
            "swamp_dragon_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_SWAMP_DRAGON_MEAT = ITEMS.register(
            "cooked_swamp_dragon_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationModifier(1.0f)
                            .build())));
    public static final DeferredHolder<Item, Item> HORSESHOE_CRAB_MEAT = ITEMS.register(
            "horseshoe_crab_meat",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_HORSESHOE_CRAB_MEAT = ITEMS.register(
            "cooked_horseshoe_crab_meat",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> HORSESHOE_CRAB_STINGER =
            ITEMS.register("horseshoe_crab_stinger", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ECHINOMORPHUS_CONVERGENS_SHELL =
            ITEMS.register("echinomorphus_convergens_shell", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> TACHYCARIS_GUSTATUS_MEAT = ITEMS.register(
            "tachycaris_gustatus_meat",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.4f)
                            .build())));
    public static final DeferredHolder<Item, Item> REMIPES_SICARIUS = ITEMS.register(
            "remipes_sicarius",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.3f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_REMIPES_SICARIUS = ITEMS.register(
            "cooked_remipes_sicarius",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.6f)
                            .build())));
    public static final DeferredHolder<Item, Item> CHLAMYDOSELACHOIDES = ITEMS.register(
            "chlamydoselachoides",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_CHLAMYDOSELACHOIDES = ITEMS.register(
            "cooked_chlamydoselachoides",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationModifier(1.0f)
                            .build())));
    public static final DeferredHolder<Item, Item> CHLAMYDOSELACHOIDES_TOOTH =
            ITEMS.register("chlamydoselachoides_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SARCOPETERUS = ITEMS.register(
            "sarcopterus",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.2f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_SARCOPETERUS = ITEMS.register(
            "cooked_sarcopterus",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.4f)
                            .build())));
    public static final DeferredHolder<Item, Item> SAEVUS_MEAT = ITEMS.register(
            "saevus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(1.0f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_SAEVUS_MEAT = ITEMS.register(
            "cooked_saevus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(12)
                            .saturationModifier(1.2f)
                            .build())));
    public static final DeferredHolder<Item, Item> ACICULABULAR = ITEMS.register(
            "aciculabular",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.6f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_ACICULABULAR = ITEMS.register(
            "cooked_aciculabular",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(7)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> LABIUM = ITEMS.register(
            "labium",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.2f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_LABIUM = ITEMS.register(
            "cooked_labium",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4f)
                            .build())));
    public static final DeferredHolder<Item, Item> PLANIDENS = ITEMS.register(
            "planidens",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_PLANIDENS = ITEMS.register(
            "cooked_planidens",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> LONGICOLLIS = ITEMS.register(
            "longicollis",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_LONGICOLLIS = ITEMS.register(
            "cooked_longicollis",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> DINOSAURIFORMIS_MEAT = ITEMS.register(
            "dinosauriformis_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_DINOSAURIFORMIS_MEAT = ITEMS.register(
            "cooked_dinosauriformis_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> ANTIQUUS_MEAT = ITEMS.register(
            "antiquus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_ANTIQUE_MEAT = ITEMS.register(
            "cooked_antiquus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> BRACHYPTERUS_MEAT = ITEMS.register(
            "brachypterus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_BRACHYPTERUS_MEAT = ITEMS.register(
            "cooked_brachypterus_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> PTEROCHIRUS_DUX_MEAT = ITEMS.register(
            "dux_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_PTEROCHIRUS_DUX_MEAT = ITEMS.register(
            "cooked_dux_meat",
            () -> new DragonMeat(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> DRAGON_BONE =
            ITEMS.register("dragon_bone", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DRAGON_BONE_FLUTE =
            ITEMS.register("dragon_bone_flute", () -> new DragonBoneFlute(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SOUL_FLUTE =
            ITEMS.register("soul_flute", () -> new SoulFlute(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> CHLAMYDOSELACHOIDES_TOOTH_SWORD = ITEMS.register(
            "chlamydoselachoides_tooth_sword",
            () -> new AcanthodiiToothKnife(Tiers.IRON, 5, -2.6F, new Item.Properties().durability(250)));
    public static final DeferredHolder<Item, Item> DRAGON_CLAW_HARPOON =
            ITEMS.register("dragon_claw_harpoon", () -> new DragonClawHarpoon(new Item.Properties().durability(1500)));
    public static final DeferredHolder<Item, Item> DRAGON_CLAW_HARPOON_INVENTORY =
            ITEMS.register("dragon_claw_harpoon_inventory", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> TOURNIQUET =
            ITEMS.register("tourniquet", () -> new Tourniquet(new Item.Properties()));

    public static void registerComposterBlock() {
        ComposterBlock.COMPOSTABLES.put(ErsItems.BONE_FECES.get(), 0.95F);
        ComposterBlock.COMPOSTABLES.put(ErsItems.SMALL_FECES.get(), 0.95F);
        ComposterBlock.COMPOSTABLES.put(ErsItems.LARGE_FECES.get(), 0.95F);
        ComposterBlock.COMPOSTABLES.put(ErsItems.GLASSES_FECES.get(), 0.95F);
        ComposterBlock.COMPOSTABLES.put(ErsItems.TEL_FECES.get(), 0.95F);
        ComposterBlock.COMPOSTABLES.put(ErsItems.FECES.get(), 0.95F);
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
