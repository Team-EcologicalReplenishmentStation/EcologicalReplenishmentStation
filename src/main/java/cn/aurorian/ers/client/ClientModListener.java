package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.model.entity.ChlamydoselachoidesModel;
import cn.aurorian.ers.client.model.entity.DragonClawHarpoonModel;
import cn.aurorian.ers.client.model.entity.EchinomorphusConvergensModel;
import cn.aurorian.ers.client.model.layer.ErsLayers;
import cn.aurorian.ers.client.render.ErsRendererWithGlowingMask;
import cn.aurorian.ers.client.render.block.ArtifacialNestRender;
import cn.aurorian.ers.client.render.block.ErsBlockRenderer;
import cn.aurorian.ers.client.render.block.FecesRender;
import cn.aurorian.ers.client.render.entity.*;
import cn.aurorian.ers.client.render.entity.PterochirusDuxRender;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.inventory.AquicornisDinosauriformisScreen;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.inventory.CristatodromeusBrachypterusScreen;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.inventory.DentisaurusLongirostrisScreen;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.inventory.EosuchosaurusAntiquusScreen;
import cn.aurorian.ers.entity.creatures.pterochirusdux.inventory.PterochirusDuxScreen;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.inventory.TerridensaurusSaevusScreen;
import cn.aurorian.ers.init.ErsBlockEntities;
import cn.aurorian.ers.init.ErsContainers;
import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsKeyBindings;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(
        modid = EcologicalReplenishmentStation.MODID,
        value = Dist.CLIENT)
public final class ClientModListener {
    @SubscribeEvent
    public static void registerReloadListeners(final RegisterClientReloadListenersEvent event) {
        // ResourceManager is reused across F3+T reloads, so identity checks are insufficient.
        event.registerReloadListener((ResourceManagerReloadListener) manager -> ErsAnimationCache.clear());
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ErsEntities.SUB_HITBOX.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ErsEntities.DENTISAURUS_LONGIROSTRIS.get(), SwampDragonRender::new);
        event.registerEntityRenderer(
                ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(), AquicornisDinosauriformisRender::new);
        event.registerEntityRenderer(ErsEntities.LATIMERIA_PERCOIDES.get(), ErsRendererWithGlowingMask::new);
        event.registerEntityRenderer(ErsEntities.LATIMERIA_SUCHOMIMUS.get(), SuchomimusRender::new);
        event.registerEntityRenderer(
                ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(),
                (EntityRendererProvider.Context context) -> new ErsRendererWithGlowingMask<>(context, 10));
        event.registerEntityRenderer(
                ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(),
                (EntityRendererProvider.Context context) -> new ErsRenderer<>(context, 50));
        event.registerEntityRenderer(
                ErsEntities.TACHYPLEUS_GLADIUS.get(),
                (EntityRendererProvider.Context context) -> new ErsRenderer<>(context, 15));
        event.registerEntityRenderer(
                ErsEntities.TACHYCARIS_GUSTATUS.get(),
                (EntityRendererProvider.Context context) -> new ErsRenderer<>(context, 15));
        event.registerEntityRenderer(
                ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(),
                (EntityRendererProvider.Context context) ->
                        new ErsRenderer<>(context, new ChlamydoselachoidesModel(), 45));
        event.registerEntityRenderer(ErsEntities.TERRIDENSAURUS_SAEVUS.get(), TerridensaurusSaevusRender::new);
        event.registerEntityRenderer(ErsEntities.MANDGEMARE_LABIUM.get(), MandgemareLabiumRender::new);
        event.registerEntityRenderer(ErsEntities.BENTHOSUCHUS_PLANIDENS.get(), PlanidensRender::new);
        event.registerEntityRenderer(ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(), EosuchosaurusAntiquusRender::new);
        event.registerEntityRenderer(
                ErsEntities.ECHINOMORPHUS_CONVERGENS.get(),
                (EntityRendererProvider.Context context) ->
                        new ErsRenderer<>(context, new EchinomorphusConvergensModel(), 0));
        event.registerEntityRenderer(ErsEntities.PTEROCHIRUS_DUX.get(), PterochirusDuxRender::new);
        event.registerEntityRenderer(
                ErsEntities.REMIPES_SICARIUS.get(),
                (EntityRendererProvider.Context context) -> new ErsRenderer<>(context, 15));
        event.registerEntityRenderer(
                ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(),
                (EntityRendererProvider.Context context) -> new ErsRenderer<>(context, 10));
        event.registerEntityRenderer(
                ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.get(), CristatodromeusBrachypterusRender::new);
        event.registerBlockEntityRenderer(
                ErsBlockEntities.BONE_FECES_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) ->
                        new FecesRender(ErsBlockEntities.BONE_FECES_BLOCK_ENTITY.get()));
        event.registerBlockEntityRenderer(
                ErsBlockEntities.SMALL_FECES_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) ->
                        new FecesRender(ErsBlockEntities.SMALL_FECES_BLOCK_ENTITY.get()));
        event.registerBlockEntityRenderer(
                ErsBlockEntities.LARGE_FECES_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) ->
                        new FecesRender(ErsBlockEntities.LARGE_FECES_BLOCK_ENTITY.get()));
        event.registerBlockEntityRenderer(
                ErsBlockEntities.GLASSES_FECES_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) ->
                        new FecesRender(ErsBlockEntities.GLASSES_FECES_BLOCK_ENTITY.get()));
        event.registerBlockEntityRenderer(
                ErsBlockEntities.TEL_FECES_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) ->
                        new FecesRender(ErsBlockEntities.TEL_FECES_BLOCK_ENTITY.get()));
        event.registerBlockEntityRenderer(
                ErsBlockEntities.SWAMP_DRAGON_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.SAEVUS_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.DINOSAURIFORMIS_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.ANTIQUUS_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.BRACHYPTERUS_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.DUX_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ErsBlockRenderer<>());
        event.registerBlockEntityRenderer(
                ErsBlockEntities.ARTIFICIAL_NEST_BLOCK_ENTITY.get(),
                (BlockEntityRendererProvider.Context context) -> new ArtifacialNestRender());

        event.registerEntityRenderer(ErsEntities.DRAGON_CLAW_HARPOON.get(), DragonClawHarpoonRender::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ErsLayers.DRAGON_CLAW_HARPOON, DragonClawHarpoonModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerContainers(final RegisterMenuScreensEvent event) {
        event.register(ErsContainers.SWAMP_DRAGON_CONTAINER.get(), DentisaurusLongirostrisScreen::new);
        event.register(ErsContainers.AQUICORNIS_DINOSAURIFORMIS_CONTAINER.get(), AquicornisDinosauriformisScreen::new);
        event.register(ErsContainers.TERRIDENS_SAEVUS_CONTAINER.get(), TerridensaurusSaevusScreen::new);
        event.register(ErsContainers.EOSUCHOSAURUS_ANTIQUUS_CONTAINER.get(), EosuchosaurusAntiquusScreen::new);
        event.register(ErsContainers.CRISTATODROMEUS_BRACHYPTERUS_CONTAINER.get(), CristatodromeusBrachypterusScreen::new);
        event.register(ErsContainers.PTEROCHIRUS_DUX_CONTAINER.get(), PterochirusDuxScreen::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ErsKeyBindings.DIVE_KEY);
        event.register(ErsKeyBindings.ATTACK_KEY);
        event.register(ErsKeyBindings.ATTACK2_KEY);
        event.register(ErsKeyBindings.ATTACK3_KEY);
        event.register(ErsKeyBindings.ATTACK4_KEY);
    }
}
