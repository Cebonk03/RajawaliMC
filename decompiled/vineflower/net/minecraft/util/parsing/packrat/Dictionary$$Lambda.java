package net.minecraft.util.parsing.packrat;

import java.util.Map.Entry;
import java.util.function.Function;

// $VF: synthetic class
final class Dictionary$$Lambda implements Function {
   private Dictionary$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Entry)var1).getKey();
   }
}
