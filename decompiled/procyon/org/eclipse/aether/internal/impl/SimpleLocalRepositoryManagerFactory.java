// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Objects;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.localrepo.LocalRepositoryManagerFactory;

@Singleton
@Named("simple")
public class SimpleLocalRepositoryManagerFactory implements LocalRepositoryManagerFactory, Service
{
    public static final String NAME = "simple";
    private float priority;
    private LocalPathComposer localPathComposer;
    
    @Deprecated
    public SimpleLocalRepositoryManagerFactory() {
        this.localPathComposer = new DefaultLocalPathComposer();
    }
    
    @Inject
    public SimpleLocalRepositoryManagerFactory(final LocalPathComposer localPathComposer) {
        this.localPathComposer = Objects.requireNonNull(localPathComposer);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.localPathComposer = Objects.requireNonNull((LocalPathComposer)locator.getService((Class<T>)LocalPathComposer.class));
    }
    
    @Override
    public LocalRepositoryManager newInstance(final RepositorySystemSession session, final LocalRepository repository) throws NoLocalRepositoryManagerException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        if ("".equals(repository.getContentType()) || "simple".equals(repository.getContentType())) {
            return new SimpleLocalRepositoryManager(repository.getBasedir(), "simple", this.localPathComposer);
        }
        throw new NoLocalRepositoryManagerException(repository);
    }
    
    @Override
    public float getPriority() {
        return this.priority;
    }
    
    public SimpleLocalRepositoryManagerFactory setPriority(final float priority) {
        this.priority = priority;
        return this;
    }
}
