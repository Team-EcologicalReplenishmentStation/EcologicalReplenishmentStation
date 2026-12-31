package cn.aurorian.oasis.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.render.entity.ErsRenderer;
import cn.aurorian.oasis.client.model.DurovelaSpecimenModel;
import cn.aurorian.oasis.client.model.PygopodusAnnulatumModel;
import cn.aurorian.oasis.client.render.ImperiovenatorRegiusRender;
import cn.aurorian.oasis.client.render.PterocursorXianluoRender;
import cn.aurorian.oasis.client.render.TubunasusClyderotundaRender;
import cn.aurorian.oasis.client.render.TubunasusDurovelaRender;
import cn.aurorian.oasis.client.render.UngulaCristocornusRender;
import cn.aurorian.oasis.entity.imperiovenatorregius.inventory.ImperiovenatorRegiusScreen;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.inventory.TubunasusClyderotundaScreen;
import cn.aurorian.oasis.entity.tubunasusdurovela.inventory.TubunasusDurovelaScreen;
import cn.aurorian.oasis.entity.ungulacristocornus.inventory.UngulaCristocornusScreen;
import cn.aurorian.oasis.init.OasisBlockEntities;
import cn.aurorian.oasis.init.OasisContainers;
import cn.aurorian.oasis.init.OasisEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@EventBusSubscriber(
        modid = EcologicalReplenishmentStation.MODID,
        value = Dist.CLIENT)
public class OasisClientModListener {
    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OasisEntities.CAERULEUS.get(), context ->
                new software.bernie.geckolib.renderer.GeoEntityRenderer<>(context,
                        new cn.aurorian.oasis.client.model.CaeruleusModel()));
        event.registerEntityRenderer(OasisEntities.PTEROCURSOR_XIANLUO.get(), PterocursorXianluoRender::new);
        event.registerEntityRenderer(OasisEntities.KUIYUS_ICHTHYOIDES.get(), context ->
                new ErsRenderer<>(context, new cn.aurorian.oasis.client.model.KuiyusIchthyoidesModel(), 45));
        event.registerEntityRenderer(OasisEntities.TUBUNASUS_DUROVELA.get(), TubunasusDurovelaRender::new);
        event.registerEntityRenderer(OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(), TubunasusClyderotundaRender::new);
        event.registerEntityRenderer(
                OasisEntities.PYGOPODUS_ANNULATUM.get(),
                (EntityRendererProvider.Context context) ->
                        new ErsRenderer<>(context, new PygopodusAnnulatumModel(), 0));
        event.registerEntityRenderer(OasisEntities.IMPERIOVENATOR_REGIUS.get(), ImperiovenatorRegiusRender::new);
        event.registerEntityRenderer(OasisEntities.UNGULA_CRISTOCORNUS.get(), UngulaCristocornusRender::new);

        event.registerBlockEntityRenderer(
                OasisBlockEntities.DUROVELA_SPECIMEN_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new GeoBlockRenderer<>(new DurovelaSpecimenModel()));
    }

    @SubscribeEvent
    public static void registerScreens(final RegisterMenuScreensEvent event) {
        event.register(OasisContainers.DUROVELA_CONTAINER.get(), TubunasusDurovelaScreen::new);
        event.register(OasisContainers.CLYDEROTUNDA_CONTAINER.get(), TubunasusClyderotundaScreen::new);
        event.register(OasisContainers.REGIUS_CONTAINER.get(), ImperiovenatorRegiusScreen::new);
        event.register(OasisContainers.UNGULA_CRISTOCORNUS_CONTAINER.get(), UngulaCristocornusScreen::new);
    }
}
