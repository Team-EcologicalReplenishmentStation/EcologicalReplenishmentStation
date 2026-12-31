package cn.aurorian.ers.api.hitbox;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Shared model and region definitions for all instances of a GeckoLib entity type. */
public final class GeckoHitboxProfile {
    private static final double MIN_THICKNESS = 1D / 64;

    private final List<Region> regions;
    private final Supplier<GeckoHitboxRig> model;
    private final Supplier<GeckoHitboxRig> alternateModel;

    public GeckoHitboxProfile(Class<?> resourceOwner, String modelPath, @Nullable String alternateModelPath,
            String animationPath, List<Region> regions) {
        this.regions = List.copyOf(regions);
        model = Suppliers.memoize(() -> load(resourceOwner, modelPath, animationPath));
        alternateModel = alternateModelPath == null ? model
                : Suppliers.memoize(() -> load(resourceOwner, alternateModelPath, animationPath));
    }

    /** Uses ERS resource conventions: entity/model.geo.json, entity/model_elite.geo.json and the shared animation. */
    public static GeckoHitboxProfile forEntityModels(Class<?> resourceOwner, ResourceLocation model,
            List<Region> regions) {
        return forEntityModels(resourceOwner, model, true, regions);
    }

    /** Set hasEliteModel to false when all adult variants share the same model. */
    public static GeckoHitboxProfile forEntityModels(Class<?> resourceOwner, ResourceLocation model,
            boolean hasEliteModel, List<Region> regions) {
        String assets = "/assets/" + model.getNamespace();
        String modelPath = assets + "/geo/entity/" + model.getPath();
        return new GeckoHitboxProfile(resourceOwner, modelPath + ".geo.json",
                hasEliteModel ? modelPath + "_elite.geo.json" : null,
                assets + "/animations/entity/" + model.getPath() + ".animation.json", regions);
    }

    public SubHitboxManager createManager(Entity parent, int updateInterval) {
        SubHitboxManager hitboxes = new SubHitboxManager(parent, updateInterval);
        for (Region region : regions) {
            hitboxes.add(region.name(), 1F, 1F, 1F, Vec3.ZERO)
                    .damageMultiplier(region.damageMultiplier())
                    .enabled(false);
        }
        return hitboxes;
    }

    /** Retrieves the rig on first use. A failed load is logged once and returns null. */
    @Nullable
    public GeckoHitboxRig rig(boolean alternate) {
        return (alternate ? alternateModel : model).get();
    }

    /** Applies a sampled pose to the registered regions. Pass null to disable them. */
    public void apply(SubHitboxManager hitboxes, @Nullable GeckoHitboxRig.Pose pose, boolean armored) {
        Entity parent = hitboxes.getParent();
        float yaw = (parent instanceof LivingEntity living ? living.yBodyRot : parent.getYRot()) * Mth.DEG_TO_RAD;
        for (Region region : regions) {
            SubHitboxManager.Part part = hitboxes.get(region.name());
            List<AABB> boxes = pose == null ? List.of()
                    : pose.slicedBounds(region.bones(), armored ? region.armorBones() : List.of());
            part.enabled(!boxes.isEmpty());
            if (boxes.isEmpty()) {
                part.additionalBounds(List.of());
                continue;
            }
            boxes = boxes.stream().map(GeckoHitboxProfile::withMinimumThickness).toList();
            AABB bounds = boxes.getFirst();
            Vec3 center = bounds.getCenter();
            part.offset(new Vec3(center.x, bounds.minY, center.z).yRot(yaw))
                    .size((float) bounds.getXsize(), (float) bounds.getYsize(), (float) bounds.getZsize());
            part.additionalBounds(boxes.subList(1, boxes.size()));
        }
    }

    private static AABB withMinimumThickness(AABB bounds) {
        // Flat meshes still need a small thickness for hit detection.
        return bounds.inflate(Math.max(0, MIN_THICKNESS - bounds.getXsize()) / 2,
                Math.max(0, MIN_THICKNESS - bounds.getYsize()) / 2,
                Math.max(0, MIN_THICKNESS - bounds.getZsize()) / 2);
    }

    @Nullable
    private static GeckoHitboxRig load(Class<?> resourceOwner, String modelPath, String animationPath) {
        try {
            return GeckoHitboxRig.load(resourceOwner, modelPath, animationPath);
        } catch (IOException | RuntimeException | LinkageError exception) {
            LogUtils.getLogger().error("Unable to load hitbox rig {}", modelPath, exception);
            return null;
        }
    }

    public record Region(String name, List<String> bones, List<String> armorBones, float damageMultiplier) {
        public Region(String name, List<String> bones, List<String> armorBones) {
            this(name, bones, armorBones, 1F);
        }

        public Region(String name, String... bones) {
            this(name, List.of(bones), List.of());
        }

        public Region(String name, float damageMultiplier, String... bones) {
            this(name, List.of(bones), List.of(), damageMultiplier);
        }

        public Region {
            bones = List.copyOf(bones);
            armorBones = List.copyOf(armorBones);
        }
    }
}
