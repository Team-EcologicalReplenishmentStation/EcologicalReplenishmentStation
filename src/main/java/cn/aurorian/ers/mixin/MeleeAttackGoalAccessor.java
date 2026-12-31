package cn.aurorian.ers.mixin;

import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MeleeAttackGoal.class)
public interface MeleeAttackGoalAccessor {
    @Accessor("ticksUntilNextAttack")
    void ers$setTicksUntilNextAttack(int ticks);

    @Accessor("ticksUntilNextPathRecalculation")
    void ers$setTicksUntilNextPathRecalculation(int ticks);
}
