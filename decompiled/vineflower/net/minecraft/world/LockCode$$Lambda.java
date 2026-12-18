package net.minecraft.world;

import java.util.function.Function;

// $VF: synthetic class
final class LockCode$$Lambda implements Function {
   private LockCode$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((LockCode)var1).predicate();
   }
}
