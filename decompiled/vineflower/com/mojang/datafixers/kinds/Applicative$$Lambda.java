package com.mojang.datafixers.kinds;

import com.mojang.datafixers.util.Function3;
import java.util.function.Function;

// $VF: synthetic class
final class Applicative$$Lambda implements Function {
   private Applicative$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Function3)var1).curry();
   }
}
