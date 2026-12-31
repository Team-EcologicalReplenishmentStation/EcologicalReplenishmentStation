package cn.aurorian.ers.client.render.entity;

import cn.aurorian.ers.client.model.entity.SuchomimusModel;
import cn.aurorian.ers.entity.creatures.latimeriasuchomimus.LatimeriaSuchomimusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SuchomimusRender extends ErsRenderer<LatimeriaSuchomimusEntity> {
    public SuchomimusRender(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SuchomimusModel(), 40);
    }
}
