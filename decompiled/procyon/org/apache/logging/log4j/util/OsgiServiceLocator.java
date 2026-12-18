// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import org.osgi.framework.wiring.BundleRevision;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Bundle;
import java.util.function.Function;
import org.osgi.framework.FrameworkUtil;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.Objects;
import java.util.stream.Stream;
import java.lang.invoke.MethodHandles;
import org.apache.logging.log4j.Logger;

public class OsgiServiceLocator
{
    private static final Logger LOGGER;
    private static final boolean OSGI_AVAILABLE;
    
    private static boolean checkOsgiAvailable() {
        try {
            final Class<?> clazz = Class.forName("org.osgi.framework.FrameworkUtil");
            return clazz.getMethod("getBundle", Class.class).invoke(null, OsgiServiceLocator.class) != null;
        }
        catch (final ClassNotFoundException | NoSuchMethodException | LinkageError e) {
            return false;
        }
        catch (final Throwable error) {
            OsgiServiceLocator.LOGGER.error("Unknown error checking OSGI environment.", error);
            return false;
        }
    }
    
    public static boolean isAvailable() {
        return OsgiServiceLocator.OSGI_AVAILABLE;
    }
    
    public static <T> Stream<T> loadServices(final Class<T> serviceType, final MethodHandles.Lookup lookup) {
        return loadServices(serviceType, lookup, true);
    }
    
    public static <T> Stream<T> loadServices(final Class<T> serviceType, final MethodHandles.Lookup lookup, final boolean verbose) {
        final Class<?> lookupClass = Objects.requireNonNull(lookup, "lookup").lookupClass();
        return loadServices(serviceType, lookupClass, StatusLogger.getLogger());
    }
    
    static <T> Stream<T> loadServices(final Class<T> serviceType, final Class<?> callerClass, final Logger logger) {
        final Bundle bundle = FrameworkUtil.getBundle((Class)callerClass);
        if (bundle != null && !isFragment(bundle)) {
            final BundleContext ctx = bundle.getBundleContext();
            if (ctx == null) {
                final String message = "Unable to load OSGi services for service {}: bundle {} (state {}) does not have a valid BundleContext";
                final Supplier[] paramSuppliers = new Supplier[3];
                final int n = 0;
                Objects.requireNonNull(serviceType);
                paramSuppliers[n] = serviceType::getName;
                final int n2 = 1;
                final Bundle obj = bundle;
                Objects.requireNonNull(obj);
                paramSuppliers[n2] = obj::getSymbolicName;
                paramSuppliers[2] = (() -> {
                    switch (bundle.getState()) {
                        case 1: {
                            return "UNINSTALLED";
                        }
                        case 2: {
                            return "INSTALLED";
                        }
                        case 4: {
                            return "RESOLVED";
                        }
                        case 8: {
                            return "STARTING";
                        }
                        case 16: {
                            return "STOPPING";
                        }
                        case 32: {
                            return "ACTIVE";
                        }
                        default: {
                            return "UNKNOWN";
                        }
                    }
                });
                logger.warn(message, (Supplier<?>[])paramSuppliers);
            }
            else {
                try {
                    final Stream stream = ctx.getServiceReferences((Class)serviceType, (String)null).stream();
                    final BundleContext obj2 = ctx;
                    Objects.requireNonNull(obj2);
                    return stream.map(obj2::getService);
                }
                catch (final Exception e) {
                    logger.error("Unable to load OSGI services for service {}", serviceType, e);
                }
            }
        }
        return Stream.empty();
    }
    
    private static boolean isFragment(final Bundle bundle) {
        try {
            return (((BundleRevision)bundle.adapt((Class)BundleRevision.class)).getTypes() & 0x1) != 0x0;
        }
        catch (final SecurityException ignored) {
            return false;
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        OSGI_AVAILABLE = checkOsgiAvailable();
    }
}
