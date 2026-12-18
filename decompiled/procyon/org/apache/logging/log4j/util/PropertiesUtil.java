// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.List;
import java.util.function.Predicate;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.ServiceLoader;
import java.util.Set;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.regex.Matcher;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.time.Duration;
import java.util.ResourceBundle;
import java.nio.charset.Charset;
import java.util.Objects;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Pattern;
import org.apache.logging.log4j.Logger;
import aQute.bnd.annotation.spi.ServiceConsumer;

@ServiceConsumer(value = PropertySource.class, resolution = "optional", cardinality = "multiple")
public final class PropertiesUtil
{
    private static final Logger LOGGER;
    private static final String LOG4J_PROPERTIES_FILE_NAME = "log4j2.component.properties";
    private static final String LOG4J_SYSTEM_PROPERTIES_FILE_NAME = "log4j2.system.properties";
    private static final Lazy<PropertiesUtil> COMPONENT_PROPERTIES;
    private static final Pattern DURATION_PATTERN;
    private final Environment environment;
    
    public PropertiesUtil(final Properties props) {
        this(new PropertiesPropertySource(props));
    }
    
    public PropertiesUtil(final String propertiesFileName) {
        this(propertiesFileName, true);
    }
    
    private PropertiesUtil(final String propertiesFileName, final boolean useTccl) {
        this(new PropertyFilePropertySource(propertiesFileName, useTccl));
    }
    
    PropertiesUtil(final PropertySource source) {
        this.environment = new Environment(source, null);
    }
    
    static Properties loadClose(final InputStream in, final Object source) {
        final Properties props = new Properties();
        if (null != in) {
            try {
                props.load(in);
            }
            catch (final IOException error) {
                PropertiesUtil.LOGGER.error("Unable to read source `{}`", source, error);
                try {
                    in.close();
                }
                catch (final IOException error) {
                    PropertiesUtil.LOGGER.error("Unable to close source `{}`", source, error);
                }
            }
            finally {
                try {
                    in.close();
                }
                catch (final IOException error2) {
                    PropertiesUtil.LOGGER.error("Unable to close source `{}`", source, error2);
                }
            }
        }
        return props;
    }
    
    public static PropertiesUtil getProperties() {
        return PropertiesUtil.COMPONENT_PROPERTIES.get();
    }
    
    public void addPropertySource(final PropertySource propertySource) {
        this.environment.addPropertySource(Objects.requireNonNull(propertySource));
    }
    
    public void removePropertySource(final PropertySource propertySource) {
        this.environment.removePropertySource(Objects.requireNonNull(propertySource));
    }
    
    public boolean hasProperty(final String name) {
        return this.environment.containsKey(name);
    }
    
    public boolean getBooleanProperty(final String name) {
        return this.getBooleanProperty(name, false);
    }
    
    public boolean getBooleanProperty(final String name, final boolean defaultValue) {
        final String prop = this.getStringProperty(name);
        return (prop == null) ? defaultValue : "true".equalsIgnoreCase(prop);
    }
    
    public boolean getBooleanProperty(final String name, final boolean defaultValueIfAbsent, final boolean defaultValueIfPresent) {
        final String prop = this.getStringProperty(name);
        return (prop == null) ? defaultValueIfAbsent : (prop.isEmpty() ? defaultValueIfPresent : "true".equalsIgnoreCase(prop));
    }
    
    public Boolean getBooleanProperty(final String[] prefixes, final String key, final Supplier<Boolean> supplier) {
        for (final String prefix : prefixes) {
            if (this.hasProperty(prefix + key)) {
                return this.getBooleanProperty(prefix + key);
            }
        }
        return (supplier != null) ? supplier.get() : null;
    }
    
    public Charset getCharsetProperty(final String name) {
        return this.getCharsetProperty(name, Charset.defaultCharset());
    }
    
    public Charset getCharsetProperty(final String name, final Charset defaultValue) {
        final String charsetName = this.getStringProperty(name);
        if (charsetName == null) {
            return defaultValue;
        }
        if (Charset.isSupported(charsetName)) {
            return Charset.forName(charsetName);
        }
        final ResourceBundle bundle = getCharsetsResourceBundle();
        if (bundle.containsKey(name)) {
            final String mapped = bundle.getString(name);
            if (Charset.isSupported(mapped)) {
                return Charset.forName(mapped);
            }
        }
        PropertiesUtil.LOGGER.warn("Unable to read charset `{}` from property `{}`. Falling back to the default: `{}`", charsetName, name, defaultValue);
        return defaultValue;
    }
    
    public double getDoubleProperty(final String name, final double defaultValue) {
        final String prop = this.getStringProperty(name);
        if (prop != null) {
            try {
                return Double.parseDouble(prop);
            }
            catch (final NumberFormatException e) {
                PropertiesUtil.LOGGER.warn("Unable to read double `{}` from property `{}`. Falling back to the default: `{}`", prop, name, defaultValue, e);
            }
        }
        return defaultValue;
    }
    
    public int getIntegerProperty(final String name, final int defaultValue) {
        final String prop = this.getStringProperty(name);
        if (prop != null) {
            try {
                return Integer.parseInt(prop.trim());
            }
            catch (final NumberFormatException e) {
                PropertiesUtil.LOGGER.warn("Unable to read int `{}` from property `{}`. Falling back to the default: `{}`", prop, name, defaultValue, e);
            }
        }
        return defaultValue;
    }
    
    public Integer getIntegerProperty(final String[] prefixes, final String key, final Supplier<Integer> supplier) {
        for (final String prefix : prefixes) {
            if (this.hasProperty(prefix + key)) {
                return this.getIntegerProperty(prefix + key, 0);
            }
        }
        return (supplier != null) ? supplier.get() : null;
    }
    
    public long getLongProperty(final String name, final long defaultValue) {
        final String prop = this.getStringProperty(name);
        if (prop != null) {
            try {
                return Long.parseLong(prop);
            }
            catch (final NumberFormatException e) {
                PropertiesUtil.LOGGER.warn("Unable to read long `{}` from property `{}`. Falling back to the default: `{}`", prop, name, defaultValue, e);
            }
        }
        return defaultValue;
    }
    
    public Long getLongProperty(final String[] prefixes, final String key, final Supplier<Long> supplier) {
        for (final String prefix : prefixes) {
            if (this.hasProperty(prefix + key)) {
                return this.getLongProperty(prefix + key, 0L);
            }
        }
        return (supplier != null) ? supplier.get() : null;
    }
    
    public Duration getDurationProperty(final String name, final Duration defaultValue) {
        final String prop = this.getStringProperty(name);
        try {
            return parseDuration(prop);
        }
        catch (final IllegalArgumentException e) {
            PropertiesUtil.LOGGER.warn("Unable to read duration `{}` from property `{}`.\nExpected format 'n unit', where 'n' is an integer and 'unit' is one of: {}.", prop, name, PropertiesUtil.TimeUnit.access$400().collect(Collectors.joining(", ")), e);
            return defaultValue;
        }
    }
    
    public Duration getDurationProperty(final String[] prefixes, final String key, final Supplier<Duration> supplier) {
        for (final String prefix : prefixes) {
            if (this.hasProperty(prefix + key)) {
                return this.getDurationProperty(prefix + key, null);
            }
        }
        return (supplier != null) ? supplier.get() : null;
    }
    
    public String getStringProperty(final String[] prefixes, final String key, final Supplier<String> supplier) {
        for (final String prefix : prefixes) {
            final String result = this.getStringProperty(prefix + key);
            if (result != null) {
                return result;
            }
        }
        return (supplier != null) ? supplier.get() : null;
    }
    
    public String getStringProperty(final String name) {
        return this.environment.get(name);
    }
    
    public String getStringProperty(final String name, final String defaultValue) {
        final String prop = this.getStringProperty(name);
        return (prop == null) ? defaultValue : prop;
    }
    
    public static Properties getSystemProperties() {
        try {
            return new Properties(System.getProperties());
        }
        catch (final SecurityException error) {
            PropertiesUtil.LOGGER.error("Unable to access system properties.", error);
            return new Properties();
        }
    }
    
    @Deprecated
    public void reload() {
    }
    
    public static Properties extractSubset(final Properties properties, final String prefix) {
        final Properties subset = new Properties();
        if (prefix == null || prefix.isEmpty()) {
            return subset;
        }
        final String prefixToMatch = (prefix.charAt(prefix.length() - 1) != '.') ? (prefix + '.') : prefix;
        final Collection<String> keys = new ArrayList<String>();
        for (final String key : properties.stringPropertyNames()) {
            if (key.startsWith(prefixToMatch)) {
                subset.setProperty(key.substring(prefixToMatch.length()), properties.getProperty(key));
                keys.add(key);
            }
        }
        for (final String key : keys) {
            properties.remove(key);
        }
        return subset;
    }
    
    static ResourceBundle getCharsetsResourceBundle() {
        return ResourceBundle.getBundle("Log4j-charsets");
    }
    
    public static Map<String, Properties> partitionOnCommonPrefixes(final Properties properties) {
        return partitionOnCommonPrefixes(properties, false);
    }
    
    public static Map<String, Properties> partitionOnCommonPrefixes(final Properties properties, final boolean includeBaseKey) {
        final Map<String, Properties> parts = new ConcurrentHashMap<String, Properties>();
        for (final String key : properties.stringPropertyNames()) {
            final int idx = key.indexOf(46);
            if (idx < 0) {
                if (!includeBaseKey) {
                    continue;
                }
                if (!parts.containsKey(key)) {
                    parts.put(key, new Properties());
                }
                parts.get(key).setProperty("", properties.getProperty(key));
            }
            else {
                final String prefix = key.substring(0, idx);
                if (!parts.containsKey(prefix)) {
                    parts.put(prefix, new Properties());
                }
                parts.get(prefix).setProperty(key.substring(idx + 1), properties.getProperty(key));
            }
        }
        return parts;
    }
    
    public boolean isOsWindows() {
        return SystemPropertiesPropertySource.getSystemProperty("os.name", "").startsWith("Windows");
    }
    
    static Duration parseDuration(final CharSequence value) {
        final Matcher matcher = PropertiesUtil.DURATION_PATTERN.matcher(value);
        if (matcher.matches()) {
            return Duration.of(parseDurationAmount(matcher.group(1)), PropertiesUtil.TimeUnit.access$700(matcher.group(2)));
        }
        throw new IllegalArgumentException("Invalid duration value '" + (Object)value + "'.");
    }
    
    private static long parseDurationAmount(final String amount) {
        try {
            return Long.parseLong(amount);
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException("Invalid duration amount '" + amount + "'", e);
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        COMPONENT_PROPERTIES = Lazy.lazy(() -> new PropertiesUtil("log4j2.component.properties", false));
        DURATION_PATTERN = Pattern.compile("([+-]?\\d+)\\s*(\\w+)?", 2);
    }
    
    private static final class Environment
    {
        private final Set<PropertySource> sources;
        private final ThreadLocal<PropertySource> CURRENT_PROPERTY_SOURCE;
        
        private Environment(final PropertySource propertySource) {
            this.sources = (Set<PropertySource>)ConcurrentHashMap.newKeySet();
            this.CURRENT_PROPERTY_SOURCE = new ThreadLocal<PropertySource>();
            final PropertySource sysProps = new PropertyFilePropertySource("log4j2.system.properties", false);
            try {
                sysProps.forEach((key, value) -> {
                    if (System.getProperty(key) == null) {
                        System.setProperty(key, value);
                    }
                    return;
                });
            }
            catch (final SecurityException e) {
                PropertiesUtil.LOGGER.warn("Unable to set Java system properties from {} file, due to security restrictions.", "log4j2.system.properties", e);
            }
            this.sources.add(propertySource);
            final Stream<PropertySource> safeStream = ServiceLoaderUtil.safeStream(PropertySource.class, (ServiceLoader<? extends PropertySource>)ServiceLoader.load((Class<? extends S>)PropertySource.class, PropertiesUtil.class.getClassLoader()), PropertiesUtil.LOGGER);
            final Set<PropertySource> sources = this.sources;
            Objects.requireNonNull(sources);
            safeStream.forEach(sources::add);
        }
        
        private void addPropertySource(final PropertySource propertySource) {
            this.sources.add(propertySource);
        }
        
        private void removePropertySource(final PropertySource propertySource) {
            this.sources.remove(propertySource);
        }
        
        private String get(final String key) {
            final List<CharSequence> tokens = PropertySource.Util.tokenize(key);
            return this.sources.stream().sorted((Comparator<? super Object>)PropertySource.Comparator.INSTANCE).map(source -> {
                if (!tokens.isEmpty()) {
                    final String normalKey = Objects.toString(source.getNormalForm(tokens), null);
                    if (normalKey != null && this.sourceContainsProperty(source, normalKey)) {
                        return this.sourceGetProperty(source, normalKey);
                    }
                }
                return this.sourceGetProperty(source, key);
            }).filter(Objects::nonNull).findFirst().orElse(null);
        }
        
        private boolean sourceContainsProperty(final PropertySource source, final String key) {
            final PropertySource recursiveSource = this.CURRENT_PROPERTY_SOURCE.get();
            if (recursiveSource == null) {
                this.CURRENT_PROPERTY_SOURCE.set(source);
                try {
                    return source.containsProperty(key);
                }
                catch (final Exception e) {
                    PropertiesUtil.LOGGER.warn("Failed to retrieve Log4j property {} from property source {}.", key, source, e);
                }
                finally {
                    this.CURRENT_PROPERTY_SOURCE.remove();
                }
            }
            PropertiesUtil.LOGGER.warn("Recursive call to `containsProperty()` from property source {}.", recursiveSource);
            return false;
        }
        
        private String sourceGetProperty(final PropertySource source, final String key) {
            final PropertySource recursiveSource = this.CURRENT_PROPERTY_SOURCE.get();
            if (recursiveSource == null) {
                this.CURRENT_PROPERTY_SOURCE.set(source);
                try {
                    return source.getProperty(key);
                }
                catch (final Exception e) {
                    PropertiesUtil.LOGGER.warn("Failed to retrieve Log4j property {} from property source {}.", key, source, e);
                }
                finally {
                    this.CURRENT_PROPERTY_SOURCE.remove();
                }
            }
            PropertiesUtil.LOGGER.warn("Recursive call to `getProperty()` from property source {}.", recursiveSource);
            return null;
        }
        
        private boolean containsKey(final String key) {
            final List<CharSequence> tokens = PropertySource.Util.tokenize(key);
            return this.sources.stream().anyMatch(s -> {
                final CharSequence normalizedKey = tokens.isEmpty() ? null : s.getNormalForm(tokens);
                return this.sourceContainsProperty(s, key) || (normalizedKey != null && this.sourceContainsProperty(s, normalizedKey.toString()));
            });
        }
    }
}
