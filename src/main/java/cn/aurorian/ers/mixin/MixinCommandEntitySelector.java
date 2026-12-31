package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.UUID;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySelector.class)
public abstract class MixinCommandEntitySelector {
    @WrapOperation(method = "findEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getEntity(Ljava/util/UUID;)Lnet/minecraft/world/entity/Entity;"))
    private Entity ers$resolveParentUuid(ServerLevel level, UUID uuid, Operation<Entity> original) {
        Entity target = original.call(level, uuid);
        if (target instanceof SubHitboxEntity part) {
            Entity parent = part.getParent();
            if (parent != null && parent.isAlive()) return parent;
        }
        return target;
    }
}
