package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.server.commands.KillCommand;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(KillCommand.class)
public abstract class MixinKillCommand {
    @ModifyVariable(method = "kill", at = @At("HEAD"), argsOnly = true)
    private static Collection<? extends Entity> ers$resolveKillTargets(Collection<? extends Entity> targets) {
        Set<Entity> resolvedTargets = new LinkedHashSet<>();
        for (Entity target : targets) {
            if (target instanceof SubHitboxEntity part) {
                Entity parent = part.getParent();
                if (parent != null && parent.isAlive()) {
                    resolvedTargets.add(parent);
                    continue;
                }
            }
            resolvedTargets.add(target);
        }
        return resolvedTargets;
    }
}
