package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.guide.GuideModels;
import cn.aurorian.ers.api.guide.GuideText;
import cn.aurorian.ers.api.guide.RegisterRidingGuideEvent;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.packet.GuidePackets;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class RidingGuideScreen extends Screen {
    private final PreviewRotation rotation = new PreviewRotation();
    private static final ResourceLocation TEXTURE = EcologicalReplenishmentStation.prefix("textures/gui/riding_guide.png");
    private static final int WIDTH = 306, HEIGHT = 183, INK = 0x423228, BROWN = 0x694835;
    private static final int COLUMNS = 5, CAPACITY = 20, LINES = 11;
    private final List<List<ResourceLocation>> sections = new ArrayList<>();
    private final Map<ResourceLocation, RegisterRidingGuideEvent.Entry<?>> entries;
    private record Preview(ResourceLocation id, int index) {}
    private final Map<Preview, LivingEntity> models = new HashMap<>();
    private List<? extends GuideModels.Form<?>> forms = List.of();
    private int formIndex;
    private record Line(FormattedCharSequence text, int color) {}
    private final List<List<Line>> pages = new ArrayList<>();
    private int left, top, section, page;
    private ResourceLocation selected;
    private ResourceLocation indexPreview;
    private final PreviewRotation portrait = new PreviewRotation();

    public static void open() {
        Minecraft.getInstance().setScreen(new RidingGuideScreen());
    }

    private RidingGuideScreen() {
        super(Component.translatable("gui.ers.riding_guide"));
        entries = RegisterRidingGuideEvent.collect();
        Comparator<String> order = Comparator.comparingInt((String ns) -> switch (ns) {
            case "ers" -> 0;
            case "oasis" -> 1;
            default -> 2;
        }).thenComparing(Comparator.naturalOrder());
        var groups = entries.keySet().stream().sorted().collect(
                Collectors.groupingBy(ResourceLocation::getNamespace, () -> new TreeMap<>(order), Collectors.toList()));
        for (var ids : groups.values()) {
            for (int i = 0; i < ids.size(); i += CAPACITY) {
                sections.add(ids.subList(i, Math.min(i + CAPACITY, ids.size())));
            }
        }
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        // A portrait and the large preview can share one model. Advance it only once per tick.
        for (var mob : models.values()) mob.tickCount++;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.blit(TEXTURE, left, top, 0, 0, WIDTH, HEIGHT, 512, 256);
        if (sections.isEmpty()) return;
        Component tip = selected == null ? renderIndex(g, mx, my) : renderEntry(g, mx, my);
        int current = selected == null ? section : page;
        int count = selected == null ? sections.size() : pages.size();
        if (count > 1) {
            centered(g, Component.literal((current + 1) + " / " + count), 229, 156, 60);
            if (current > 0) arrow(g, mx, my, 166, 0);
            if (current + 1 < count) arrow(g, mx, my, 279, 10);
        }
        if (tip != null) g.renderTooltip(font, tip, mx, my);
    }

    private Component renderIndex(GuiGraphics g, int mx, int my) {
        var ids = sections.get(section);
        centered(g, title, 77, 15, 125);
        String namespace = ids.getFirst().getNamespace();
        centered(g, Component.translatableWithFallback("gui.ers.riding_guide." + namespace, namespace), 229, 15, 130);
        ResourceLocation hovered = portraitAt(mx, my);
        if (indexPreview == null) indexPreview = ids.getFirst();
        if (!rotation.dragging() && hovered != null && !hovered.equals(indexPreview)) {
            indexPreview = hovered;
            rotation.reset();
        }
        model(g, indexPreview, 16, 29, 122, 65, 48, rotation);
        centered(g, name(indexPreview), 77, 98, 122);
        int y = 116;
        for (var line : font.split(Component.translatable("gui.ers.riding_guide.intro"), 122)) {
            g.drawString(font, line, left + 16, top + y, INK, false);
            y += 11;
        }
        for (int i = 0; i < ids.size(); i++) {
            int x = 160 + i % COLUMNS * 28, row = 30 + i / COLUMNS * 29;
            if (ids.get(i).equals(hovered)) sprite(g, x - 1, row - 1, 334, 33, 28, 28);
            else sprite(g, x, row, 307, 34, 26, 26);
            model(g, ids.get(i), x + 4, row + 4, 18, 18, 14, portrait);
        }
        return hovered == null ? null : name(hovered);
    }

    private Component renderEntry(GuiGraphics g, int mx, int my) {
        boolean back = overBack(mx, my);
        sprite(g, 13, back ? 15 : 16, 307, 20, 13, 13);
        centered(g, name(selected), 85, 19, 106);
        model(g, selected, 12, 35, 130, 105, 76, rotation);
        boolean locked = compassLocked();
        if (!locked && overCompass(mx, my)) sprite(g, 258, 9, 358, 63, 41, 41);
        else sprite(g, 259, 10, 307, 64, 39, 39);
        if (locked) {
            sprite(g, 264, 15, 312, 105, 29, 29);
        } else {
            g.pose().pushPose();
            g.pose().translate(left + 278, top + 29, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(GuideWaypoint.angle(selected)));
            g.blit(TEXTURE, -4, -11, 347, 72, 9, 18, 512, 256);
            g.pose().popPose();
        }
        centered(g, Component.translatable("gui.ers.riding_guide"), 208, 24, 88);
        var lines = pages.get(page);
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            g.drawString(font, line.text(), left + 165, top + 52 + i * 9, line.color(), false);
        }
        if (forms.size() > 1) {
            arrow(g, mx, my, 15, 0);
            arrow(g, mx, my, 124, 10);
            centered(g, forms.get(formIndex).label(), 77, 156, 80);
        }
        if (overCompass(mx, my)) {
            if (locked) return Component.translatable("gui.ers.riding_guide.track.locked",
                    entries.get(selected).requiredLevel(), ErsAttachments.peakTamingLevel(minecraft.player))
                    .withStyle(ChatFormatting.RED);
            return GuideWaypoint.tooltip(selected);
        }
        return back ? Component.translatable("gui.ers.riding_guide.index") : null;
    }

    private boolean compassLocked() {
        return !GuideWaypoint.tracking(selected)
                && ErsAttachments.peakTamingLevel(minecraft.player) < entries.get(selected).requiredLevel();
    }

    private boolean overCompass(double mx, double my) {
        double dx = mx - left - 278, dy = my - top - 29;
        return dx * dx + dy * dy <= 19 * 19;
    }

    private boolean overBack(double mx, double my) {
        return hit(mx, my, 10, 13, 19, 19);
    }

    private void model(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int size, PreviewRotation view) {
        var config = entries.get(id).models();
        int index = selected == null ? config.defaultIndex() : formIndex;
        var mob = models.computeIfAbsent(new Preview(id, index), this::createPreview);
        if (mob == null) return;
        var reference = config.forms().get(index).useDefaultScale()
                ? models.computeIfAbsent(new Preview(id, config.defaultIndex()), this::createPreview)
                : mob;
        if (reference == null) return;
        int scale = Math.max(1, Math.round(size / Math.max(reference.getBbWidth(), reference.getBbHeight())));
        view.render(g, mob, left + x, top + y, w, h, scale);
    }

    private LivingEntity createPreview(Preview preview) {
        var mob = entries.get(preview.id()).createPreview(minecraft.level, preview.index());
        if (mob != null) SoulPreview.prepare(mob);
        return mob;
    }

    private void centered(GuiGraphics g, Component text, int x, int y, int maxWidth) {
        float scale = Math.min(1f, (float) maxWidth / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(left + x, top + y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, -font.width(text) / 2, 0, BROWN, false);
        g.pose().popPose();
    }

    private Component name(ResourceLocation id) {
        return entries.get(id).type().getDescription();
    }

    private void sprite(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(TEXTURE, left + x, top + y, u, v, w, h, 512, 256);
    }

    private void arrow(GuiGraphics g, int mx, int my, int x, int v) {
        sprite(g, x, hit(mx, my, x - 2, 153, 18, 15) ? 155 : 156, 307, v, 13, 10);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= left + x && my >= top + y && mx < left + x + w && my < top + y + h;
    }

    private ResourceLocation portraitAt(double mx, double my) {
        var ids = sections.get(section);
        for (int i = 0; i < ids.size(); i++) {
            if (hit(mx, my, 160 + i % COLUMNS * 28, 30 + i / COLUMNS * 29, 26, 26)) return ids.get(i);
        }
        return null;
    }

    private void select(ResourceLocation id) {
        rotation.release(0);
        if (id != null) indexPreview = id;
        selected = id;
        forms = id == null ? List.of() : entries.get(id).models().forms();
        formIndex = id == null ? 0 : entries.get(id).models().defaultIndex();
        page = 0;
        pages.clear();
        if (id != null) buildPages(id);
        minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.7f, 1);
    }

    private void buildPages(ResourceLocation id) {
        List<Line> current = new ArrayList<>();
        for (String topic : GuideText.TOPICS) {
            var heading = Component.translatable("gui.ers.riding_guide." + topic).withStyle(ChatFormatting.BOLD);
            var body = Component.translatableWithFallback(GuideText.key(id, topic), "—");
            List<Line> paragraph = new ArrayList<>();
            for (var line : font.split(heading, 128)) paragraph.add(new Line(line, BROWN));
            for (var line : font.split(body, 128)) paragraph.add(new Line(line, INK));

            // Keep each heading with its paragraph when it fits on a fresh page.
            if (!current.isEmpty() && current.size() + 1 + paragraph.size() > LINES) {
                pages.add(current);
                current = new ArrayList<>();
            }
            if (!current.isEmpty()) current.add(new Line(FormattedCharSequence.EMPTY, INK));
            for (var line : paragraph) {
                if (current.size() == LINES) {
                    pages.add(current);
                    current = new ArrayList<>();
                }
                current.add(line);
            }
        }
        pages.add(current);
    }

    private boolean turn(int step) {
        if (selected == null) {
            if (section + step < 0 || section + step >= sections.size()) return false;
            section += step;
            indexPreview = null;
            rotation.reset();
        } else {
            if (page + step < 0 || page + step >= pages.size()) return false;
            page += step;
        }
        minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.7f, 1);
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
    public boolean mouseClicked(double mx, double my, int button) {
        if (selected != null && (button == 1 || (button == 0 && overBack(mx, my)))) {
            select(null);
            return true;
        }
        if (sections.isEmpty()) return false;
        if (overModel(mx, my) && rotation.begin(button)) return true;
        if (button != 0) return false;
        if (selected != null && overCompass(mx, my)) {
            if (compassLocked()) return true;
            PacketDistributor.sendToServer(new GuidePackets.Toggle(selected));
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.7f, 1);
            return true;
        }
        if (hit(mx, my, 164, 153, 18, 15)) return turn(-1);
        if (hit(mx, my, 277, 153, 18, 15)) return turn(1);
        if (selected == null) {
            var id = portraitAt(mx, my);
            if (id == null) return false;
            select(id);
        } else {
            if (forms.size() < 2) return false;
            int step = hit(mx, my, 13, 153, 18, 15) ? -1 : hit(mx, my, 122, 153, 18, 15) ? 1 : 0;
            if (step == 0) return false;
            formIndex = Math.floorMod(formIndex + step, forms.size());
            minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.7f, 1);
        }
        return true;
    }

    private boolean overModel(double mx, double my) {
        return selected == null ? hit(mx, my, 16, 29, 122, 65) : hit(mx, my, 12, 35, 130, 105);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (dy == 0 || sections.isEmpty()) return false;
        if (overModel(mx, my)) {
            rotation.zoom(dy);
            return true;
        }
        return turn(dy < 0 ? 1 : -1);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_LEFT) return turn(-1);
        if (key == GLFW.GLFW_KEY_RIGHT) return turn(1);
        if (selected != null && key == GLFW.GLFW_KEY_ESCAPE) {
            select(null);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
}
