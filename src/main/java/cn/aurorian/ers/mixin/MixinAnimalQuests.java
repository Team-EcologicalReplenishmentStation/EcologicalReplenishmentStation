package cn.aurorian.ers.mixin;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.quest.CreatureQuests;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public abstract class MixinAnimalQuests {
    @Inject(method = "usePlayerItem", at = @At("TAIL"))
    private void ers$fed(Player player, InteractionHand hand, ItemStack stack, CallbackInfo ci) {
        if ((Object) this instanceof Feedable animal) animal.recordFeeding(player);
    }

    // Read both causes before vanilla clears them, including offspring delivered as items.
    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("HEAD"))
    private void ers$bred(ServerLevel level, Animal mate, AgeableMob baby, CallbackInfo ci) {
        if (baby == null) return;
        Animal parent = (Animal) (Object) this;
        var first = parent.getLoveCause();
        var second = mate.getLoveCause();
        CreatureQuests.bred(first, baby.getType());
        if (second != first) CreatureQuests.bred(second, baby.getType());
    }
}
