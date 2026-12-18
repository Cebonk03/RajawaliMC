package net.minecraft.util;

import java.security.PrivateKey;
import java.util.function.Function;

// $VF: synthetic class
final class Crypt$$Lambda implements Function {
   private Crypt$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return Crypt.pemRsaPrivateKeyToString((PrivateKey)var1);
   }
}
