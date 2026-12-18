/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.collection;

import java.util.List;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.graph.Dependency;

public interface DependencyCollectionContext {
    public RepositorySystemSession getSession();

    public Artifact getArtifact();

    public Dependency getDependency();

    public List<Dependency> getManagedDependencies();
}

