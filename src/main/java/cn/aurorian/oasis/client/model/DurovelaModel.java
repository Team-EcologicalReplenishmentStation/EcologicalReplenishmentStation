package cn.aurorian.oasis.client.model;

import cn.aurorian.ers.molang.ErsMolang;
import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.tubunasusdurovela.TubunasusDurovelaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.loading.math.MathParser;

public class DurovelaModel extends OasisModel<TubunasusDurovelaEntity> {
    @Override
    public ResourceLocation getModelResource(TubunasusDurovelaEntity entity) {
        if (entity.isBaby()) {
            return Oasis.prefix("geo/entity/tubunasus_durovela_baby.geo.json");
        } else return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getTextureResource(TubunasusDurovelaEntity entity) {
        String base = "textures/entity/tubunasus_durovela/base";

        if (entity.isBaby()) {
            base = "textures/entity/tubunasus_durovela/baby";
        } else {
            if (entity.hasCustomName()) {
                if (entity.getCustomName().getString().equals("dark")) return Oasis.prefix(base + "_dark.png");
                if (entity.getCustomName().getString().equals("D3WOJDIWLANLAND"))
                    return Oasis.prefix(base + "_D3WOJDIWLANLAND.png");
            }
        }

        switch (entity.getVariant().getId()) {
            case 1 -> base = base + "_blue.png";
            case 2 -> base = base + "_green.png";
            case 3 -> base = base + "_white.png";
            default -> base = base + ".png";
        }

        return Oasis.prefix(base);
    }

    @Override
    public ResourceLocation getAnimationResource(TubunasusDurovelaEntity entity) {
        if (entity.isBaby()) return Oasis.prefix("animations/entity/tubunasus_durovela_baby.animation.json");
        else return super.getAnimationResource(entity);
    }

    @Override
    public void applyMolangQueries(software.bernie.geckolib.animation.AnimationState<TubunasusDurovelaEntity> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        TubunasusDurovelaEntity animatable = animationState.getAnimatable();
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
