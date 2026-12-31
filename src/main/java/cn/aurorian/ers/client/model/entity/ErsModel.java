package cn.aurorian.ers.client.model.entity;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.client.ErsAnimationCache;
import cn.aurorian.ers.entity.ErsEntity;
import cn.aurorian.ers.entity.ErsGeckoHitboxVehicle;
import cn.aurorian.ers.molang.ErsMolang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ErsModel<T extends Mob & GeoAnimatable & ErsEntity<T>> extends GeoModel<T> {
    @Override
    public ResourceLocation getModelResource(T entity) {
        return EcologicalReplenishmentStation.prefix("geo/entity/"
                + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath()
                + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(T entity) {
        return EcologicalReplenishmentStation.prefix("textures/entity/"
                + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath()
                + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(T entity) {
        return EcologicalReplenishmentStation.prefix("animations/entity/"
                + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath()
                + ".animation.json");
    }

    @Override
    public Animation getAnimation(T animatable, String name) {
        ResourceLocation location = getAnimationResource(animatable);
        // Only bypass bulk loading when the entire file is absent from GeckoLib's cache.
        if (!GeckoLibCache.getBakedAnimations().containsKey(location)) {
            Animation animation = ErsAnimationCache.getAnimation(location, name);
            if (animation != null) {
                return animation;
            }
        }
        return super.getAnimation(animatable, name);
    }

    @Override
    public void applyMolangQueries(AnimationState<T> animationState, double animTime) {
        super.applyMolangQueries(animationState, animTime);
        if (animationState.getAnimatable() instanceof ErsGeckoHitboxVehicle<?> vehicle) {
            var pose = vehicle.modelPose(animationState.getPartialTick());
            MathParser.setVariable(ErsMolang.V_TURN, pose::turn);
            MathParser.setVariable(ErsMolang.W_TURN, pose::waterTurn);
            MathParser.setVariable(ErsMolang.MOVE_TURN, pose::moveTurn);
        }
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        EntityModelData modelData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        if (modelData != null) {
            // Normalize before animators distribute yaw across neck bones: a
            // whole turn is equivalent for the head, but not for each segment.
            animationState.setData(DataTickets.ENTITY_MODEL_DATA, new EntityModelData(
                    modelData.isSitting(), modelData.isChild(),
                    Mth.wrapDegrees(modelData.netHeadYaw()), modelData.headPitch()));
        }
        animatable.getAnimator().setPartialTick(animationState.getPartialTick());
        animatable.getAnimator().animate(this, animationState);
        // Custom additive offsets must not prevent GeckoLib from resetting bones next frame.
        for (GeoBone bone : getAnimationProcessor().getRegisteredBones()) {
            bone.resetStateChanges();
        }
    }
}
