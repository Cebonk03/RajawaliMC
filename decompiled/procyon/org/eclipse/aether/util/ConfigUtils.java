// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Map;

public final class ConfigUtils
{
    private ConfigUtils() {
    }
    
    public static Object getObject(final Map<?, ?> properties, final Object defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
    
    public static Object getObject(final RepositorySystemSession session, final Object defaultValue, final String... keys) {
        return getObject(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static String getString(final Map<?, ?> properties, final String defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof String) {
                return (String)value;
            }
        }
        return defaultValue;
    }
    
    public static String getString(final RepositorySystemSession session, final String defaultValue, final String... keys) {
        return getString(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static int getInteger(final Map<?, ?> properties, final int defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof Number) {
                return ((Number)value).intValue();
            }
            if (value instanceof String) {
                try {
                    return Integer.parseInt((String)value);
                }
                catch (final NumberFormatException ex) {}
            }
        }
        return defaultValue;
    }
    
    public static int getInteger(final RepositorySystemSession session, final int defaultValue, final String... keys) {
        return getInteger(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static long getLong(final Map<?, ?> properties, final long defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof Number) {
                return ((Number)value).longValue();
            }
            if (value instanceof String) {
                try {
                    return Long.parseLong((String)value);
                }
                catch (final NumberFormatException ex) {}
            }
        }
        return defaultValue;
    }
    
    public static long getLong(final RepositorySystemSession session, final long defaultValue, final String... keys) {
        return getLong(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static float getFloat(final Map<?, ?> properties, final float defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof Number) {
                return ((Number)value).floatValue();
            }
            if (value instanceof String) {
                try {
                    return Float.parseFloat((String)value);
                }
                catch (final NumberFormatException ex) {}
            }
        }
        return defaultValue;
    }
    
    public static float getFloat(final RepositorySystemSession session, final float defaultValue, final String... keys) {
        return getFloat(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static boolean getBoolean(final Map<?, ?> properties, final boolean defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof Boolean) {
                return (boolean)value;
            }
            if (value instanceof String) {
                return Boolean.parseBoolean((String)value);
            }
        }
        return defaultValue;
    }
    
    public static boolean getBoolean(final RepositorySystemSession session, final boolean defaultValue, final String... keys) {
        return getBoolean(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static List<?> getList(final Map<?, ?> properties, final List<?> defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof List) {
                return (List)value;
            }
            if (value instanceof Collection) {
                return Collections.unmodifiableList((List<?>)new ArrayList<Object>((Collection<?>)value));
            }
        }
        return defaultValue;
    }
    
    public static List<?> getList(final RepositorySystemSession session, final List<?> defaultValue, final String... keys) {
        return getList(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static Map<?, ?> getMap(final Map<?, ?> properties, final Map<?, ?> defaultValue, final String... keys) {
        for (final String key : keys) {
            final Object value = properties.get(key);
            if (value instanceof Map) {
                return (Map)value;
            }
        }
        return defaultValue;
    }
    
    public static Map<?, ?> getMap(final RepositorySystemSession session, final Map<?, ?> defaultValue, final String... keys) {
        return getMap(session.getConfigProperties(), defaultValue, keys);
    }
    
    public static List<String> parseCommaSeparatedNames(final String commaSeparatedNames) {
        if (commaSeparatedNames == null || commaSeparatedNames.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(commaSeparatedNames.split(",")).filter(s -> s != null && !s.trim().isEmpty()).collect((Collector<? super String, ?, List<String>>)Collectors.toList());
    }
    
    public static List<String> parseCommaSeparatedUniqueNames(final String commaSeparatedNames) {
        return parseCommaSeparatedNames(commaSeparatedNames).stream().distinct().collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
    }
}
