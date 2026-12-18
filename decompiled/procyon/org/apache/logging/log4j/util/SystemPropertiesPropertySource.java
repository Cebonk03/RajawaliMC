// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Collection;
import java.util.Properties;
import java.util.Objects;
import org.apache.logging.log4j.Logger;
import aQute.bnd.annotation.spi.ServiceProvider;

@ServiceProvider(value = PropertySource.class, resolution = "optional")
public class SystemPropertiesPropertySource implements PropertySource
{
    private static final Logger LOGGER;
    private static final int DEFAULT_PRIORITY = 0;
    private static final String PREFIX = "log4j2.";
    private static final PropertySource INSTANCE;
    
    public static PropertySource provider() {
        return SystemPropertiesPropertySource.INSTANCE;
    }
    
    public static String getSystemProperty(final String key, final String defaultValue) {
        final String value = SystemPropertiesPropertySource.INSTANCE.getProperty(key);
        return (value != null) ? value : defaultValue;
    }
    
    private static void logException(final SecurityException error) {
        SystemPropertiesPropertySource.LOGGER.error("The Java system properties are not available to Log4j due to security restrictions.", error);
    }
    
    private static void logException(final SecurityException error, final String key) {
        SystemPropertiesPropertySource.LOGGER.error("The Java system property {} is not available to Log4j due to security restrictions.", key, error);
    }
    
    @Override
    public int getPriority() {
        return 0;
    }
    
    @Override
    public void forEach(final BiConsumer<String, String> action) {
        Properties properties;
        try {
            properties = System.getProperties();
        }
        catch (final SecurityException e) {
            logException(e);
            return;
        }
        final Object[] keySet;
        synchronized (properties) {
            keySet = properties.keySet().toArray();
        }
        for (final Object key : keySet) {
            final String keyStr = Objects.toString(key, null);
            action.accept(keyStr, properties.getProperty(keyStr));
        }
    }
    
    @Override
    public CharSequence getNormalForm(final Iterable<? extends CharSequence> tokens) {
        return "log4j2." + (Object)Util.joinAsCamelCase(tokens);
    }
    
    @Override
    public Collection<String> getPropertyNames() {
        try {
            return System.getProperties().stringPropertyNames();
        }
        catch (final SecurityException e) {
            logException(e);
            return super.getPropertyNames();
        }
    }
    
    @Override
    public String getProperty(final String key) {
        try {
            return System.getProperty(key);
        }
        catch (final SecurityException e) {
            logException(e, key);
            return super.getProperty(key);
        }
    }
    
    @Override
    public boolean containsProperty(final String key) {
        return this.getProperty(key) != null;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        INSTANCE = new SystemPropertiesPropertySource();
    }
}
