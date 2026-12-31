package cn.aurorian.ers.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

public class ErsClientConfig {
    private static final int CONFIG_VERSION = 2;
    private static final String CONFIG_FILE_NAME = "ers-client-v" + CONFIG_VERSION + ".toml";

    public static final ModConfigSpec CLIENT_CONFIG;
    public static final ModConfigSpec.IntValue QUEST_BUTTON_OFFSET_X;
    public static final ModConfigSpec.IntValue QUEST_BUTTON_OFFSET_Y;
    public static final ModConfigSpec.BooleanValue ENABLE_MOUNT_CAMERA_CORRECTION;
    public static final ModConfigSpec.DoubleValue MOUNT_CAMERA_BACK_DISTANCE_OFFSET;
    public static final ModConfigSpec.DoubleValue MOUNT_CAMERA_BACK_VERTICAL_OFFSET;
    public static final ModConfigSpec.DoubleValue MOUNT_CAMERA_FRONT_DISTANCE_OFFSET;
    public static final ModConfigSpec.DoubleValue MOUNT_CAMERA_FRONT_VERTICAL_OFFSET;

    static {
        ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();
        CLIENT_BUILDER.comment("Client settings").push("client");

        QUEST_BUTTON_OFFSET_X = CLIENT_BUILDER
                .comment("Horizontal quest button offset in GUI pixels. Positive moves right.")
                .defineInRange("QuestButtonOffsetX", 0, -512, 512);
        QUEST_BUTTON_OFFSET_Y = CLIENT_BUILDER
                .comment("Vertical quest button offset in GUI pixels. Positive moves down.")
                .defineInRange("QuestButtonOffsetY", 0, -512, 512);

        ENABLE_MOUNT_CAMERA_CORRECTION = CLIENT_BUILDER
                .comment("Enable custom camera correction while riding ERS mounts.")
                .define("EnableMountCameraCorrection", true);

        CLIENT_BUILDER.comment("Mount camera settings").push("mountCamera");

        MOUNT_CAMERA_BACK_DISTANCE_OFFSET = CLIENT_BUILDER
                .comment("Additional third person back camera distance while riding ERS mounts.")
                .defineInRange("BackDistanceOffset", 0.0, -32.0, 32.0);
        MOUNT_CAMERA_BACK_VERTICAL_OFFSET = CLIENT_BUILDER
                .comment("Additional third person back vertical camera offset while riding ERS mounts.")
                .defineInRange("BackVerticalOffset", 0.0, -16.0, 16.0);
        MOUNT_CAMERA_FRONT_DISTANCE_OFFSET = CLIENT_BUILDER
                .comment("Additional third person front camera distance while riding ERS mounts.")
                .defineInRange("FrontDistanceOffset", 0.0, -32.0, 32.0);
        MOUNT_CAMERA_FRONT_VERTICAL_OFFSET = CLIENT_BUILDER
                .comment("Additional third person front vertical camera offset while riding ERS mounts.")
                .defineInRange("FrontVerticalOffset", 0.0, -16.0, 16.0);

        CLIENT_BUILDER.pop();
        CLIENT_BUILDER.pop();
        CLIENT_CONFIG = CLIENT_BUILDER.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, CLIENT_CONFIG, CONFIG_FILE_NAME);
    }
}
