package io.papermc.paper.plugin.entrypoint.strategy.modern;

import com.google.common.collect.Maps;
import com.google.common.graph.GraphBuilder;
import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.plugin.UnknownDependencyException;
import org.slf4j.Logger;

public class ModernPluginLoadingStrategy<T> implements ProviderLoadingStrategy<T> {
   private static final Logger LOGGER = LogUtils.getClassLogger();
   private final ProviderConfiguration<T> configuration;

   public ModernPluginLoadingStrategy(ProviderConfiguration<T> onLoad) {
      this.configuration = onLoad;
   }

   @Override
   public List<ProviderLoadingStrategy.ProviderPair<T>> loadProviders(List<PluginProvider<T>> pluginProviders, MetaDependencyTree dependencyTree) {
      Map<String, ModernPluginLoadingStrategy.PluginProviderEntry<T>> providerMap = new HashMap<>();
      Map<String, PluginProvider<?>> providerMapMirror = Maps.transformValues(providerMap, entry -> entry.provider);
      List<PluginProvider<T>> validatedProviders = new ArrayList<>();

      for (PluginProvider<T> provider : pluginProviders) {
         PluginMeta providerConfig = provider.getMeta();
         ModernPluginLoadingStrategy.PluginProviderEntry<T> entry = new ModernPluginLoadingStrategy.PluginProviderEntry<>(provider);
         ModernPluginLoadingStrategy.PluginProviderEntry<T> replacedProvider = providerMap.put(providerConfig.getName(), entry);
         if (replacedProvider != null) {
            LOGGER.error(
               String.format(
                  "Ambiguous plugin name '%s' for files '%s' and '%s' in '%s'",
                  providerConfig.getName(),
                  provider.getSource(),
                  replacedProvider.provider.getSource(),
                  replacedProvider.provider.getParentSource()
               )
            );
            this.configuration.onGenericError(replacedProvider.provider);
         }

         for (String extra : providerConfig.getProvidedPlugins()) {
            ModernPluginLoadingStrategy.PluginProviderEntry<T> replacedExtraProvider = providerMap.putIfAbsent(extra, entry);
            if (replacedExtraProvider != null) {
               LOGGER.warn(
                  String.format("`%s' is provided by both `%s' and `%s'", extra, providerConfig.getName(), replacedExtraProvider.provider.getMeta().getName())
               );
            }
         }
      }

      for (PluginProvider<?> validated : pluginProviders) {
         dependencyTree.add(validated);
      }

      for (PluginProvider<T> provider : pluginProviders) {
         PluginMeta configuration = provider.getMeta();
         List<String> missingDependencies = provider.validateDependencies(dependencyTree);
         if (missingDependencies.isEmpty()) {
            validatedProviders.add(provider);
         } else {
            LOGGER.error(
               "Could not load '%s' in '%s'".formatted(provider.getSource(), provider.getParentSource()),
               new UnknownDependencyException(missingDependencies, configuration.getName())
            );
            providerMap.remove(configuration.getName());
            dependencyTree.remove(provider);
            this.configuration.onGenericError(provider);
         }
      }

      LoadOrderTree loadOrderTree = new LoadOrderTree(providerMapMirror, GraphBuilder.directed().build());

      for (PluginProvider<?> validated : validatedProviders) {
         loadOrderTree.add(validated);
      }

      List<String> reversedTopographicSort = loadOrderTree.getLoadOrder();
      List<ProviderLoadingStrategy.ProviderPair<T>> loadedPlugins = new ArrayList<>();

      for (String providerIdentifier : reversedTopographicSort) {
         ModernPluginLoadingStrategy.PluginProviderEntry<T> retrievedProviderEntry = providerMap.get(providerIdentifier);
         if (retrievedProviderEntry != null && !retrievedProviderEntry.provided) {
            retrievedProviderEntry.provided = true;
            PluginProvider<T> retrievedProvider = retrievedProviderEntry.provider;

            try {
               this.configuration.applyContext(retrievedProvider, dependencyTree);
               if (this.configuration.preloadProvider(retrievedProvider)) {
                  T instance = retrievedProvider.createInstance();
                  if (this.configuration.load(retrievedProvider, instance)) {
                     loadedPlugins.add(new ProviderLoadingStrategy.ProviderPair<>(retrievedProvider, instance));
                  }
               }
            } catch (Throwable ex) {
               LOGGER.error("Could not load plugin '%s' in folder '%s'".formatted(retrievedProvider.getFileName(), retrievedProvider.getParentSource()), ex);
            }
         }
      }

      return loadedPlugins;
   }

   private static class PluginProviderEntry<T> {
      private final PluginProvider<T> provider;
      private boolean provided;

      private PluginProviderEntry(PluginProvider<T> provider) {
         this.provider = provider;
      }
   }
}
