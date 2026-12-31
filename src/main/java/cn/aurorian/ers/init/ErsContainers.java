package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.inventory.AquicornisDinosauriformisContainerMenu;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.inventory.CristatodromeusBrachypterusContainerMenu;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.inventory.DentisaurusLongirostrisContainerMenu;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.EosuchosaurusAntiquusEntity;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.inventory.EosuchosaurusAntiquusContainerMenu;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import cn.aurorian.ers.entity.creatures.pterochirusdux.inventory.PterochirusDuxContainerMenu;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.inventory.TerridensaurusSaevusContainerMenu;
import net.minecraft.world.inventory.MenuType;
import cn.aurorian.ers.entity.inventory.MountMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsContainers {
    public static final DeferredRegister<MenuType<?>> CONTAINERS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MENU, EcologicalReplenishmentStation.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<DentisaurusLongirostrisContainerMenu>> SWAMP_DRAGON_CONTAINER =
            CONTAINERS.register(
                    "swamp_dragon_container",
                    () -> MountMenus.register(DentisaurusLongirostrisEntity.class,
                            DentisaurusLongirostrisContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AquicornisDinosauriformisContainerMenu>>
            AQUICORNIS_DINOSAURIFORMIS_CONTAINER = CONTAINERS.register(
                    "aquicornis_dinosauriformis_container",
                    () -> MountMenus.register(AquicornisDinosauriformisEntity.class,
                            AquicornisDinosauriformisContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<TerridensaurusSaevusContainerMenu>> TERRIDENS_SAEVUS_CONTAINER =
            CONTAINERS.register(
                    "terridens_saevus_container",
                    () -> MountMenus.register(TerridensaurusSaevusEntity.class,
                            TerridensaurusSaevusContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EosuchosaurusAntiquusContainerMenu>> EOSUCHOSAURUS_ANTIQUUS_CONTAINER =
            CONTAINERS.register(
                    "eosuchosaurus_antiquus_container",
                    () -> MountMenus.register(EosuchosaurusAntiquusEntity.class,
                            EosuchosaurusAntiquusContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CristatodromeusBrachypterusContainerMenu>>
            CRISTATODROMEUS_BRACHYPTERUS_CONTAINER = CONTAINERS.register(
                    "cristatodromeus_brachypterus_container",
                    () -> MountMenus.register(CristatodromeusBrachypterusEntity.class,
                            CristatodromeusBrachypterusContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PterochirusDuxContainerMenu>> PTEROCHIRUS_DUX_CONTAINER =
            CONTAINERS.register(
                    "pterochirus_dux_container",
                    () -> MountMenus.register(PterochirusDuxEntity.class,
                            PterochirusDuxContainerMenu::new));

    public static void register(IEventBus bus) {
        CONTAINERS.register(bus);
    }
}
