package cn.aurorian.oasis.client.model;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import net.minecraft.resources.ResourceLocation;

public class CaeruleusModel extends OasisModel<CaeruleusEntity> {
    @Override public ResourceLocation getModelResource(CaeruleusEntity entity) {
        return Oasis.prefix("geo/entity/caeruleus.geo.json");
    }
    @Override public ResourceLocation getTextureResource(CaeruleusEntity entity) {
        return Oasis.prefix("textures/entity/caeruleus/" + entity.getVariant().getName() + ".png");
    }
    @Override public ResourceLocation getAnimationResource(CaeruleusEntity entity) {
        return Oasis.prefix("animations/entity/caeruleus.animation.json");
    }
}
