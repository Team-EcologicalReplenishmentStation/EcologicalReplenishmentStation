package cn.aurorian.ers;

import cn.aurorian.ers.client.ErsDataTickets;
import cn.aurorian.ers.client.animator.AnimationLibrary;
import cn.aurorian.ers.client.gui.VehicleStaminaRenderer;
import cn.aurorian.ers.config.ErsClientConfig;
import cn.aurorian.ers.config.ErsServerConfig;
import cn.aurorian.ers.init.*;
import cn.aurorian.oasis.init.*;
import cn.aurorian.oasis.init.OasisBlocks;
import cn.aurorian.oasis.init.OasisItems;
import java.util.Locale;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(EcologicalReplenishmentStation.MODID)
public class EcologicalReplenishmentStation {

    public static final String MODID = "ers";

    public static boolean AlexsMobsLoaded;
    public static boolean PrehistoricFaunaLoaded;
    public static boolean leawindLoaded = false;

    public EcologicalReplenishmentStation(IEventBus modEventBus, ModContainer modContainer) {
        initRegister(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::setupClient);
        ErsClientConfig.register(modContainer);
        ErsServerConfig.register(modContainer);

        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(VehicleStaminaRenderer::registerStaminaOverlay);
        }
    }

    private void initRegister(IEventBus eventBus) {
        ErsAttachments.register(eventBus);
        ErsVehicleAi.register(eventBus);
        ErsEntities.register(eventBus);
        ErsContainers.register(eventBus);
        ErsBlocks.register(eventBus);
        ErsBlockEntities.register(eventBus);
        ErsItems.register(eventBus);
        ErsMobEffects.register(eventBus);
        ErsCreativeTab.register(eventBus);
        ErsSerializers.register(eventBus);
        ErsDataTickets.register();
        ErsSounds.SOUND_EVENTS.register(eventBus);
        ErsParticleType.PARTICLE_TYPES.register(eventBus);
        ErsBiomeModifierSerializers.register(eventBus);
        ErsGlobalLootModifiers.register(eventBus);

        OasisEntities.register(eventBus);
        OasisBlocks.register(eventBus);
        cn.aurorian.oasis.world.OasisTreeWorldgen.register(eventBus);
        OasisBlockEntities.register(eventBus);
        OasisContainers.register(eventBus);
        OasisItems.register(eventBus);
        OasisCreativeTab.register(eventBus);
        OasisMobEffects.register(eventBus);
        OasisPotion.register(eventBus);
        OasisSounds.SOUND_EVENTS.register(eventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        AlexsMobsLoaded = ModList.get().isLoaded("alexsmobs");
        PrehistoricFaunaLoaded = ModList.get().isLoaded("prehistoricfauna");
        ErsItems.registerComposterBlock();
    }

    public void setupClient(FMLClientSetupEvent event) {
        AnimationLibrary.init();
        leawindLoaded = ModList.get().isLoaded("leawind_third_person");
        ItemProperties.register(
                ErsItems.DRAGON_CLAW_HARPOON.get(),
                prefix("throwing"),
                (stack, level, entity, p) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    public static ResourceLocation prefix(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name.toLowerCase(Locale.ROOT));
    }
}
