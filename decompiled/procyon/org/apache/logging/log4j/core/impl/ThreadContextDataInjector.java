// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.impl;

import org.apache.logging.log4j.spi.ReadOnlyThreadContextMap;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.util.ReadOnlyStringMap;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import org.apache.logging.log4j.core.ContextDataInjector;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.util.StringMap;
import org.apache.logging.log4j.core.config.Property;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.Objects;
import org.apache.logging.log4j.util.ServiceLoaderUtil;
import java.util.ServiceLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.util.ContextDataProvider;
import aQute.bnd.annotation.spi.ServiceConsumer;

@ServiceConsumer(value = ContextDataProvider.class, resolution = "optional", cardinality = "multiple")
public class ThreadContextDataInjector
{
    private static final Logger LOGGER;
    public static Collection<ContextDataProvider> contextDataProviders;
    private static final List<ContextDataProvider> SERVICE_PROVIDERS;
    
    @Deprecated
    public static void initServiceProviders() {
    }
    
    private static List<ContextDataProvider> getServiceProviders() {
        final List<ContextDataProvider> providers = new ArrayList<ContextDataProvider>();
        final Stream<ContextDataProvider> safeStream = ServiceLoaderUtil.safeStream(ContextDataProvider.class, (ServiceLoader<? extends ContextDataProvider>)ServiceLoader.load((Class<? extends S>)ContextDataProvider.class, ThreadContextDataInjector.class.getClassLoader()), ThreadContextDataInjector.LOGGER);
        final List<ContextDataProvider> obj = providers;
        Objects.requireNonNull((ArrayList)obj);
        safeStream.forEach(obj::add);
        return Collections.unmodifiableList((List<? extends ContextDataProvider>)providers);
    }
    
    public static void copyProperties(final List<Property> properties, final StringMap result) {
        if (properties != null) {
            for (int i = 0; i < properties.size(); ++i) {
                final Property prop = properties.get(i);
                result.putValue(prop.getName(), prop.getValue());
            }
        }
    }
    
    private static List<ContextDataProvider> getProviders() {
        final List<ContextDataProvider> providers = new ArrayList<ContextDataProvider>(ThreadContextDataInjector.contextDataProviders.size() + ThreadContextDataInjector.SERVICE_PROVIDERS.size());
        providers.addAll(ThreadContextDataInjector.contextDataProviders);
        providers.addAll(ThreadContextDataInjector.SERVICE_PROVIDERS);
        return providers;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        ThreadContextDataInjector.contextDataProviders = new ConcurrentLinkedDeque<ContextDataProvider>();
        SERVICE_PROVIDERS = getServiceProviders();
    }
    
    private abstract static class AbstractContextDataInjector implements ContextDataInjector
    {
        final List<ContextDataProvider> providers;
        
        AbstractContextDataInjector() {
            this.providers = getProviders();
        }
        
        @Override
        public Object getValue(final String key) {
            for (final ContextDataProvider provider : this.providers) {
                final Object value = provider.getValue(key);
                if (value != null) {
                    return value;
                }
            }
            return null;
        }
    }
    
    public static class ForDefaultThreadContextMap extends AbstractContextDataInjector
    {
        @Override
        public StringMap injectContextData(final List<Property> props, final StringMap ignore) {
            Map<String, String> copy;
            if (this.providers.size() == 1) {
                copy = this.providers.get(0).supplyContextData();
            }
            else {
                copy = new HashMap<String, String>();
                for (final ContextDataProvider provider : this.providers) {
                    copy.putAll(provider.supplyContextData());
                }
            }
            if (props == null || props.isEmpty()) {
                return (StringMap)(copy.isEmpty() ? ContextDataFactory.emptyFrozenContextData() : frozenStringMap(copy));
            }
            final StringMap result = (StringMap)new JdkMapAdapterStringMap((Map)new HashMap(copy), false);
            for (int i = 0; i < props.size(); ++i) {
                final Property prop = props.get(i);
                if (!copy.containsKey(prop.getName())) {
                    result.putValue(prop.getName(), prop.getValue());
                }
            }
            result.freeze();
            return result;
        }
        
        private static JdkMapAdapterStringMap frozenStringMap(final Map<String, String> copy) {
            return new JdkMapAdapterStringMap((Map)copy, true);
        }
        
        @Override
        public ReadOnlyStringMap rawContextData() {
            final ReadOnlyThreadContextMap map = ThreadContext.getThreadContextMap();
            if (map != null) {
                return map.getReadOnlyContextData();
            }
            final Map<String, String> copy = ThreadContext.getImmutableContext();
            return (ReadOnlyStringMap)(copy.isEmpty() ? ContextDataFactory.emptyFrozenContextData() : new JdkMapAdapterStringMap((Map)copy, true));
        }
    }
}
