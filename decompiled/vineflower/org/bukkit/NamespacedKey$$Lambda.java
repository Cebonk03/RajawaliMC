package org.bukkit;

import java.util.function.IntConsumer;

// $VF: synthetic class
final class NamespacedKey$$Lambda implements IntConsumer {
   private final String arg$1;
   private final String arg$2;
   private final String arg$3;

   private NamespacedKey$$Lambda(String var1, String var2, String var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(int var1) {
      NamespacedKey.lambda$checkError$0(this.arg$1, this.arg$2, this.arg$3, var1);
   }
}
