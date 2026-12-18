// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Iterator;
import java.util.Set;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import org.bukkit.plugin.UnknownDependencyException;
import java.util.logging.Level;
import java.util.Map;
import java.util.LinkedList;
import java.util.Collection;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;
import java.util.logging.Logger;

public class LegacyPluginLoadingStrategy<T> implements ProviderLoadingStrategy<T>
{
    private static final Logger LOGGER;
    private final ProviderConfiguration<T> configuration;
    
    public LegacyPluginLoadingStrategy(final ProviderConfiguration<T> onLoad) {
        this.configuration = onLoad;
    }
    
    @Override
    public List<ProviderPair<T>> loadProviders(final List<PluginProvider<T>> providers, final MetaDependencyTree dependencyTree) {
        final List<ProviderPair<T>> javapluginsLoaded = new ArrayList<ProviderPair<T>>();
        final MutableGraph<String> dependencyGraph = dependencyTree.getGraph();
        final Map<String, PluginProvider<T>> providersToLoad = new HashMap<String, PluginProvider<T>>();
        final Set<String> loadedPlugins = new HashSet<String>();
        final Map<String, String> pluginsProvided = new HashMap<String, String>();
        final Map<String, Collection<String>> dependencies = new HashMap<String, Collection<String>>();
        final Map<String, Collection<String>> softDependencies = new HashMap<String, Collection<String>>();
        for (final PluginProvider<T> provider : providers) {
            final PluginMeta configuration = provider.getMeta();
            final PluginProvider<T> replacedProvider = providersToLoad.put(configuration.getName(), provider);
            dependencyTree.addDirectDependency(configuration.getName());
            if (replacedProvider != null) {
                LegacyPluginLoadingStrategy.LOGGER.severe(String.format("Ambiguous plugin name `%s' for files `%s' and `%s' in `%s'", configuration.getName(), provider.getSource(), replacedProvider.getSource(), replacedProvider.getParentSource()));
            }
            final String removedProvided = pluginsProvided.remove(configuration.getName());
            if (removedProvided != null) {
                LegacyPluginLoadingStrategy.LOGGER.warning(String.format("Ambiguous plugin name `%s'. It is also provided by `%s'", configuration.getName(), removedProvided));
            }
            for (final String provided : configuration.getProvidedPlugins()) {
                final PluginProvider<T> pluginProvider = providersToLoad.get(provided);
                if (pluginProvider != null) {
                    LegacyPluginLoadingStrategy.LOGGER.warning(String.format("`%s provides `%s' while this is also the name of `%s' in `%s'", provider.getSource(), provided, pluginProvider.getSource(), provider.getParentSource()));
                }
                else {
                    final String replacedPlugin = pluginsProvided.put(provided, configuration.getName());
                    dependencyTree.addDirectDependency(provided);
                    if (replacedPlugin == null) {
                        continue;
                    }
                    LegacyPluginLoadingStrategy.LOGGER.warning(String.format("`%s' is provided by both `%s' and `%s'", provided, configuration.getName(), replacedPlugin));
                }
            }
            final Collection<String> softDependencySet = provider.getMeta().getPluginSoftDependencies();
            if (softDependencySet != null && !softDependencySet.isEmpty()) {
                if (softDependencies.containsKey(configuration.getName())) {
                    softDependencies.get(configuration.getName()).addAll(softDependencySet);
                }
                else {
                    softDependencies.put(configuration.getName(), new LinkedList<String>(softDependencySet));
                }
                for (final String depend : softDependencySet) {
                    dependencyGraph.putEdge(configuration.getName(), depend);
                }
            }
            final Collection<String> dependencySet = provider.getMeta().getPluginDependencies();
            if (dependencySet != null && !dependencySet.isEmpty()) {
                dependencies.put(configuration.getName(), new LinkedList<String>(dependencySet));
                for (final String depend2 : dependencySet) {
                    dependencyGraph.putEdge(configuration.getName(), depend2);
                }
            }
            final Collection<String> loadBeforeSet = provider.getMeta().getLoadBeforePlugins();
            if (loadBeforeSet != null && !loadBeforeSet.isEmpty()) {
                for (final String loadBeforeTarget : loadBeforeSet) {
                    if (softDependencies.containsKey(loadBeforeTarget)) {
                        softDependencies.get(loadBeforeTarget).add(configuration.getName());
                    }
                    else {
                        final Collection<String> shortSoftDependency = new LinkedList<String>();
                        shortSoftDependency.add(configuration.getName());
                        softDependencies.put(loadBeforeTarget, shortSoftDependency);
                    }
                    dependencyGraph.putEdge(loadBeforeTarget, configuration.getName());
                }
            }
        }
        while (!providersToLoad.isEmpty()) {
            boolean missingDependency = true;
            Iterator<Map.Entry<String, PluginProvider<T>>> providerIterator = providersToLoad.entrySet().iterator();
            while (providerIterator.hasNext()) {
                final Map.Entry<String, PluginProvider<T>> entry = providerIterator.next();
                final String providerIdentifier = entry.getKey();
                if (dependencies.containsKey(providerIdentifier)) {
                    final Iterator<String> dependencyIterator = dependencies.get(providerIdentifier).iterator();
                    final Set<String> missingHardDependencies = new HashSet<String>(dependencies.get(providerIdentifier).size());
                    while (dependencyIterator.hasNext()) {
                        final String dependency = dependencyIterator.next();
                        if (loadedPlugins.contains(dependency)) {
                            dependencyIterator.remove();
                        }
                        else {
                            if (providersToLoad.containsKey(dependency) || pluginsProvided.containsKey(dependency)) {
                                continue;
                            }
                            missingHardDependencies.add(dependency);
                        }
                    }
                    if (!missingHardDependencies.isEmpty()) {
                        missingDependency = false;
                        providerIterator.remove();
                        pluginsProvided.values().removeIf(s -> s.equals(providerIdentifier));
                        softDependencies.remove(providerIdentifier);
                        dependencies.remove(providerIdentifier);
                        LegacyPluginLoadingStrategy.LOGGER.log(Level.SEVERE, "Could not load '" + String.valueOf(entry.getValue().getSource()) + "' in folder '" + String.valueOf(entry.getValue().getParentSource()), (Throwable)new UnknownDependencyException(missingHardDependencies, providerIdentifier));
                    }
                    if (dependencies.containsKey(providerIdentifier) && dependencies.get(providerIdentifier).isEmpty()) {
                        dependencies.remove(providerIdentifier);
                    }
                }
                if (softDependencies.containsKey(providerIdentifier)) {
                    final Iterator<String> softDependencyIterator = softDependencies.get(providerIdentifier).iterator();
                    while (softDependencyIterator.hasNext()) {
                        final String softDependency = softDependencyIterator.next();
                        if (!providersToLoad.containsKey(softDependency) && !pluginsProvided.containsKey(softDependency)) {
                            softDependencyIterator.remove();
                        }
                    }
                    if (softDependencies.get(providerIdentifier).isEmpty()) {
                        softDependencies.remove(providerIdentifier);
                    }
                }
                if (!dependencies.containsKey(providerIdentifier) && !softDependencies.containsKey(providerIdentifier) && providersToLoad.containsKey(providerIdentifier)) {
                    final PluginProvider<T> file = providersToLoad.get(providerIdentifier);
                    providerIterator.remove();
                    pluginsProvided.values().removeIf(s -> s.equals(providerIdentifier));
                    missingDependency = false;
                    try {
                        this.configuration.applyContext(file, dependencyTree);
                        final T loadedPlugin = file.createInstance();
                        this.warnIfPaperPlugin(file);
                        if (!this.configuration.load(file, loadedPlugin)) {
                            continue;
                        }
                        loadedPlugins.add(file.getMeta().getName());
                        loadedPlugins.addAll(file.getMeta().getProvidedPlugins());
                        javapluginsLoaded.add(new ProviderPair<T>(file, loadedPlugin));
                    }
                    catch (final Throwable ex) {
                        LegacyPluginLoadingStrategy.LOGGER.log(Level.SEVERE, "Could not load '" + String.valueOf(file.getSource()) + "' in folder '" + String.valueOf(file.getParentSource()), ex);
                    }
                }
            }
            if (missingDependency) {
                providerIterator = providersToLoad.entrySet().iterator();
                while (providerIterator.hasNext()) {
                    final Map.Entry<String, PluginProvider<T>> entry = providerIterator.next();
                    final String plugin = entry.getKey();
                    if (!dependencies.containsKey(plugin)) {
                        softDependencies.remove(plugin);
                        missingDependency = false;
                        final PluginProvider<T> file = entry.getValue();
                        providerIterator.remove();
                        try {
                            this.configuration.applyContext(file, dependencyTree);
                            final T loadedPlugin = file.createInstance();
                            this.warnIfPaperPlugin(file);
                            if (this.configuration.load(file, loadedPlugin)) {
                                loadedPlugins.add(file.getMeta().getName());
                                loadedPlugins.addAll(file.getMeta().getProvidedPlugins());
                                javapluginsLoaded.add(new ProviderPair<T>(file, loadedPlugin));
                            }
                            break;
                        }
                        catch (final Throwable ex) {
                            LegacyPluginLoadingStrategy.LOGGER.log(Level.SEVERE, "Could not load '" + String.valueOf(file.getSource()) + "' in folder '" + String.valueOf(file.getParentSource()), ex);
                        }
                    }
                }
                if (!missingDependency) {
                    continue;
                }
                softDependencies.clear();
                dependencies.clear();
                final Iterator<PluginProvider<T>> failedPluginIterator = providersToLoad.values().iterator();
                while (failedPluginIterator.hasNext()) {
                    final PluginProvider<T> file2 = failedPluginIterator.next();
                    failedPluginIterator.remove();
                    LegacyPluginLoadingStrategy.LOGGER.log(Level.SEVERE, "Could not load '" + String.valueOf(file2.getSource()) + "' in folder '" + String.valueOf(file2.getParentSource()) + "': circular dependency detected");
                }
            }
        }
        return javapluginsLoaded;
    }
    
    private void warnIfPaperPlugin(final PluginProvider<T> provider) {
        if (provider instanceof PaperPluginParent.PaperServerPluginProvider) {
            provider.getLogger().warn("Loading Paper plugin in the legacy plugin loading logic. This is not recommended and may introduce some differences into load order. It's highly recommended you move away from this if you are wanting to use Paper plugins.");
        }
    }
    
    static {
        LOGGER = Logger.getLogger("LegacyPluginLoadingStrategy");
    }
}
