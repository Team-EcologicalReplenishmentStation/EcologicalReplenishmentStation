package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.ErsFlyableVehicle;
import cn.aurorian.ers.entity.inventory.AbstractMountContainerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID, value = Dist.CLIENT)
public final class SoulPreview {
    private SoulPreview() {}

    @SubscribeEvent
    public static void onInventoryInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen
                && screen.getMenu() instanceof AbstractMountContainerMenu<?> menu && menu.isFlutePreview()) {
            prepare(menu.entity);
        }
    }

    @SubscribeEvent
    public static void tickInventoryPreview(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen
                && screen.getMenu() instanceof AbstractMountContainerMenu<?> menu && menu.isFlutePreview()) {
            // Detached copies need an animation clock without AI or physics.
            menu.entity.tickCount++;
        }
    }

    @SuppressWarnings("unchecked")
    static void prepare(LivingEntity pet) {
        if (!(pet instanceof GeoEntity animatable)) return;
        pet.setOnGround(true);
        if (pet instanceof TamableAnimal animal) {
            animal.setOrderedToSit(false);
            animal.setInSittingPose(false);
        }
        if (pet instanceof ErsFlyableVehicle<?> flyer) flyer.setFlying(false);

        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(pet) instanceof GeoEntityRenderer<?> renderer)) return;
        // Only the copy made for this screen owns these controllers. Never change the live mount.
        var manager = animatable.getAnimatableInstanceCache().getManagerForId(pet.getId());
        GeoModel<GeoEntity> model = (GeoModel<GeoEntity>) renderer.getGeoModel();
        // Some aquatic species only have a swimming loop and a stranded animation.
        String loop = "animation.idle";
        if (model.getAnimation(animatable, loop) == null) {
            loop = "animation.swim";
            if (model.getAnimation(animatable, loop) == null) return;
        }
        manager.getAnimationControllers().clear();
        var idle = RawAnimation.begin().thenLoop(loop);
        manager.addController(new AnimationController<>(animatable, "main", 0, state -> state.setAndContinue(idle)));
    }
}
