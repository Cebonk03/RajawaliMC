package org.apache.maven.repository.internal;

import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.building.ModelCache;
import org.eclipse.aether.RepositorySystemSession;

@Singleton
@Named
public class DefaultModelCacheFactory implements ModelCacheFactory {
   @Override
   public ModelCache createCache(RepositorySystemSession session) {
      return DefaultModelCache.newInstance(session);
   }
}
