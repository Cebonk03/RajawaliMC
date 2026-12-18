// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.selector;

import org.eclipse.aether.collection.DependencyCollectionContext;
import java.util.Objects;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.collection.DependencySelector;

public final class OptionalDependencySelector implements DependencySelector
{
    private final int depth;
    
    public OptionalDependencySelector() {
        this.depth = 0;
    }
    
    private OptionalDependencySelector(final int depth) {
        this.depth = depth;
    }
    
    @Override
    public boolean selectDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        return this.depth < 2 || !dependency.isOptional();
    }
    
    @Override
    public DependencySelector deriveChildSelector(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        if (this.depth >= 2) {
            return this;
        }
        return new OptionalDependencySelector(this.depth + 1);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final OptionalDependencySelector that = (OptionalDependencySelector)obj;
        return this.depth == that.depth;
    }
    
    @Override
    public int hashCode() {
        int hash = this.getClass().hashCode();
        hash = hash * 31 + this.depth;
        return hash;
    }
    
    @Override
    public String toString() {
        return String.format("%s(depth: %d)", this.getClass().getSimpleName(), this.depth);
    }
}
