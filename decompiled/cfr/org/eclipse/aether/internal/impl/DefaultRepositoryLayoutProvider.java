/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.internal.impl.PrioritizedComponent;
import org.eclipse.aether.internal.impl.PrioritizedComponents;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.layout.RepositoryLayout;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutFactory;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutProvider;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.transfer.NoRepositoryLayoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Named
public final class DefaultRepositoryLayoutProvider
implements RepositoryLayoutProvider,
Service {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultRepositoryLayoutProvider.class);
    private Collection<RepositoryLayoutFactory> factories = new ArrayList<RepositoryLayoutFactory>();
    private static transient /* synthetic */ String WHeyBInIHj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public DefaultRepositoryLayoutProvider() {
    }

    @Inject
    public DefaultRepositoryLayoutProvider(Set<RepositoryLayoutFactory> layoutFactories) {
        this.setRepositoryLayoutFactories(layoutFactories);
    }

    @Override
    public void initService(ServiceLocator locator) {
        this.setRepositoryLayoutFactories(locator.getServices(RepositoryLayoutFactory.class));
    }

    public DefaultRepositoryLayoutProvider addRepositoryLayoutFactory(RepositoryLayoutFactory factory) {
        this.factories.add(Objects.requireNonNull(factory, "layout factory cannot be null"));
        return this;
    }

    public DefaultRepositoryLayoutProvider setRepositoryLayoutFactories(Collection<RepositoryLayoutFactory> factories) {
        this.factories = factories == null ? new ArrayList<RepositoryLayoutFactory>() : factories;
        return this;
    }

    @Override
    public RepositoryLayout newRepositoryLayout(RepositorySystemSession session, RemoteRepository repository) throws NoRepositoryLayoutException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "remote repository cannot be null");
        PrioritizedComponents<RepositoryLayoutFactory> factories = new PrioritizedComponents<RepositoryLayoutFactory>(session);
        for (RepositoryLayoutFactory repositoryLayoutFactory : this.factories) {
            factories.add(repositoryLayoutFactory, repositoryLayoutFactory.getPriority());
        }
        ArrayList<NoRepositoryLayoutException> errors = new ArrayList<NoRepositoryLayoutException>();
        for (PrioritizedComponent prioritizedComponent : factories.getEnabled()) {
            try {
                return ((RepositoryLayoutFactory)prioritizedComponent.getComponent()).newInstance(session, repository);
            }
            catch (NoRepositoryLayoutException e) {
                errors.add(e);
            }
        }
        if (LOGGER.isDebugEnabled() && errors.size() > 1) {
            for (Exception exception : errors) {
                LOGGER.debug("Could not obtain layout factory for {}", (Object)repository, (Object)exception);
            }
        }
        StringBuilder stringBuilder = new StringBuilder(256);
        if (factories.isEmpty()) {
            stringBuilder.append("No layout factories registered");
        } else {
            stringBuilder.append("Cannot access ").append(repository.getUrl());
            stringBuilder.append(" with type ").append(repository.getContentType());
            stringBuilder.append(" using the available layout factories: ");
            factories.list(stringBuilder);
        }
        throw new NoRepositoryLayoutException(repository, stringBuilder.toString(), errors.size() == 1 ? (Throwable)errors.get(0) : null);
    }
}

