// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.dependency;

import java.util.Iterator;
import io.papermc.paper.plugin.configuration.PluginMeta;
import com.google.common.graph.MutableGraph;

public class SimpleMetaDependencyTree extends MetaDependencyTree
{
    public SimpleMetaDependencyTree() {
    }
    
    public SimpleMetaDependencyTree(final MutableGraph<String> graph) {
        super(graph);
    }
    
    @Override
    protected void registerDependencies(final String identifier, final PluginMeta meta) {
        for (final String dependency : meta.getPluginDependencies()) {
            super.graph.putEdge(identifier, dependency);
        }
        for (final String dependency : meta.getPluginSoftDependencies()) {
            super.graph.putEdge(identifier, dependency);
        }
    }
    
    @Override
    protected void unregisterDependencies(final String identifier, final PluginMeta meta) {
        for (final String dependency : meta.getPluginDependencies()) {
            super.graph.removeEdge(identifier, dependency);
        }
        for (final String dependency : meta.getPluginSoftDependencies()) {
            super.graph.removeEdge(identifier, dependency);
        }
    }
}
