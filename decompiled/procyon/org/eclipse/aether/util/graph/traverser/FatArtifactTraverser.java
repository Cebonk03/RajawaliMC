// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.traverser;

import org.eclipse.aether.collection.DependencyCollectionContext;
import java.util.Objects;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.collection.DependencyTraverser;

public final class FatArtifactTraverser implements DependencyTraverser
{
    @Override
    public boolean traverseDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        final String prop = dependency.getArtifact().getProperty("includesDependencies", "");
        return !Boolean.parseBoolean(prop);
    }
    
    @Override
    public DependencyTraverser deriveChildTraverser(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        return this;
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (null != obj && this.getClass().equals(obj.getClass()));
    }
    
    @Override
    public int hashCode() {
        return this.getClass().hashCode();
    }
}
