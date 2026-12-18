/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.repository.internal;

import org.apache.maven.model.building.ModelCache;
import org.eclipse.aether.RepositorySystemSession;

public interface ModelCacheFactory {
    public ModelCache createCache(RepositorySystemSession var1);
}

