package org.bukkit.craftbukkit.inventory;

import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.bukkit.inventory.Recipe;

public class RecipeIterator implements Iterator<Recipe> {
   private final Iterator<Entry<RecipeType<?>, RecipeHolder<?>>> recipes = MinecraftServer.getServer().getRecipeManager().recipes.byType.entries().iterator();
   private RecipeHolder<?> currentRecipe;

   @Override
   public boolean hasNext() {
      return this.recipes.hasNext();
   }

   public Recipe next() {
      this.currentRecipe = this.recipes.next().getValue();
      return this.currentRecipe.toBukkitRecipe();
   }

   @Override
   public void remove() {
      MinecraftServer.getServer().getRecipeManager().recipes.byKey.remove(this.currentRecipe.id());
      this.recipes.remove();
      MinecraftServer.getServer().getRecipeManager().finalizeRecipeLoading();
      MinecraftServer.getServer().getPlayerList().reloadRecipes();
   }
}
