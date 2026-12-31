package cn.aurorian.oasis.client.model;

import cn.aurorian.ers.molang.ErsMolang;
import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.loading.math.MathParser;

public class UngulaCristocornusModel extends OasisModel<UngulaCristocornusEntity> {
    @Override
    public ResourceLocation getModelResource(UngulaCristocornusEntity entity) {
        String model = entity.isBaby() ? "ungula_cristocornus_baby" : "ungula_cristocornus";
        return Oasis.prefix("geo/entity/" + model + ".geo.json");
    }

    @Override
    public ResourceLocation getAnimationResource(UngulaCristocornusEntity entity) {
        String animation = entity.isBaby() ? "ungula_cristocornus_baby" : "ungula_cristocornus";
        return Oasis.prefix("animations/entity/" + animation + ".animation.json");
    }

    @Override
    public ResourceLocation getTextureResource(UngulaCristocornusEntity entity) {
        String age = entity.isBaby() ? "_baby_" : "_";
        String variant = entity.isSecondGeneration() ? "tamed" : "wild";
        return Oasis.prefix("textures/entity/ungula_cristocornus" + age + variant + ".png");
    }

    @Override
    public void applyMolangQueries(software.bernie.geckolib.animation.AnimationState<UngulaCristocornusEntity> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        UngulaCristocornusEntity animatable = animationState.getAnimatable();
        MathParser parser = new MathParser();
        if (animatable.getRotDirection().isNone()) {
            parser.setVariable(ErsMolang.MOVE_TURN, () -> 0);
        } else if (animatable.getRotDirection().isRight()) {
            parser.setVariable(ErsMolang.MOVE_TURN, () -> 90);

        } else if (animatable.getRotDirection().isLeft()) {
            parser.setVariable(ErsMolang.MOVE_TURN, () -> -90);
        }
    }
}
