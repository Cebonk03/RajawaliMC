// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.selector;

import org.eclipse.aether.collection.DependencyCollectionContext;
import java.util.Objects;
import org.eclipse.aether.graph.Dependency;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.HashSet;
import java.util.Collection;
import org.eclipse.aether.collection.DependencySelector;

public final class ScopeDependencySelector implements DependencySelector
{
    private final boolean transitive;
    private final Collection<String> included;
    private final Collection<String> excluded;
    
    public ScopeDependencySelector(final Collection<String> included, final Collection<String> excluded) {
        this.transitive = false;
        this.included = clone(included);
        this.excluded = clone(excluded);
    }
    
    private static Collection<String> clone(final Collection<String> scopes) {
        Collection<String> copy;
        if (scopes == null || scopes.isEmpty()) {
            copy = null;
        }
        else {
            copy = new HashSet<String>(scopes);
            if (copy.size() <= 2) {
                copy = new ArrayList<String>(new TreeSet<String>(copy));
            }
        }
        return copy;
    }
    
    public ScopeDependencySelector(final String... excluded) {
        this(null, (excluded != null) ? Arrays.asList(excluded) : null);
    }
    
    private ScopeDependencySelector(final boolean transitive, final Collection<String> included, final Collection<String> excluded) {
        this.transitive = transitive;
        this.included = included;
        this.excluded = excluded;
    }
    
    @Override
    public boolean selectDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        if (!this.transitive) {
            return true;
        }
        final String scope = dependency.getScope();
        return (this.included == null || this.included.contains(scope)) && (this.excluded == null || !this.excluded.contains(scope));
    }
    
    @Override
    public DependencySelector deriveChildSelector(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        if (this.transitive || context.getDependency() == null) {
            return this;
        }
        return new ScopeDependencySelector(true, this.included, this.excluded);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final ScopeDependencySelector that = (ScopeDependencySelector)obj;
        return this.transitive == that.transitive && Objects.equals(this.included, that.included) && Objects.equals(this.excluded, that.excluded);
    }
    
    @Override
    public int hashCode() {
        int hash = 17;
        hash = hash * 31 + (this.transitive ? 1 : 0);
        hash = hash * 31 + ((this.included != null) ? this.included.hashCode() : 0);
        hash = hash * 31 + ((this.excluded != null) ? this.excluded.hashCode() : 0);
        return hash;
    }
    
    @Override
    public String toString() {
        return String.format("%s(included: %s, excluded: %s, transitive: %s)", this.getClass().getSimpleName(), this.included, this.excluded, this.transitive);
    }
}
