package cn.aurorian.oasis.init;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@EventBusSubscriber(modid = cn.aurorian.ers.EcologicalReplenishmentStation.MODID)
public class OasisPotionRecipe {
    @SubscribeEvent
    public static void registerRecipes(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addRecipe(
                Ingredient.of(PotionContents.createItemStack(Items.POTION, Potions.AWKWARD)),
                Ingredient.of(OasisItems.EMBRYO.get()),
                PotionContents.createItemStack(Items.POTION, OasisPotion.EMBRYO_HEALING));
    }
}
