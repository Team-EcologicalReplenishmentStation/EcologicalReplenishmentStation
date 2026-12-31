package cn.aurorian.ers.entity.creatures.pterochirusdux.inventory;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class PterochirusDuxScreen extends AbstractContainerScreen<PterochirusDuxContainerMenu> {
    private static final ResourceLocation TEXTURE =
            EcologicalReplenishmentStation.prefix("textures/container/pterochirus_dux_container.png");
    private static final ResourceLocation ELITE_TEXTURE =
            EcologicalReplenishmentStation.prefix("textures/container/pterochirus_dux_container_elite.png");

    public PterochirusDuxScreen(PterochirusDuxContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = this.menu.entity.isElite() ? ELITE_TEXTURE : TEXTURE;
        guiGraphics.blit(texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        this.menu.entity.getAnimator().isInScreen = true;
        InventoryScreen.renderEntityInInventoryFollowsMouse(
                guiGraphics,
                this.leftPos + 20,
                this.topPos + 10,
                this.leftPos + 82,
                this.topPos + 70,
                10,
                0.0F,
                mouseX,
                mouseY,
                this.menu.entity);
        this.menu.entity.getAnimator().isInScreen = false;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
