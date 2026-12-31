package cn.aurorian.ers.mixin;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class MixinForgeGui {
    @Shadow
    public int rightHeight;

    @Unique
    private static final ResourceLocation ERS_VEHICLE_HEART_CONTAINER =
            ResourceLocation.withDefaultNamespace("hud/heart/vehicle_container");
    @Unique
    private static final ResourceLocation ERS_VEHICLE_HEART_FULL =
            ResourceLocation.withDefaultNamespace("hud/heart/vehicle_full");
    @Unique
    private static final ResourceLocation ERS_VEHICLE_HEART_HALF =
            ResourceLocation.withDefaultNamespace("hud/heart/vehicle_half");

    @Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
    protected void renderHealthMount(GuiGraphics guiGraphics, CallbackInfo ci) {
        int width = guiGraphics.guiWidth();
        int height = guiGraphics.guiHeight();
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        Entity tmp = player.getVehicle();
        if (tmp instanceof ErsTamableVehicle<?>) {
            if (minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
                ci.cancel();
                return;
            }

            int left_align = width / 2 + 91;
            minecraft.getProfiler().popPush("mountHealth");
            RenderSystem.enableBlend();
            LivingEntity mount = (LivingEntity) tmp;

            float health = mount.getHealth();
            float healthMax = mount.getMaxHealth();
            float healthPercent = health / healthMax;

            int top = height - this.rightHeight;

            int totalHearts = 10;

            for (int i = 0; i < totalHearts; ++i) {
                int x = left_align - i * 8 - 9;
                guiGraphics.blitSprite(ERS_VEHICLE_HEART_CONTAINER, x, top, 9, 9);
            }

            int filledHearts = (int) (totalHearts * healthPercent);
            float partialHeart = (totalHearts * healthPercent) - filledHearts;

            for (int i = 0; i < filledHearts; ++i) {
                int x = left_align - i * 8 - 9;
                guiGraphics.blitSprite(ERS_VEHICLE_HEART_FULL, x, top, 9, 9);
            }

            if (partialHeart > 0 && filledHearts < totalHearts) {
                int x = left_align - filledHearts * 8 - 9;
                guiGraphics.blitSprite(ERS_VEHICLE_HEART_HALF, x, top, 9, 9);
            }

            this.rightHeight += 10;
            RenderSystem.disableBlend();
            ci.cancel();
        }
    }
}
