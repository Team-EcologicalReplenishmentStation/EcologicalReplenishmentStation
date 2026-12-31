package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.packet.QuestClickPacket;
import cn.aurorian.ers.quest.CreatureQuest;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class QuestScreen extends Screen {
    static final ResourceLocation TEXTURE = EcologicalReplenishmentStation.prefix("textures/gui/quest.png");
    private int left, top;

    public QuestScreen() {
        super(Component.translatable("gui.ers.quests"));
    }

    @Override
    protected void init() {
        left = (width - 86) / 2;
        top = (height - 116) / 2;
        addRenderableWidget(new Button(left + 73, top + 1, 13, 13, Component.translatable("gui.back"),
                button -> onClose(), narration -> narration.get()) {
            @Override
            protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
                if (isHoveredOrFocused()) g.blit(TEXTURE, getX() + 2, getY() + 2, 115, 15, 9, 9);
                else g.blit(TEXTURE, getX() + 3, getY() + 3, 104, 16, 7, 7);
            }
        });
        for (int row = 0; row < CreatureQuest.ROWS; row++) {
            addRenderableWidget(new QuestButton(row, false));
            addRenderableWidget(new QuestButton(row, true));
        }
    }

    private List<CreatureQuest> quests() {
        return minecraft.player == null ? List.of() : minecraft.player.getData(ErsAttachments.QUESTS).rows();
    }

    private final class QuestButton extends Button {
        private final int row;
        private final boolean refresh;

        QuestButton(int row, boolean refresh) {
            super(left + (refresh ? 64 : 53), top + 22 + row * 14, 11, 11,
                    Component.translatable(refresh ? "selectServer.refresh" : "gui.ers.quests.claim"),
                    button -> PacketDistributor.sendToServer(new QuestClickPacket(row, refresh)),
                    narration -> narration.get());
            this.row = row;
            this.refresh = refresh;
            active = false;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            var list = quests();
            active = row < list.size() && (refresh ? list.get(row).canRefresh(minecraft.player.getData(ErsAttachments.QUEST_CLOCK))
                    : list.get(row).canClaim());
            boolean highlight = active && isHoveredOrFocused();
            int u = refresh ? 116 : 105;
            int v = (refresh ? 40 : 41) + (active ? 0 : 22);
            int y = getY() + (refresh ? 2 : 3);
            if (highlight) g.blit(TEXTURE, getX(), y - 1, u - 1, v + 10, refresh ? 11 : 10, refresh ? 10 : 8);
            else g.blit(TEXTURE, getX() + 1, y, u, v, refresh ? 9 : 8, refresh ? 8 : 6);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.blit(TEXTURE, left, top, 16, 16, 86, 116);

        if (minecraft.player != null) {
            int level = minecraft.player.getData(ErsAttachments.TAMING_LEVEL);
            Component label = Component.translatable("gui.ers.quests.level", level);
            int textWidth = font.width(label);
            float scale = Math.min(1.0F, 60.0F / Math.max(1, textWidth));
            g.pose().pushPose();
            g.pose().translate(left + 43, top + 9, 0);
            g.pose().scale(scale, scale, 1);
            g.drawString(font, label, -textWidth / 2, -font.lineHeight / 2, 0xFF39281D, false);
            g.pose().popPose();
        }

        var list = quests();
        for (int row = 0; row < CreatureQuest.ROWS; row++) {
            int y = top + 21 + row * 14;
            g.blit(TEXTURE, left + 9, y, 104, 25, 69, 13);
            if (row >= list.size()) continue;
            var quest = list.get(row);
            if (quest.claimed()) {
                g.blit(TEXTURE, left + 15, y + 3, 105, 71, 33, 7);
                continue;
            }
            var egg = SpawnEggItem.byId(BuiltInRegistries.ENTITY_TYPE.get(quest.target()));
            if (egg != null) {
                g.pose().pushPose();
                g.pose().translate(left + 11, y + 1, 0);
                g.pose().scale(0.6875F, 0.6875F, 1);
                g.renderItem(egg.getDefaultInstance(), 0, 0);
                g.pose().popPose();
            }
            Component action = Component.translatable("gui.ers.quests." + quest.action());
            float scale = Math.min(1F, 28F / Math.max(1, font.width(action)));
            g.pose().pushPose();
            g.pose().translate(left + 37, y + 7, 0);
            g.pose().scale(scale, scale, 1);
            g.drawString(font, action, -font.width(action) / 2, -font.lineHeight / 2, 0xFF39281D, false);
            g.pose().popPose();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int dy = mouseY - top - 21;
        var list = quests();
        if (mouseX < left + 9 || mouseX >= left + 78 || dy < 0 || dy % 14 >= 13 || dy / 14 >= list.size()) return;
        var quest = list.get(dy / 14);
        var name = BuiltInRegistries.ENTITY_TYPE.get(quest.target()).getDescription();
        Component detail = Component.translatable("gui.ers.quests." + quest.action() + ".detail", name);
        long remaining = minecraft.player.getData(ErsAttachments.QUEST_CLOCK).remaining(quest.refreshAt());
        long seconds = Math.max(0, remaining + 19) / 20;
        Component refresh = seconds > 0 ? Component.translatable("gui.ers.quests.wait", seconds / 60,
                String.format(java.util.Locale.ROOT, "%02d", seconds % 60))
                : quest.canClaim() ? Component.translatable("gui.ers.quests.claim_first") : null;
        Component status = Component.translatable(quest.claimed() ? "gui.ers.quests.claimed"
                : quest.canClaim() ? "gui.ers.quests.claim" : "gui.ers.quests.reward");
        g.renderComponentTooltip(font, refresh == null ? List.of(detail, status) : List.of(detail, status, refresh), mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(minecraft.player != null && minecraft.player.isAlive()
                ? new InventoryScreen(minecraft.player) : null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
