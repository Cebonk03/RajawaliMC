package io.papermc.paper.plugin.lifecycle.event.types;

import java.util.Comparator;
import java.util.OptionalInt;

// $VF: synthetic class
final class PrioritizableLifecycleEventType$$Lambda implements Comparator {
   private PrioritizableLifecycleEventType$$Lambda() {
   }

   @Override
   public int compare(Object var1, Object var2) {
      return PrioritizableLifecycleEventType.lambda$static$1((OptionalInt)var1, (OptionalInt)var2);
   }
}
