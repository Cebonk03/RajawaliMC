// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.filter;

import java.util.Iterator;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Inject;
import java.util.Objects;
import java.util.HashMap;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilterSource;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;

@Singleton
@Named
public final class DefaultRemoteRepositoryFilterManager implements RemoteRepositoryFilterManager
{
    private static final String INSTANCE_KEY;
    private final Map<String, RemoteRepositoryFilterSource> sources;
    
    @Deprecated
    public DefaultRemoteRepositoryFilterManager() {
        this.sources = new HashMap<String, RemoteRepositoryFilterSource>();
    }
    
    @Inject
    public DefaultRemoteRepositoryFilterManager(final Map<String, RemoteRepositoryFilterSource> sources) {
        this.sources = Objects.requireNonNull(sources);
    }
    
    @Override
    public RemoteRepositoryFilter getRemoteRepositoryFilter(final RepositorySystemSession session) {
        return (RemoteRepositoryFilter)session.getData().computeIfAbsent((Object)DefaultRemoteRepositoryFilterManager.INSTANCE_KEY, () -> {
            final HashMap filters = new HashMap<String, RemoteRepositoryFilter>();
            this.sources.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<String, RemoteRepositoryFilterSource> entry = iterator.next();
                final RemoteRepositoryFilter filter = entry.getValue().getRemoteRepositoryFilter(session);
                if (filter != null) {
                    filters.put(entry.getKey(), filter);
                }
            }
            if (!filters.isEmpty()) {
                return new DefaultRemoteRepositoryFilterManager.Participants((Map)filters, (DefaultRemoteRepositoryFilterManager.DefaultRemoteRepositoryFilterManager$1)null);
            }
            else {
                return null;
            }
        });
    }
    
    static {
        INSTANCE_KEY = DefaultRemoteRepositoryFilterManager.class.getName() + ".instance";
    }
}
