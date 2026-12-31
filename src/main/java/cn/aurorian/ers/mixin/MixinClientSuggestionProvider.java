package cn.aurorian.ers.mixin;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientSuggestionProvider.class)
public abstract class MixinClientSuggestionProvider {
    @WrapOperation(method = "getSelectedEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getStringUUID()Ljava/lang/String;"))
    private String ers$suggestParentUuid(Entity target, Operation<String> original) {
        if (target instanceof SubHitboxEntity part) {
            Entity parent = part.getParent();
            if (parent != null && parent.isAlive()) return original.call(parent);
        }
        return original.call(target);
    }
}
