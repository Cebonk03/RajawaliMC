package net.minecraft.core;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureFlagSet;

// $VF: synthetic class
final class HolderLookup$RegistryLookup$$Lambda implements Predicate {
   private final FeatureFlagSet arg$1;

   private HolderLookup$RegistryLookup$$Lambda(FeatureFlagSet var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return HolderLookup.RegistryLookup.lambda$filterFeatures$0(this.arg$1, var1);
   }
}
