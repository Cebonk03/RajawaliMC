package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import java.util.function.Predicate;
import org.bukkit.plugin.Plugin;

// $VF: synthetic class
final class LifecycleEventRunner$$Lambda implements Predicate {
   private final Plugin arg$1;

   private LifecycleEventRunner$$Lambda(Plugin var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return LifecycleEventRunner.lambda$removeEventHandlersOwnedBy$3(this.arg$1, (AbstractLifecycleEventType.RegisteredHandler)var1);
   }
}
