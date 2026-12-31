package cn.aurorian.oasis.init;

import cn.aurorian.ers.item.ErsMobLargeBucket;
import cn.aurorian.ers.item.ErsSaddleItem;
import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.tubunasusdurovela.TubunasusDurovelaEntity;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import cn.aurorian.oasis.item.CookedAnnulatumItem;
import cn.aurorian.oasis.item.EmptyMilkBottleItem;
import cn.aurorian.oasis.item.equipment.HorseShoe;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, Oasis.MODID);
    public static final DeferredHolder<Item, Item> CAERULEUS = ITEMS.register("caeruleus",
            () -> new cn.aurorian.oasis.item.CaeruleusItem(false, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CAERULEUS_BABY = ITEMS.register("caeruleus_baby",
            () -> new cn.aurorian.oasis.item.CaeruleusItem(true, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CAERULEUS_SPAWN_EGG = ITEMS.register("caeruleus_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.CAERULEUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PTEROCURSOR_XIANLUO_SPAWN_EGG = ITEMS.register(
            "pterocursor_xianluo_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.PTEROCURSOR_XIANLUO.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> UMBRELLA_TREE = ITEMS.register(
            "umbrella_tree", () -> new BlockItem(OasisBlocks.UMBRELLA_TREE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> UMBRELLA_TREE_LEAVES = ITEMS.register(
            "umbrella_tree_leaves", () -> new BlockItem(OasisBlocks.UMBRELLA_TREE_LEAVES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> UMBRELLA_TREE_WOOD = ITEMS.register(
            "umbrella_tree_wood", () -> new BlockItem(OasisBlocks.UMBRELLA_TREE_WOOD.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> TUBUNASUS_DUROVELA_SPAWN_EGG = OasisItems.ITEMS.register(
            "durovela_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.TUBUNASUS_DUROVELA.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TUBUNASUS_CLYDEROTUNDA_SPAWN_EGG = OasisItems.ITEMS.register(
            "clyderotunda_spawn_egg",
            () -> new SpawnEggItem(
                    OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PYGOPODUS_ANNULATUM_SPAWN_EGG = OasisItems.ITEMS.register(
            "annulatum_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.PYGOPODUS_ANNULATUM.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> IMPERIOVENATOR_REGIUS_SPAWN_EGG = OasisItems.ITEMS.register(
            "imperiovenator_spawn_egg",
            () -> new SpawnEggItem(
                    OasisEntities.IMPERIOVENATOR_REGIUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> UNGULA_CRISTOCORNUS_SPAWN_EGG = OasisItems.ITEMS.register(
            "ungula_cristocornus_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.UNGULA_CRISTOCORNUS.get(), 0xFFFFFF, 0x000000, new Item.Properties()));

    public static final DeferredHolder<Item, Item> TUBUNASUS_DUROVELA_LARGE_BUCKET = OasisItems.ITEMS.register(
            "durovela_large_bucket",
            () -> new ErsMobLargeBucket(
                    OasisEntities.TUBUNASUS_DUROVELA.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> TUBUNASUS_SADDLE =
            OasisItems.ITEMS.register("tubunasus_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(cn.aurorian.ers.entity.ErsTamableVehicle<?> entity) {
                    return entity instanceof TubunasusDurovelaEntity;
                }
            });
    public static final DeferredHolder<Item, Item> CRISTOCORNUS_SADDLE = OasisItems.ITEMS.register(
            "cristocornus_saddle", () -> new ErsSaddleItem(new Item.Properties().stacksTo(1)) {
                @Override
                protected boolean canEquip(cn.aurorian.ers.entity.ErsTamableVehicle<?> entity) {
                    return entity instanceof UngulaCristocornusEntity;
                }
            });

    public static final DeferredHolder<Item, Item> HORSESHOE =
            OasisItems.ITEMS.register("horseshoe", () -> new HorseShoe(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BONE = ITEMS.register("bone", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HEART = ITEMS.register("heart", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> INTESTINES =
            ITEMS.register("intestines", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LEATHER = ITEMS.register("leather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LIVER = ITEMS.register("liver", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LUNG = ITEMS.register("lung", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> EMBRYO = ITEMS.register("embryo", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COOKED_LUNG = ITEMS.register(
            "cooked_lung",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationModifier(0.6f)
                            .effect(() -> new MobEffectInstance(OasisMobEffects.BREATH_HOLD, 72000), 1)
                            .build())));
    public static final DeferredHolder<Item, Item> KIDNEY = ITEMS.register("kidney", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COOKED_KIDNEY = ITEMS.register(
            "cooked_kidney",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(1f)
                            .effect(() -> new MobEffectInstance(OasisMobEffects.APHRODISIAC, 72000), 1)
                            .build())));
    public static final DeferredHolder<Item, Item> ANNULATUM = ITEMS.register(
            "annulatum",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.5f)
                            .build())));
    public static final DeferredHolder<Item, Item> TUBUNASUS_MEAT = ITEMS.register(
            "tubunasus_meat",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.8f)
                            .build())));
    public static final DeferredHolder<Item, Item> COOKED_ANNULATUM = ITEMS.register(
            "cooked_annulatum",
            () -> new CookedAnnulatumItem(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.8f)
                            .build())));

    public static final DeferredHolder<Item, Item> TEASELGOURD = ITEMS.register(
            "teaselgourd",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4f)
                            .build())));
    public static final DeferredHolder<Item, Item> CUDMILK = ITEMS.register("cudmilk", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> EMPTY_MILK_BOTTLE =
            ITEMS.register("empty_milk_bottle", () -> new EmptyMilkBottleItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> DUROVELA_SPECIMEN = ITEMS.register(
            "durovela_specimen", () -> new BlockItem(OasisBlocks.DUROVELA_SPECIMEN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> CLYDEROTUNDA_SPECIMEN = ITEMS.register(
            "clyderotunda_specimen",
            () -> new BlockItem(OasisBlocks.CLYDEROTUNDA_SPECIMEN.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> KUIYUS_ICHTHYOIDES_SPAWN_EGG = ITEMS.register(
            "kuiyus_ichthyoides_spawn_egg",
            () -> new SpawnEggItem(OasisEntities.KUIYUS_ICHTHYOIDES.get(), 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> KUIYUS_ICHTHYOIDES_BUCKET = ITEMS.register(
            "kuiyus_ichthyoides_bucket",
            () -> new net.minecraft.world.item.MobBucketItem(
                    OasisEntities.KUIYUS_ICHTHYOIDES.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
