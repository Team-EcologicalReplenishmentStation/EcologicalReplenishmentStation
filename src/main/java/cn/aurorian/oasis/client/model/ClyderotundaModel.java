package cn.aurorian.oasis.client.model;

import cn.aurorian.ers.molang.ErsMolang;
import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.tubunasusclyderotunda.TubunasusClyderotundaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.loading.math.MathParser;

public class ClyderotundaModel extends OasisModel<TubunasusClyderotundaEntity> {
    @Override
    public ResourceLocation getModelResource(TubunasusClyderotundaEntity entity) {
        if (entity.isBaby()) {
            return Oasis.prefix("geo/entity/tubunasus_clyderotunda_baby.geo.json");
        } else return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getTextureResource(TubunasusClyderotundaEntity entity) {
        String base = "textures/entity/tubunasus_clyderotunda";

        if (entity.isBaby()) {
            base = base + "_baby.png";
            return Oasis.prefix(base);
        }

        if (entity.getGender()) {
            base = base + "_male.png";
        } else base = base + "_female.png";

        return Oasis.prefix(base);
    }

    @Override
    public ResourceLocation getAnimationResource(TubunasusClyderotundaEntity entity) {
        if (entity.isBaby()) return Oasis.prefix("animations/entity/tubunasus_durovela_baby.animation.json");
        else return super.getAnimationResource(entity);
    }

    @Override
    public void applyMolangQueries(software.bernie.geckolib.animation.AnimationState<TubunasusClyderotundaEntity> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        TubunasusClyderotundaEntity animatable = animationState.getAnimatable();
        MathParser parser = new MathParser();
        if (animatable.getRotDirection().isNone()) {
            parser.setVariable(ErsMolang.V_TURN, () -> 0);
        } else if (animatable.getRotDirection().isRight()) {
            parser.setVariable(ErsMolang.V_TURN, () -> 40);

        } else if (animatable.getRotDirection().isLeft()) {
            parser.setVariable(ErsMolang.V_TURN, () -> -40);
        }
    }
}
