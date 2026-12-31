package cn.aurorian.oasis.client.render;

import cn.aurorian.ers.client.render.entity.ErsRenderer;
import cn.aurorian.oasis.client.model.OasisModel;
import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class PterocursorXianluoRender extends ErsRenderer<PterocursorXianluoEntity> {
    public PterocursorXianluoRender(EntityRendererProvider.Context context) {
        super(context, new OasisModel<>(), 0);
    }

    @Override
    protected void applyRotations(PterocursorXianluoEntity entity, PoseStack poseStack, float ageInTicks,
                                  float rotationYaw, float partialTick, float nativeScale) {
        LivingEntity target = entity.getHeldTarget();
        if (target != null) {
            rotationYaw = Mth.rotLerp(partialTick, target.yBodyRotO, target.yBodyRot) - 90.0F;
        }
        super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
    }
}
