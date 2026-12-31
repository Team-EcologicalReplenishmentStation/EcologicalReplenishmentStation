package cn.aurorian.oasis.client.model;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.ers.client.model.entity.ErsModel;
import cn.aurorian.ers.entity.creatures.acanthodeschlamydoselachoides.AcanthodesChlamydoselachoidesEntity;
import net.minecraft.resources.ResourceLocation;

public class KuiyusIchthyoidesModel extends ErsModel<AcanthodesChlamydoselachoidesEntity> {
    @Override
    public ResourceLocation getModelResource(AcanthodesChlamydoselachoidesEntity entity) {
        return Oasis.prefix("geo/entity/kuiyus_ichthyoides.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AcanthodesChlamydoselachoidesEntity entity) {
        return Oasis.prefix("textures/entity/kuiyus_ichthyoides.png");
    }

    @Override
    public ResourceLocation getAnimationResource(AcanthodesChlamydoselachoidesEntity entity) {
        return Oasis.prefix("animations/entity/kuiyus_ichthyoides.animation.json");
    }
}
