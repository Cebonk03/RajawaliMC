package org.bukkit.craftbukkit;

import java.util.Set;
import java.util.function.Predicate;

// $VF: synthetic class
final class CraftServer$$Lambda implements Predicate {
   private final Set arg$1;

   private CraftServer$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.contains((String)var1);
   }
}
