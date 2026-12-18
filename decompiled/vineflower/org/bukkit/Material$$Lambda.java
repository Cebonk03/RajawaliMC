package org.bukkit;

import com.google.common.base.Supplier;

// $VF: synthetic class
final class Material$$Lambda implements Supplier {
   private final Material arg$1;

   private Material$$Lambda(Material var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$new$1();
   }
}
