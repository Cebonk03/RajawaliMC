package org.eclipse.aether.internal.impl.collect;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.impl.DependencyCollector;
import org.eclipse.aether.internal.impl.collect.bf.BfDependencyCollector;
import org.eclipse.aether.internal.impl.collect.df.DfDependencyCollector;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.util.ConfigUtils;

@Singleton
@Named
public class DefaultDependencyCollector implements DependencyCollector, Service {
   private static final String CONFIG_PROP_COLLECTOR_IMPL = "aether.dependencyCollector.impl";
   private static final String DEFAULT_COLLECTOR_IMPL = "df";
   private final Map<String, DependencyCollectorDelegate> delegates;

   @Deprecated
   public DefaultDependencyCollector() {
      this.delegates = new HashMap<>();
   }

   @Inject
   public DefaultDependencyCollector(Map<String, DependencyCollectorDelegate> delegates) {
      this.delegates = Objects.requireNonNull(delegates);
   }

   @Override
   public void initService(ServiceLocator locator) {
      BfDependencyCollector bf = new BfDependencyCollector();
      bf.initService(locator);
      DfDependencyCollector df = new DfDependencyCollector();
      df.initService(locator);
      this.delegates.put("bf", bf);
      this.delegates.put("df", df);
   }

   @Override
   public CollectResult collectDependencies(RepositorySystemSession session, CollectRequest request) throws DependencyCollectionException {
      String delegateName = ConfigUtils.getString(session, "df", "aether.dependencyCollector.impl");
      DependencyCollectorDelegate delegate = this.delegates.get(delegateName);
      if (delegate == null) {
         throw new IllegalArgumentException("Unknown collector impl: '" + delegateName + "', known implementations are " + this.delegates.keySet());
      } else {
         return delegate.collectDependencies(session, request);
      }
   }
}
