package net.minecraft.world.item.crafting;

import java.util.function.Function;

// $VF: synthetic class
final class CustomRecipe$Serializer$$Lambda implements Function {
   private final CustomRecipe.Serializer.Factory arg$1;

   private CustomRecipe$Serializer$$Lambda(CustomRecipe.Serializer.Factory var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.create((CraftingBookCategory)var1);
   }
}
