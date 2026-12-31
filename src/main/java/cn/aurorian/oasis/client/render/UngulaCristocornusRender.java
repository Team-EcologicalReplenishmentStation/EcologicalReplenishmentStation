package cn.aurorian.oasis.client.render;

import cn.aurorian.ers.client.render.entity.ErsRenderer;
import cn.aurorian.oasis.client.model.UngulaCristocornusModel;
import cn.aurorian.oasis.client.render.layer.UngulaCristocornusLayer;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class UngulaCristocornusRender extends ErsRenderer<UngulaCristocornusEntity> {
    public UngulaCristocornusRender(EntityRendererProvider.Context context) {
        super(context, new UngulaCristocornusModel(), 7);
        addRenderLayer(new UngulaCristocornusLayer(this));
    }
}
