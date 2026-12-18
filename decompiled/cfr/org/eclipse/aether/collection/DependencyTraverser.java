/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.collection;

import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.graph.Dependency;

public interface DependencyTraverser {
    public boolean traverseDependency(Dependency var1);

    public DependencyTraverser deriveChildTraverser(DependencyCollectionContext var1);
}

