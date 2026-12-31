package cn.aurorian.ers.data.loot;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsItems;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.data.loot.packs.VanillaEntityLoot;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jetbrains.annotations.NotNull;

public class ErsEntityLoot extends VanillaEntityLoot {
    public ErsEntityLoot(HolderLookup.Provider registries) {
        super(registries);
    }

    @Override
    public void generate() {
        this.add(
                ErsEntities.DENTISAURUS_LONGIROSTRIS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.SWAMP_DRAGON_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0.0F, 1.0F))))
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.FLUORESCENCE_LENS.get())))
                        .withPool(LootPool.lootPool()
                                .when(LootItemRandomChanceCondition.randomChance(0.3F))
                                .add(LootItem.lootTableItem(ErsItems.SWAMP_DRAGON_CLAW.get()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries,
                                        UniformGenerator.between(0.0F, 1.0F)))));
        this.add(
                ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.DINOSAURIFORMIS_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries,
                                        UniformGenerator.between(0.0F, 1.0F)))));
        this.add(
                ErsEntities.LATIMERIA_PERCOIDES.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.PERCH.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries,
                                        UniformGenerator.between(0.0F, 1.0F)))));
        this.add(
                ErsEntities.LATIMERIA_SUCHOMIMUS.get(),
                LootTable.lootTable()
                        //
                        // .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                        //                        .add(LootItem.lootTableItem(ErsItems.SUCHOMIMUS_TOOTH.get()))
                        //                        .when(LootItemRandomChanceCondition.randomChance(0.3F))
                        //
                        // .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0.0F,
                        // 1.0F))))

                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.SUCHOMIMUS.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));
        this.add(
                ErsEntities.TACHYPLEUS_GLADIUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.HORSESHOE_CRAB_STINGER.get()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0.0F, 1.0F))))
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.HORSESHOE_CRAB_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));
        this.add(
                ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.CHLAMYDOSELACHOIDES_TOOTH.get()))
                                .when(LootItemRandomChanceCondition.randomChance(0.3F))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0.0F, 1.0F))))
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.CHLAMYDOSELACHOIDES.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));
        this.add(
                ErsEntities.TERRIDENSAURUS_SAEVUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.SAEVUS_MEAT.get()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0.0F, 1.0F)))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.SARCOPETERUS.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.ACICULABULAR.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.MANDGEMARE_LABIUM.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.LABIUM.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.BENTHOSUCHUS_PLANIDENS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.PLANIDENS.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.TACHYCARIS_GUSTATUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.TACHYCARIS_GUSTATUS_MEAT.get()))));

        this.add(
                ErsEntities.REMIPES_SICARIUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.REMIPES_SICARIUS.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries,
                                        UniformGenerator.between(0.0F, 1.0F)))));

        this.add(
                ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.ANTIQUUS_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.PTEROCHIRUS_DUX.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.PTEROCHIRUS_DUX_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries,
                                        UniformGenerator.between(0.0F, 1.0F)))));

        this.add(ErsEntities.ECHINOMORPHUS_CONVERGENS.get(), LootTable.lootTable());

        this.add(
                ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.LONGICOLLIS.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));

        this.add(
                ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.get(),
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(ErsItems.BRACHYPTERUS_MEAT.get()))
                                .apply(SmeltItemFunction.smelted()
                                        .when(shouldSmeltLoot()))));
    }

    @Override
    protected @NotNull Stream<EntityType<?>> getKnownEntityTypes() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(entities -> Objects.requireNonNull(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entities))
                        .getNamespace()
                        .equals(EcologicalReplenishmentStation.MODID));
    }
}
