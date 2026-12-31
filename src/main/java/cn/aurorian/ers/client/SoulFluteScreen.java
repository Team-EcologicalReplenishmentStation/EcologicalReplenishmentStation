package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.inventory.MountMenus;
import cn.aurorian.ers.item.soul.SoulFlute;
import cn.aurorian.ers.packet.SoulFlutePackets.Action;
import cn.aurorian.ers.packet.SoulFlutePackets.Rename;
import cn.aurorian.ers.packet.SoulFlutePackets.Select;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class SoulFluteScreen extends Screen {
    private final PreviewRotation rotation = new PreviewRotation();
    private static final ResourceLocation TEXTURE = EcologicalReplenishmentStation.prefix("textures/container/summon.png");
    private static final int[] BUTTON_X = {62, 79, 96, 113};
    private static final int BUTTON_SIZE = 15;
    private static final int BUTTON_Y = 69;
    private final List<Entry> entries = new ArrayList<>();
    private static final int PAGE_SIZE = 5;
    private static final int ROW_STEP = 27;
    private static final int BASE_HEIGHT = 90;
    private static final int CLOSE_X = 135;
    private static final int CLOSE_Y = -1;
    private int left, top, page;
    private static final int DOUBLE_CLICK_MS = 300;
    private Entry pending, editing;
    private long clickTime;
    private EditBox editor;
    private String initialName;
    private Entry selected;
    private ErsTamable<?> preview;
    private UUID quick;
    private int tamingLevel;
    private Component tooltip;

    private record Entry(CompoundTag data, Component name, Component species, ItemStack egg) {
        UUID id() {
            return UUID.fromString(data.getString("StringUUID"));
        }

        boolean favorite() {
            return data.getBoolean("Favorite");
        }

        int releaseSeconds() {
            return data.getInt("ReleaseSeconds");
        }

        void send(Action action) {
            PacketDistributor.sendToServer(new Select(id(), action));
        }
    }

    public static void open(CompoundTag menu) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        SoulFluteScreen screen = new SoulFluteScreen();
        screen.tamingLevel = menu.getInt("TamingLevel");
        if (menu.hasUUID("Quick")) screen.quick = menu.getUUID("Quick");
        for (Tag entry : menu.getList("Entries", Tag.TAG_COMPOUND)) {
            CompoundTag data = (CompoundTag) entry;
            ResourceLocation id = ResourceLocation.tryParse(data.getString("EntityType"));
            if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) continue;
            var type = BuiltInRegistries.ENTITY_TYPE.get(id);
            Component species = type.getDescription();
            SpawnEggItem egg = SpawnEggItem.byId(type);
            Component name = data.contains("CustomName")
                    ? Component.Serializer.fromJson(data.getString("CustomName"), client.level.registryAccess()) : null;
            screen.entries.add(new Entry(data, name == null ? species : name, species,
                    egg == null ? ItemStack.EMPTY : egg.getDefaultInstance()));
        }
        screen.sort();
        client.setScreen(screen);
    }

    public static void updateLevel(UUID id, int level, int balance) {
        if (!(Minecraft.getInstance().screen instanceof SoulFluteScreen screen)) return;
        screen.tamingLevel = balance;
        for (Entry entry : screen.entries) {
            if (!entry.id().equals(id)) continue;
            entry.data.putInt(ErsTamable.SOUL_LEVEL_KEY, level);
            if (screen.selected == entry && screen.preview != null) screen.preview.setSoulLevel(level);
            break;
        }
    }

    public static void updateRelease(UUID id, int seconds) {
        if (!(Minecraft.getInstance().screen instanceof SoulFluteScreen screen)) return;
        Entry entry = screen.entries.stream().filter(e -> e.id().equals(id)).findFirst().orElse(null);
        if (entry == null) return;
        if (seconds >= 0) {
            entry.data.putInt("ReleaseSeconds", seconds);
            return;
        }
        if (entry == screen.pending) screen.pending = null;
        if (entry == screen.editing) {
            screen.editing = null;
            screen.editor = null;
        }
        if (id.equals(screen.quick)) screen.quick = null;
        screen.entries.remove(entry);
        if (screen.selected == entry) screen.back();
        Entry anchor = screen.selected != null ? screen.selected : screen.editing;
        screen.page = anchor != null ? screen.entries.indexOf(anchor) / PAGE_SIZE
                : Mth.clamp(screen.page, 0, Math.max(0, screen.pages() - 1));
        screen.init();
    }

    private SoulFluteScreen() {
        super(Component.translatable("item.ers.soul_flute"));
    }

    private void sort() {
        entries.sort(Comparator.comparing(Entry::favorite).reversed());
    }

    @Override
    protected void init() {
        left = (width - 136) / 2;
        centerPanel();
        if (editing != null) editor.setPosition(left + 35, top + 31 + entries.indexOf(editing) % PAGE_SIZE * ROW_STEP);
    }

    private int listExtension() {
        // Keep the frame stable when paging to a partially filled last page.
        return (Mth.clamp(entries.size(), 2, PAGE_SIZE) - 2) * ROW_STEP;
    }

    private void centerPanel() {
        int panelHeight = BASE_HEIGHT + (selected == null ? listExtension() : 0);
        top = (height - panelHeight) / 2;
    }

    private void renderFrame(GuiGraphics g) {
        // Repeat only the flat section of the side rails, preserving both end caps.
        int extra = selected == null ? listExtension() : 0;
        sprite(g, 0, 0, 11, 11, 136, 32);
        for (int offset = 0; offset < extra; offset += ROW_STEP) {
            sprite(g, 0, 32 + offset, 11, 43, 136, ROW_STEP);
        }
        sprite(g, 0, 32 + extra, 11, 43, 136, BASE_HEIGHT - 32);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        // The detached preview needs an animation clock, but must never run AI or physics.
        if (preview != null) preview.tickCount++;
        if (pending != null && Util.getMillis() - clickTime > DOUBLE_CLICK_MS) showDetails(pending);
    }

    private boolean hit(double x, double y, int u, int v, int w, int h) {
        return x >= left + u && x < left + u + w && y >= top + v && y < top + v + h;
    }

    private boolean overClose(double x, double y) {
        return hit(x, y, CLOSE_X, CLOSE_Y, 13, 12);
    }

    private void sprite(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(TEXTURE, left + x, top + y, u, v, w, h);
    }

    private void label(GuiGraphics g, Component text, int x, int y, int maxWidth, int color) {
        g.drawString(font, font.substrByWidth(text, maxWidth).getString(), left + x, top + y, color);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        tooltip = null;
        renderFrame(g);
        if (overClose(mx, my)) sprite(g, CLOSE_X, CLOSE_Y, 160, 41, 13, 12);
        else sprite(g, CLOSE_X + 1, CLOSE_Y + 1, 148, 42, 11, 10);
        if (selected == null) renderList(g, mx, my);
        else renderDetails(g, mx, my);
        if (editing != null) editor.render(g, mx, my, delta);
        else if (tooltip != null) g.renderTooltip(font, tooltip, mx, my);
    }

    private void renderList(GuiGraphics g, int mx, int my) {
        if (entries.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("soul.ers.empty"), left + 68, top + 41, 0xFFE2A3);
            g.drawCenteredString(font, Component.translatable("soul.ers.hint"), left + 68, top + 56, 0x9BDEDE);
            return;
        }
        for (int i = 0; i < PAGE_SIZE && page * PAGE_SIZE + i < entries.size(); i++) {
            Entry entry = entries.get(page * PAGE_SIZE + i);
            int y = 23 + i * ROW_STEP;
            boolean hover = hit(mx, my, 9, y, 118, 25);
            if (hover) sprite(g, 8, y - 1, 19, 193, 120, 27);
            else sprite(g, 9, y, 20, 102, 118, 25);
            if (entry.favorite()) sprite(g, 111, y + 7, 139, 109, 11, 10);
            g.renderItem(entry.egg, left + 14, top + y + 4);
            if (entry != editing) label(g, entry.name, 35, y + 8, 70, 0xFFFFFF);
            if (hover && mx >= left + 107) tooltip = favoriteTip(entry);
            else if (hover && mx >= left + 33) tooltip = Component.translatable("soul.ers.rename", entry.name);
        }
        int footer = 77 + listExtension();
        if (page > 0) sprite(g, 37, footer, 148, 21, 13, 9);
        if (page + 1 < pages()) sprite(g, 86, footer, 148, 31, 13, 9);
        g.drawCenteredString(font, (page + 1) + "/" + pages(), left + 68, top + footer, 0xFFDD96);
    }

    private int pages() {
        return (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE;
    }

    private Component favoriteTip(Entry entry) {
        return Component.translatable(entry.favorite() ? "soul.ers.unstar" : "soul.ers.star");
    }

    private void renderDetails(GuiGraphics g, int mx, int my) {
        sprite(g, 9, 23, 20, 128, 51, 64);
        sprite(g, 111, 23, 162, 21, 13, 13);
        if (hit(mx, my, 110, 22, 16, 15)) tooltip = Component.translatable("gui.back");
        if (preview != null) {
            int scale = Mth.clamp((int) (38 / Math.max(preview.getBbHeight(), preview.getBbWidth())), 5, 28);
            rotation.render(g, preview, left + 11, top + 25, 47, 60, scale);
        }
        label(g, selected.name, 63, 25, 46, 0xFFDF99);
        if (hit(mx, my, 62, 23, 47, 12)) tooltip = selected.name;
        label(g, selected.species, 63, 38, 63, 0xFFFFFF);
        if (hit(mx, my, 62, 37, 64, 10)) tooltip = selected.species;
        label(g, Component.translatable("soul.ers.level", ErsTamable.storedSoulLevel(selected.data)),
                63, 51, 63, 0xAFEEEF);
        int seconds = selected.releaseSeconds();
        if (seconds > 0) {
            String time = String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            g.fill(left + 13, top + 72, left + 56, top + 84, 0xBA000000);
            g.drawCenteredString(font, time, left + 34, top + 74, 0xFFB295);
        }
        boolean hasInventory = MountMenus.supports(preview);
        boolean isQuick = selected.id().equals(quick);
        for (int i = 0; i < BUTTON_X.length; i++) {
            int x = BUTTON_X[i];
            boolean hover = overButton(mx, my, i);
            boolean releasing = i == 3 && seconds > 0;
            int u = 73 + 23 * i;
            g.pose().pushPose();
            g.pose().translate(left + x, top + BUTTON_Y, 0);
            g.pose().scale(BUTTON_SIZE / 18F, BUTTON_SIZE / 18F, 1);
            if (releasing) g.blit(TEXTURE, 0, 0, 165, 129, 18, 18);
            else if (hover || (i == 1 && isQuick)) g.blit(TEXTURE, -1, -1, u - 1, 149, 20, 20);
            else g.blit(TEXTURE, 0, 0, u, 129, 18, 18);
            if (releasing || (i == 0 && !hasInventory) || (i == 2 && tamingLevel == 0)) {
                g.fill(0, 0, 18, 18, 0x88000000);
            }
            g.pose().popPose();
            if (!hover) continue;
            if (i == 3) {
                tooltip = Component.translatable(releasing ? "soul.ers.cancel_release" : "soul.ers.release")
                        .withColor(releasing ? 0x94E6E3 : 0xFF8585);
            } else if (i == 2) {
                g.renderComponentTooltip(font, List.of(
                        Component.translatable("soul.ers.upgrade"),
                        Component.translatable("soul.ers.balance", tamingLevel).withColor(
                                tamingLevel > 0 ? 0x94E6E3 : 0xFF8585),
                        Component.translatable("soul.ers.bonus").withColor(0xFFDF99)), mx, my);
            } else if (i == 0) {
                tooltip = Component.translatable(hasInventory ? "soul.ers.gear" : "soul.ers.no_gear");
            } else {
                tooltip = Component.translatable(isQuick ? "soul.ers.unquick" : "soul.ers.quick");
            }
        }
    }

    private boolean overButton(double x, double y, int index) {
        return hit(x, y, BUTTON_X[index], BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE);
    }

    private void toggle(Entry entry) {
        entry.send(Action.FAVORITE);
        entry.data.putBoolean("Favorite", !entry.favorite());
        sort();
        page = entries.indexOf(entry) / PAGE_SIZE;
    }

    private void showDetails(Entry entry) {
        pending = null;
        selected = entry;
        rotation.reset();
        centerPanel();
        preview = SoulFlute.restore(minecraft.level, entry.data);
        if (preview != null) SoulPreview.prepare(preview);
    }

    private void beginRename(Entry entry, int row) {
        editing = entry;
        editor = new EditBox(font, left + 35, top + 31 + row * ROW_STEP, 70, 10, entry.name);
        editor.setBordered(false);
        editor.setMaxLength(Rename.MAX_LENGTH);
        editor.setValue(entry.name.getString());
        initialName = editor.getValue();
        editor.setHighlightPos(0);
        editor.setFocused(true);
    }

    private void finishRename() {
        String name = editor.getValue().strip();
        if (!editor.getValue().equals(initialName)) {
            CompoundTag data = editing.data;
            PacketDistributor.sendToServer(new Rename(UUID.fromString(data.getString("StringUUID")), name));
            Component display = name.isEmpty() ? editing.species : Component.literal(name);
            if (name.isEmpty()) data.remove("CustomName");
            else data.putString("CustomName", Component.Serializer.toJson(display, minecraft.level.registryAccess()));
            entries.set(entries.indexOf(editing), new Entry(data, display, editing.species, editing.egg));
        }
        editing = null;
        editor = null;
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return editing != null ? editor.charTyped(character, modifiers) : super.charTyped(character, modifiers);
    }

    private void back() {
        rotation.reset();
        selected = null;
        centerPanel();
        preview = null;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (editing != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                editing = null;
                editor = null;
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) finishRename();
            else editor.keyPressed(key, scan, modifiers);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && selected != null) {
            back();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (editing != null) return true;
        pending = null;
        if (selected == null && pages() > 1) page = Mth.clamp(page - (int) Math.signum(vertical), 0, pages() - 1);
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return rotation.drag(button, dx, dy) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return rotation.release(button) || super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && overClose(x, y)) {
            pending = null;
            if (editing != null) finishRename();
            onClose();
            return true;
        }
        if (editing != null) {
            if (!editor.mouseClicked(x, y, button)) finishRename();
            return true;
        }
        Entry previous = pending;
        pending = null;
        if (preview != null && hit(x, y, 11, 25, 47, 60) && rotation.begin(button)) return true;
        if (selected != null && button == 1) {
            back();
            return true;
        }
        if (button != 0) return false;
        if (selected != null) {
            if (hit(x, y, 110, 22, 16, 15)) back();
            else if (overButton(x, y, 0)) {
                if (MountMenus.supports(preview)) selected.send(Action.INVENTORY);
            } else if (overButton(x, y, 1)) {
                selected.send(Action.QUICK);
                quick = selected.id().equals(quick) ? null : selected.id();
            } else if (overButton(x, y, 2)) {
                selected.send(Action.UPGRADE);
            } else if (overButton(x, y, 3)) {
                selected.send(selected.releaseSeconds() > 0 ? Action.CANCEL_RELEASE : Action.RELEASE);
            }
            return true;
        }
        int footer = 77 + listExtension();
        if (page > 0 && hit(x, y, 35, footer - 1, 17, 11)) page--;
        else if (page + 1 < pages() && hit(x, y, 84, footer - 1, 17, 11)) page++;
        else for (int i = 0; i < PAGE_SIZE && page * PAGE_SIZE + i < entries.size(); i++) {
            if (!hit(x, y, 9, 23 + i * ROW_STEP, 118, 25)) continue;
            Entry entry = entries.get(page * PAGE_SIZE + i);
            if (x >= left + 107) toggle(entry);
            else if (x < left + 33) showDetails(entry);
            else if (entry == previous && Util.getMillis() - clickTime <= DOUBLE_CLICK_MS) beginRename(entry, i);
            else {
                // Delay only name clicks so a double click stays on the list.
                pending = entry;
                clickTime = Util.getMillis();
            }
            return true;
        }
        return true;
    }
}
