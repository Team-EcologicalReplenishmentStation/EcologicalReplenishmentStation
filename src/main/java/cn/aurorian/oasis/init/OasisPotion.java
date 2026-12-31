package cn.aurorian.oasis.init;

import cn.aurorian.oasis.Oasis;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OasisPotion {
    public static final DeferredRegister<Potion> POTION = DeferredRegister.create(net.minecraft.core.registries.Registries.POTION, Oasis.MODID);

    public static final DeferredHolder<Potion, Potion> EMBRYO_HEALING =
            POTION.register("embryo_healing", () -> new Potion(new MobEffectInstance(MobEffects.REGENERATION, 72000)));

    public static void register(IEventBus eventBus) {
        POTION.register(eventBus);
    }
}
