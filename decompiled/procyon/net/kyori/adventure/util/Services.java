// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.util;

import net.kyori.adventure.internal.properties.AdventureProperties;
import java.util.Collections;
import java.util.ServiceConfigurationError;
import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;

public final class Services
{
    private static final boolean SERVICE_LOAD_FAILURES_ARE_FATAL;
    
    private Services() {
    }
    
    @NotNull
    public static <P> Optional<P> service(@NotNull final Class<P> type) {
        final ServiceLoader<P> loader = Services0.loader(type);
        final Iterator<P> it = loader.iterator();
        while (it.hasNext()) {
            P instance;
            try {
                instance = it.next();
            }
            catch (final Throwable t) {
                if (Services.SERVICE_LOAD_FAILURES_ARE_FATAL) {
                    throw new IllegalStateException("Encountered an exception loading service " + type, t);
                }
                continue;
            }
            if (it.hasNext()) {
                throw new IllegalStateException("Expected to find one service " + type + ", found multiple");
            }
            return Optional.of(instance);
        }
        return Optional.empty();
    }
    
    @NotNull
    public static <P> Optional<P> serviceWithFallback(@NotNull final Class<P> type) {
        final ServiceLoader<P> loader = Services0.loader(type);
        final Iterator<P> it = loader.iterator();
        P firstFallback = null;
        while (it.hasNext()) {
            P instance;
            try {
                instance = it.next();
            }
            catch (final Throwable t) {
                if (Services.SERVICE_LOAD_FAILURES_ARE_FATAL) {
                    throw new IllegalStateException("Encountered an exception loading service " + type, t);
                }
                continue;
            }
            if (!(instance instanceof Services.Fallback)) {
                return Optional.of(instance);
            }
            if (firstFallback != null) {
                continue;
            }
            firstFallback = instance;
        }
        return Optional.ofNullable(firstFallback);
    }
    
    public static <P> Set<P> services(final Class<? extends P> clazz) {
        final ServiceLoader<? extends P> loader = Services0.loader(clazz);
        final Set<P> providers = new HashSet<P>();
        final Iterator<? extends P> it = loader.iterator();
        while (it.hasNext()) {
            P instance;
            try {
                instance = (P)it.next();
            }
            catch (final ServiceConfigurationError ex) {
                if (Services.SERVICE_LOAD_FAILURES_ARE_FATAL) {
                    throw new IllegalStateException("Encountered an exception loading a provider for " + clazz + ": ", ex);
                }
                continue;
            }
            providers.add(instance);
        }
        return Collections.unmodifiableSet((Set<? extends P>)providers);
    }
    
    static {
        SERVICE_LOAD_FAILURES_ARE_FATAL = Boolean.TRUE.equals(AdventureProperties.SERVICE_LOAD_FAILURES_ARE_FATAL.value());
    }
}
