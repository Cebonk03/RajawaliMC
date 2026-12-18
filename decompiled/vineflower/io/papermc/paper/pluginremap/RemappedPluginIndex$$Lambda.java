package io.papermc.paper.pluginremap;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

// $VF: synthetic class
final class RemappedPluginIndex$$Lambda implements Predicate {
   private final List arg$1;
   private final Function arg$2;

   private RemappedPluginIndex$$Lambda(List var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean test(Object var1) {
      return RemappedPluginIndex.lambda$getAllIfPresent$3(this.arg$1, this.arg$2, (String)var1);
   }
}
