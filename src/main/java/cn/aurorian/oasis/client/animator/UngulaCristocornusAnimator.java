package cn.aurorian.oasis.client.animator;

import cn.aurorian.ers.client.animator.GeneralAnimator;
import cn.aurorian.ers.client.animator.MountedHeadYaw;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import java.util.List;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class UngulaCristocornusAnimator extends GeneralAnimator<UngulaCristocornusEntity> {
    private static final String[] TAIL_BONES = {"tail1", "tail2", "tail3", "tail4", "tail5"};
    private static final String[] NECK_BONES = {"neck1", "neck2", "neck3", "neck4", "neck5"};
    private static final float[] NECK_YAW_FACTORS = {0.16f, 0.22f, 0.28f, 0.34f, 0f};
    private static final float[] NECK_YAW_Z_FACTORS = {-0.1f, -0.2f, -0.2f, -0.2f, -0.3f};
    private static final float[] NECK_PITCH_FACTORS = {0.12f, 0.20f, 0.28f, 0.40f, 0f};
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
    private float lastStableHeadCompensate;

    private final MountedHeadYaw mountedHeadYaw = new MountedHeadYaw(25.0f, 5.0f);

    @Override
    public void tick() {
        super.tick();
        mountedHeadYaw.tick(entity);
    }

    public UngulaCristocornusAnimator(UngulaCristocornusEntity entity) {
        super(entity);
    }

    @Override
    public void animate(
            GeoModel<UngulaCristocornusEntity> model, AnimationState<UngulaCristocornusEntity> animationState) {
        animTail(model);
        if (!animationState.getAnimatable().getAnimator().isInScreen) {
            animHead(model, animationState);
        }
    }

    private void animTail(GeoModel<UngulaCristocornusEntity> model) {
        List<GeoBone> tailBones = getBonesByName(TAIL_BONES, model);
        if (tailBones.isEmpty()) {
            return;
        }

        int tailCount = tailBones.size();
        if (tailSmoothedYaw.length != tailCount) {
            tailSmoothedYaw = new float[tailCount];
        }

        for (int i = 0; i < tailCount; i++) {
            float progress = tailCount == 1 ? 1.0f : (float) i / (tailCount - 1);
            int delay = TAIL_DELAY_BASE + i * TAIL_DELAY_STEP;
            float yawDelta = Mth.wrapDegrees(yawTrail.get(partialTicks, 0, delay));
            float weight = Mth.lerp(progress, TAIL_ROOT_WEIGHT, TAIL_TIP_WEIGHT);
            float limit = Mth.lerp(progress, TAIL_ROOT_LIMIT, TAIL_TIP_LIMIT);
            float targetYaw = Mth.clamp(yawDelta * TAIL_SWING_FACTOR * weight, -limit, limit);
            float response =
                    Math.abs(targetYaw) < Math.abs(tailSmoothedYaw[i]) ? TAIL_RECENTER_RESPONSE : TAIL_BEND_RESPONSE;
            tailSmoothedYaw[i] = Mth.lerp(response, tailSmoothedYaw[i], targetYaw);

            GeoBone tail = tailBones.get(i);
            tail.setRotY(tail.getRotY() + (float) Math.toRadians(tailSmoothedYaw[i]));
        }
    }

    private void animHead(
            GeoModel<UngulaCristocornusEntity> model, AnimationState<UngulaCristocornusEntity> animationState) {
        EntityModelData modelData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        List<GeoBone> neckBones = getBonesByName(NECK_BONES, model);
        float headYaw = (float) Math.toRadians(mountedHeadYaw.getModelYaw(
                entity, animationState.getPartialTick(), modelData.netHeadYaw()));
        float headPitch = (float) Math.toRadians(modelData.headPitch());

        for (int i = 0; i < neckBones.size(); i++) {
            GeoBone neck = neckBones.get(i);
            if (neck.getName().equals("neck1")) {
                float targetCompensation = (float) Math.toRadians(getModelPitch(animationState.getPartialTick()));
                if (entity.getStableHead()) {
                    neck.setRotX(neck.getRotX() - targetCompensation);
                    lastStableHeadCompensate = targetCompensation;
                } else {
                    float currentCompensation = Mth.approach(lastStableHeadCompensate, 0, 0.01f);
                    neck.setRotX(neck.getRotX() - currentCompensation);
                    lastStableHeadCompensate = currentCompensation;
                }
            }
            neck.setRotY(neck.getRotY() + headYaw * NECK_YAW_FACTORS[i] * 1.4f);
            neck.setRotZ(neck.getRotZ() + headYaw * NECK_YAW_Z_FACTORS[i]);
            neck.setRotX(neck.getRotX() + headPitch * NECK_PITCH_FACTORS[i]);
        }
    }
}
