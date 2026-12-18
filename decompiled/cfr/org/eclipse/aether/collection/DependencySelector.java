/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.collection;

import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.graph.Dependency;

public interface DependencySelector {
    public boolean selectDependency(Dependency var1);

    public DependencySelector deriveChildSelector(DependencyCollectionContext var1);
}

