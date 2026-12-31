package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.loading.math.MathParser;

public class PterochirusDuxModel extends ErsModel<PterochirusDuxEntity> {
    private final Map<PterochirusDuxEntity, MoveTurnState> moveTurnStates = new WeakHashMap<>();

    @Override
    public ResourceLocation getModelResource(PterochirusDuxEntity entity) {
        if (!entity.isMature()) {
            return EcologicalReplenishmentStation.prefix("geo/entity/pterochirus_dux_baby.geo.json");
        }
        if (entity.isElite()) {
            return EcologicalReplenishmentStation.prefix("geo/entity/pterochirus_dux_elite.geo.json");
        }
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getTextureResource(PterochirusDuxEntity entity) {
        String age = entity.isMature() ? "base" : "baby";
        String variant = entity.getVariant() == PterochirusDuxEntity.Variant.ORIGINAL
                ? ""
                : "_" + entity.getVariant().getName();
        String texture = age + variant + ".png";
        return EcologicalReplenishmentStation.prefix("textures/entity/pterochirus_dux/" + texture);
    }

    @Override
    public ResourceLocation getAnimationResource(PterochirusDuxEntity entity) {
        if (!entity.isMature()) {
            return EcologicalReplenishmentStation.prefix("animations/entity/pterochirus_dux_baby.animation.json");
        }
        return super.getAnimationResource(entity);
    }

    @Override
    public void applyMolangQueries(software.bernie.geckolib.animation.AnimationState<PterochirusDuxEntity> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        PterochirusDuxEntity animatable = animationState.getAnimatable();
        float swoop = animatable.getWingFoldAngle(animationState.getPartialTick());
        MathParser.setVariable("v.swoop", () -> swoop);

        MoveTurnState state = moveTurnStates.computeIfAbsent(animatable, entity -> new MoveTurnState(animTime));
        double delta = Math.max(0.0D, Math.min(animTime - state.lastAnimTime, 1.0D));
        state.lastAnimTime = animTime;

        double target = 0.0D;
        if (animatable.getRotDirection().isLeft()) {
            target = -60;
        } else if (animatable.getRotDirection().isRight()) {
            target = 60;
        }

        if (animatable.getAttackState().getType().isTurning()) {
            target = target * 2;
            state.value = target;
        } else {
            double step = (target == 0.0D ? 5 : 3) * delta;
            state.value = approach(state.value, target, step);
        }

        double moveTurn = state.value;

        if (animatable.isFlying()) {
            new MathParser().setVariable("v.move_turn", () -> -moveTurn);
        } else {
            new MathParser().setVariable("v.move_turn", () -> moveTurn);
        }
    }

    private static double approach(double value, double target, double step) {
        if (value < target) {
            return Math.min(value + step, target);
        }
        if (value > target) {
            return Math.max(value - step, target);
        }
        return value;
    }

    private static class MoveTurnState {
        private double value;
        private double lastAnimTime;

        private MoveTurnState(double lastAnimTime) {
            this.lastAnimTime = lastAnimTime;
        }
    }
}
