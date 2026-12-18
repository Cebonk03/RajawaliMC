// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.RepositorySystemSession;

public interface DependencyGraphTransformationContext
{
    RepositorySystemSession getSession();
    
    Object get(final Object p0);
    
    Object put(final Object p0, final Object p1);
}
