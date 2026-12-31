package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus.EosuchosaurusAntiquusEntity;
import net.minecraft.resources.ResourceLocation;

public class AntiquusModel extends ErsModel<EosuchosaurusAntiquusEntity> {
    @Override
    public ResourceLocation getTextureResource(EosuchosaurusAntiquusEntity entity) {
        String base =
                "textures/entity/eosuchosaurus_antiquus/" + entity.getVariant().getName();

        if (!entity.isMature()) {
            base = base + "_baby";
        }

        return EcologicalReplenishmentStation.prefix(base + ".png");
    }

    @Override
    public ResourceLocation getModelResource(EosuchosaurusAntiquusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix("geo/entity/eosuchosaurus_antiquus_baby.geo.json");
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getAnimationResource(EosuchosaurusAntiquusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix(
                    "animations/entity/eosuchosaurus_antiquus_baby.animation.json");
        return super.getAnimationResource(entity);
    }

}
