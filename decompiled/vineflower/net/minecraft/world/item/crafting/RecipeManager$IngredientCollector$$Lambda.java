package net.minecraft.world.item.crafting;

import java.util.List;
import java.util.function.Consumer;

// $VF: synthetic class
final class RecipeManager$IngredientCollector$$Lambda implements Consumer {
   private final List arg$1;

   private RecipeManager$IngredientCollector$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((Ingredient)var1);
   }
}
