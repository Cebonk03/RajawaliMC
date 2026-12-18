package org.bukkit.event;

import java.util.Set;
import java.util.function.Consumer;

// $VF: synthetic class
final class HandlerList$$Lambda implements Consumer {
   private final Set arg$1;

   private HandlerList$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((String)var1);
   }
}
