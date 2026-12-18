// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Iterator;
import org.eclipse.aether.transfer.NoRepositoryLayoutException;
import org.eclipse.aether.spi.connector.layout.RepositoryLayout;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutFactory;
import java.util.Collection;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutProvider;

@Singleton
@Named
public final class DefaultRepositoryLayoutProvider implements RepositoryLayoutProvider, Service
{
    private static final Logger LOGGER;
    private Collection<RepositoryLayoutFactory> factories;
    
    @Deprecated
    public DefaultRepositoryLayoutProvider() {
        this.factories = new ArrayList<RepositoryLayoutFactory>();
    }
    
    @Inject
    public DefaultRepositoryLayoutProvider(final Set<RepositoryLayoutFactory> layoutFactories) {
        this.factories = new ArrayList<RepositoryLayoutFactory>();
        this.setRepositoryLayoutFactories(layoutFactories);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setRepositoryLayoutFactories(locator.getServices(RepositoryLayoutFactory.class));
    }
    
    public DefaultRepositoryLayoutProvider addRepositoryLayoutFactory(final RepositoryLayoutFactory factory) {
        this.factories.add(Objects.requireNonNull(factory, "layout factory cannot be null"));
        return this;
    }
    
    public DefaultRepositoryLayoutProvider setRepositoryLayoutFactories(final Collection<RepositoryLayoutFactory> factories) {
        if (factories == null) {
            this.factories = new ArrayList<RepositoryLayoutFactory>();
        }
        else {
            this.factories = factories;
        }
        return this;
    }
    
    @Override
    public RepositoryLayout newRepositoryLayout(final RepositorySystemSession session, final RemoteRepository repository) throws NoRepositoryLayoutException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "remote repository cannot be null");
        final PrioritizedComponents<RepositoryLayoutFactory> factories = new PrioritizedComponents<RepositoryLayoutFactory>(session);
        for (final RepositoryLayoutFactory factory : this.factories) {
            factories.add(factory, factory.getPriority());
        }
        final List<NoRepositoryLayoutException> errors = new ArrayList<NoRepositoryLayoutException>();
        for (final PrioritizedComponent<RepositoryLayoutFactory> factory2 : factories.getEnabled()) {
            try {
                return factory2.getComponent().newInstance(session, repository);
            }
            catch (final NoRepositoryLayoutException e) {
                errors.add(e);
                continue;
            }
            break;
        }
        if (DefaultRepositoryLayoutProvider.LOGGER.isDebugEnabled() && errors.size() > 1) {
            for (final Exception e2 : errors) {
                DefaultRepositoryLayoutProvider.LOGGER.debug("Could not obtain layout factory for {}", repository, e2);
            }
        }
        final StringBuilder buffer = new StringBuilder(256);
        if (factories.isEmpty()) {
            buffer.append("No layout factories registered");
        }
        else {
            buffer.append("Cannot access ").append(repository.getUrl());
            buffer.append(" with type ").append(repository.getContentType());
            buffer.append(" using the available layout factories: ");
            factories.list(buffer);
        }
        throw new NoRepositoryLayoutException(repository, buffer.toString(), (errors.size() == 1) ? ((Throwable)errors.get(0)) : null);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultRepositoryLayoutProvider.class);
    }
}
