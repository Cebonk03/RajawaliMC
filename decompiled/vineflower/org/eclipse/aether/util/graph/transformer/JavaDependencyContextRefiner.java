package org.eclipse.aether.util.graph.transformer;

import java.util.Objects;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;

public final class JavaDependencyContextRefiner implements DependencyGraphTransformer {
   @Override
   public DependencyNode transformGraph(DependencyNode node, DependencyGraphTransformationContext context) throws RepositoryException {
      Objects.requireNonNull(node, "node cannot be null");
      Objects.requireNonNull(context, "context cannot be null");
      String ctx = node.getRequestContext();
      if ("project".equals(ctx)) {
         String scope = this.getClasspathScope(node);
         if (scope != null) {
            ctx = ctx + '/' + scope;
            node.setRequestContext(ctx);
         }
      }

      for (DependencyNode child : node.getChildren()) {
         this.transformGraph(child, context);
      }

      return node;
   }

   private String getClasspathScope(DependencyNode node) {
      Dependency dependency = node.getDependency();
      if (dependency == null) {
         return null;
      } else {
         String scope = dependency.getScope();
         if ("compile".equals(scope) || "system".equals(scope) || "provided".equals(scope)) {
            return "compile";
         } else if ("runtime".equals(scope)) {
            return "runtime";
         } else {
            return "test".equals(scope) ? "test" : null;
         }
      }
   }
}
