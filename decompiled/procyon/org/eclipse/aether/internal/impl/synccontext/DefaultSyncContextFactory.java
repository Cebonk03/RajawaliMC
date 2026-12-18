// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext;

import org.eclipse.aether.internal.impl.synccontext.named.NamedLockFactoryAdapter;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Objects;
import org.eclipse.aether.internal.impl.synccontext.named.NamedLockFactoryAdapterFactory;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;

@Singleton
@Named
public final class DefaultSyncContextFactory implements SyncContextFactory, Service
{
    private static final String ADAPTER_KEY;
    private NamedLockFactoryAdapterFactory namedLockFactoryAdapterFactory;
    
    @Inject
    public DefaultSyncContextFactory(final NamedLockFactoryAdapterFactory namedLockFactoryAdapterFactory) {
        this.namedLockFactoryAdapterFactory = Objects.requireNonNull(namedLockFactoryAdapterFactory);
    }
    
    @Deprecated
    public DefaultSyncContextFactory() {
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.namedLockFactoryAdapterFactory = Objects.requireNonNull((NamedLockFactoryAdapterFactory)locator.getService((Class<T>)NamedLockFactoryAdapterFactory.class));
    }
    
    @Override
    public SyncContext newInstance(final RepositorySystemSession session, final boolean shared) {
        Objects.requireNonNull(session, "session cannot be null");
        final NamedLockFactoryAdapter adapter = (NamedLockFactoryAdapter)session.getData().computeIfAbsent((Object)DefaultSyncContextFactory.ADAPTER_KEY, () -> this.namedLockFactoryAdapterFactory.getAdapter(session));
        return adapter.newInstance(session, shared);
    }
    
    static {
        ADAPTER_KEY = DefaultSyncContextFactory.class.getName() + ".adapter";
    }
}
