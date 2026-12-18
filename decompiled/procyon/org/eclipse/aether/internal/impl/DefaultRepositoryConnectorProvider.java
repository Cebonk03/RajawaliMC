// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.Authentication;
import java.util.List;
import java.util.Iterator;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.internal.impl.filter.FilteringRepositoryConnector;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.spi.connector.RepositoryConnectorFactory;
import java.util.Collection;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.RepositoryConnectorProvider;

@Singleton
@Named
public class DefaultRepositoryConnectorProvider implements RepositoryConnectorProvider, Service
{
    private static final Logger LOGGER;
    private Collection<RepositoryConnectorFactory> connectorFactories;
    private RemoteRepositoryFilterManager remoteRepositoryFilterManager;
    
    @Deprecated
    public DefaultRepositoryConnectorProvider() {
        this.connectorFactories = new ArrayList<RepositoryConnectorFactory>();
    }
    
    @Inject
    public DefaultRepositoryConnectorProvider(final Set<RepositoryConnectorFactory> connectorFactories, final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
        this.connectorFactories = new ArrayList<RepositoryConnectorFactory>();
        this.setRepositoryConnectorFactories(connectorFactories);
        this.setRemoteRepositoryFilterManager(remoteRepositoryFilterManager);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setRepositoryConnectorFactories(locator.getServices(RepositoryConnectorFactory.class));
        this.setRemoteRepositoryFilterManager(locator.getService(RemoteRepositoryFilterManager.class));
    }
    
    public DefaultRepositoryConnectorProvider addRepositoryConnectorFactory(final RepositoryConnectorFactory factory) {
        this.connectorFactories.add(Objects.requireNonNull(factory, "repository connector factory cannot be null"));
        return this;
    }
    
    public DefaultRepositoryConnectorProvider setRepositoryConnectorFactories(final Collection<RepositoryConnectorFactory> factories) {
        if (factories == null) {
            this.connectorFactories = new ArrayList<RepositoryConnectorFactory>();
        }
        else {
            this.connectorFactories = factories;
        }
        return this;
    }
    
    public DefaultRepositoryConnectorProvider setRemoteRepositoryFilterManager(final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
        this.remoteRepositoryFilterManager = Objects.requireNonNull(remoteRepositoryFilterManager);
        return this;
    }
    
    @Override
    public RepositoryConnector newRepositoryConnector(final RepositorySystemSession session, final RemoteRepository repository) throws NoRepositoryConnectorException {
        Objects.requireNonNull(repository, "remote repository cannot be null");
        if (!repository.isBlocked()) {
            final RemoteRepositoryFilter filter = this.remoteRepositoryFilterManager.getRemoteRepositoryFilter(session);
            final PrioritizedComponents<RepositoryConnectorFactory> factories = new PrioritizedComponents<RepositoryConnectorFactory>(session);
            for (final RepositoryConnectorFactory factory : this.connectorFactories) {
                factories.add(factory, factory.getPriority());
            }
            final List<NoRepositoryConnectorException> errors = new ArrayList<NoRepositoryConnectorException>();
            for (final PrioritizedComponent<RepositoryConnectorFactory> factory2 : factories.getEnabled()) {
                try {
                    final RepositoryConnector connector = factory2.getComponent().newInstance(session, repository);
                    if (DefaultRepositoryConnectorProvider.LOGGER.isDebugEnabled()) {
                        final StringBuilder buffer = new StringBuilder(256);
                        buffer.append("Using connector ").append(connector.getClass().getSimpleName());
                        Utils.appendClassLoader(buffer, (Object)connector);
                        buffer.append(" with priority ").append(factory2.getPriority());
                        buffer.append(" for ").append(repository.getUrl());
                        Authentication auth = repository.getAuthentication();
                        if (auth != null) {
                            buffer.append(" with ").append(auth);
                        }
                        final Proxy proxy = repository.getProxy();
                        if (proxy != null) {
                            buffer.append(" via ").append(proxy.getHost()).append(':').append(proxy.getPort());
                            auth = proxy.getAuthentication();
                            if (auth != null) {
                                buffer.append(" with ").append(auth);
                            }
                        }
                        DefaultRepositoryConnectorProvider.LOGGER.debug(buffer.toString());
                    }
                    if (filter != null) {
                        return (RepositoryConnector)new FilteringRepositoryConnector(repository, connector, filter);
                    }
                    return connector;
                }
                catch (final NoRepositoryConnectorException e) {
                    errors.add(e);
                    continue;
                }
                break;
            }
            if (DefaultRepositoryConnectorProvider.LOGGER.isDebugEnabled() && errors.size() > 1) {
                for (final Exception e2 : errors) {
                    DefaultRepositoryConnectorProvider.LOGGER.debug("Could not obtain connector factory for {}", repository, e2);
                }
            }
            final StringBuilder buffer2 = new StringBuilder(256);
            if (factories.isEmpty()) {
                buffer2.append("No connector factories available");
            }
            else {
                buffer2.append("Cannot access ").append(repository.getUrl());
                buffer2.append(" with type ").append(repository.getContentType());
                buffer2.append(" using the available connector factories: ");
                factories.list(buffer2);
            }
            throw new NoRepositoryConnectorException(repository, buffer2.toString(), (errors.size() == 1) ? ((Throwable)errors.get(0)) : null);
        }
        if (repository.getMirroredRepositories().isEmpty()) {
            throw new NoRepositoryConnectorException(repository, "Blocked repository: " + repository);
        }
        throw new NoRepositoryConnectorException(repository, "Blocked mirror for repositories: " + repository.getMirroredRepositories());
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultRepositoryConnectorProvider.class);
    }
}
