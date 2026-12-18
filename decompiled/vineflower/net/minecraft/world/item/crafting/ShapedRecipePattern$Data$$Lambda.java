package net.minecraft.world.item.crafting;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

// $VF: synthetic class
final class ShapedRecipePattern$Data$$Lambda implements BiFunction {
   private ShapedRecipePattern$Data$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ShapedRecipePattern.Data((Map<Character, Ingredient>)var1, (List<String>)var2);
   }
}
