package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.config.ErsClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID, value = Dist.CLIENT)
public final class QuestInventoryButton extends Button {
    private final AbstractContainerScreen<?> inventory;

    private QuestInventoryButton(AbstractContainerScreen<?> inventory) {
        super(0, 0, 18, 18, Component.translatable("gui.ers.quests"),
                button -> Minecraft.getInstance().setScreen(new QuestScreen()), DEFAULT_NARRATION);
        this.inventory = inventory;
        setTooltip(Tooltip.create(getMessage()));
        visible = false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void addButton(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            event.addListener(new QuestInventoryButton((AbstractContainerScreen<?>) event.getScreen()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void updatePlacement(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen)) return;
        for (var child : event.getScreen().children()) {
            if (child instanceof QuestInventoryButton button) {
                button.place();
                break;
            }
        }
    }

    private void place() {
        visible = false;
        boolean creative = inventory instanceof CreativeModeInventoryScreen;
        if (inventory instanceof CreativeModeInventoryScreen screen && !screen.isInventoryOpen()) return;
        if (inventory instanceof InventoryScreen screen && screen.width < 379 && screen.getRecipeBookComponent().isVisible()) return;
        if (!inventory.getMenu().getCarried().isEmpty()) return;

        // Follow the inventory when the recipe book shifts it. Leave the screen edges
        // free for overlay sidebars that do not register vanilla widgets.
        int x = inventory.getGuiLeft() + ErsClientConfig.QUEST_BUTTON_OFFSET_X.get();
        int y = inventory.getGuiTop() + ErsClientConfig.QUEST_BUTTON_OFFSET_Y.get();
        if (!creative) {
            for (int offset = 0; offset + width <= inventory.getXSize(); offset += 20) {
                if (tryPlace(x + 2 + offset, y - 20)) return;
            }
            if (((InventoryScreen) inventory).getRecipeBookComponent().isVisible()) return;
        }
        for (int offset = 0; offset + height <= inventory.getYSize(); offset += 20) {
            if (tryPlace(x - 20, y + 2 + offset)) return;
        }
    }

    private boolean tryPlace(int x, int y) {
        if (x < 26 || y < 2 || x + width > inventory.width - 2 || y + height > inventory.height - 2) return false;
        if (y < 26 && x < 64) return false;
        if (x < inventory.getGuiLeft() + inventory.getXSize() && x + width > inventory.getGuiLeft()
                && y < inventory.getGuiTop() + inventory.getYSize() && y + height > inventory.getGuiTop()) return false;
        for (var child : inventory.children()) {
            if (child instanceof AbstractWidget other && other != this && other.visible
                    && x < other.getX() + other.getWidth() && x + width > other.getX()
                    && y < other.getY() + other.getHeight() && y + height > other.getY()) return false;
        }
        setPosition(x, y);
        visible = true;
        return true;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int u = active && isHoveredOrFocused() ? 144 : 128;
        g.blit(QuestScreen.TEXTURE, getX() + 1, getY() + 1, u, 48, 16, 16);
    }
}
