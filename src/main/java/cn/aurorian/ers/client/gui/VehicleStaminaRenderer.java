package cn.aurorian.ers.client.gui;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class VehicleStaminaRenderer {
    static Minecraft minecraft = Minecraft.getInstance();
    public static ResourceLocation STAMINA = EcologicalReplenishmentStation.prefix("textures/gui/stamina.png");
    protected static final RandomSource random = RandomSource.create();
    public static void renderLayer(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        render(minecraft.gui, guiGraphics, guiGraphics.guiWidth(), guiGraphics.guiHeight(), minecraft.player);
    }

    @SuppressWarnings("unused")
    public static void render(Gui gui, GuiGraphics guiGraphics, int width, int height, Player player) {
        if (player != null
                && minecraft.gameMode != null
                && minecraft.gameMode.canHurtPlayer()
                && player.getVehicle() instanceof ErsTamableVehicle<?> vehicle) {
            minecraft.getProfiler().push("stamina");
            RenderSystem.enableBlend();

            int left = width / 2 + 91;
            int top = height - gui.rightHeight;
            gui.rightHeight += 10;

            float level = vehicle.getStamina() / 5;

            for (int i = 0; i < 10; ++i) {
                int idx = i * 2 + 1;
                int x = left - i * 8 - 9;
                int y = top;

                if (level <= 50 && gui.getGuiTicks() % (level * 3 + 1) == 0) {
                    y = top + (random.nextInt(3) - 1);
                }

                guiGraphics.blit(STAMINA, x, y, 0, 0, 9, 9, 25, 9);

                if (idx < level) guiGraphics.blit(STAMINA, x, y, 16, 0, 9, 9, 25, 9);
                else if (idx == level) guiGraphics.blit(STAMINA, x, y, 8, 0, 9, 9, 25, 9);
            }
            RenderSystem.disableBlend();

            minecraft.getProfiler().pop();
        }
    }

    public static void registerStaminaOverlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.VEHICLE_HEALTH, EcologicalReplenishmentStation.prefix("stamina"), VehicleStaminaRenderer::renderLayer);
    }
}
