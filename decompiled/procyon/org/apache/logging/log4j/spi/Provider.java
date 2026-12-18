// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.spi;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Objects;
import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.simple.SimpleLoggerContextFactory;
import org.apache.logging.log4j.util.LoaderUtil;
import java.util.Properties;
import java.lang.ref.WeakReference;
import java.net.URL;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class Provider
{
    protected static final String CURRENT_VERSION = "2.6.0";
    @Deprecated
    public static final String FACTORY_PRIORITY = "FactoryPriority";
    @Deprecated
    public static final String THREAD_CONTEXT_MAP = "ThreadContextMap";
    @Deprecated
    public static final String LOGGER_CONTEXT_FACTORY = "LoggerContextFactory";
    public static final String PROVIDER_PROPERTY_NAME = "log4j.provider";
    private static final String DISABLE_CONTEXT_MAP = "log4j2.disableThreadContextMap";
    private static final String DISABLE_THREAD_CONTEXT = "log4j2.disableThreadContext";
    private static final int DEFAULT_PRIORITY = -1;
    private static final Logger LOGGER;
    private final int priority;
    @Deprecated
    private final String className;
    private final Class<? extends LoggerContextFactory> loggerContextFactoryClass;
    @Deprecated
    private final String threadContextMap;
    private final Class<? extends ThreadContextMap> threadContextMapClass;
    private final String versions;
    @Deprecated
    private final URL url;
    @Deprecated
    private final WeakReference<ClassLoader> classLoader;
    
    @Deprecated
    public Provider(final Properties props, final URL url, final ClassLoader classLoader) {
        this.url = url;
        this.classLoader = new WeakReference<ClassLoader>(classLoader);
        final String weight = props.getProperty("FactoryPriority");
        this.priority = ((weight == null) ? -1 : Integer.parseInt(weight));
        this.className = props.getProperty("LoggerContextFactory");
        this.threadContextMap = props.getProperty("ThreadContextMap");
        this.loggerContextFactoryClass = null;
        this.threadContextMapClass = null;
        this.versions = null;
    }
    
    public Provider(final Integer priority, final String versions) {
        this(priority, versions, null, null);
    }
    
    public Provider(final Integer priority, final String versions, final Class<? extends LoggerContextFactory> loggerContextFactoryClass) {
        this(priority, versions, loggerContextFactoryClass, null);
    }
    
    public Provider(final Integer priority, final String versions, final Class<? extends LoggerContextFactory> loggerContextFactoryClass, final Class<? extends ThreadContextMap> threadContextMapClass) {
        this.priority = ((priority != null) ? priority : -1);
        this.versions = versions;
        this.loggerContextFactoryClass = loggerContextFactoryClass;
        this.threadContextMapClass = threadContextMapClass;
        this.className = null;
        this.threadContextMap = null;
        this.url = null;
        this.classLoader = new WeakReference<ClassLoader>(null);
    }
    
    public String getVersions() {
        return (this.versions != null) ? this.versions : "";
    }
    
    public Integer getPriority() {
        return this.priority;
    }
    
    public String getClassName() {
        return (this.loggerContextFactoryClass != null) ? this.loggerContextFactoryClass.getName() : this.className;
    }
    
    public Class<? extends LoggerContextFactory> loadLoggerContextFactory() {
        if (this.loggerContextFactoryClass != null) {
            return this.loggerContextFactoryClass;
        }
        final String className = this.getClassName();
        final ClassLoader loader = this.classLoader.get();
        if (loader == null || className == null) {
            return null;
        }
        try {
            final Class<?> clazz = loader.loadClass(className);
            if (LoggerContextFactory.class.isAssignableFrom(clazz)) {
                return clazz.asSubclass(LoggerContextFactory.class);
            }
            Provider.LOGGER.error("Class {} specified in {} does not extend {}", className, this.getUrl(), LoggerContextFactory.class.getName());
        }
        catch (final Exception e) {
            Provider.LOGGER.error("Unable to create class {} specified in {}", className, this.getUrl(), e);
        }
        return null;
    }
    
    public LoggerContextFactory getLoggerContextFactory() {
        final Class<? extends LoggerContextFactory> implementation = this.loadLoggerContextFactory();
        if (implementation != null) {
            try {
                return LoaderUtil.newInstanceOf(implementation);
            }
            catch (final ReflectiveOperationException e) {
                Provider.LOGGER.error("Failed to instantiate logger context factory {}.", implementation.getName(), e);
            }
        }
        Provider.LOGGER.error("Falling back to simple logger context factory: {}", SimpleLoggerContextFactory.class.getName());
        return (LoggerContextFactory)SimpleLoggerContextFactory.INSTANCE;
    }
    
    public String getThreadContextMap() {
        return (this.threadContextMapClass != null) ? this.threadContextMapClass.getName() : this.threadContextMap;
    }
    
    public Class<? extends ThreadContextMap> loadThreadContextMap() {
        if (this.threadContextMapClass != null) {
            return this.threadContextMapClass;
        }
        final String threadContextMap = this.getThreadContextMap();
        final ClassLoader loader = this.classLoader.get();
        if (loader == null || threadContextMap == null) {
            return null;
        }
        try {
            final Class<?> clazz = loader.loadClass(threadContextMap);
            if (ThreadContextMap.class.isAssignableFrom(clazz)) {
                return clazz.asSubclass(ThreadContextMap.class);
            }
            Provider.LOGGER.error("Class {} specified in {} does not extend {}", threadContextMap, this.getUrl(), ThreadContextMap.class.getName());
        }
        catch (final Exception e) {
            Provider.LOGGER.error("Unable to load class {} specified in {}", threadContextMap, this.url, e);
        }
        return null;
    }
    
    public ThreadContextMap getThreadContextMapInstance() {
        final Class<? extends ThreadContextMap> implementation = this.loadThreadContextMap();
        if (implementation != null) {
            try {
                return LoaderUtil.newInstanceOf(implementation);
            }
            catch (final ReflectiveOperationException e) {
                Provider.LOGGER.error("Failed to instantiate logger context factory {}.", implementation.getName(), e);
            }
        }
        final PropertiesUtil props = PropertiesUtil.getProperties();
        return (props.getBooleanProperty("log4j2.disableThreadContextMap") || props.getBooleanProperty("log4j2.disableThreadContext")) ? NoOpThreadContextMap.INSTANCE : new DefaultThreadContextMap();
    }
    
    @Deprecated
    public URL getUrl() {
        return this.url;
    }
    
    @Override
    public String toString() {
        final StringBuilder result = new StringBuilder("Provider '").append(this.getClass().getName()).append("'");
        if (this.priority != -1) {
            result.append("\n\tpriority = ").append(this.priority);
        }
        final String threadContextMap = this.getThreadContextMap();
        if (threadContextMap != null) {
            result.append("\n\tthreadContextMap = ").append(threadContextMap);
        }
        final String loggerContextFactory = this.getClassName();
        if (loggerContextFactory != null) {
            result.append("\n\tloggerContextFactory = ").append(loggerContextFactory);
        }
        if (this.url != null) {
            result.append("\n\turl = ").append(this.url);
        }
        if (Provider.class.equals(this.getClass())) {
            final ClassLoader loader = this.classLoader.get();
            if (loader == null) {
                result.append("\n\tclassLoader = null or not reachable");
            }
            else {
                result.append("\n\tclassLoader = ").append(loader);
            }
        }
        return result.toString();
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Provider) {
            final Provider provider = (Provider)o;
            return Objects.equals(this.priority, provider.priority) && Objects.equals(this.className, provider.className) && Objects.equals(this.loggerContextFactoryClass, provider.loggerContextFactoryClass) && Objects.equals(this.versions, provider.versions);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.priority, this.className, this.loggerContextFactoryClass, this.versions);
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
