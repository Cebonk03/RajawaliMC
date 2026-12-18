// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import org.eclipse.aether.RepositoryException;
import java.util.Objects;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.collection.DependencyGraphTransformer;

public final class ChainedDependencyGraphTransformer implements DependencyGraphTransformer
{
    private final DependencyGraphTransformer[] transformers;
    
    public ChainedDependencyGraphTransformer(final DependencyGraphTransformer... transformers) {
        if (transformers == null) {
            this.transformers = new DependencyGraphTransformer[0];
        }
        else {
            this.transformers = transformers;
        }
    }
    
    public static DependencyGraphTransformer newInstance(final DependencyGraphTransformer transformer1, final DependencyGraphTransformer transformer2) {
        if (transformer1 == null) {
            return transformer2;
        }
        if (transformer2 == null) {
            return transformer1;
        }
        return new ChainedDependencyGraphTransformer(new DependencyGraphTransformer[] { transformer1, transformer2 });
    }
    
    @Override
    public DependencyNode transformGraph(DependencyNode node, final DependencyGraphTransformationContext context) throws RepositoryException {
        Objects.requireNonNull(node, "node cannot be null");
        Objects.requireNonNull(context, "context cannot be null");
        for (final DependencyGraphTransformer transformer : this.transformers) {
            node = transformer.transformGraph(node, context);
        }
        return node;
    }
}
