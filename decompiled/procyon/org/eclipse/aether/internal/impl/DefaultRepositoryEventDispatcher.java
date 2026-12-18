// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.Iterator;
import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.spi.locator.ServiceLocator;
import java.util.Objects;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.RepositoryListener;
import java.util.Collection;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.RepositoryEventDispatcher;

@Singleton
@Named
public class DefaultRepositoryEventDispatcher implements RepositoryEventDispatcher, Service
{
    private static final Logger LOGGER;
    private Collection<RepositoryListener> listeners;
    
    @Deprecated
    public DefaultRepositoryEventDispatcher() {
        this.listeners = new ArrayList<RepositoryListener>();
    }
    
    @Inject
    public DefaultRepositoryEventDispatcher(final Set<RepositoryListener> listeners) {
        this.listeners = new ArrayList<RepositoryListener>();
        this.setRepositoryListeners(listeners);
    }
    
    public DefaultRepositoryEventDispatcher addRepositoryListener(final RepositoryListener listener) {
        this.listeners.add(Objects.requireNonNull(listener, "repository listener cannot be null"));
        return this;
    }
    
    public DefaultRepositoryEventDispatcher setRepositoryListeners(final Collection<RepositoryListener> listeners) {
        if (listeners == null) {
            this.listeners = new ArrayList<RepositoryListener>();
        }
        else {
            this.listeners = listeners;
        }
        return this;
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setRepositoryListeners(locator.getServices(RepositoryListener.class));
    }
    
    @Override
    public void dispatch(final RepositoryEvent event) {
        Objects.requireNonNull(event, "event cannot be null");
        if (!this.listeners.isEmpty()) {
            for (final RepositoryListener listener : this.listeners) {
                this.dispatch(event, listener);
            }
        }
        final RepositoryListener listener2 = event.getSession().getRepositoryListener();
        if (listener2 != null) {
            this.dispatch(event, listener2);
        }
    }
    
    private void dispatch(final RepositoryEvent event, final RepositoryListener listener) {
        try {
            switch (DefaultRepositoryEventDispatcher.DefaultRepositoryEventDispatcher$1.$SwitchMap$org$eclipse$aether$RepositoryEvent$EventType[event.getType().ordinal()]) {
                case 1: {
                    listener.artifactDeployed(event);
                    break;
                }
                case 2: {
                    listener.artifactDeploying(event);
                    break;
                }
                case 3: {
                    listener.artifactDescriptorInvalid(event);
                    break;
                }
                case 4: {
                    listener.artifactDescriptorMissing(event);
                    break;
                }
                case 5: {
                    listener.artifactDownloaded(event);
                    break;
                }
                case 6: {
                    listener.artifactDownloading(event);
                    break;
                }
                case 7: {
                    listener.artifactInstalled(event);
                    break;
                }
                case 8: {
                    listener.artifactInstalling(event);
                    break;
                }
                case 9: {
                    listener.artifactResolved(event);
                    break;
                }
                case 10: {
                    listener.artifactResolving(event);
                    break;
                }
                case 11: {
                    listener.metadataDeployed(event);
                    break;
                }
                case 12: {
                    listener.metadataDeploying(event);
                    break;
                }
                case 13: {
                    listener.metadataDownloaded(event);
                    break;
                }
                case 14: {
                    listener.metadataDownloading(event);
                    break;
                }
                case 15: {
                    listener.metadataInstalled(event);
                    break;
                }
                case 16: {
                    listener.metadataInstalling(event);
                    break;
                }
                case 17: {
                    listener.metadataInvalid(event);
                    break;
                }
                case 18: {
                    listener.metadataResolved(event);
                    break;
                }
                case 19: {
                    listener.metadataResolving(event);
                    break;
                }
                default: {
                    throw new IllegalStateException("unknown repository event type " + event.getType());
                }
            }
        }
        catch (final Exception | LinkageError e) {
            this.logError(e, listener);
        }
    }
    
    private void logError(final Throwable e, final Object listener) {
        DefaultRepositoryEventDispatcher.LOGGER.warn("Failed to dispatch repository event to {}", listener.getClass().getCanonicalName(), e);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultRepositoryEventDispatcher.class);
    }
}
