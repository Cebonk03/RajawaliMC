// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.selector;

import org.eclipse.aether.collection.DependencyCollectionContext;
import java.util.Iterator;
import java.util.Objects;
import org.eclipse.aether.graph.Dependency;
import java.util.Collections;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Arrays;
import java.util.Set;
import org.eclipse.aether.collection.DependencySelector;

public final class AndDependencySelector implements DependencySelector
{
    private final Set<? extends DependencySelector> selectors;
    private int hashCode;
    
    public AndDependencySelector(final DependencySelector... selectors) {
        if (selectors != null && selectors.length > 0) {
            this.selectors = new LinkedHashSet<DependencySelector>(Arrays.asList(selectors));
        }
        else {
            this.selectors = Collections.emptySet();
        }
    }
    
    public AndDependencySelector(final Collection<? extends DependencySelector> selectors) {
        if (selectors != null && !selectors.isEmpty()) {
            this.selectors = new LinkedHashSet<DependencySelector>(selectors);
        }
        else {
            this.selectors = Collections.emptySet();
        }
    }
    
    private AndDependencySelector(final Set<DependencySelector> selectors) {
        if (selectors != null && !selectors.isEmpty()) {
            this.selectors = selectors;
        }
        else {
            this.selectors = Collections.emptySet();
        }
    }
    
    public static DependencySelector newInstance(final DependencySelector selector1, final DependencySelector selector2) {
        if (selector1 == null) {
            return selector2;
        }
        if (selector2 == null || selector2.equals(selector1)) {
            return selector1;
        }
        return new AndDependencySelector(new DependencySelector[] { selector1, selector2 });
    }
    
    @Override
    public boolean selectDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        for (final DependencySelector selector : this.selectors) {
            if (!selector.selectDependency(dependency)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public DependencySelector deriveChildSelector(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        int seen = 0;
        Set<DependencySelector> childSelectors = null;
        for (final DependencySelector selector : this.selectors) {
            final DependencySelector childSelector = selector.deriveChildSelector(context);
            if (childSelectors != null) {
                if (childSelector == null) {
                    continue;
                }
                childSelectors.add(childSelector);
            }
            else if (selector != childSelector) {
                childSelectors = new LinkedHashSet<DependencySelector>();
                if (seen > 0) {
                    for (final DependencySelector s : this.selectors) {
                        if (childSelectors.size() >= seen) {
                            break;
                        }
                        childSelectors.add(s);
                    }
                }
                if (childSelector == null) {
                    continue;
                }
                childSelectors.add(childSelector);
            }
            else {
                ++seen;
            }
        }
        if (childSelectors == null) {
            return this;
        }
        if (childSelectors.size() > 1) {
            return new AndDependencySelector(childSelectors);
        }
        if (childSelectors.isEmpty()) {
            return null;
        }
        return childSelectors.iterator().next();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final AndDependencySelector that = (AndDependencySelector)obj;
        return this.selectors.equals(that.selectors);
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
        final StringBuilder builder = new StringBuilder().append(this.getClass().getSimpleName()).append('(');
        final Iterator<? extends DependencySelector> iterator = this.selectors.iterator();
        while (iterator.hasNext()) {
            final DependencySelector selector = (DependencySelector)iterator.next();
            builder.append(selector.toString());
            if (iterator.hasNext()) {
                builder.append(" && ");
            }
        }
        return builder.append(')').toString();
    }
}
