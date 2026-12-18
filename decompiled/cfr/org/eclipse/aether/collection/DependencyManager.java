/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.collection;

import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencyManagement;
import org.eclipse.aether.graph.Dependency;

public interface DependencyManager {
    public DependencyManagement manageDependency(Dependency var1);

    public DependencyManager deriveChildManager(DependencyCollectionContext var1);
}

