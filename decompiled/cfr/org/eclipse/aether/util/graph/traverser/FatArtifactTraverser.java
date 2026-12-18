/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.util.graph.traverser;

import java.util.Objects;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.graph.Dependency;

public final class FatArtifactTraverser
implements DependencyTraverser {
    private static transient /* synthetic */ String JmpDkmBWzJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean traverseDependency(Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        String prop = dependency.getArtifact().getProperty("includesDependencies", "");
        return !Boolean.parseBoolean(prop);
    }

    @Override
    public DependencyTraverser deriveChildTraverser(DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        return this;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return null != obj && this.getClass().equals(obj.getClass());
    }

    public int hashCode() {
        return this.getClass().hashCode();
    }
}

