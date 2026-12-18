/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.util.graph.transformer;

import java.util.Objects;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.graph.DependencyNode;

public final class ChainedDependencyGraphTransformer
implements DependencyGraphTransformer {
    private final DependencyGraphTransformer[] transformers;
    private static transient /* synthetic */ String DfdRyaTVEc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChainedDependencyGraphTransformer(DependencyGraphTransformer ... transformers) {
        this.transformers = transformers == null ? new DependencyGraphTransformer[0] : transformers;
    }

    public static DependencyGraphTransformer newInstance(DependencyGraphTransformer transformer1, DependencyGraphTransformer transformer2) {
        if (transformer1 == null) {
            return transformer2;
        }
        if (transformer2 == null) {
            return transformer1;
        }
        return new ChainedDependencyGraphTransformer(transformer1, transformer2);
    }

    @Override
    public DependencyNode transformGraph(DependencyNode node, DependencyGraphTransformationContext context) throws RepositoryException {
        Objects.requireNonNull(node, "node cannot be null");
        Objects.requireNonNull(context, "context cannot be null");
        for (DependencyGraphTransformer transformer : this.transformers) {
            node = transformer.transformGraph(node, context);
        }
        return node;
    }
}

