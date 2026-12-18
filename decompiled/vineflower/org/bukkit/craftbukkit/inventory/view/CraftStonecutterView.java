package org.bukkit.craftbukkit.inventory.view;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.StonecutterInventory;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.inventory.view.StonecutterView;
import org.jetbrains.annotations.NotNull;

public class CraftStonecutterView extends CraftInventoryView<StonecutterMenu, StonecutterInventory> implements StonecutterView {
   public CraftStonecutterView(HumanEntity player, StonecutterInventory viewing, StonecutterMenu container) {
      super(player, viewing, container);
   }

   @Override
   public int getSelectedRecipeIndex() {
      return ((StonecutterMenu)super.container).getSelectedRecipeIndex();
   }

   @NotNull
   @Override
   public List<StonecuttingRecipe> getRecipes() {
      List<StonecuttingRecipe> recipes = new ArrayList<>();

      for (SelectableRecipe.SingleInputEntry<StonecutterRecipe> recipe : ((StonecutterMenu)super.container).getVisibleRecipes().entries()) {
         recipe.recipe().recipe().map(RecipeHolder::toBukkitRecipe).ifPresent(bukkit -> recipes.add(bukkit));
      }

      return recipes;
   }

   @Override
   public int getRecipeAmount() {
      return ((StonecutterMenu)super.container).getNumberOfVisibleRecipes();
   }
}
