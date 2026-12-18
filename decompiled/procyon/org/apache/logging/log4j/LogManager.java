// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j;

import org.apache.logging.log4j.internal.LogManagerStatus;
import org.apache.logging.log4j.util.ProviderUtil;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.message.MessageFactory;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;
import org.apache.logging.log4j.util.StackLocatorUtil;
import org.apache.logging.log4j.spi.Terminable;
import java.net.URI;
import org.apache.logging.log4j.simple.SimpleLoggerContextFactory;
import org.apache.logging.log4j.spi.LoggerContext;
import org.apache.logging.log4j.spi.LoggerContextFactory;

public class LogManager
{
    @Deprecated
    public static final String FACTORY_PROPERTY_NAME = "log4j2.loggerContextFactory";
    public static final String ROOT_LOGGER_NAME = "";
    private static final Logger LOGGER;
    private static final String FQCN;
    private static volatile LoggerContextFactory factory;
    
    protected LogManager() {
    }
    
    public static boolean exists(final String name) {
        return getContext().hasLogger(name);
    }
    
    public static LoggerContext getContext() {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, null, null, true);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, (ClassLoader)null, (Object)null, true);
        }
    }
    
    public static LoggerContext getContext(final boolean currentContext) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, null, null, currentContext, null, null);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, (ClassLoader)null, (Object)null, currentContext, (URI)null, (String)null);
        }
    }
    
    public static LoggerContext getContext(final ClassLoader loader, final boolean currentContext) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, loader, null, currentContext);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, loader, (Object)null, currentContext);
        }
    }
    
    public static LoggerContext getContext(final ClassLoader loader, final boolean currentContext, final Object externalContext) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, loader, externalContext, currentContext);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, loader, externalContext, currentContext);
        }
    }
    
    public static LoggerContext getContext(final ClassLoader loader, final boolean currentContext, final URI configLocation) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, loader, null, currentContext, configLocation, null);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, loader, (Object)null, currentContext, configLocation, (String)null);
        }
    }
    
    public static LoggerContext getContext(final ClassLoader loader, final boolean currentContext, final Object externalContext, final URI configLocation) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, loader, externalContext, currentContext, configLocation, null);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, loader, externalContext, currentContext, configLocation, (String)null);
        }
    }
    
    public static LoggerContext getContext(final ClassLoader loader, final boolean currentContext, final Object externalContext, final URI configLocation, final String name) {
        try {
            return LogManager.factory.getContext(LogManager.FQCN, loader, externalContext, currentContext, configLocation, name);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(LogManager.FQCN, loader, externalContext, currentContext, configLocation, name);
        }
    }
    
    protected static LoggerContext getContext(final String fqcn, final boolean currentContext) {
        try {
            return LogManager.factory.getContext(fqcn, null, null, currentContext);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(fqcn, (ClassLoader)null, (Object)null, currentContext);
        }
    }
    
    protected static LoggerContext getContext(final String fqcn, final ClassLoader loader, final boolean currentContext) {
        try {
            return LogManager.factory.getContext(fqcn, loader, null, currentContext);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(fqcn, loader, (Object)null, currentContext);
        }
    }
    
    protected static LoggerContext getContext(final String fqcn, final ClassLoader loader, final boolean currentContext, final URI configLocation, final String name) {
        try {
            return LogManager.factory.getContext(fqcn, loader, null, currentContext, configLocation, name);
        }
        catch (final IllegalStateException ex) {
            LogManager.LOGGER.warn("{} Using SimpleLogger", ex.getMessage());
            return SimpleLoggerContextFactory.INSTANCE.getContext(fqcn, loader, (Object)null, currentContext);
        }
    }
    
    public static void shutdown() {
        shutdown(false);
    }
    
    public static void shutdown(final boolean currentContext) {
        LogManager.factory.shutdown(LogManager.FQCN, null, currentContext, false);
    }
    
    public static void shutdown(final boolean currentContext, final boolean allContexts) {
        LogManager.factory.shutdown(LogManager.FQCN, null, currentContext, allContexts);
    }
    
    public static void shutdown(final LoggerContext context) {
        if (context instanceof Terminable) {
            ((Terminable)context).terminate();
        }
    }
    
    public static LoggerContextFactory getFactory() {
        return LogManager.factory;
    }
    
    public static void setFactory(final LoggerContextFactory factory) {
        LogManager.factory = factory;
    }
    
    public static Logger getFormatterLogger() {
        return getFormatterLogger(StackLocatorUtil.getCallerClass(2));
    }
    
    public static Logger getFormatterLogger(final Class<?> clazz) {
        return getLogger((clazz != null) ? clazz : StackLocatorUtil.getCallerClass(2), (MessageFactory)StringFormatterMessageFactory.INSTANCE);
    }
    
    public static Logger getFormatterLogger(final Object value) {
        return getLogger((value != null) ? value.getClass() : StackLocatorUtil.getCallerClass(2), (MessageFactory)StringFormatterMessageFactory.INSTANCE);
    }
    
    public static Logger getFormatterLogger(final String name) {
        return (name == null) ? getFormatterLogger(StackLocatorUtil.getCallerClass(2)) : getLogger(name, (MessageFactory)StringFormatterMessageFactory.INSTANCE);
    }
    
    private static Class<?> callerClass(final Class<?> clazz) {
        if (clazz != null) {
            return clazz;
        }
        final Class<?> candidate = StackLocatorUtil.getCallerClass(3);
        if (candidate == null) {
            throw new UnsupportedOperationException("No class provided, and an appropriate one cannot be found.");
        }
        return candidate;
    }
    
    public static Logger getLogger() {
        return getLogger(StackLocatorUtil.getCallerClass(2));
    }
    
    public static Logger getLogger(final Class<?> clazz) {
        final Class<?> cls = callerClass(clazz);
        return getContext(cls.getClassLoader(), false).getLogger(cls);
    }
    
    public static Logger getLogger(final Class<?> clazz, final MessageFactory messageFactory) {
        final Class<?> cls = callerClass(clazz);
        return getContext(cls.getClassLoader(), false).getLogger(cls, messageFactory);
    }
    
    public static Logger getLogger(final MessageFactory messageFactory) {
        return getLogger(StackLocatorUtil.getCallerClass(2), messageFactory);
    }
    
    public static Logger getLogger(final Object value) {
        return getLogger((value != null) ? value.getClass() : StackLocatorUtil.getCallerClass(2));
    }
    
    public static Logger getLogger(final Object value, final MessageFactory messageFactory) {
        return getLogger((value != null) ? value.getClass() : StackLocatorUtil.getCallerClass(2), messageFactory);
    }
    
    public static Logger getLogger(final String name) {
        return (name != null) ? getContext(false).getLogger(name) : getLogger(StackLocatorUtil.getCallerClass(2));
    }
    
    public static Logger getLogger(final String name, final MessageFactory messageFactory) {
        return (name != null) ? getContext(false).getLogger(name, messageFactory) : getLogger(StackLocatorUtil.getCallerClass(2), messageFactory);
    }
    
    protected static Logger getLogger(final String fqcn, final String name) {
        return LogManager.factory.getContext(fqcn, null, null, false).getLogger(name);
    }
    
    public static Logger getRootLogger() {
        return getLogger("");
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        FQCN = LogManager.class.getName();
        LogManager.factory = ProviderUtil.getProvider().getLoggerContextFactory();
        LogManagerStatus.setInitialized(true);
    }
}
