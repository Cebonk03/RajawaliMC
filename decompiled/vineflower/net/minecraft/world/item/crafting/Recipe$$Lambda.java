package net.minecraft.world.item.crafting;

import java.util.function.Function;

// $VF: synthetic class
final class Recipe$$Lambda implements Function {
   private Recipe$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((RecipeSerializer)var1).streamCodec();
   }
}
