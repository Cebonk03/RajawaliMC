/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.synccontext.legacy;

import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.impl.SyncContextFactory;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;

@Singleton
@Named
@Deprecated
public final class DefaultSyncContextFactory
implements SyncContextFactory,
Service {
    private org.eclipse.aether.spi.synccontext.SyncContextFactory delegate;
    private static transient /* synthetic */ String RfIzFAoiPm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public DefaultSyncContextFactory() {
    }

    @Inject
    public DefaultSyncContextFactory(org.eclipse.aether.spi.synccontext.SyncContextFactory delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public void initService(ServiceLocator locator) {
        this.delegate = Objects.requireNonNull(locator.getService(org.eclipse.aether.spi.synccontext.SyncContextFactory.class));
    }

    @Override
    public SyncContext newInstance(RepositorySystemSession session, boolean shared) {
        Objects.requireNonNull(session, "session cannot be null");
        return this.delegate.newInstance(session, shared);
    }
}

