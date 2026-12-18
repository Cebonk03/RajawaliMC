// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.RepositoryException;
import java.util.Iterator;
import java.util.Objects;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.collection.DependencyGraphTransformer;

public final class JavaDependencyContextRefiner implements DependencyGraphTransformer
{
    @Override
    public DependencyNode transformGraph(final DependencyNode node, final DependencyGraphTransformationContext context) throws RepositoryException {
        Objects.requireNonNull(node, "node cannot be null");
        Objects.requireNonNull(context, "context cannot be null");
        String ctx = node.getRequestContext();
        if ("project".equals(ctx)) {
            final String scope = this.getClasspathScope(node);
            if (scope != null) {
                ctx = ctx + '/' + scope;
                node.setRequestContext(ctx);
            }
        }
        for (final DependencyNode child : node.getChildren()) {
            this.transformGraph(child, context);
        }
        return node;
    }
    
    private String getClasspathScope(final DependencyNode node) {
        final Dependency dependency = node.getDependency();
        if (dependency == null) {
            return null;
        }
        final String scope = dependency.getScope();
        if ("compile".equals(scope) || "system".equals(scope) || "provided".equals(scope)) {
            return "compile";
        }
        if ("runtime".equals(scope)) {
            return "runtime";
        }
        if ("test".equals(scope)) {
            return "test";
        }
        return null;
    }
}
