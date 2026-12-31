package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.effect.AphrodisiacEffect;
import cn.aurorian.oasis.effect.BreathHoldEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT, Oasis.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> APHRODISIAC =
            MOB_EFFECTS.register("aphrodisiac", () -> new AphrodisiacEffect(MobEffectCategory.NEUTRAL, 0xDC143C)
                    .addAttributeModifier(
                            Attributes.MOVEMENT_SPEED,
                            ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "aphrodisiac_movement_speed"),
                            0.20000000298023224,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(
                            Attributes.ATTACK_SPEED,
                            ResourceLocation.fromNamespaceAndPath(Oasis.MODID, "aphrodisiac_attack_speed"),
                            0.10000000149011612,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static final DeferredHolder<MobEffect, MobEffect> BREATH_HOLD =
            MOB_EFFECTS.register("breath_hold", () -> new BreathHoldEffect(MobEffectCategory.BENEFICIAL, 0x1E90FF));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
