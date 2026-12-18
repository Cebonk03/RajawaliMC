// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.impl;

import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.util.LoaderUtil;
import org.apache.logging.log4j.core.context.internal.GarbageFreeSortedArrayThreadContextMap;
import org.apache.logging.log4j.spi.DefaultThreadContextMap;
import org.apache.logging.log4j.spi.NoOpThreadContextMap;
import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.spi.ThreadContextMap;
import org.apache.logging.log4j.spi.LoggerContextFactory;
import org.apache.logging.log4j.util.Lazy;
import org.apache.logging.log4j.Logger;
import aQute.bnd.annotation.spi.ServiceProvider;
import org.jspecify.annotations.NullMarked;
import org.apache.logging.log4j.spi.Provider;

@NullMarked
@ServiceProvider(value = Provider.class, resolution = "optional")
public class Log4jProvider extends Provider
{
    private static final String NO_OP_CONTEXT_MAP = "NoOp";
    private static final String WEB_APP_CONTEXT_MAP = "WebApp";
    private static final String GARBAGE_FREE_CONTEXT_MAP = "GarbageFree";
    private static final String DISABLE_CONTEXT_MAP = "log4j2.disableThreadContextMap";
    private static final String DISABLE_THREAD_CONTEXT = "log4j2.disableThreadContext";
    private static final String THREAD_CONTEXT_MAP_PROPERTY = "log4j2.threadContextMap";
    private static final String GC_FREE_THREAD_CONTEXT_PROPERTY = "log4j2.garbagefree.threadContextMap";
    private static final String WEB_APP_CLASS_NAME = "org.apache.logging.log4j.spi.DefaultThreadContextMap";
    private static final String GARBAGE_FREE_CLASS_NAME = "org.apache.logging.log4j.core.context.internal.GarbageFreeSortedArrayThreadContextMap";
    private static final Logger LOGGER;
    private final Lazy<LoggerContextFactory> loggerContextFactoryLazy;
    private final Lazy<ThreadContextMap> threadContextMapLazy;
    
    public Log4jProvider() {
        super(10, "2.6.0", Log4jContextFactory.class);
        this.loggerContextFactoryLazy = (Lazy<LoggerContextFactory>)Lazy.lazy(Log4jContextFactory::new);
        this.threadContextMapLazy = Lazy.lazy(this::createThreadContextMap);
    }
    
    @Override
    public LoggerContextFactory getLoggerContextFactory() {
        return this.loggerContextFactoryLazy.get();
    }
    
    @Override
    public ThreadContextMap getThreadContextMapInstance() {
        return this.threadContextMapLazy.get();
    }
    
    private ThreadContextMap createThreadContextMap() {
        final PropertiesUtil props = PropertiesUtil.getProperties();
        if (props.getBooleanProperty("log4j2.disableThreadContextMap") || props.getBooleanProperty("log4j2.disableThreadContext")) {
            return NoOpThreadContextMap.INSTANCE;
        }
        String threadContextMapClass = props.getStringProperty("log4j2.threadContextMap");
        if (threadContextMapClass == null) {
            threadContextMapClass = (props.getBooleanProperty("log4j2.garbagefree.threadContextMap") ? "GarbageFree" : "WebApp");
        }
        final String s = threadContextMapClass;
        switch (s) {
            case "NoOp": {
                return NoOpThreadContextMap.INSTANCE;
            }
            case "WebApp":
            case "org.apache.logging.log4j.spi.DefaultThreadContextMap": {
                return new DefaultThreadContextMap();
            }
            case "org.apache.logging.log4j.spi.GarbageFreeSortedArrayThreadContextMap":
            case "GarbageFree":
            case "org.apache.logging.log4j.core.context.internal.GarbageFreeSortedArrayThreadContextMap": {
                return (ThreadContextMap)new GarbageFreeSortedArrayThreadContextMap();
            }
            default: {
                try {
                    return LoaderUtil.newCheckedInstanceOf(threadContextMapClass, ThreadContextMap.class);
                }
                catch (final Exception e) {
                    Log4jProvider.LOGGER.error("Unable to create instance of class {}.", threadContextMapClass, e);
                    Log4jProvider.LOGGER.warn("Falling back to {}.", NoOpThreadContextMap.class.getName());
                    return NoOpThreadContextMap.INSTANCE;
                }
                break;
            }
        }
    }
    
    void resetThreadContextMap() {
        this.threadContextMapLazy.set(null);
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
