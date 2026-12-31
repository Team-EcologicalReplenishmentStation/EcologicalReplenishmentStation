package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.cristatodromeusbrachypterus.CristatodromeusBrachypterusEntity;
import net.minecraft.resources.ResourceLocation;

public class CristatodromeusBrachypterusModel extends ErsModel<CristatodromeusBrachypterusEntity> {
    @Override
    public ResourceLocation getTextureResource(CristatodromeusBrachypterusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix("textures/entity/cristatodromeus_brachypterus/baby.png");

        return EcologicalReplenishmentStation.prefix("textures/entity/cristatodromeus_brachypterus/"
                + entity.getVariant().getName() + ".png");
    }

    @Override
    public ResourceLocation getModelResource(CristatodromeusBrachypterusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix("geo/entity/cristatodromeus_brachypterus_baby.geo.json");
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getAnimationResource(CristatodromeusBrachypterusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix(
                    "animations/entity/cristatodromeus_brachypterus_baby.animation.json");
        return super.getAnimationResource(entity);
    }
}
