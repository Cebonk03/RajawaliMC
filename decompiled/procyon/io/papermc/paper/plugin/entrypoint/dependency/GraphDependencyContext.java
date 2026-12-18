// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.dependency;

import java.util.Iterator;
import java.util.Set;
import com.google.common.graph.Graph;
import com.google.common.graph.Graphs;
import io.papermc.paper.plugin.configuration.PluginMeta;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;

public class GraphDependencyContext implements DependencyContext
{
    private final MutableGraph<String> dependencyGraph;
    
    public GraphDependencyContext(final MutableGraph<String> dependencyGraph) {
        this.dependencyGraph = dependencyGraph;
    }
    
    @Override
    public boolean isTransitiveDependency(final PluginMeta plugin, final PluginMeta depend) {
        final String pluginIdentifier = plugin.getName();
        if (this.dependencyGraph.nodes().contains(pluginIdentifier)) {
            final Set<String> reachableNodes = Graphs.reachableNodes(this.dependencyGraph, pluginIdentifier);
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
    public boolean hasDependency(final String pluginIdentifier) {
        return this.dependencyGraph.nodes().contains(pluginIdentifier);
    }
    
    public MutableGraph<String> getDependencyGraph() {
        return this.dependencyGraph;
    }
    
    @Override
    public String toString() {
        return "GraphDependencyContext{dependencyGraph=" + String.valueOf(this.dependencyGraph);
    }
}
