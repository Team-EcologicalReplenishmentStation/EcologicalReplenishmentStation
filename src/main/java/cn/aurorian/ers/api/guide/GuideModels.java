package cn.aurorian.ers.api.guide;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.util.ErsUtils;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;

/** Ordered preview forms. The default form is also used for the index portrait. */
public record GuideModels<T extends LivingEntity>(int defaultIndex, List<Form<T>> forms) {
    public GuideModels {
        forms = List.copyOf(forms);
        Objects.checkIndex(defaultIndex, forms.size());
    }

    /** Setup runs once on a detached preview. Optionally use the default model's dimensions for framing. */
    public record Form<T extends LivingEntity>(Component label, Consumer<T> setup, boolean useDefaultScale) {
        public Form {
            Objects.requireNonNull(label);
            Objects.requireNonNull(setup);
        }

        public Form(Component label, Consumer<T> setup) {
            this(label, setup, false);
        }
    }

    public static <T extends LivingEntity> GuideModels<T> single() {
        return new GuideModels<>(0, List.of(adult()));
    }

    public static <T extends LivingEntity> GuideModels<T> growth() {
        return new GuideModels<>(1, List.of(baby(), adult()));
    }

    public static <T extends ErsTamableVehicle<?>> GuideModels<T> growthWithElite() {
        return new GuideModels<>(1, List.of(baby(), adult(),
                new Form<>(label("elite"), mob -> setAge(mob, false, true), true)));
    }

    public static <T extends LivingEntity> GuideModels<T> sexes(BiConsumer<T, Boolean> setMale) {
        return new GuideModels<>(0, List.of(new Form<>(label("female"), mob -> setMale.accept(mob, false)),
                new Form<>(label("male"), mob -> setMale.accept(mob, true))));
    }

    /** Juveniles share one appearance. Both adults use the same framing to preserve size differences. */
    public static <T extends LivingEntity> GuideModels<T> growthWithSexes(BiConsumer<T, Boolean> setMale) {
        return new GuideModels<>(1, List.of(baby(), sexedAdult(setMale, false), sexedAdult(setMale, true)));
    }

    private static <T extends LivingEntity> Form<T> sexedAdult(BiConsumer<T, Boolean> setMale, boolean male) {
        var name = Component.empty().append(label("adult")).append(" ").append(label(male ? "male" : "female"));
        return new Form<>(name, mob -> {
            setAge(mob, false, false);
            setMale.accept(mob, male);
        }, male);
    }

    private static Component label(String key) {
        return Component.translatable("gui.ers.riding_guide.form." + key);
    }

    private static <T extends LivingEntity> Form<T> baby() {
        return new Form<>(label("baby"), mob -> setAge(mob, true, false));
    }

    private static <T extends LivingEntity> Form<T> adult() {
        return new Form<>(label("adult"), mob -> setAge(mob, false, false));
    }

    private static void setAge(LivingEntity mob, boolean baby, boolean elite) {
        if (mob instanceof ErsTamableVehicle<?> mount && mount.doAgeTick()) {
            mount.setAgeInDays(baby ? 1 : elite ? 38 : 30);
            mount.setMature(!baby);
            mount.setElite(elite);
            mount.setRenderSize(baby ? ErsUtils.calculateBabyRenderSize(1) : 1.0F);
        } else if (mob instanceof AgeableMob ageable) {
            ageable.setBaby(baby);
        }
    }
}
