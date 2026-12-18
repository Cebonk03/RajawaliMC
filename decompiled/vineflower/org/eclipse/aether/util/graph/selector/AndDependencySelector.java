package org.eclipse.aether.util.graph.selector;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.graph.Dependency;

public final class AndDependencySelector implements DependencySelector {
   private final Set<? extends DependencySelector> selectors;
   private int hashCode;

   public AndDependencySelector(DependencySelector... selectors) {
      if (selectors != null && selectors.length > 0) {
         this.selectors = new LinkedHashSet<>(Arrays.asList(selectors));
      } else {
         this.selectors = Collections.emptySet();
      }
   }

   public AndDependencySelector(Collection<? extends DependencySelector> selectors) {
      if (selectors != null && !selectors.isEmpty()) {
         this.selectors = new LinkedHashSet<>(selectors);
      } else {
         this.selectors = Collections.emptySet();
      }
   }

   private AndDependencySelector(Set<DependencySelector> selectors) {
      if (selectors != null && !selectors.isEmpty()) {
         this.selectors = selectors;
      } else {
         this.selectors = Collections.emptySet();
      }
   }

   public static DependencySelector newInstance(DependencySelector selector1, DependencySelector selector2) {
      if (selector1 == null) {
         return selector2;
      } else {
         return selector2 != null && !selector2.equals(selector1) ? new AndDependencySelector(selector1, selector2) : selector1;
      }
   }

   @Override
   public boolean selectDependency(Dependency dependency) {
      Objects.requireNonNull(dependency, "dependency cannot be null");

      for (DependencySelector selector : this.selectors) {
         if (!selector.selectDependency(dependency)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public DependencySelector deriveChildSelector(DependencyCollectionContext context) {
      Objects.requireNonNull(context, "context cannot be null");
      int seen = 0;
      Set<DependencySelector> childSelectors = null;

      for (DependencySelector selector : this.selectors) {
         DependencySelector childSelector = selector.deriveChildSelector(context);
         if (childSelectors != null) {
            if (childSelector != null) {
               childSelectors.add(childSelector);
            }
         } else if (selector == childSelector) {
            seen++;
         } else {
            childSelectors = new LinkedHashSet<>();
            if (seen > 0) {
               for (DependencySelector s : this.selectors) {
                  if (childSelectors.size() >= seen) {
                     break;
                  }

                  childSelectors.add(s);
               }
            }

            if (childSelector != null) {
               childSelectors.add(childSelector);
            }
         }
      }

      if (childSelectors == null) {
         return this;
      } else if (childSelectors.size() > 1) {
         return new AndDependencySelector(childSelectors);
      } else {
         return childSelectors.isEmpty() ? null : childSelectors.iterator().next();
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (null != obj && this.getClass().equals(obj.getClass())) {
         AndDependencySelector that = (AndDependencySelector)obj;
         return this.selectors.equals(that.selectors);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      if (this.hashCode == 0) {
         int hash = 17;
         hash = hash * 31 + this.selectors.hashCode();
         this.hashCode = hash;
      }

      return this.hashCode;
   }

   @Override
   public String toString() {
      StringBuilder builder = new StringBuilder().append(this.getClass().getSimpleName()).append('(');
      Iterator<? extends DependencySelector> iterator = this.selectors.iterator();

      while (iterator.hasNext()) {
         DependencySelector selector = iterator.next();
         builder.append(selector.toString());
         if (iterator.hasNext()) {
            builder.append(" && ");
         }
      }

      return builder.append(')').toString();
   }
}
