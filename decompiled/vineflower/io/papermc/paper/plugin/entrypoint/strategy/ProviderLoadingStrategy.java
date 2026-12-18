package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;

public interface ProviderLoadingStrategy<P> {
   List<ProviderLoadingStrategy.ProviderPair<P>> loadProviders(List<PluginProvider<P>> var1, MetaDependencyTree var2);

   record ProviderPair<P>(PluginProvider<P> provider, P provided) {
   }
}
