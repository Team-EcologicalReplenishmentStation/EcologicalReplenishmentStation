package cn.aurorian.oasis.data;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.init.OasisItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class OasisItemModelProvider extends ItemModelProvider {

    public OasisItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Oasis.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        this.withExistingParent("kuiyus_ichthyoides_spawn_egg", this.mcLoc("item/generated"))
                .texture("layer0", this.modLoc("item/kuiyus_ichthyoides_spawn_egg"));
        this.withExistingParent("kuiyus_ichthyoides_bucket", this.mcLoc("item/generated"))
                .texture("layer0", this.modLoc("item/kuiyus_ichthyoides_bucket"));
        this.simpleItem(OasisItems.CAERULEUS.get());
        this.simpleItem(OasisItems.CAERULEUS_BABY.get());
        this.simpleItem(OasisItems.CAERULEUS_SPAWN_EGG.get());
        this.simpleItem(OasisItems.PTEROCURSOR_XIANLUO_SPAWN_EGG.get());
        this.getBuilder("umbrella_tree").parent(new ModelFile.UncheckedModelFile(modLoc("block/umbrella_tree")));
        this.getBuilder("umbrella_tree_wood")
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/umbrella_tree_wood")));
        this.getBuilder("umbrella_tree_leaves")
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/umbrella_tree_leaves")));

        // Oasis
        this.simpleItem(OasisItems.TUBUNASUS_DUROVELA_SPAWN_EGG.get());
        this.simpleItem(OasisItems.TUBUNASUS_CLYDEROTUNDA_SPAWN_EGG.get());
        this.simpleItem(OasisItems.PYGOPODUS_ANNULATUM_SPAWN_EGG.get());
        this.simpleItem(OasisItems.IMPERIOVENATOR_REGIUS_SPAWN_EGG.get());
        this.simpleItem(OasisItems.UNGULA_CRISTOCORNUS_SPAWN_EGG.get());
        this.simpleItem(OasisItems.CRISTOCORNUS_SADDLE.get());
        this.simpleItem(OasisItems.TUBUNASUS_DUROVELA_LARGE_BUCKET.get());
        this.simpleItem(OasisItems.TUBUNASUS_SADDLE.get());
        this.simpleItem(OasisItems.HORSESHOE.get());
        this.simpleItem(OasisItems.BONE.get());
        this.simpleItem(OasisItems.HEART.get());
        this.simpleItem(OasisItems.INTESTINES.get());
        this.simpleItem(OasisItems.LEATHER.get());
        this.simpleItem(OasisItems.LIVER.get());
        this.simpleItem(OasisItems.LUNG.get());
        this.simpleItem(OasisItems.EMBRYO.get());
        this.simpleItem(OasisItems.COOKED_LUNG.get());
        this.simpleItem(OasisItems.KIDNEY.get());
        this.simpleItem(OasisItems.COOKED_KIDNEY.get());
        this.simpleItem(OasisItems.ANNULATUM.get());
        this.simpleItem(OasisItems.TUBUNASUS_MEAT.get());
        this.simpleItem(OasisItems.COOKED_ANNULATUM.get());
        this.simpleItem(OasisItems.TEASELGOURD.get());
        this.simpleItem(OasisItems.CUDMILK.get());
        this.simpleItem(OasisItems.EMPTY_MILK_BOTTLE.get());

        this.simpleItem(OasisItems.DUROVELA_SPECIMEN.get());
        //        this.simpleItem(OasisItems.CLYDEROTUNDA_SPECIMEN.get());
    }

    private void simpleItem(Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        this.withExistingParent(path, this.mcLoc("item/generated")).texture("layer0", this.modLoc("item/" + path));
    }
}
