package org.apache.maven.repository.internal;

import org.apache.maven.model.building.ModelCache;
import org.eclipse.aether.RepositorySystemSession;

public interface ModelCacheFactory {
   ModelCache createCache(RepositorySystemSession var1);
}
