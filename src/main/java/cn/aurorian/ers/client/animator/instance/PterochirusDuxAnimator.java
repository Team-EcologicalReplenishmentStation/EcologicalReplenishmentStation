package cn.aurorian.ers.client.animator.instance;

import cn.aurorian.ers.client.animator.TriggeredOverlayAnimator;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class PterochirusDuxAnimator extends TriggeredOverlayAnimator<PterochirusDuxEntity> {
    private float[] tailSmoothedYaw = new float[0];
    private float smoothedHeadYaw = 0f;
    private float smoothedBodyRoll = 0f;
    private float previousBodyRoll = 0f;
    private static final float MAX_BODY_ROLL = 60f * Mth.DEG_TO_RAD;
    private static final int TAIL_DELAY_BASE = 2;
    private static final int TAIL_DELAY_STEP = 2;
    private static final float TAIL_SWING_FACTOR = 0.12f;
    private static final float TAIL_ROOT_WEIGHT = 1.45f;
    private static final float TAIL_TIP_WEIGHT = 1.25f;
    private static final float TAIL_ROOT_LIMIT = 8.0f;
    private static final float TAIL_TIP_LIMIT = 26.0f;
    private static final float TAIL_BEND_RESPONSE = 0.35f;
    private static final float TAIL_RECENTER_RESPONSE = 0.08f;

    public PterochirusDuxAnimator(PterochirusDuxEntity entity) {
        super(entity);
    }

    @Override
    public void tick() {
        super.tick();
        previousBodyRoll = smoothedBodyRoll;
        // Head and body yaw arrive independently on observers. Use the vehicle's
        // own shortest turn instead, and update smoothing once per game tick.
        float turn = Mth.wrapDegrees(entity.getYRot() - entity.yRotO);
        float target = canBank()
                ? Mth.clamp(-turn * 12f * Mth.DEG_TO_RAD, -MAX_BODY_ROLL, MAX_BODY_ROLL)
                : 0f;
        float response = Math.abs(target) > Math.abs(smoothedBodyRoll) ? 0.35f : 0.25f;
        smoothedBodyRoll = Mth.lerp(response, smoothedBodyRoll, target);
    }

    private boolean canBank() {
        return (entity.isFlying() || entity.isAiFlying())
                && !entity.isInFluidType()
                && entity.getAttackState().getType().canMove();
    }

    @Override
    public void animate(GeoModel<PterochirusDuxEntity> model, AnimationState<PterochirusDuxEntity> animationState) {
        animTail(model);
        if (!animationState.getAnimatable().getAnimator().isInScreen) {
            animHead(model, animationState);
        }

        applyTriggeredAnimation(model, animationState);
        animBody(model, animationState);
    }

    protected void animBody(GeoModel<PterochirusDuxEntity> model, AnimationState<PterochirusDuxEntity> animationState) {
        if (!canBank()) {
            return;
        }
        float roll = Mth.clamp(
                Mth.lerp(animationState.getPartialTick(), previousBodyRoll, smoothedBodyRoll),
                -MAX_BODY_ROLL,
                MAX_BODY_ROLL);
        // Flight clips have zero Z rotation on "all". Set the final angle after
        // overlays, rather than adding to a pose retained from an earlier render.
        model.getBone("all").ifPresent(body -> {
            float rollDelta = roll - body.getRotZ();
            body.setRotZ(roll);
            if (rollDelta != 0f) {
                model.getBone("neck1").ifPresent(neckRoot -> stabilizeNeckRoll(neckRoot, body, rollDelta));
            }
        });
    }

    private void stabilizeNeckRoll(GeoBone neckRoot, GeoBone body, float rollDelta) {
        Quaternionf parentRotation = new Quaternionf();
        Quaternionf boneRotation = new Quaternionf();
        for (GeoBone parent = neckRoot.getParent(); ; parent = parent.getParent()) {
            if (parent == null) {
                return;
            }
            parentRotation.premul(boneRotation.rotationZYX(parent.getRotZ(), parent.getRotY(), parent.getRotX()));
            if (parent == body) {
                break;
            }
        }

        // Apply the inverse body roll in the neck root's parent space.
        Quaternionf neckRotation = boneRotation.rotationZYX(neckRoot.getRotZ(), neckRoot.getRotY(), neckRoot.getRotX());
        Vector3f angles = parentRotation.conjugate(new Quaternionf())
                .rotateZ(-rollDelta)
                .mul(parentRotation)
                .mul(neckRotation)
                .get(new Matrix3f())
                .getEulerAnglesZYX(new Vector3f());
        neckRoot.setRotX(angles.x);
        neckRoot.setRotY(angles.y);
        neckRoot.setRotZ(angles.z);
    }

    protected void animTail(GeoModel<PterochirusDuxEntity> model) {
        String[] tailBoneNames = new String[] {"tail1", "tail2", "tail3", "tail4", "tail5", "tail6"};
        List<GeoBone> tailBones = getBonesByName(tailBoneNames, model);
        if (tailBones.isEmpty()) {
            return;
        }

        int tailCount = tailBones.size();
        if (tailSmoothedYaw.length != tailCount) {
            tailSmoothedYaw = new float[tailCount];
        }

        for (int i = 0; i < tailCount; i++) {
            GeoBone tail = tailBones.get(i);
            float segmentProgress = tailCount == 1 ? 1.0f : (float) i / (tailCount - 1);
            int delay = TAIL_DELAY_BASE + i * TAIL_DELAY_STEP;

            float yawDelta = Mth.wrapDegrees(yawTrail.get(partialTicks, 0, delay));
            float swingWeight = Mth.lerp(segmentProgress, TAIL_ROOT_WEIGHT, TAIL_TIP_WEIGHT);
            float segmentLimit = Mth.lerp(segmentProgress, TAIL_ROOT_LIMIT, TAIL_TIP_LIMIT);
            float targetYawOfs = Mth.clamp(yawDelta * TAIL_SWING_FACTOR * swingWeight, -segmentLimit, segmentLimit);
            float currentYawOfs = tailSmoothedYaw[i];
            float response =
                    Math.abs(targetYawOfs) < Math.abs(currentYawOfs) ? TAIL_RECENTER_RESPONSE : TAIL_BEND_RESPONSE;
            currentYawOfs = Mth.lerp(response, currentYawOfs, targetYawOfs);
            tailSmoothedYaw[i] = currentYawOfs;

            tail.setRotY((float) (tail.getRotY() + Math.toRadians(currentYawOfs)));
        }
    }

    protected void animHead(GeoModel<PterochirusDuxEntity> model, AnimationState<PterochirusDuxEntity> animationState) {
        EntityModelData modelData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        String[] boneNames = new String[] {"neck1", "neck2", "neck3", "neck4", "head"};
        List<GeoBone> bones = getBonesByName(boneNames, model);

        // Head and body yaw can differ by whole turns; normalize before splitting across neck bones.
        float netHeadYaw = (float) Math.toRadians(Mth.wrapDegrees(modelData.netHeadYaw()));
        float headPitch = (float) Math.toRadians(modelData.headPitch());

        if ((entity.isFlying() || entity.isInWater()) && entity.getControllingPassenger() instanceof Player player) {
            float yawDifference = Mth.clamp(Mth.wrapDegrees(player.getYRot() - entity.getYRot()), -75f, 75f);
            float targetHeadYaw = (float) -Math.toRadians(yawDifference);
            netHeadYaw = Mth.lerp(0.25f, smoothedHeadYaw, targetHeadYaw);
            smoothedHeadYaw = netHeadYaw;
            if (entity.isInWater()) {
                headPitch = (float) Math.toRadians(Mth.clamp(player.getXRot(), -45f, 45f));
            }
        }

        if (animationState.getAnimatable().getAttackState().getType().isTurning()) {
            netHeadYaw = Mth.approach(netHeadYaw, 0, Math.abs(netHeadYaw) * 0.2f);
            headPitch = Mth.approach(headPitch, 0, Math.abs(headPitch) * 0.2f);
        }

        float[] yawFactors = {0.16f, 0.2f, 0.22f, 0.28f, 0.06f};

        for (int i = 0; i < bones.size(); i++) {
            GeoBone bone = bones.get(i);
            float yawFactor = yawFactors[i];
            if (animationState.getAnimatable().getAttackState().getType().isTurning()) {
                yawFactor *= Math.max(
                        0,
                        1f
                                - (animationState
                                                        .getAnimatable()
                                                        .getAttackState()
                                                        .getType()
                                                        .getAnimationLength()
                                                - animationState.getAnimatable().getAttackState().animatorTick)
                                        * 0.025f);
            }

            bone.setRotY(bone.getRotY() + netHeadYaw * yawFactor * 0.5F);
            if (!entity.isFlying()) bone.setRotZ(bone.getRotZ() - netHeadYaw * yawFactor);
            bone.setRotX(bone.getRotX() + headPitch * yawFactor);
        }
    }
}
