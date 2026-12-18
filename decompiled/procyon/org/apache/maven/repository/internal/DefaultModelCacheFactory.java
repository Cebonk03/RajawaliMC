// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.apache.maven.model.building.ModelCache;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named
public class DefaultModelCacheFactory implements ModelCacheFactory
{
    @Override
    public ModelCache createCache(final RepositorySystemSession session) {
        return DefaultModelCache.newInstance(session);
    }
}
