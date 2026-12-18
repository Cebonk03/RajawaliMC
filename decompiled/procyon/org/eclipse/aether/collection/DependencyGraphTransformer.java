// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.graph.DependencyNode;

public interface DependencyGraphTransformer
{
    DependencyNode transformGraph(final DependencyNode p0, final DependencyGraphTransformationContext p1) throws RepositoryException;
}
