// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import org.apache.logging.log4j.Logger;
import aQute.bnd.annotation.spi.ServiceProvider;

@ServiceProvider(value = PropertySource.class, resolution = "optional")
public class EnvironmentPropertySource implements PropertySource
{
    private static final Logger LOGGER;
    private static final String PREFIX = "LOG4J_";
    private static final int DEFAULT_PRIORITY = 100;
    private static final PropertySource INSTANCE;
    
    public static PropertySource provider() {
        return EnvironmentPropertySource.INSTANCE;
    }
    
    @Override
    public int getPriority() {
        return 100;
    }
    
    private static void logException(final SecurityException error) {
        EnvironmentPropertySource.LOGGER.error("The environment variables are not available to Log4j due to security restrictions.", error);
    }
    
    private static void logException(final SecurityException error, final String key) {
        EnvironmentPropertySource.LOGGER.error("The environment variable {} is not available to Log4j due to security restrictions.", key, error);
    }
    
    @Override
    public void forEach(final BiConsumer<String, String> action) {
        Map<String, String> getenv;
        try {
            getenv = System.getenv();
        }
        catch (final SecurityException e) {
            logException(e);
            return;
        }
        for (final Map.Entry<String, String> entry : getenv.entrySet()) {
            final String key = entry.getKey();
            if (key.startsWith("LOG4J_")) {
                action.accept(key.substring("LOG4J_".length()), entry.getValue());
            }
        }
    }
    
    @Override
    public CharSequence getNormalForm(final Iterable<? extends CharSequence> tokens) {
        final StringBuilder sb = new StringBuilder("LOG4J");
        boolean empty = true;
        for (final CharSequence token : tokens) {
            empty = false;
            sb.append('_');
            for (int i = 0; i < token.length(); ++i) {
                sb.append(Character.toUpperCase(token.charAt(i)));
            }
        }
        return empty ? null : sb.toString();
    }
    
    @Override
    public Collection<String> getPropertyNames() {
        try {
            return System.getenv().keySet();
        }
        catch (final SecurityException e) {
            logException(e);
            return super.getPropertyNames();
        }
    }
    
    @Override
    public String getProperty(final String key) {
        try {
            return System.getenv(key);
        }
        catch (final SecurityException e) {
            logException(e, key);
            return super.getProperty(key);
        }
    }
    
    @Override
    public boolean containsProperty(final String key) {
        try {
            return System.getenv().containsKey(key);
        }
        catch (final SecurityException e) {
            logException(e, key);
            return super.containsProperty(key);
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        INSTANCE = new EnvironmentPropertySource();
    }
}
