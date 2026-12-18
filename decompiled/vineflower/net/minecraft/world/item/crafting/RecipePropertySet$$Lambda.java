package net.minecraft.world.item.crafting;

import java.util.function.Function;

// $VF: synthetic class
final class RecipePropertySet$$Lambda implements Function {
   private RecipePropertySet$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Ingredient)var1).items();
   }
}
