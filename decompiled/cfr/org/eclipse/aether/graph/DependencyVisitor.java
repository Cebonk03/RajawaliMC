/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.graph;

import org.eclipse.aether.graph.DependencyNode;

public interface DependencyVisitor {
    public boolean visitEnter(DependencyNode var1);

    public boolean visitLeave(DependencyNode var1);
}

