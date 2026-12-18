package io.papermc.paper.plugin;

import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.Set;
import java.util.function.Consumer;

// $VF: synthetic class
final class PluginInitializerManager$$Lambda implements Consumer {
   private final Set arg$1;
   private final Set arg$2;

   private PluginInitializerManager$$Lambda(Set var1, Set var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      PluginInitializerManager.lambda$load$1(this.arg$1, this.arg$2, (PluginProvider)var1);
   }
}
