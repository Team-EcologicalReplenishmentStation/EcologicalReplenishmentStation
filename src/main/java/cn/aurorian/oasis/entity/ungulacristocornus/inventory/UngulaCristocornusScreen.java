package cn.aurorian.oasis.entity.ungulacristocornus.inventory;

import cn.aurorian.oasis.Oasis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class UngulaCristocornusScreen extends AbstractContainerScreen<UngulaCristocornusContainerMenu> {
    private static final ResourceLocation TEXTURE =
            Oasis.prefix("textures/container/ungula_cristocornus_container.png");

    {
        imageWidth = 176;
        imageHeight = 166;
    }

    public UngulaCristocornusScreen(UngulaCristocornusContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        menu.entity.getAnimator().isInScreen = true;
        InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics,
                leftPos + 20,
                topPos + 10,
                leftPos + 82,
                topPos + 70,
                10,
                0.0F,
                mouseX,
                mouseY,
                menu.entity);
        menu.entity.getAnimator().isInScreen = false;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
