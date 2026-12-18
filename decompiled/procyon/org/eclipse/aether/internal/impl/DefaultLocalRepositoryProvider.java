// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Iterator;
import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.spi.localrepo.LocalRepositoryManagerFactory;
import java.util.Collection;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.LocalRepositoryProvider;

@Singleton
@Named
public class DefaultLocalRepositoryProvider implements LocalRepositoryProvider, Service
{
    private static final Logger LOGGER;
    private Collection<LocalRepositoryManagerFactory> managerFactories;
    
    @Deprecated
    public DefaultLocalRepositoryProvider() {
        this.managerFactories = new ArrayList<LocalRepositoryManagerFactory>();
    }
    
    @Inject
    public DefaultLocalRepositoryProvider(final Set<LocalRepositoryManagerFactory> factories) {
        this.managerFactories = new ArrayList<LocalRepositoryManagerFactory>();
        this.setLocalRepositoryManagerFactories(factories);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setLocalRepositoryManagerFactories(locator.getServices(LocalRepositoryManagerFactory.class));
    }
    
    public DefaultLocalRepositoryProvider addLocalRepositoryManagerFactory(final LocalRepositoryManagerFactory factory) {
        this.managerFactories.add(Objects.requireNonNull(factory, "local repository manager factory cannot be null"));
        return this;
    }
    
    public DefaultLocalRepositoryProvider setLocalRepositoryManagerFactories(final Collection<LocalRepositoryManagerFactory> factories) {
        if (factories == null) {
            this.managerFactories = new ArrayList<LocalRepositoryManagerFactory>(2);
        }
        else {
            this.managerFactories = factories;
        }
        return this;
    }
    
    @Override
    public LocalRepositoryManager newLocalRepositoryManager(final RepositorySystemSession session, final LocalRepository repository) throws NoLocalRepositoryManagerException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        final PrioritizedComponents<LocalRepositoryManagerFactory> factories = new PrioritizedComponents<LocalRepositoryManagerFactory>(session);
        for (final LocalRepositoryManagerFactory factory : this.managerFactories) {
            factories.add(factory, factory.getPriority());
        }
        final List<NoLocalRepositoryManagerException> errors = new ArrayList<NoLocalRepositoryManagerException>();
        for (final PrioritizedComponent<LocalRepositoryManagerFactory> factory2 : factories.getEnabled()) {
            try {
                final LocalRepositoryManager manager = factory2.getComponent().newInstance(session, repository);
                if (DefaultLocalRepositoryProvider.LOGGER.isDebugEnabled()) {
                    final StringBuilder buffer = new StringBuilder(256);
                    buffer.append("Using manager ").append(manager.getClass().getSimpleName());
                    Utils.appendClassLoader(buffer, (Object)manager);
                    buffer.append(" with priority ").append(factory2.getPriority());
                    buffer.append(" for ").append(repository.getBasedir());
                    DefaultLocalRepositoryProvider.LOGGER.debug(buffer.toString());
                }
                return manager;
            }
            catch (final NoLocalRepositoryManagerException e) {
                errors.add(e);
                continue;
            }
            break;
        }
        if (DefaultLocalRepositoryProvider.LOGGER.isDebugEnabled() && errors.size() > 1) {
            for (final Exception e2 : errors) {
                DefaultLocalRepositoryProvider.LOGGER.debug("Could not obtain local repository manager for {}", repository, e2);
            }
        }
        final StringBuilder buffer2 = new StringBuilder(256);
        if (factories.isEmpty()) {
            buffer2.append("No local repository managers registered");
        }
        else {
            buffer2.append("Cannot access ").append(repository.getBasedir());
            buffer2.append(" with type ").append(repository.getContentType());
            buffer2.append(" using the available factories ");
            factories.list(buffer2);
        }
        throw new NoLocalRepositoryManagerException(repository, buffer2.toString(), (errors.size() == 1) ? ((Throwable)errors.get(0)) : null);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultLocalRepositoryProvider.class);
    }
}
