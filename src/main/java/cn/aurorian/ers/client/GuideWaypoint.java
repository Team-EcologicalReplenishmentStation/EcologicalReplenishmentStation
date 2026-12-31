package cn.aurorian.ers.client;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.packet.GuidePackets.State;
import cn.aurorian.ers.packet.GuidePackets.Update;
import com.mojang.math.Axis;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector4f;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID, value = Dist.CLIENT)
public final class GuideWaypoint {
    private GuideWaypoint() {}

    private static Update active;
    private static ResourceLocation noticeSpecies;
    private static Component notice;
    private static long noticeUntil;
    private static Vector4f projected;

    public static void update(Update next) {
        var mc = Minecraft.getInstance();
        boolean changed = active == null || active.state() != next.state() || !active.species().equals(next.species());
        active = switch (next.state()) {
            case SEARCHING, HABITAT, WILD -> next;
            default -> null;
        };
        projected = null;
        if (changed && mc.player != null) {
            noticeSpecies = next.species();
            notice = text(next.state().name().toLowerCase(Locale.ROOT));
            noticeUntil = mc.level.getGameTime() + 70;
            mc.player.displayClientMessage(notice, true);
        }
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        active = null;
        projected = null;
        notice = null;
    }

    private static Component text(String key) {
        return Component.translatable("gui.ers.riding_guide.track." + key);
    }

    private static boolean visible() {
        var mc = Minecraft.getInstance();
        return active != null && mc.level != null && mc.player != null
                && active.dimension().equals(mc.level.dimension().location());
    }

    static boolean tracking(ResourceLocation id) {
        return visible() && active.species().equals(id);
    }

    static Component tooltip(ResourceLocation id) {
        var level = Minecraft.getInstance().level;
        if (notice != null && id.equals(noticeSpecies) && level != null
                && level.getGameTime() < noticeUntil && active == null) return notice;
        if (!tracking(id)) {
            var player = Minecraft.getInstance().player;
            return player != null && player.getData(ErsAttachments.TAMING_LEVEL) < 1
                    ? text("insufficient").copy().withStyle(net.minecraft.ChatFormatting.RED) : text("start");
        }
        if (active.state() == State.SEARCHING) return text("searching");
        return text(active.state() == State.HABITAT ? "habitat" : "wild").copy()
                .append("  " + distance() + " m  ").append(text("stop"));
    }

    private static int distance() {
        var player = Minecraft.getInstance().player;
        var delta = active.pos().getCenter().subtract(player.position());
        return (int) Math.round(active.state() == State.HABITAT ? delta.horizontalDistance() : delta.length());
    }

    static float angle(ResourceLocation id) {
        if (!tracking(id)) return 0;
        var player = Minecraft.getInstance().player;
        if (active.state() == State.SEARCHING) return player.tickCount * 12f;
        var delta = active.pos().getCenter().subtract(player.position());
        return -Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(delta.x, delta.z)) + player.getYRot());
    }

    @SubscribeEvent
    public static void project(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !visible()
                || active.state() == State.SEARCHING) return;
        Vec3 delta = active.pos().getCenter().add(0, 1, 0).subtract(event.getCamera().getPosition());
        projected = new Vector4f((float) delta.x, (float) delta.y, (float) delta.z, 1)
                .mul(event.getModelViewMatrix()).mul(event.getProjectionMatrix());
    }

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(EcologicalReplenishmentStation.prefix("guide_waypoint"), GuideWaypoint::draw);
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        var mc = Minecraft.getInstance();
        if (!visible() || projected == null || mc.options.hideGui || mc.screen != null) return;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        float w = Math.max(0.001f, Math.abs(projected.w));
        float x = projected.x / w * cx, y = -projected.y / w * cy;
        if (projected.w <= 0) {
            x = Math.copySign(cx * 2f, x);
            y = 0;
        }
        var label = BuiltInRegistries.ENTITY_TYPE.get(active.species()).getDescription().copy()
                .append("  " + distance() + " m");
        int half = mc.font.width(label) / 2 + 4;
        int limit = Math.max(1, cx - half - 4);
        float clip = Math.max(1, Math.max(Math.abs(x) / limit, Math.abs(y) / Math.max(1, cy - 36)));
        int px = cx + Math.round(x / clip), py = cy + Math.round(y / clip);
        int color = active.state() == State.HABITAT ? 0xffffcd68 : 0xff87efbd;
        g.pose().pushPose();
        g.pose().translate(px, py, 0);
        if (clip > 1) {
            g.pose().mulPose(Axis.ZP.rotation((float) Math.atan2(y, x)));
            for (int i = 0; i < 5; i++) g.fill(2 + i, i - 4, 3 + i, 5 - i, color);
        } else {
            g.pose().mulPose(Axis.ZP.rotationDegrees(45));
            g.fill(-4, -4, 4, 4, 0xe0201713);
            g.fill(-3, -3, 3, 3, color);
            g.fill(-1, -1, 1, 1, 0xff402a20);
        }
        g.pose().popPose();
        g.fill(px - half, py - 20, px + half, py - 8, 0xb01c1510);
        g.drawCenteredString(mc.font, label, px, py - 18, color);
    }
}
