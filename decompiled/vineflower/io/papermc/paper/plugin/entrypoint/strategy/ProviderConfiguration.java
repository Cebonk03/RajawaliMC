package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;

public interface ProviderConfiguration<T> {
   void applyContext(PluginProvider<T> var1, DependencyContext var2);

   boolean load(PluginProvider<T> var1, T var2);

   default boolean preloadProvider(PluginProvider<T> provider) {
      return true;
   }

   default void onGenericError(PluginProvider<T> provider) {
   }
}
