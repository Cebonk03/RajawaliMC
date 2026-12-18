package org.eclipse.aether.util.graph.traverser;

import java.util.Objects;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.graph.Dependency;

public final class FatArtifactTraverser implements DependencyTraverser {
   @Override
   public boolean traverseDependency(Dependency dependency) {
      Objects.requireNonNull(dependency, "dependency cannot be null");
      String prop = dependency.getArtifact().getProperty("includesDependencies", "");
      return !Boolean.parseBoolean(prop);
   }

   @Override
   public DependencyTraverser deriveChildTraverser(DependencyCollectionContext context) {
      Objects.requireNonNull(context, "context cannot be null");
      return this;
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj ? true : null != obj && this.getClass().equals(obj.getClass());
   }

   @Override
   public int hashCode() {
      return this.getClass().hashCode();
   }
}
