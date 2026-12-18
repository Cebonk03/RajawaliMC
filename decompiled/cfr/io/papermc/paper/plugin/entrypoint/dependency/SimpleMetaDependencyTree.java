/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.dependency;

import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;

public class SimpleMetaDependencyTree
extends MetaDependencyTree {
    private static transient /* synthetic */ String jaDOyMtVoX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleMetaDependencyTree() {
    }

    public SimpleMetaDependencyTree(MutableGraph<String> graph) {
        super(graph);
    }

    @Override
    protected void registerDependencies(String identifier, PluginMeta meta) {
        for (String dependency : meta.getPluginDependencies()) {
            this.graph.putEdge(identifier, dependency);
        }
        for (String dependency : meta.getPluginSoftDependencies()) {
            this.graph.putEdge(identifier, dependency);
        }
    }

    @Override
    protected void unregisterDependencies(String identifier, PluginMeta meta) {
        for (String dependency : meta.getPluginDependencies()) {
            this.graph.removeEdge(identifier, dependency);
        }
        for (String dependency : meta.getPluginSoftDependencies()) {
            this.graph.removeEdge(identifier, dependency);
        }
    }
}

