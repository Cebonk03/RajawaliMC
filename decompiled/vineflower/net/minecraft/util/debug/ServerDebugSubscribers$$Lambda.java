package net.minecraft.util.debug;

import java.util.List;
import java.util.function.Predicate;

// $VF: synthetic class
final class ServerDebugSubscribers$$Lambda implements Predicate {
   private ServerDebugSubscribers$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ((List)var1).isEmpty();
   }
}
