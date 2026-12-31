package cn.aurorian.ers.client;

import cn.aurorian.ers.config.ErsClientConfig;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

public class MountCameraManager {
    private static CameraType previousPerspective = CameraType.FIRST_PERSON;
    private static boolean changedPerspective = false;
    private static boolean wasRidingErsMount = false;

    public static void onDragonMount() {
        if (changedPerspective || !ErsClientConfig.ENABLE_MOUNT_CAMERA_CORRECTION.get()) {
            return;
        }

        previousPerspective = Minecraft.getInstance().options.getCameraType();
        Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
        changedPerspective = true;
    }

    public static void onDragonDismount() {
        if (!changedPerspective) {
            return;
        }

        Minecraft.getInstance().options.setCameraType(previousPerspective);
        changedPerspective = false;
    }

    public static void updateMountState() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean isRidingErsMount = minecraft.player != null
                && minecraft.player.getVehicle() instanceof ErsTamableVehicle<?>;

        if (isRidingErsMount && !wasRidingErsMount) {
            onDragonMount();
        } else if (!isRidingErsMount && wasRidingErsMount) {
            onDragonDismount();
        }

        wasRidingErsMount = isRidingErsMount;
    }

    public static void setMountCameraAngles(Camera camera) {
        if (!ErsClientConfig.ENABLE_MOUNT_CAMERA_CORRECTION.get()) {
            return;
        }

        if (Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getVehicle() instanceof ErsTamableVehicle<?> rideable) {
            if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                boolean isBackView = Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
                double distance = rideable.getThirdPersonCameraDistance(isBackView)
                        + (isBackView
                                ? ErsClientConfig.MOUNT_CAMERA_BACK_DISTANCE_OFFSET.get()
                                : ErsClientConfig.MOUNT_CAMERA_FRONT_DISTANCE_OFFSET.get());
                double verticalOffset = rideable.getThirdPersonCameraVerticalOffset(isBackView)
                        + (isBackView
                                ? ErsClientConfig.MOUNT_CAMERA_BACK_VERTICAL_OFFSET.get()
                                : ErsClientConfig.MOUNT_CAMERA_FRONT_VERTICAL_OFFSET.get());

                cn.aurorian.ers.mixin.CameraAccessor accessor = (cn.aurorian.ers.mixin.CameraAccessor) camera;
                accessor.ers$move(0, (float) verticalOffset, 0);
                accessor.ers$move(-accessor.ers$getMaxZoom((float) distance), 0, 0);
                // do distance calcs AFTER our new position is set
            }
        }
    }
}
