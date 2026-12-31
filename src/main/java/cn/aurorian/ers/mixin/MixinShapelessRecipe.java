package cn.aurorian.ers.mixin;

import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.init.ErsTagKeys;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShapelessRecipe.class)
public abstract class MixinShapelessRecipe {
    @Shadow
    @Final
    NonNullList<Ingredient> ingredients;

    @Shadow
    @Final
    ItemStack result;

    @Inject(
            method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void ers$excludeKnownFishFromGenericRecipes(
            CraftingInput input, net.minecraft.world.level.Level level, CallbackInfoReturnable<Boolean> cir) {
        if (result.is(ErsItems.FISH_FILLET.get())
                && ingredients.stream().noneMatch(MixinShapelessRecipe::isKnownFishOnly)) {
            for (ItemStack itemStack : input.items()) {
                if (itemStack.is(ErsTagKeys.KNOWN_FISH)) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
    }

    private static boolean isKnownFishOnly(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0) {
            return false;
        }
        for (ItemStack item : items) {
            if (!item.is(ErsTagKeys.KNOWN_FISH)) {
                return false;
            }
        }
        return true;
    }
}
