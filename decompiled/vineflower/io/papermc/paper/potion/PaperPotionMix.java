package io.papermc.paper.potion;

import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.inventory.RecipeChoice;

public record PaperPotionMix(ItemStack result, Predicate<ItemStack> input, Predicate<ItemStack> ingredient) {
   public PaperPotionMix(PotionMix potionMix) {
      this(CraftItemStack.asNMSCopy(potionMix.getResult()), convert(potionMix.getInput()), convert(potionMix.getIngredient()));
   }

   static Predicate<ItemStack> convert(RecipeChoice choice) {
      return choice instanceof PredicateRecipeChoice predicateRecipeChoice
         ? stack -> predicateRecipeChoice.test(CraftItemStack.asBukkitCopy(stack))
         : CraftRecipe.toIngredient(choice, true);
   }
}
