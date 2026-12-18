// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.graph.Dependency;

public interface DependencyManager
{
    DependencyManagement manageDependency(final Dependency p0);
    
    DependencyManager deriveChildManager(final DependencyCollectionContext p0);
}
