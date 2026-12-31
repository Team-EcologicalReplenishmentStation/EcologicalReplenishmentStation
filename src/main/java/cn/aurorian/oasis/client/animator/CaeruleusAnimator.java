package cn.aurorian.oasis.client.animator;

import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import java.util.List;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class CaeruleusAnimator extends GeneralAnimator<CaeruleusEntity> {
    private static final String[] TAIL_BONES = {"tail1", "tail2", "tail3", "tail4", "tail5", "tail6"};
    private static final int TAIL_DELAY_BASE = 2;
    private static final int TAIL_DELAY_STEP = 2;
    private static final float TAIL_SWING_FACTOR = 0.18f;
    private static final float TAIL_ROOT_WEIGHT = 0.8f;
    private static final float TAIL_TIP_WEIGHT = 1.4f;
    private static final float TAIL_ROOT_LIMIT = 8.0f;
    private static final float TAIL_TIP_LIMIT = 24.0f;
    private static final float TAIL_BEND_RESPONSE = 0.35f;
    private static final float TAIL_RECENTER_RESPONSE = 0.08f;

    private float[] tailSmoothedYaw = new float[0];

    public CaeruleusAnimator(CaeruleusEntity entity) {
        super(entity);
    }

    @Override
    public void animate(GeoModel<CaeruleusEntity> model, AnimationState<CaeruleusEntity> animationState) {
        animTail(model);
    }

    protected void animTail(GeoModel<CaeruleusEntity> model) {
        List<GeoBone> tailBones = getBonesByName(TAIL_BONES, model);
        if (tailBones.isEmpty()) return;

        int tailCount = tailBones.size();
        if (tailSmoothedYaw.length != tailCount) tailSmoothedYaw = new float[tailCount];

        for (int i = 0; i < tailCount; i++) {
            float progress = tailCount == 1 ? 1.0f : (float) i / (tailCount - 1);
            int delay = TAIL_DELAY_BASE + i * TAIL_DELAY_STEP;
            float yawDelta = Mth.wrapDegrees(yawTrail.get(partialTicks, 0, delay));
            float weight = Mth.lerp(progress, TAIL_ROOT_WEIGHT, TAIL_TIP_WEIGHT);
            float limit = Mth.lerp(progress, TAIL_ROOT_LIMIT, TAIL_TIP_LIMIT);
            float targetYaw = Mth.clamp(yawDelta * TAIL_SWING_FACTOR * weight, -limit, limit);
            float response = Math.abs(targetYaw) < Math.abs(tailSmoothedYaw[i])
                    ? TAIL_RECENTER_RESPONSE : TAIL_BEND_RESPONSE;
            tailSmoothedYaw[i] = Mth.lerp(response, tailSmoothedYaw[i], targetYaw);

            GeoBone tail = tailBones.get(i);
            tail.setRotY(tail.getRotY() + (float) Math.toRadians(tailSmoothedYaw[i]));
        }
    }
}
