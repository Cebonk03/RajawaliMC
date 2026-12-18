// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.impl;

import org.apache.logging.log4j.spi.ReadOnlyThreadContextMap;
import org.apache.logging.log4j.spi.CopyOnWrite;
import org.apache.logging.log4j.spi.DefaultThreadContextMap;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.util.LoaderUtil;
import org.apache.logging.log4j.core.ContextDataInjector;

public class ContextDataInjectorFactory
{
    private static final String CONTEXT_DATA_INJECTOR_PROPERTY = "log4j2.ContextDataInjector";
    
    public static ContextDataInjector createInjector() {
        try {
            return LoaderUtil.newCheckedInstanceOfProperty("log4j2.ContextDataInjector", ContextDataInjector.class, ContextDataInjectorFactory::createDefaultInjector);
        }
        catch (final ReflectiveOperationException e) {
            StatusLogger.getLogger().warn("Could not create ContextDataInjector: {}", e.getMessage(), e);
            return createDefaultInjector();
        }
    }
    
    private static ContextDataInjector createDefaultInjector() {
        final ReadOnlyThreadContextMap threadContextMap = ThreadContext.getThreadContextMap();
        if (threadContextMap instanceof DefaultThreadContextMap || threadContextMap == null) {
            return new ThreadContextDataInjector.ForDefaultThreadContextMap();
        }
        if (threadContextMap instanceof CopyOnWrite) {
            return (ContextDataInjector)new ThreadContextDataInjector.ForCopyOnWriteThreadContextMap();
        }
        return (ContextDataInjector)new ThreadContextDataInjector.ForGarbageFreeThreadContextMap();
    }
}
