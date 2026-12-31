package cn.aurorian.ers.client.render.entity;

import cn.aurorian.ers.client.model.entity.PterochirusDuxModel;
import cn.aurorian.ers.client.render.entity.layer.PterochirusDuxHiddenLayer;
import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class PterochirusDuxRender extends ErsRenderer<PterochirusDuxEntity> {

    public PterochirusDuxRender(EntityRendererProvider.Context ctx) {
        super(ctx, new PterochirusDuxModel(), 5);
        addRenderLayer(new PterochirusDuxHiddenLayer(this));
    }
}
