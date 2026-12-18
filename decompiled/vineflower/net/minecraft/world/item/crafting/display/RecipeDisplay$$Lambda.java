package net.minecraft.world.item.crafting.display;

import java.util.function.Function;

// $VF: synthetic class
final class RecipeDisplay$$Lambda implements Function {
   private RecipeDisplay$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((RecipeDisplay.Type)var1).streamCodec();
   }
}
