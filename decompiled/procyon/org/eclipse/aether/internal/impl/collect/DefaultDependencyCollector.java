// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.collect;

import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.internal.impl.collect.df.DfDependencyCollector;
import org.eclipse.aether.internal.impl.collect.bf.BfDependencyCollector;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.DependencyCollector;

@Singleton
@Named
public class DefaultDependencyCollector implements DependencyCollector, Service
{
    private static final String CONFIG_PROP_COLLECTOR_IMPL = "aether.dependencyCollector.impl";
    private static final String DEFAULT_COLLECTOR_IMPL = "df";
    private final Map<String, DependencyCollectorDelegate> delegates;
    
    @Deprecated
    public DefaultDependencyCollector() {
        this.delegates = new HashMap<String, DependencyCollectorDelegate>();
    }
    
    @Inject
    public DefaultDependencyCollector(final Map<String, DependencyCollectorDelegate> delegates) {
        this.delegates = Objects.requireNonNull(delegates);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        final BfDependencyCollector bf = new BfDependencyCollector();
        bf.initService(locator);
        final DfDependencyCollector df = new DfDependencyCollector();
        df.initService(locator);
        this.delegates.put("bf", bf);
        this.delegates.put("df", df);
    }
    
    @Override
    public CollectResult collectDependencies(final RepositorySystemSession session, final CollectRequest request) throws DependencyCollectionException {
        final String delegateName = ConfigUtils.getString(session, "df", "aether.dependencyCollector.impl");
        final DependencyCollectorDelegate delegate = this.delegates.get(delegateName);
        if (delegate == null) {
            throw new IllegalArgumentException("Unknown collector impl: '" + delegateName + "', known implementations are " + this.delegates.keySet());
        }
        return delegate.collectDependencies(session, request);
    }
}
