package org.eclipse.aether.internal.impl;

import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.spi.localrepo.LocalRepositoryManagerFactory;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;

@Singleton
@Named("simple")
public class SimpleLocalRepositoryManagerFactory implements LocalRepositoryManagerFactory, Service {
   public static final String NAME = "simple";
   private float priority;
   private LocalPathComposer localPathComposer;

   @Deprecated
   public SimpleLocalRepositoryManagerFactory() {
      this.localPathComposer = new DefaultLocalPathComposer();
   }

   @Inject
   public SimpleLocalRepositoryManagerFactory(LocalPathComposer localPathComposer) {
      this.localPathComposer = Objects.requireNonNull(localPathComposer);
   }

   @Override
   public void initService(ServiceLocator locator) {
      this.localPathComposer = Objects.requireNonNull(locator.getService(LocalPathComposer.class));
   }

   @Override
   public LocalRepositoryManager newInstance(RepositorySystemSession session, LocalRepository repository) throws NoLocalRepositoryManagerException {
      Objects.requireNonNull(session, "session cannot be null");
      Objects.requireNonNull(repository, "repository cannot be null");
      if (!"".equals(repository.getContentType()) && !"simple".equals(repository.getContentType())) {
         throw new NoLocalRepositoryManagerException(repository);
      } else {
         return new SimpleLocalRepositoryManager(repository.getBasedir(), "simple", this.localPathComposer);
      }
   }

   @Override
   public float getPriority() {
      return this.priority;
   }

   public SimpleLocalRepositoryManagerFactory setPriority(float priority) {
      this.priority = priority;
      return this;
   }
}
