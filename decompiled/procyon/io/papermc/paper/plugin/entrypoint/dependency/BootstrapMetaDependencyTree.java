// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.dependency;

import java.util.Iterator;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.configuration.PluginMeta;
import com.google.common.graph.MutableGraph;
import com.google.common.graph.GraphBuilder;

public class BootstrapMetaDependencyTree extends MetaDependencyTree
{
    public BootstrapMetaDependencyTree() {
        this(GraphBuilder.directed().build());
    }
    
    public BootstrapMetaDependencyTree(final MutableGraph<String> graph) {
        super(graph);
    }
    
    @Override
    protected void registerDependencies(final String identifier, final PluginMeta meta) {
        if (meta instanceof final PaperPluginMeta paperPluginMeta) {
            for (final String dependency : paperPluginMeta.getBootstrapDependencies().keySet()) {
                super.graph.putEdge(identifier, dependency);
            }
            return;
        }
        throw new IllegalStateException("Only paper plugins can have a bootstrapper!");
    }
    
    @Override
    protected void unregisterDependencies(final String identifier, final PluginMeta meta) {
        if (meta instanceof final PaperPluginMeta paperPluginMeta) {
            for (final String dependency : paperPluginMeta.getBootstrapDependencies().keySet()) {
                super.graph.removeEdge(identifier, dependency);
            }
            return;
        }
        throw new IllegalStateException("PluginMeta must be a PaperPluginMeta");
    }
    
    @Override
    public String toString() {
        return "BootstrapDependencyTree{graph=" + String.valueOf(super.graph);
    }
}
