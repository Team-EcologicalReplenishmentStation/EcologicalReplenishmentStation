package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.molang.ErsMolang;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.loading.math.MathParser;

public class DinosauriformisModel extends ErsModel<AquicornisDinosauriformisEntity> {

    @Override
    public ResourceLocation getModelResource(AquicornisDinosauriformisEntity entity) {
        if (!entity.isMature()) {
            return EcologicalReplenishmentStation.prefix("geo/entity/aquicornis_dinosauriformis_baby.geo.json");
        }
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getTextureResource(AquicornisDinosauriformisEntity animatable) {
        String base = "textures/entity/aquicornis_dinosauriformis/"
                + animatable.getVariant().getName();
        ;

        if (!animatable.isMature()) {
            base = base + "_baby";
        }

        return EcologicalReplenishmentStation.prefix(base + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(AquicornisDinosauriformisEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix(
                    "animations/entity/aquicornis_dinosauriformis_baby.animation.json");
        return super.getAnimationResource(entity);
    }

    @Override
    public void applyMolangQueries(software.bernie.geckolib.animation.AnimationState<AquicornisDinosauriformisEntity> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        AquicornisDinosauriformisEntity animatable = animationState.getAnimatable();
        MathParser parser = new MathParser();

        if (animatable.getRotDirection().isNone()) {
            parser.setVariable(ErsMolang.V_TURN, () -> 0);
            parser.setVariable(ErsMolang.W_TURN, () -> 0);
        } else if (animatable.getRotDirection().isRight()) {
            parser.setVariable(ErsMolang.V_TURN, () -> 50);
            parser.setVariable(ErsMolang.W_TURN, () -> 70);

        } else if (animatable.getRotDirection().isLeft()) {
            parser.setVariable(ErsMolang.V_TURN, () -> -50);
            parser.setVariable(ErsMolang.W_TURN, () -> -70);
        }
    }
}
