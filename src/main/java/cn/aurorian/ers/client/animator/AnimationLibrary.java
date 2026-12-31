package cn.aurorian.ers.client.animator;

/**
 * 动画定义中心 - 在一个地方集中定义和注册所有代码格式的动画
 * <p>
 * 使用方式：
 * 1. 在mod初始化时调用 AnimationLibrary.init()
 * 2. 在Animator中通过 AnimationRegistry.getInstance().get("animationName") 获取动画
 * <p>
 * 优点：
 * - 所有动画定义在一个地方，易于维护
 * - 不需要为每个动画创建独立的类
 * - 支持灵活的添加/删除动画
 */
public class AnimationLibrary {
    private static boolean initialized = false;

    public static synchronized void init() {
        if (initialized) return;

        // register animations here

        registerAnimations();

        // Mark initialization complete only after every animation is registered.
        initialized = true;

        // registerAttackAnimationsExample();
    }

    private static void registerAnimations() {
        new AnimationBuilder(1f)
                .addRotationX(
                        "neck1", new float[] {0f, 0.1667f, 0.3333f, 0.5f, 1f}, new float[] {0f, 18.5f, 30f, 20f, 0f})
                .addRotationX(
                        "neck2", new float[] {0f, 0.1667f, 0.3333f, 0.5f, 1f}, new float[] {0f, -12.5f, 25f, 25f, 0f})
                .addRotationX(
                        "neck3", new float[] {0f, 0.1667f, 0.3333f, 0.5f, 1f}, new float[] {0f, -15f, -12.5f, -5f, 0f})
                .addRotationX(
                        "neck4", new float[] {0f, 0.1667f, 0.3333f, 0.5f, 1f}, new float[] {0f, -20f, -35f, -35f, 0f})
                .addRotationX(
                        "head", new float[] {0f, 0.1667f, 0.3333f, 0.5f, 1f}, new float[] {0f, 32.5f, -2.61f, 3.7f, 0f})
                .addRotationX("jaw", new float[] {0f, 0.1667f, 0.25f, 0.5f, 1f}, new float[] {0f, 10f, 1.1f, 0f, 0f})
                .buildAndRegister("pterochirus_dux.attack");

        new AnimationBuilder(0.5f)
                .addPosition(
                        "all", new float[] {0f, 0.0833f, 0.5f},
                        new float[] {0f, -0.866130105f, 0f},
                        new float[] {0f, -0.000362781803f, 0f},
                        new float[] {0f, -0.999637218f, 0f})
                .addRotation(
                        "waist", new float[] {0f, 0.0833f, 0.1667f, 0.5f},
                        new float[] {0f, 0f, 7.5f, 0f},
                        null,
                        new float[] {0f, -10f, -8f, 0f})
                .addRotation(
                        "right_armA", new float[] {0f, 0.0833f, 0.5f},
                        null,
                        new float[] {0f, -1.73226021f, 0f},
                        new float[] {0f, -17.3226021f, 0f})
                .addRotation(
                        "left_armA", new float[] {0f, 0.0833f, 0.5f},
                        null,
                        new float[] {0f, 1.73226021f, 0f},
                        new float[] {0f, 17.3226021f, 0f})
                .addRotation(
                        "neck1", new float[] {0f, 0.0833f, 0.1667f, 0.5f},
                        new float[] {0f, 12.5f, 0f, 0f},
                        null,
                        new float[] {0f, 2.5f, 0f, 0f})
                .addRotationX(
                        "neck3", new float[] {0f, 0.0833f, 0.1667f, 0.5f},
                        new float[] {0f, -7.5f, 0f, 0f})
                .addRotationX(
                        "head", new float[] {0f, 0.0833f, 0.1667f, 0.5f},
                        new float[] {0f, -25f, 0f, 0f})
                .addRotationX(
                        "jaw", new float[] {0f, 0.0833f, 0.1667f, 0.5f},
                        new float[] {0f, 57.5f, 0f, 0f})
                .addRotation(
                        "tail1", new float[] {0f, 0.0833f, 0.5f},
                        new float[] {0f, -1.73226021f, 0f},
                        new float[] {0f, -17.3226021f, 0f},
                        new float[] {0f, -4.33065052f, 0f})
                .addRotation(
                        "tail2", new float[] {0f, 0.1667f, 0.5f},
                        new float[] {0f, -1.99927444f, 0f},
                        new float[] {0f, -17.3226021f, 0f},
                        new float[] {0f, -2.49909305f, 0f})
                .addRotation(
                        "tail3", new float[] {0f, 0.25f, 0.5f},
                        new float[] {0f, -3.6739404e-16f, 0f},
                        new float[] {0f, -20f, 0f},
                        new float[] {0f, -3.061617e-16f, 0f})
                .addRotation(
                        "left_legA", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {0.01261f, 0.73428f, -5.01945f, -9.77349f, -12.591f, -13.17011f, -11.74369f, -9.0779f, -5.98506f, -3.1216f, -0.95723f, 0.14977f, 0.01261f},
                        new float[] {-0.15537f, -1.03553f, -1.37097f, -0.73706f, -0.28377f, 0.0076f, 0.18366f, 0.28229f, 0.31303f, 0.27185f, 0.16164f, 0.00554f, -0.15537f},
                        new float[] {0.37739f, 2.43221f, 4.12688f, 3.06505f, 1.99456f, 1.04578f, 0.29495f, -0.22233f, -0.49191f, -0.52193f, -0.34615f, -0.02215f, 0.37739f})
                .addRotation(
                        "left_legB", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {-0.04991f, -3.89887f, 1.58549f, 9.3471f, 14.38332f, 15.91126f, 14.2125f, 10.6049f, 6.45986f, 2.79286f, 0.2352f, -0.77968f, -0.04991f},
                        new float[] {-0.44641f, 0.05143f, -0.52312f, -1.40461f, -1.94585f, -2.09802f, -1.91163f, -1.5363f, -1.11975f, -0.76049f, -0.50824f, -0.39568f, -0.44641f},
                        new float[] {-0.46818f, -0.50791f, -0.31751f, -0.19592f, -0.13298f, -0.1056f, -0.1133f, -0.17207f, -0.27918f, -0.40091f, -0.49238f, -0.51785f, -0.46818f})
                .addRotation(
                        "left_legC", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {0.03644f, 3.12754f, 3.26366f, 0.27597f, -1.92267f, -2.84897f, -2.55126f, -1.58406f, -0.50876f, 0.31412f, 0.72135f, 0.6348f, 0.03644f},
                        new float[] {0.32706f, 1.93264f, 3.25775f, 2.38556f, 1.65395f, 1.04378f, 0.50857f, 0.05551f, -0.25979f, -0.38384f, -0.30117f, -0.04133f, 0.32706f},
                        new float[] {0.3824f, -1.37177f, -2.62572f, -1.78188f, -0.9084f, -0.13148f, 0.45604f, 0.82636f, 0.99463f, 0.99354f, 0.86039f, 0.63979f, 0.3824f})
                .addRotation(
                        "right_legA", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {0.01248f, 0.58623f, -5.32459f, -10.04412f, -12.79335f, -13.26413f, -11.74378f, -9.02105f, -5.90667f, -3.04565f, -0.8991f, 0.18653f, 0.01248f},
                        new float[] {0.15686f, -0.67397f, -1.33137f, -0.98187f, -0.69789f, -0.44208f, -0.18281f, 0.07228f, 0.2842f, 0.40941f, 0.42324f, 0.32878f, 0.15686f},
                        new float[] {-0.38103f, 1.65152f, 3.37654f, 2.40533f, 1.41511f, 0.48964f, -0.29782f, -0.87714f, -1.20205f, -1.26698f, -1.10708f, -0.78581f, -0.38103f})
                .addRotation(
                        "right_legB", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {-0.05013f, -3.48738f, 2.41171f, 10.03913f, 14.87652f, 16.13862f, 14.21237f, 10.46154f, 6.25654f, 2.59142f, 0.07859f, -0.87373f, -0.05013f},
                        new float[] {0.45091f, 0.23444f, 0.7817f, 1.47995f, 1.96925f, 2.10884f, 1.9148f, 1.52149f, 1.07438f, 0.68684f, 0.43114f, 0.34868f, 0.45091f},
                        new float[] {0.47285f, 0.72844f, 0.47753f, 0.18609f, 0.08912f, 0.08546f, 0.11754f, 0.17493f, 0.25618f, 0.34968f, 0.43438f, 0.48307f, 0.47285f})
                .addRotation(
                        "right_legC", new float[] {0f, 0.0417f, 0.0833f, 0.125f, 0.1667f, 0.2083f, 0.25f, 0.2917f, 0.3333f, 0.375f, 0.4167f, 0.4583f, 0.5f},
                        new float[] {0.03679f, 2.89937f, 2.82685f, -0.07506f, -2.16619f, -2.96046f, -2.55097f, -1.51149f, -0.40336f, 0.42112f, 0.80625f, 0.68503f, 0.03679f},
                        new float[] {-0.33023f, 1.59472f, 2.83472f, 1.63841f, 0.6807f, -0.01754f, -0.51134f, -0.84806f, -1.02864f, -1.04007f, -0.89131f, -0.62872f, -0.33023f},
                        new float[] {-0.38633f, -1.64437f, -2.75998f, -2.30573f, -1.7215f, -1.07089f, -0.459f, 0.0133f, 0.28972f, 0.35841f, 0.23967f, -0.02643f, -0.38633f})
                .buildAndRegister("pterocursor_xianluo.attack");
    }

    /**
     * 添加自定义动画（对于临时或特殊的动画）
     * 也可以直接在这个方法中添加
     */
    public static void registerCustomAnimation(String key, KeyframeAnimation animation) {
        AnimationRegistry.getInstance().register(key, animation);
    }
}
