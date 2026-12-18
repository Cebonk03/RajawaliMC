// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Iterator;
import org.eclipse.aether.transfer.NoTransporterException;
import org.eclipse.aether.spi.connector.transport.Transporter;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;
import java.util.Collection;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.connector.transport.TransporterProvider;

@Singleton
@Named
public final class DefaultTransporterProvider implements TransporterProvider, Service
{
    private static final Logger LOGGER;
    private Collection<TransporterFactory> factories;
    
    @Deprecated
    public DefaultTransporterProvider() {
        this.factories = new ArrayList<TransporterFactory>();
    }
    
    @Inject
    public DefaultTransporterProvider(final Set<TransporterFactory> transporterFactories) {
        this.factories = new ArrayList<TransporterFactory>();
        this.setTransporterFactories(transporterFactories);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setTransporterFactories(locator.getServices(TransporterFactory.class));
    }
    
    public DefaultTransporterProvider addTransporterFactory(final TransporterFactory factory) {
        this.factories.add(Objects.requireNonNull(factory, "transporter factory cannot be null"));
        return this;
    }
    
    public DefaultTransporterProvider setTransporterFactories(final Collection<TransporterFactory> factories) {
        if (factories == null) {
            this.factories = new ArrayList<TransporterFactory>();
        }
        else {
            this.factories = factories;
        }
        return this;
    }
    
    @Override
    public Transporter newTransporter(final RepositorySystemSession session, final RemoteRepository repository) throws NoTransporterException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        final PrioritizedComponents<TransporterFactory> factories = new PrioritizedComponents<TransporterFactory>(session);
        for (final TransporterFactory factory : this.factories) {
            factories.add(factory, factory.getPriority());
        }
        final List<NoTransporterException> errors = new ArrayList<NoTransporterException>();
        for (final PrioritizedComponent<TransporterFactory> factory2 : factories.getEnabled()) {
            try {
                final Transporter transporter = factory2.getComponent().newInstance(session, repository);
                if (DefaultTransporterProvider.LOGGER.isDebugEnabled()) {
                    final StringBuilder buffer = new StringBuilder(256);
                    buffer.append("Using transporter ").append(transporter.getClass().getSimpleName());
                    Utils.appendClassLoader(buffer, (Object)transporter);
                    buffer.append(" with priority ").append(factory2.getPriority());
                    buffer.append(" for ").append(repository.getUrl());
                    DefaultTransporterProvider.LOGGER.debug(buffer.toString());
                }
                return transporter;
            }
            catch (final NoTransporterException e) {
                errors.add(e);
                continue;
            }
            break;
        }
        if (DefaultTransporterProvider.LOGGER.isDebugEnabled() && errors.size() > 1) {
            for (final Exception e2 : errors) {
                DefaultTransporterProvider.LOGGER.debug("Could not obtain transporter factory for {}", repository, e2);
            }
        }
        final StringBuilder buffer2 = new StringBuilder(256);
        if (factories.isEmpty()) {
            buffer2.append("No transporter factories registered");
        }
        else {
            buffer2.append("Cannot access ").append(repository.getUrl());
            buffer2.append(" using the registered transporter factories: ");
            factories.list(buffer2);
        }
        throw new NoTransporterException(repository, buffer2.toString(), (errors.size() == 1) ? ((Throwable)errors.get(0)) : null);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultTransporterProvider.class);
    }
}
