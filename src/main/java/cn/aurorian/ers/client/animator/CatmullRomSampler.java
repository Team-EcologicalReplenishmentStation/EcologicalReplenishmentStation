package cn.aurorian.ers.client.animator;

public class CatmullRomSampler {
    /**
     * Catmull-Rom曲线采样函数
     * @param times 时间数组（递增）
     * @param values 对应的值数组
     * @param t 采样时间（在times范围内会自动clamp）
     * @return 采样值
     */
    public static float sample(float[] times, float[] values, float t) {
        if (times.length != values.length) {
            throw new IllegalArgumentException("The lengths of the times and values arrays must be the same");
        }
        if (times.length < 2) {
            return times.length == 1 ? values[0] : 0f;
        }

        int n = times.length;
        t = Math.max(times[0], Math.min(t, times[n - 1]));

        int i = 0;
        while (i < n - 2 && t > times[i + 1]) {
            i++;
        }

        float p0 = values[Math.max(i - 1, 0)];
        float p1 = values[i];
        float p2 = values[Math.min(i + 1, n - 1)];
        float p3 = values[Math.min(i + 2, n - 1)];

        float segLen = times[Math.min(i + 1, n - 1)] - times[i];
        float localT = segLen == 0 ? 0 : (t - times[i]) / segLen;

        float t2 = localT * localT;
        float t3 = t2 * localT;

        return 0.5f
                * ((2 * p1)
                        + (-p0 + p2) * localT
                        + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                        + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
    }
}
