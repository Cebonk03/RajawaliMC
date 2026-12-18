package net.minecraft.world.item.crafting.display;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureFlagSet;

// $VF: synthetic class
final class SlotDisplay$Composite$$Lambda implements Predicate {
   private final FeatureFlagSet arg$1;

   private SlotDisplay$Composite$$Lambda(FeatureFlagSet var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return SlotDisplay.Composite.lambda$isEnabled$2(this.arg$1, (SlotDisplay)var1);
   }
}
