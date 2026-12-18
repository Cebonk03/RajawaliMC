package net.minecraft.world.item.crafting.display;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureFlagSet;

// $VF: synthetic class
final class ShapedCraftingRecipeDisplay$$Lambda implements Predicate {
   private final FeatureFlagSet arg$1;

   private ShapedCraftingRecipeDisplay$$Lambda(FeatureFlagSet var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return ShapedCraftingRecipeDisplay.lambda$isEnabled$1(this.arg$1, (SlotDisplay)var1);
   }
}
