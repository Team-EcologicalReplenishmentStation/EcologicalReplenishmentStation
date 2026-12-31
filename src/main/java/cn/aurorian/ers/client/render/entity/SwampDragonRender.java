package cn.aurorian.ers.client.render.entity;

import net.neoforged.neoforge.network.PacketDistributor;

import cn.aurorian.ers.client.model.entity.SwampDragonModel;
import cn.aurorian.ers.client.render.entity.layer.SwampDragonEyeLayer;
import cn.aurorian.ers.client.render.entity.layer.SwampDragonHiddenLayer;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import cn.aurorian.ers.packet.ErsTamableTrackFoodPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SwampDragonRender extends GeoEntityRenderer<DentisaurusLongirostrisEntity> {

    public SwampDragonRender(EntityRendererProvider.Context ctx) {
        super(ctx, new SwampDragonModel());
        addRenderLayer(new SwampDragonHiddenLayer(this));
        addRenderLayer(new SwampDragonEyeLayer(this));
        this.shadowRadius = 0.5F;
    }

    @Override
    protected void applyRotations(
            DentisaurusLongirostrisEntity animatable,
            PoseStack poseStack,
            float ageInTicks,
            float rotationYaw,
            float partialTick,
            float nativeScale) {
        super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        float scale = animatable.getRenderSize();

        poseStack.scale(scale, scale, scale);

        if (!animatable.getAnimator().isInScreen) {
            ErsRenderer.applyModelPitch(poseStack, animatable.modelPose(partialTick));
        }
    }

    @Override
    public void renderFinal(
            PoseStack poseStack,
            DentisaurusLongirostrisEntity animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int packedColor) {
        super.renderFinal(
                poseStack,
                animatable,
                model,
                bufferSource,
                buffer,
                partialTick,
                packedLight,
                packedOverlay,
                packedColor);
        model.getBone("Food").ifPresent(bone -> {
            if (!animatable.getAttackState().isEmpty()) {
                // 向服务器发包
                PacketDistributor.sendToServer(new ErsTamableTrackFoodPacket(
                        animatable.getId(),
                        new Vector3f((float) bone.getLocalPosition().x, (float) bone.getLocalPosition().y, (float)
                                bone.getLocalPosition().z)));
            }
        });
    }
}
