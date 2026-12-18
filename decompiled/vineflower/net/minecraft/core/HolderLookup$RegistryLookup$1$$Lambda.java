package net.minecraft.core;

import java.util.function.Predicate;

// $VF: synthetic class
final class HolderLookup$RegistryLookup$1$$Lambda implements Predicate {
   private final Predicate arg$1;

   private HolderLookup$RegistryLookup$1$$Lambda(Predicate var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return <unrepresentable>.lambda$listElements$1(this.arg$1, (Holder.Reference)var1);
   }
}
