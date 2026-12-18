// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.dependency;

import io.papermc.paper.plugin.provider.PluginProvider;
import com.google.common.graph.Graph;
import com.google.common.graph.Graphs;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.HashSet;
import com.google.common.graph.GraphBuilder;
import java.util.Set;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;

public abstract class MetaDependencyTree implements DependencyContext
{
    protected final MutableGraph<String> graph;
    protected final Set<String> dependencies;
    
    public MetaDependencyTree() {
        this(GraphBuilder.directed().build());
    }
    
    public MetaDependencyTree(final MutableGraph<String> graph) {
        this.dependencies = new HashSet<String>();
        this.graph = graph;
    }
    
    public void add(final PluginMeta configuration) {
        final String identifier = configuration.getName();
        this.registerDependencies(identifier, configuration);
        this.graph.addNode(identifier);
        for (final String provides : configuration.getProvidedPlugins()) {
            this.graph.putEdge(identifier, provides);
            this.dependencies.add(provides);
        }
        this.dependencies.add(identifier);
    }
    
    protected abstract void registerDependencies(final String p0, final PluginMeta p1);
    
    public void remove(final PluginMeta configuration) {
        final String identifier = configuration.getName();
        this.unregisterDependencies(identifier, configuration);
        this.graph.removeNode(identifier);
        for (final String provides : configuration.getProvidedPlugins()) {
            this.graph.removeEdge(identifier, provides);
            this.dependencies.remove(provides);
        }
        this.dependencies.remove(identifier);
    }
    
    protected abstract void unregisterDependencies(final String p0, final PluginMeta p1);
    
    @Override
    public boolean isTransitiveDependency(@NotNull final PluginMeta plugin, @NotNull final PluginMeta depend) {
        final String pluginIdentifier = plugin.getName();
        if (this.graph.nodes().contains(pluginIdentifier)) {
            final Set<String> reachableNodes = Graphs.reachableNodes(this.graph, pluginIdentifier);
            if (reachableNodes.contains(depend.getName())) {
                return true;
            }
            for (final String provided : depend.getProvidedPlugins()) {
                if (reachableNodes.contains(provided)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    public boolean hasDependency(@NotNull final String pluginIdentifier) {
        return this.dependencies.contains(pluginIdentifier);
    }
    
    public void addDirectDependency(final String dependency) {
        this.dependencies.add(dependency);
    }
    
    @Override
    public String toString() {
        return "SimpleDependencyTree{graph=" + String.valueOf(this.graph);
    }
    
    public MutableGraph<String> getGraph() {
        return this.graph;
    }
    
    public void add(final PluginProvider<?> provider) {
        this.add(provider.getMeta());
    }
    
    public void remove(final PluginProvider<?> provider) {
        this.remove(provider.getMeta());
    }
}
