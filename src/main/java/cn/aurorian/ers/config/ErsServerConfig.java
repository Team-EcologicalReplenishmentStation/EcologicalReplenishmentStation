package cn.aurorian.ers.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

public class ErsServerConfig {
    public static final ModConfigSpec SERVER_CONFIG;
    public static final ModConfigSpec.IntValue HATCHING_RATE;
    public static final ModConfigSpec.IntValue MATURE_RATE;
    public static final ModConfigSpec.DoubleValue MOB_SPAWN_WEIGHT_MULTIPLIER;

    static {
        ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();
        COMMON_BUILDER.comment("General settings").push("general");
        HATCHING_RATE = COMMON_BUILDER
                .comment("The rate at which eggs hatch. Higher is faster. Default is 48000 ticks (40 minutes).")
                .defineInRange("EggHatchingSpeedMultiplier", 1, 1, Integer.MAX_VALUE);
        MATURE_RATE = COMMON_BUILDER
                .comment("The rate at which creatures grow up. Higher is faster. Default is 24000 ticks (20 minutes).")
                .defineInRange("BabyMatureSpeedMultiplier", 1, 1, Integer.MAX_VALUE);
        MOB_SPAWN_WEIGHT_MULTIPLIER = COMMON_BUILDER
                .comment(
                        "Multiplier applied to the natural spawn weights of all creatures from this mod. 0 disables natural spawning.")
                .defineInRange("MobSpawnWeightMultiplier", 1.0, 0.0, 1000.0);

        COMMON_BUILDER.pop();
        SERVER_CONFIG = COMMON_BUILDER.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SERVER_CONFIG);
    }
}
