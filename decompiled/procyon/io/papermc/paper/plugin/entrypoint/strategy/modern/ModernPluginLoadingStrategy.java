// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy.modern;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Iterator;
import java.util.Map;
import com.google.common.graph.GraphBuilder;
import java.util.Collection;
import org.bukkit.plugin.UnknownDependencyException;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import java.util.ArrayList;
import com.google.common.collect.Maps;
import java.util.HashMap;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import org.slf4j.Logger;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;

public class ModernPluginLoadingStrategy<T> implements ProviderLoadingStrategy<T>
{
    private static final Logger LOGGER;
    private final ProviderConfiguration<T> configuration;
    
    public ModernPluginLoadingStrategy(final ProviderConfiguration<T> onLoad) {
        this.configuration = onLoad;
    }
    
    @Override
    public List<ProviderPair<T>> loadProviders(final List<PluginProvider<T>> pluginProviders, final MetaDependencyTree dependencyTree) {
        final Map<String, PluginProviderEntry<T>> providerMap = new HashMap<String, PluginProviderEntry<T>>();
        PluginProviderEntry<T> entry = null;
        final Map<String, PluginProvider<?>> providerMapMirror = (Map<String, PluginProvider<?>>)Maps.transformValues(providerMap, entry -> entry.provider);
        final List<PluginProvider<T>> validatedProviders = new ArrayList<PluginProvider<T>>();
        for (final PluginProvider<T> provider : pluginProviders) {
            final PluginMeta providerConfig = provider.getMeta();
            entry = new PluginProviderEntry<T>(provider);
            final PluginProviderEntry<T> replacedProvider = providerMap.put(providerConfig.getName(), entry);
            if (replacedProvider != null) {
                ModernPluginLoadingStrategy.LOGGER.error(String.format("Ambiguous plugin name '%s' for files '%s' and '%s' in '%s'", providerConfig.getName(), provider.getSource(), replacedProvider.provider.getSource(), replacedProvider.provider.getParentSource()));
                this.configuration.onGenericError(replacedProvider.provider);
            }
            for (final String extra : providerConfig.getProvidedPlugins()) {
                final PluginProviderEntry<T> replacedExtraProvider = providerMap.putIfAbsent(extra, entry);
                if (replacedExtraProvider != null) {
                    ModernPluginLoadingStrategy.LOGGER.warn(String.format("`%s' is provided by both `%s' and `%s'", extra, providerConfig.getName(), replacedExtraProvider.provider.getMeta().getName()));
                }
            }
        }
        for (final PluginProvider<?> validated : pluginProviders) {
            dependencyTree.add(validated);
        }
        for (final PluginProvider<T> provider : pluginProviders) {
            final PluginMeta configuration = provider.getMeta();
            final List<String> missingDependencies = provider.validateDependencies(dependencyTree);
            if (missingDependencies.isEmpty()) {
                validatedProviders.add(provider);
            }
            else {
                ModernPluginLoadingStrategy.LOGGER.error("Could not load '%s' in '%s'".formatted(provider.getSource(), provider.getParentSource()), new UnknownDependencyException(missingDependencies, configuration.getName()));
                providerMap.remove(configuration.getName());
                dependencyTree.remove(provider);
                this.configuration.onGenericError(provider);
            }
        }
        final LoadOrderTree loadOrderTree = new LoadOrderTree(providerMapMirror, GraphBuilder.directed().build());
        for (final PluginProvider<?> validated2 : validatedProviders) {
            loadOrderTree.add(validated2);
        }
        final List<String> reversedTopographicSort = loadOrderTree.getLoadOrder();
        final List<ProviderPair<T>> loadedPlugins = new ArrayList<ProviderPair<T>>();
        for (final String providerIdentifier : reversedTopographicSort) {
            final PluginProviderEntry<T> retrievedProviderEntry = providerMap.get(providerIdentifier);
            if (retrievedProviderEntry != null) {
                if (retrievedProviderEntry.provided) {
                    continue;
                }
                retrievedProviderEntry.provided = true;
                final PluginProvider<T> retrievedProvider = retrievedProviderEntry.provider;
                try {
                    this.configuration.applyContext(retrievedProvider, dependencyTree);
                    if (!this.configuration.preloadProvider(retrievedProvider)) {
                        continue;
                    }
                    final T instance = retrievedProvider.createInstance();
                    if (!this.configuration.load(retrievedProvider, instance)) {
                        continue;
                    }
                    loadedPlugins.add(new ProviderPair<T>(retrievedProvider, instance));
                }
                catch (final Throwable ex) {
                    ModernPluginLoadingStrategy.LOGGER.error("Could not load plugin '%s' in folder '%s'".formatted(retrievedProvider.getFileName(), retrievedProvider.getParentSource()), ex);
                }
            }
        }
        return loadedPlugins;
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    private static class PluginProviderEntry<T>
    {
        private final PluginProvider<T> provider;
        private boolean provided;
        
        private PluginProviderEntry(final PluginProvider<T> provider) {
            this.provider = provider;
        }
    }
}
