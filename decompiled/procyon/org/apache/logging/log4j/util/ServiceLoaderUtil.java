// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.ServiceConfigurationError;
import java.util.function.Consumer;
import java.util.Iterator;
import java.util.Spliterators;
import java.util.Collection;
import java.util.Spliterator;
import java.util.stream.StreamSupport;
import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Stream;
import org.apache.logging.log4j.Logger;
import java.util.ServiceLoader;

@InternalApi
public final class ServiceLoaderUtil
{
    private static final int MAX_BROKEN_SERVICES = 8;
    
    private ServiceLoaderUtil() {
    }
    
    public static <S> Stream<S> safeStream(final Class<S> serviceType, final ServiceLoader<? extends S> serviceLoader, final Logger logger) {
        Objects.requireNonNull(serviceLoader, "serviceLoader");
        final Collection<Class<?>> classes = new HashSet<Class<?>>();
        final Stream<S> services = StreamSupport.stream(new ServiceLoaderSpliterator<S>(serviceType, serviceLoader, logger, null), false);
        final Class<?> callerClass = StackLocatorUtil.getCallerClass(2);
        final Stream<S> allServices = (OsgiServiceLocator.isAvailable() && callerClass != null) ? Stream.concat((Stream<? extends S>)services, (Stream<? extends S>)OsgiServiceLocator.loadServices((Class<? extends T>)serviceType, callerClass, logger)) : services;
        return allServices.filter(service -> classes.add(service.getClass()));
    }
    
    private static final class ServiceLoaderSpliterator<S> extends Spliterators.AbstractSpliterator<S>
    {
        private final String serviceName;
        private final Iterator<? extends S> serviceIterator;
        private final Logger logger;
        
        private ServiceLoaderSpliterator(final Class<S> serviceType, final Iterable<? extends S> serviceLoader, final Logger logger) {
            super(Long.MAX_VALUE, 1296);
            this.serviceName = serviceType.getName();
            this.serviceIterator = serviceLoader.iterator();
            this.logger = logger;
        }
        
        @Override
        public boolean tryAdvance(final Consumer<? super S> action) {
            int i = 8;
            while (i-- > 0) {
                try {
                    if (this.serviceIterator.hasNext()) {
                        action.accept((Object)this.serviceIterator.next());
                        return true;
                    }
                    continue;
                }
                catch (final ServiceConfigurationError | LinkageError e) {
                    this.logger.warn("Unable to load implementation for service {}", this.serviceName, e);
                    continue;
                }
                catch (final Exception e2) {
                    this.logger.warn("Unexpected exception  while loading implementation for service {}", this.serviceName, e2);
                    throw e2;
                }
                break;
            }
            return false;
        }
    }
}
