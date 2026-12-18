// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.legacy;

import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Objects;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.SyncContextFactory;

@Singleton
@Named
@Deprecated
public final class DefaultSyncContextFactory implements SyncContextFactory, Service
{
    private org.eclipse.aether.spi.synccontext.SyncContextFactory delegate;
    
    @Deprecated
    public DefaultSyncContextFactory() {
    }
    
    @Inject
    public DefaultSyncContextFactory(final org.eclipse.aether.spi.synccontext.SyncContextFactory delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.delegate = Objects.requireNonNull((org.eclipse.aether.spi.synccontext.SyncContextFactory)locator.getService((Class<T>)org.eclipse.aether.spi.synccontext.SyncContextFactory.class));
    }
    
    @Override
    public SyncContext newInstance(final RepositorySystemSession session, final boolean shared) {
        Objects.requireNonNull(session, "session cannot be null");
        return this.delegate.newInstance(session, shared);
    }
}
