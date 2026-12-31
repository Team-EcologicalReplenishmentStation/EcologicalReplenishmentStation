package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Oasis.MODID);
    public static DeferredHolder<CreativeModeTab, CreativeModeTab> ERS_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oasis_group"))
            .icon(() -> OasisItems.TUBUNASUS_DUROVELA_SPAWN_EGG.get().getDefaultInstance())
            .displayItems((par, output) -> {
                output.accept(OasisItems.UMBRELLA_TREE.get());
                output.accept(OasisItems.UMBRELLA_TREE_WOOD.get());
                output.accept(OasisItems.UMBRELLA_TREE_LEAVES.get());

                output.accept(OasisItems.TUBUNASUS_DUROVELA_SPAWN_EGG.get());
                output.accept(OasisItems.TUBUNASUS_CLYDEROTUNDA_SPAWN_EGG.get());
                output.accept(OasisItems.PYGOPODUS_ANNULATUM_SPAWN_EGG.get());
                output.accept(OasisItems.IMPERIOVENATOR_REGIUS_SPAWN_EGG.get());
                output.accept(OasisItems.UNGULA_CRISTOCORNUS_SPAWN_EGG.get());
                output.accept(OasisItems.CAERULEUS_SPAWN_EGG.get());
                output.accept(OasisItems.PTEROCURSOR_XIANLUO_SPAWN_EGG.get());
                output.accept(OasisItems.KUIYUS_ICHTHYOIDES_SPAWN_EGG.get());
                output.accept(OasisItems.KUIYUS_ICHTHYOIDES_BUCKET.get());
                output.accept(OasisItems.TUBUNASUS_DUROVELA_LARGE_BUCKET.get());
                output.accept(OasisItems.CAERULEUS.get());
                output.accept(OasisItems.CAERULEUS_BABY.get());
                output.accept(OasisItems.TUBUNASUS_SADDLE.get());
                output.accept(OasisItems.CRISTOCORNUS_SADDLE.get());
                output.accept(OasisItems.HORSESHOE.get());
                output.accept(OasisItems.BONE.get());
                output.accept(OasisItems.HEART.get());
                output.accept(OasisItems.INTESTINES.get());
                output.accept(OasisItems.LEATHER.get());
                output.accept(OasisItems.LIVER.get());
                output.accept(OasisItems.LUNG.get());
                output.accept(OasisItems.EMBRYO.get());
                output.accept(OasisItems.COOKED_LUNG.get());
                output.accept(OasisItems.KIDNEY.get());
                output.accept(OasisItems.COOKED_KIDNEY.get());
                output.accept(OasisItems.ANNULATUM.get());
                output.accept(OasisItems.COOKED_ANNULATUM.get());
                output.accept(OasisItems.TUBUNASUS_MEAT.get());

                output.accept(OasisItems.TEASELGOURD.get());
                output.accept(OasisItems.CUDMILK.get());
                output.accept(OasisItems.EMPTY_MILK_BOTTLE.get());
                output.accept(OasisItems.DUROVELA_SPECIMEN.get());
                //                output.accept(OasisItems.CLYDEROTUNDA_SPECIMEN.get());
            })
            .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
