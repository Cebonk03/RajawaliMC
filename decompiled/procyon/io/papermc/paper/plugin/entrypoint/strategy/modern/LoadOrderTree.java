// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy.modern;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Set;
import io.papermc.paper.plugin.entrypoint.strategy.PluginGraphCycleException;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.HashSet;
import io.papermc.paper.plugin.entrypoint.strategy.JohnsonSimpleCycles;
import com.google.common.collect.Lists;
import com.google.common.graph.Graph;
import io.papermc.paper.plugin.entrypoint.strategy.TopographicGraphSorter;
import java.util.List;
import java.util.Iterator;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.Map;
import org.slf4j.Logger;

class LoadOrderTree
{
    private static final Logger LOGGER;
    private final Map<String, PluginProvider<?>> providerMap;
    private final MutableGraph<String> graph;
    
    public LoadOrderTree(final Map<String, PluginProvider<?>> providerMapMirror, final MutableGraph<String> graph) {
        this.providerMap = providerMapMirror;
        this.graph = graph;
    }
    
    public void add(final PluginProvider<?> provider) {
        final LoadOrderConfiguration configuration = provider.createConfiguration(this.providerMap);
        final String identifier = configuration.getMeta().getName();
        for (final String dependency : configuration.getLoadAfter()) {
            if (this.providerMap.containsKey(dependency)) {
                this.graph.putEdge(identifier, dependency);
            }
        }
        for (final String loadBeforeTarget : configuration.getLoadBefore()) {
            if (this.providerMap.containsKey(loadBeforeTarget)) {
                this.graph.putEdge(loadBeforeTarget, identifier);
            }
        }
        this.graph.addNode(identifier);
        for (final String provides : provider.getMeta().getProvidedPlugins()) {
            this.graph.putEdge(provides, identifier);
        }
    }
    
    public List<String> getLoadOrder() throws PluginGraphCycleException {
        List<String> reversedTopographicSort;
        try {
            reversedTopographicSort = Lists.reverse((List<String>)TopographicGraphSorter.sortGraph((Graph<T>)this.graph));
        }
        catch (final TopographicGraphSorter.GraphCycleException exception) {
            final List<List<String>> cycles = new JohnsonSimpleCycles<String>(this.graph).findAndRemoveSimpleCycles();
            final Set<String> cyclingPlugins = new HashSet<String>();
            final List<List<String>> list = cycles;
            final Set<String> obj = cyclingPlugins;
            Objects.requireNonNull((HashSet)obj);
            list.forEach(obj::addAll);
            if (cyclingPlugins.stream().anyMatch(plugin -> {
                final PluginProvider<?> pluginProvider = this.providerMap.get(plugin);
                return pluginProvider != null && !(pluginProvider instanceof SpigotPluginProvider);
            })) {
                this.logCycleError(cycles, this.providerMap);
            }
            try {
                reversedTopographicSort = Lists.reverse((List<String>)TopographicGraphSorter.sortGraph((Graph<T>)this.graph));
            }
            catch (final TopographicGraphSorter.GraphCycleException e) {
                throw new PluginGraphCycleException(cycles);
            }
        }
        return reversedTopographicSort;
    }
    
    private void logCycleError(final List<List<String>> cycles, final Map<String, PluginProvider<?>> providerMapMirror) {
        LoadOrderTree.LOGGER.error("=================================");
        LoadOrderTree.LOGGER.error("Circular plugin loading detected:");
        for (int i = 0; i < cycles.size(); ++i) {
            final List<String> cycle = cycles.get(i);
            LoadOrderTree.LOGGER.error("{}) {} -> {}", i + 1, String.join(" -> ", cycle), cycle.get(0));
            for (final String pluginName : cycle) {
                final PluginProvider<?> pluginProvider = providerMapMirror.get(pluginName);
                if (pluginProvider == null) {
                    return;
                }
                this.logPluginInfo(pluginProvider.getMeta());
            }
        }
        LoadOrderTree.LOGGER.error("Please report this to the plugin authors of the first plugin of each loop or join the PaperMC Discord server for further help.");
        LoadOrderTree.LOGGER.error("=================================");
    }
    
    private void logPluginInfo(final PluginMeta meta) {
        if (!meta.getLoadBeforePlugins().isEmpty()) {
            LoadOrderTree.LOGGER.error("   {} loadbefore: {}", meta.getName(), meta.getLoadBeforePlugins());
        }
        if (meta instanceof final PaperPluginMeta paperPluginMeta) {
            if (!paperPluginMeta.getLoadAfterPlugins().isEmpty()) {
                LoadOrderTree.LOGGER.error("   {} loadafter: {}", meta.getName(), paperPluginMeta.getLoadAfterPlugins());
            }
        }
        else {
            final List<String> dependencies = new ArrayList<String>();
            dependencies.addAll(meta.getPluginDependencies());
            dependencies.addAll(meta.getPluginSoftDependencies());
            if (!dependencies.isEmpty()) {
                LoadOrderTree.LOGGER.error("   {} depend/softdepend: {}", meta.getName(), dependencies);
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
