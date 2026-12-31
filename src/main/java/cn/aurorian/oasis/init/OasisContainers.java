package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.imperiovenatorregius.ImperiovenatorRegiusEntity;
import cn.aurorian.oasis.entity.imperiovenatorregius.inventory.ImperiovenatorRegiusContainerMenu;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.TubunasusClyderotundaEntity;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.inventory.TubunasusClyderotundaContainerMenu;
import cn.aurorian.oasis.entity.tubunasusdurovela.TubunasusDurovelaEntity;
import cn.aurorian.oasis.entity.tubunasusdurovela.inventory.TubunasusDurovelaContainerMenu;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import cn.aurorian.oasis.entity.ungulacristocornus.inventory.UngulaCristocornusContainerMenu;
import net.minecraft.world.inventory.MenuType;
import cn.aurorian.ers.entity.inventory.MountMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisContainers {
    public static final DeferredRegister<MenuType<?>> CONTAINERS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MENU, Oasis.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<TubunasusDurovelaContainerMenu>> DUROVELA_CONTAINER =
            CONTAINERS.register(
                    "durovela_container",
                    () -> MountMenus.register(TubunasusDurovelaEntity.class,
                            TubunasusDurovelaContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<TubunasusClyderotundaContainerMenu>> CLYDEROTUNDA_CONTAINER =
            CONTAINERS.register(
                    "tubunasus_clyderotunda_container",
                    () -> MountMenus.register(TubunasusClyderotundaEntity.class,
                            TubunasusClyderotundaContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ImperiovenatorRegiusContainerMenu>> REGIUS_CONTAINER =
            CONTAINERS.register(
                    "imperiovenator_regius_container",
                    () -> MountMenus.register(ImperiovenatorRegiusEntity.class,
                            ImperiovenatorRegiusContainerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<UngulaCristocornusContainerMenu>> UNGULA_CRISTOCORNUS_CONTAINER =
            CONTAINERS.register(
                    "ungula_cristocornus_container",
                    () -> MountMenus.register(UngulaCristocornusEntity.class,
                            UngulaCristocornusContainerMenu::new));

    public static void register(IEventBus bus) {
        CONTAINERS.register(bus);
    }
}
