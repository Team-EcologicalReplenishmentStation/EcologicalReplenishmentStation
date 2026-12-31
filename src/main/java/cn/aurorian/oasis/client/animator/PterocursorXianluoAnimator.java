package cn.aurorian.oasis.client.animator;

import cn.aurorian.ers.client.animator.TriggeredOverlayAnimator;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import java.util.List;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class PterocursorXianluoAnimator extends TriggeredOverlayAnimator<PterocursorXianluoEntity> {
    private static final String[] TAIL_BONES = {"tail1", "tail2", "tail3", "tail4", "tail5"};

    public PterocursorXianluoAnimator(PterocursorXianluoEntity entity) {
        super(entity);
    }

    @Override
    public void animate(GeoModel<PterocursorXianluoEntity> model,
                        AnimationState<PterocursorXianluoEntity> animationState) {
        if (entity.getHeldTarget() != null) {
            return;
        }

        List<GeoBone> tailBones = getBonesByName(TAIL_BONES, model);
        for (int i = 0; i < tailBones.size(); i++) {
            float progress = (float) i / (TAIL_BONES.length - 1);
            int delay = 2 + i * 2;
            float yawDelta = Mth.wrapDegrees(yawTrail.get(partialTicks, 0, delay));
            float limit = Mth.lerp(progress, 8.0F, 24.0F);
            float yawOffset = Mth.clamp(yawDelta * 0.18F, -limit, limit);

            GeoBone tail = tailBones.get(i);
            tail.setRotY(tail.getRotY() + yawOffset * Mth.DEG_TO_RAD);
        }

        this.applyTriggeredAnimation(model, animationState);
    }
}
