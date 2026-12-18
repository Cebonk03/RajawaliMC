package net.minecraft.world.item.crafting;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class RecipeHolder$$Lambda implements BiFunction {
   private RecipeHolder$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RecipeHolder((ResourceKey<Recipe<?>>)var1, (Recipe)var2);
   }
}
