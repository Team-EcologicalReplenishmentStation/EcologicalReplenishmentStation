package cn.aurorian.oasis.client.render.layer;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class UngulaCristocornusLayer extends GeoRenderLayer<UngulaCristocornusEntity> {
    private static final ResourceLocation TEXTURE = Oasis.prefix("textures/entity/ungula_cristocornus_layer.png");

    public UngulaCristocornusLayer(GeoRenderer<UngulaCristocornusEntity> renderer) {
        super(renderer);
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            UngulaCristocornusEntity entity,
            BakedGeoModel bakedModel,
            RenderType renderType,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay) {
        bakedModel.getBone("wild").ifPresent(bone -> bone.setHidden(entity.isSecondGeneration()));
        bakedModel.getBone("tamed").ifPresent(bone -> bone.setHidden(!entity.isSecondGeneration()));

        bakedModel.getBone("saddle").ifPresent(bone -> {
            float scale = entity.isSaddled() ? 1.0f : 0.0f;
            bone.setScaleX(scale);
            bone.setScaleY(scale);
            bone.setScaleZ(scale);
        });

        bakedModel.getBone("saddle2").ifPresent(bone -> {
            float scale = entity.isSaddled() ? 1.0f : 0.0f;
            bone.setScaleX(scale);
            bone.setScaleY(scale);
            bone.setScaleZ(scale);
        });

        if (!entity.isBaby()) {
            float percent = entity.getHealth() / entity.getMaxHealth();
            bakedModel.getBone("scar1").ifPresent(bone -> bone.setHidden(percent > 0.8));
            bakedModel.getBone("scar9").ifPresent(bone -> bone.setHidden(percent > 0.8));
            bakedModel.getBone("scar2").ifPresent(bone -> bone.setHidden(percent > 0.6));
            bakedModel.getBone("scar3").ifPresent(bone -> bone.setHidden(percent > 0.6));
            bakedModel.getBone("scar7").ifPresent(bone -> bone.setHidden(percent > 0.6));
            bakedModel.getBone("scar8").ifPresent(bone -> bone.setHidden(percent > 0.6));
            bakedModel.getBone("scar4").ifPresent(bone -> bone.setHidden(percent > 0.4));
            bakedModel.getBone("scar5").ifPresent(bone -> bone.setHidden(percent > 0.4));
            bakedModel.getBone("scar6").ifPresent(bone -> bone.setHidden(percent > 0.4));
        }
    }

    @Override
    public void render(
            PoseStack poseStack,
            UngulaCristocornusEntity entity,
            BakedGeoModel model,
            RenderType type,
            MultiBufferSource buffers,
            VertexConsumer buffer,
            float partial,
            int light,
            int overlay) {
        if (entity.isBaby()) return;

        RenderType layerType = RenderType.entityTranslucent(TEXTURE);
        getRenderer()
                .reRender(
                        getDefaultBakedModel(entity),
                        poseStack,
                        buffers,
                        entity,
                        layerType,
                        buffers.getBuffer(layerType),
                        partial,
                        light,
                        OverlayTexture.NO_OVERLAY,
                        0xFFFFFFFF);
    }
}
