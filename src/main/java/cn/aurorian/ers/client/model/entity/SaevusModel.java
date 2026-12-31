package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.entity.creatures.terridensaurussaevus.TerridensaurusSaevusEntity;
import net.minecraft.resources.ResourceLocation;

public class SaevusModel extends ErsModel<TerridensaurusSaevusEntity> {
    @Override
    public ResourceLocation getTextureResource(TerridensaurusSaevusEntity entity) {
        String base = "textures/entity/terridensaurus_saevus/";
        if (entity.isElite()) {
            base = base + "elite";
            if (entity.hasCustomName()) {
                String suffix =
                        switch (entity.getCustomName().getString()) {
                            case "Icarian" -> "_icarian";
                            case "Halgus_DEVIL" -> "_halgusdevil";
                            case "remake" -> "_remake";
                            case "Guardian" -> "_guardian";
                            case "Emperor" -> "_emperor";
                            case "Taroth" -> "_taroth";
                            case "Aurelia_aurita" -> "_aurelia_aurita";
                            case "Sanguinonychus" -> "_sanguinonychus";
                            default -> null;
                        };
                if (suffix != null) return EcologicalReplenishmentStation.prefix(base + suffix + ".png");
            }
        } else if (!entity.isMature()) {
            base = base + "baby";
        } else {
            base = base + "base";
        }

        switch (entity.getVariant().getId()) {
            case 0 -> base = base + ".png";
            case 1 -> base = base + "_black.png";
            case 2 -> base = base + "_lackyellow.png";
            case 3 -> base = base + "_white.png";
        }
        return EcologicalReplenishmentStation.prefix(base);
    }

    @Override
    public ResourceLocation getModelResource(TerridensaurusSaevusEntity entity) {
        if (entity.isElite()) {
            return EcologicalReplenishmentStation.prefix("geo/entity/terridensaurus_saevus_elite.geo.json");
        }
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix("geo/entity/terridensaurus_saevus_baby.geo.json");
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getAnimationResource(TerridensaurusSaevusEntity entity) {
        if (!entity.isMature())
            return EcologicalReplenishmentStation.prefix("animations/entity/terridensaurus_saevus_baby.animation.json");
        return super.getAnimationResource(entity);
    }
}
