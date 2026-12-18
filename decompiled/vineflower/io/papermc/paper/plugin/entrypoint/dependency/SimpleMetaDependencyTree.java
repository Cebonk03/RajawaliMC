package io.papermc.paper.plugin.entrypoint.dependency;

import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.configuration.PluginMeta;

public class SimpleMetaDependencyTree extends MetaDependencyTree {
   public SimpleMetaDependencyTree() {
   }

   public SimpleMetaDependencyTree(MutableGraph<String> graph) {
      super(graph);
   }

   @Override
   protected void registerDependencies(String identifier, PluginMeta meta) {
      for (String dependency : meta.getPluginDependencies()) {
         super.graph.putEdge(identifier, dependency);
      }

      for (String dependency : meta.getPluginSoftDependencies()) {
         super.graph.putEdge(identifier, dependency);
      }
   }

   @Override
   protected void unregisterDependencies(String identifier, PluginMeta meta) {
      for (String dependency : meta.getPluginDependencies()) {
         super.graph.removeEdge(identifier, dependency);
      }

      for (String dependency : meta.getPluginSoftDependencies()) {
         super.graph.removeEdge(identifier, dependency);
      }
   }
}
