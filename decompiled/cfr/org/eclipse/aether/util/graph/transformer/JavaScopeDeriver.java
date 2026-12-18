/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.util.graph.transformer;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.util.graph.transformer.ConflictResolver;

public final class JavaScopeDeriver
extends ConflictResolver.ScopeDeriver {
    private static transient /* synthetic */ String zcZImijsDZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void deriveScope(ConflictResolver.ScopeContext context) throws RepositoryException {
        context.setDerivedScope(this.getDerivedScope(context.getParentScope(), context.getChildScope()));
    }

    private String getDerivedScope(String parentScope, String childScope) {
        String derivedScope = "system".equals(childScope) || "test".equals(childScope) ? childScope : (parentScope == null || parentScope.isEmpty() || "compile".equals(parentScope) ? childScope : ("test".equals(parentScope) || "runtime".equals(parentScope) ? parentScope : ("system".equals(parentScope) || "provided".equals(parentScope) ? "provided" : "runtime")));
        return derivedScope;
    }
}

