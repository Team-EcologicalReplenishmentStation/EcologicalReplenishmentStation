package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.effect.ComfortEffect;
import cn.aurorian.ers.effect.ErsBleedingEffect;
import cn.aurorian.ers.effect.FractureEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ErsMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT, EcologicalReplenishmentStation.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> BLEEDING =
            MOB_EFFECTS.register("bleeding", () -> new ErsBleedingEffect(MobEffectCategory.HARMFUL, 0xDC143C));
    public static final DeferredHolder<MobEffect, MobEffect> COMFORT =
            MOB_EFFECTS.register("comfort", () -> new ComfortEffect(MobEffectCategory.BENEFICIAL, 0xF4D35E));
    public static final DeferredHolder<MobEffect, MobEffect> FRACTURE =
            MOB_EFFECTS.register("fracture", () -> new FractureEffect(MobEffectCategory.HARMFUL, 0x808080)
                    .addAttributeModifier(
                            Attributes.ATTACK_DAMAGE,
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                    EcologicalReplenishmentStation.MODID, "fracture_attack_damage"),
                            -0.3333333,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
