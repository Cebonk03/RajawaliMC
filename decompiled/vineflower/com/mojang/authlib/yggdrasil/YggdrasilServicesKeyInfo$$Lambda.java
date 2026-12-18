package com.mojang.authlib.yggdrasil;

import java.util.Collection;
import java.util.List;

// $VF: synthetic class
final class YggdrasilServicesKeyInfo$$Lambda implements ServicesKeySet {
   private final List arg$1;
   private final List arg$2;

   private YggdrasilServicesKeyInfo$$Lambda(List var1, List var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Collection keys(ServicesKeyType var1) {
      return YggdrasilServicesKeyInfo.lambda$fetch$2(this.arg$1, this.arg$2, var1);
   }
}
