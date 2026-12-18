// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.graph.Dependency;

public interface DependencySelector
{
    boolean selectDependency(final Dependency p0);
    
    DependencySelector deriveChildSelector(final DependencyCollectionContext p0);
}
