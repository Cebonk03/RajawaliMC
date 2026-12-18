package io.papermc.paper.plugin.entrypoint.dependency;

import com.google.common.graph.GraphBuilder;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;

public class BootstrapMetaDependencyTree extends MetaDependencyTree {
   public BootstrapMetaDependencyTree() {
      this(GraphBuilder.directed().build());
   }

   public BootstrapMetaDependencyTree(MutableGraph<String> graph) {
      super(graph);
   }

   @Override
   protected void registerDependencies(String identifier, PluginMeta meta) {
      if (!(meta instanceof PaperPluginMeta paperPluginMeta)) {
         throw new IllegalStateException("Only paper plugins can have a bootstrapper!");
      } else {
         for (String dependency : paperPluginMeta.getBootstrapDependencies().keySet()) {
            super.graph.putEdge(identifier, dependency);
         }
      }
   }

   @Override
   protected void unregisterDependencies(String identifier, PluginMeta meta) {
      if (!(meta instanceof PaperPluginMeta paperPluginMeta)) {
         throw new IllegalStateException("PluginMeta must be a PaperPluginMeta");
      } else {
         for (String dependency : paperPluginMeta.getBootstrapDependencies().keySet()) {
            super.graph.removeEdge(identifier, dependency);
         }
      }
   }

   @Override
   public String toString() {
      return "BootstrapDependencyTree{graph=" + super.graph + "}";
   }
}
