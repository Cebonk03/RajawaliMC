package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.function.Predicate;

// $VF: synthetic class
final class ServerPluginProviderStorage$$Lambda implements Predicate {
   private ServerPluginProviderStorage$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ServerPluginProviderStorage.lambda$filterLoadingProviders$0((PluginProvider)var1);
   }
}
