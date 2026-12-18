package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;

public interface CraftRecipe extends Recipe {
   void addToCraftingManager();

   default Optional<Ingredient> toNMSOptional(RecipeChoice bukkit, boolean requireNotEmpty) {
      return bukkit != null && bukkit != RecipeChoice.empty() ? Optional.of(this.toNMS(bukkit, requireNotEmpty)) : Optional.empty();
   }

   default Ingredient toNMS(RecipeChoice bukkit, boolean requireNotEmpty) {
      return toIngredient(bukkit, requireNotEmpty);
   }

   static Ingredient toIngredient(RecipeChoice bukkit, boolean requireNotEmpty) {
      Ingredient stack;
      if (bukkit == null) {
         stack = Ingredient.of();
      } else if (bukkit instanceof RecipeChoice.MaterialChoice) {
         stack = Ingredient.of(((RecipeChoice.MaterialChoice)bukkit).getChoices().stream().map(mat -> CraftItemType.bukkitToMinecraft(mat)));
      } else {
         if (!(bukkit instanceof RecipeChoice.ExactChoice)) {
            if (bukkit == RecipeChoice.empty()) {
               throw new IllegalArgumentException("This ingredient cannot be empty");
            }

            throw new IllegalArgumentException("Unknown recipe stack instance " + bukkit);
         }

         stack = Ingredient.ofStacks(((RecipeChoice.ExactChoice)bukkit).getChoices().stream().map(mat -> CraftItemStack.asNMSCopy(mat)).toList());
      }

      if (requireNotEmpty) {
         Preconditions.checkArgument(!stack.isEmpty(), "Recipe requires at least one non-air choice");
      }

      return stack;
   }

   static RecipeChoice toBukkit(Optional<Ingredient> list) {
      return list.<RecipeChoice>map(CraftRecipe::toBukkit).orElse(RecipeChoice.empty());
   }

   static RecipeChoice toBukkit(Ingredient list) {
      if (list.isEmpty()) {
         return RecipeChoice.empty();
      }

      if (!list.isExact()) {
         List<Material> choices = list.items().map(ix -> CraftItemType.minecraftToBukkit((Item)ix.value())).toList();
         return new RecipeChoice.MaterialChoice(choices);
      }

      List<ItemStack> choices = new ArrayList<>(list.itemStacks().size());

      for (net.minecraft.world.item.ItemStack i : list.itemStacks()) {
         choices.add(CraftItemStack.asBukkitCopy(i));
      }

      return new RecipeChoice.ExactChoice(choices);
   }

   static CraftingBookCategory getCategory(org.bukkit.inventory.recipe.CraftingBookCategory bukkit) {
      return CraftingBookCategory.valueOf(bukkit.name());
   }

   static org.bukkit.inventory.recipe.CraftingBookCategory getCategory(CraftingBookCategory nms) {
      return org.bukkit.inventory.recipe.CraftingBookCategory.valueOf(nms.name());
   }

   static CookingBookCategory getCategory(org.bukkit.inventory.recipe.CookingBookCategory bukkit) {
      return CookingBookCategory.valueOf(bukkit.name());
   }

   static org.bukkit.inventory.recipe.CookingBookCategory getCategory(CookingBookCategory nms) {
      return org.bukkit.inventory.recipe.CookingBookCategory.valueOf(nms.name());
   }

   static ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> toMinecraft(NamespacedKey key) {
      return ResourceKey.create(Registries.RECIPE, CraftNamespacedKey.toMinecraft(key));
   }
}
