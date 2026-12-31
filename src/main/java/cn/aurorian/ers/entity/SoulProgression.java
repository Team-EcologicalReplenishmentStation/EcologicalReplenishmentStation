package cn.aurorian.ers.entity;

/** Upgrade rules shared by stored souls and summoned entities. */
public final class SoulProgression {
    private SoulProgression() {}

    public record Upgrade(int soulLevel, int tamingLevel) {}

    public static Upgrade upgrade(int soulLevel, int tamingLevel) {
        if (tamingLevel <= 0 || soulLevel < 1 || soulLevel == Integer.MAX_VALUE) {
            return new Upgrade(soulLevel, tamingLevel);
        }
        return new Upgrade(soulLevel + 1, tamingLevel - 1);
    }

    public static int maxHealthBonus(int level) {
        return Math.max(0, level) / 5;
    }

    public static double attackDamageBonus(int level) {
        return maxHealthBonus(level) / 10.0;
    }
}
