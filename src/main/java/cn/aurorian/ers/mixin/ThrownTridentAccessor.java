package cn.aurorian.ers.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ThrownTrident.class)
public interface ThrownTridentAccessor {
    @Accessor("dealtDamage")
    void ers$setDealtDamage(boolean dealtDamage);

    @Accessor("ID_LOYALTY")
    static EntityDataAccessor<Byte> ers$getLoyaltyAccessor() {
        throw new AssertionError();
    }

    @Accessor("ID_FOIL")
    static EntityDataAccessor<Boolean> ers$getFoilAccessor() {
        throw new AssertionError();
    }
}
