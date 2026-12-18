/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.collection;

import org.eclipse.aether.RepositorySystemSession;

public interface DependencyGraphTransformationContext {
    public RepositorySystemSession getSession();

    public Object get(Object var1);

    public Object put(Object var1, Object var2);
}

