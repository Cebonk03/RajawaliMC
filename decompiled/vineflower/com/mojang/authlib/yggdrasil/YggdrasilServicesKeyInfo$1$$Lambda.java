package com.mojang.authlib.yggdrasil;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

// $VF: synthetic class
final class YggdrasilServicesKeyInfo$1$$Lambda implements Consumer {
   private final AtomicReference arg$1;

   private YggdrasilServicesKeyInfo$1$$Lambda(AtomicReference var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.set((ServicesKeySet)var1);
   }
}
