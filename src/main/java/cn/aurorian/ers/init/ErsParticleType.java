package cn.aurorian.ers.init;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.particle.BloodParticle;
import cn.aurorian.ers.particle.FallingBloodParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(
        modid = EcologicalReplenishmentStation.MODID,
        value = Dist.CLIENT)
public class ErsParticleType {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.PARTICLE_TYPE, EcologicalReplenishmentStation.MODID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD =
            PARTICLE_TYPES.register("blood", () -> new SimpleParticleType(Boolean.FALSE));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DRIPPING_BLOOD =
            PARTICLE_TYPES.register("dripping_blood", () -> new SimpleParticleType(Boolean.FALSE));

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(BLOOD.get(), BloodParticle.Provider::new);
        event.registerSpriteSet(DRIPPING_BLOOD.get(), FallingBloodParticle.Provider::new);
    }
}
