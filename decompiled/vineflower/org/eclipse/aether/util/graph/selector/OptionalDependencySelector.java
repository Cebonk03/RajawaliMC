package org.eclipse.aether.util.graph.selector;

import java.util.Objects;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.graph.Dependency;

public final class OptionalDependencySelector implements DependencySelector {
   private final int depth;

   public OptionalDependencySelector() {
      this.depth = 0;
   }

   private OptionalDependencySelector(int depth) {
      this.depth = depth;
   }

   @Override
   public boolean selectDependency(Dependency dependency) {
      Objects.requireNonNull(dependency, "dependency cannot be null");
      return this.depth < 2 || !dependency.isOptional();
   }

   @Override
   public DependencySelector deriveChildSelector(DependencyCollectionContext context) {
      Objects.requireNonNull(context, "context cannot be null");
      return this.depth >= 2 ? this : new OptionalDependencySelector(this.depth + 1);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (null != obj && this.getClass().equals(obj.getClass())) {
         OptionalDependencySelector that = (OptionalDependencySelector)obj;
         return this.depth == that.depth;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int hash = this.getClass().hashCode();
      return hash * 31 + this.depth;
   }

   @Override
   public String toString() {
      return String.format("%s(depth: %d)", this.getClass().getSimpleName(), this.depth);
   }
}
