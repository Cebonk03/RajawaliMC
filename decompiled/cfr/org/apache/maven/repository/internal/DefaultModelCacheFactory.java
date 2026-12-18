/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.repository.internal;

import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.repository.internal.DefaultModelCache;
import org.apache.maven.repository.internal.ModelCacheFactory;
import org.eclipse.aether.RepositorySystemSession;

@Singleton
@Named
public class DefaultModelCacheFactory
implements ModelCacheFactory {
    private static transient /* synthetic */ String iHtmhcbzJk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public ModelCache createCache(RepositorySystemSession session) {
        return DefaultModelCache.newInstance(session);
    }
}

