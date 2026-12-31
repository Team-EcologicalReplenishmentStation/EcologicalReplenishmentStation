package cn.aurorian.ers.client;

import cn.aurorian.ers.entity.ErsEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Each preview pane keeps its viewing angle independently of the displayed entity. */
final class PreviewRotation {
    private float yaw, pitch, zoom;
    private boolean dragging;

    PreviewRotation() {
        reset();
    }

    void reset() {
        dragging = false;
        yaw = -32;
        pitch = 8;
        zoom = 1;
    }

    void zoom(double steps) {
        zoom = Mth.clamp((float) (zoom * Math.pow(1.15, steps)), 0.25f, 4f);
    }

    boolean dragging() {
        return dragging;
    }

    boolean begin(int button) {
        if (button == 2) {
            reset();
            return true;
        }
        if (button != 0) return false;
        dragging = true;
        return true;
    }

    boolean drag(int button, double dx, double dy) {
        if (!dragging || button != 0) return false;
        yaw = Mth.wrapDegrees(yaw + (float) dx * 2);
        pitch = Mth.clamp(pitch - (float) dy, -80, 80);
        return true;
    }

    boolean release(int button) {
        if (!dragging || button != 0) return false;
        dragging = false;
        return true;
    }

    void render(GuiGraphics g, LivingEntity mob, int x, int y, int width, int height, int scale) {
        var animator = mob instanceof ErsEntity<?> ers ? ers.getAnimator() : null;
        boolean wasInScreen = animator != null && animator.isInScreen;
        float body = mob.yBodyRot, head = mob.yHeadRot, oldHead = mob.yHeadRotO;
        float oldYaw = mob.getYRot(), oldPitch = mob.getXRot();
        g.enableScissor(x, y, x + width, y + height);
        try {
            if (animator != null) animator.isInScreen = true;
            mob.yBodyRot = mob.yHeadRot = mob.yHeadRotO = 180;
            mob.setYRot(180);
            mob.setXRot(0);
            // Rotate around the model center, keeping the head aligned with the body.
            var view = new Quaternionf().rotationX(pitch * Mth.DEG_TO_RAD).rotateY(yaw * Mth.DEG_TO_RAD);
            var pose = new Quaternionf().rotationZ(Mth.PI).mul(view);
            float size = mob.getScale();
            var offset = pose.transform(new Vector3f(0, -mob.getBbHeight() / (2 * size), 0));
            InventoryScreen.renderEntityInInventory(g, x + width / 2f, y + height / 2f,
                    scale * zoom / size, offset, pose, view, mob);
        } finally {
            mob.yBodyRot = body;
            mob.yHeadRot = head;
            mob.yHeadRotO = oldHead;
            mob.setYRot(oldYaw);
            mob.setXRot(oldPitch);
            if (animator != null) animator.isInScreen = wasInScreen;
            g.disableScissor();
        }
    }
}
