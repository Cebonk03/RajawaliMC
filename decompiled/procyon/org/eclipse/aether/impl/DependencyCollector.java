// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface DependencyCollector
{
    CollectResult collectDependencies(final RepositorySystemSession p0, final CollectRequest p1) throws DependencyCollectionException;
}
