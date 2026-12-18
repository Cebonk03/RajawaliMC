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
import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.RepositoryListener;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Named
public class DefaultRepositoryEventDispatcher
implements RepositoryEventDispatcher,
Service {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultRepositoryEventDispatcher.class);
    private Collection<RepositoryListener> listeners = new ArrayList<RepositoryListener>();
    private static transient /* synthetic */ String ivhlusBgNi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public DefaultRepositoryEventDispatcher() {
    }

    @Inject
    public DefaultRepositoryEventDispatcher(Set<RepositoryListener> listeners) {
        this.setRepositoryListeners(listeners);
    }

    public DefaultRepositoryEventDispatcher addRepositoryListener(RepositoryListener listener) {
        this.listeners.add(Objects.requireNonNull(listener, "repository listener cannot be null"));
        return this;
    }

    public DefaultRepositoryEventDispatcher setRepositoryListeners(Collection<RepositoryListener> listeners) {
        this.listeners = listeners == null ? new ArrayList<RepositoryListener>() : listeners;
        return this;
    }

    @Override
    public void initService(ServiceLocator locator) {
        this.setRepositoryListeners(locator.getServices(RepositoryListener.class));
    }

    @Override
    public void dispatch(RepositoryEvent event) {
        RepositoryListener listener;
        Objects.requireNonNull(event, "event cannot be null");
        if (!this.listeners.isEmpty()) {
            for (RepositoryListener listener2 : this.listeners) {
                this.dispatch(event, listener2);
            }
        }
        if ((listener = event.getSession().getRepositoryListener()) != null) {
            this.dispatch(event, listener);
        }
    }

    private void dispatch(RepositoryEvent event, RepositoryListener listener) {
        try {
            switch (event.getType()) {
                case ARTIFACT_DEPLOYED: {
                    listener.artifactDeployed(event);
                    break;
                }
                case ARTIFACT_DEPLOYING: {
                    listener.artifactDeploying(event);
                    break;
                }
                case ARTIFACT_DESCRIPTOR_INVALID: {
                    listener.artifactDescriptorInvalid(event);
                    break;
                }
                case ARTIFACT_DESCRIPTOR_MISSING: {
                    listener.artifactDescriptorMissing(event);
                    break;
                }
                case ARTIFACT_DOWNLOADED: {
                    listener.artifactDownloaded(event);
                    break;
                }
                case ARTIFACT_DOWNLOADING: {
                    listener.artifactDownloading(event);
                    break;
                }
                case ARTIFACT_INSTALLED: {
                    listener.artifactInstalled(event);
                    break;
                }
                case ARTIFACT_INSTALLING: {
                    listener.artifactInstalling(event);
                    break;
                }
                case ARTIFACT_RESOLVED: {
                    listener.artifactResolved(event);
                    break;
                }
                case ARTIFACT_RESOLVING: {
                    listener.artifactResolving(event);
                    break;
                }
                case METADATA_DEPLOYED: {
                    listener.metadataDeployed(event);
                    break;
                }
                case METADATA_DEPLOYING: {
                    listener.metadataDeploying(event);
                    break;
                }
                case METADATA_DOWNLOADED: {
                    listener.metadataDownloaded(event);
                    break;
                }
                case METADATA_DOWNLOADING: {
                    listener.metadataDownloading(event);
                    break;
                }
                case METADATA_INSTALLED: {
                    listener.metadataInstalled(event);
                    break;
                }
                case METADATA_INSTALLING: {
                    listener.metadataInstalling(event);
                    break;
                }
                case METADATA_INVALID: {
                    listener.metadataInvalid(event);
                    break;
                }
                case METADATA_RESOLVED: {
                    listener.metadataResolved(event);
                    break;
                }
                case METADATA_RESOLVING: {
                    listener.metadataResolving(event);
                    break;
                }
                default: {
                    throw new IllegalStateException("unknown repository event type " + (Object)((Object)event.getType()));
                }
            }
        }
        catch (Exception | LinkageError e) {
            this.logError(e, listener);
        }
    }

    private void logError(Throwable e, Object listener) {
        LOGGER.warn("Failed to dispatch repository event to {}", (Object)listener.getClass().getCanonicalName(), (Object)e);
    }
}

