// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.graph.Dependency;

public interface DependencyTraverser
{
    boolean traverseDependency(final Dependency p0);
    
    DependencyTraverser deriveChildTraverser(final DependencyCollectionContext p0);
}
