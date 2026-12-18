package com.mojang.authlib.yggdrasil;

import java.util.Collection;
import java.util.function.Supplier;

// $VF: synthetic class
final class ServicesKeySet$$Lambda implements ServicesKeySet {
   private final Supplier arg$1;

   private ServicesKeySet$$Lambda(Supplier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Collection keys(ServicesKeyType var1) {
      return ServicesKeySet.lambda$lazy$1(this.arg$1, var1);
   }
}
