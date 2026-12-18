package me.lucko.spark.paper.common.ws;

import java.util.function.Supplier;

// $VF: synthetic class
final class TrustedKeyStore$$Lambda implements Supplier {
   private final CryptoAlgorithm arg$1;

   private TrustedKeyStore$$Lambda(CryptoAlgorithm var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.generateKeyPair();
   }
}
