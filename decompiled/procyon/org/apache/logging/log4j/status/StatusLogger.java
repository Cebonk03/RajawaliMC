// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.status;

import java.util.Locale;
import java.util.HashMap;
import java.io.InputStream;
import java.net.URL;
import java.time.ZoneId;
import java.util.Map;
import java.util.Properties;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import edu.umd.cs.findbugs.annotations.Nullable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.Marker;
import java.io.IOException;
import java.util.Iterator;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.apache.logging.log4j.message.MessageFactory;
import java.util.Objects;
import org.apache.logging.log4j.message.ParameterizedNoReferenceMessageFactory;
import java.util.Queue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.List;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.AbstractLogger;

public class StatusLogger extends AbstractLogger
{
    private static final long serialVersionUID = 2L;
    private static final String DEBUG_PROPERTY_NAME = "log4j2.debug";
    public static final String MAX_STATUS_ENTRIES = "log4j2.status.entries";
    static final int DEFAULT_FALLBACK_LISTENER_BUFFER_CAPACITY = 0;
    public static final String DEFAULT_STATUS_LISTENER_LEVEL = "log4j2.StatusLogger.level";
    static final Level DEFAULT_FALLBACK_LISTENER_LEVEL;
    public static final String STATUS_DATE_FORMAT = "log4j2.StatusLogger.dateFormat";
    static final String STATUS_DATE_FORMAT_ZONE = "log4j2.StatusLogger.dateFormatZone";
    public static final String PROPERTIES_FILE_NAME = "log4j2.StatusLogger.properties";
    private final Config config;
    private final StatusConsoleListener fallbackListener;
    private final List<StatusListener> listeners;
    private final transient ReadWriteLock listenerLock;
    private final transient Lock listenerReadLock;
    private final transient Lock listenerWriteLock;
    private final Queue<StatusData> buffer;
    
    StatusLogger() {
        this(StatusLogger.class.getSimpleName(), ParameterizedNoReferenceMessageFactory.INSTANCE, Config.getInstance(), new StatusConsoleListener(Objects.requireNonNull(Config.getInstance().fallbackListenerLevel), System.err));
    }
    
    public StatusLogger(final String name, final MessageFactory messageFactory, final Config config, final StatusConsoleListener fallbackListener) {
        super(Objects.requireNonNull(name, "name"), Objects.requireNonNull(messageFactory, "messageFactory"));
        this.listenerLock = new ReentrantReadWriteLock();
        this.listenerReadLock = this.listenerLock.readLock();
        this.listenerWriteLock = this.listenerLock.writeLock();
        this.buffer = new ConcurrentLinkedQueue<StatusData>();
        this.config = Objects.requireNonNull(config, "config");
        this.fallbackListener = Objects.requireNonNull(fallbackListener, "fallbackListener");
        this.listeners = new ArrayList<StatusListener>();
    }
    
    public static StatusLogger getLogger() {
        return InstanceHolder.INSTANCE;
    }
    
    public static void setLogger(final StatusLogger logger) {
        InstanceHolder.INSTANCE = Objects.requireNonNull(logger, "logger");
    }
    
    public StatusConsoleListener getFallbackListener() {
        return this.fallbackListener;
    }
    
    @Deprecated
    public void setLevel(final Level level) {
        Objects.requireNonNull(level, "level");
        this.fallbackListener.setLevel(level);
    }
    
    public void registerListener(final StatusListener listener) {
        Objects.requireNonNull(listener, "listener");
        this.listenerWriteLock.lock();
        try {
            this.listeners.add(listener);
        }
        finally {
            this.listenerWriteLock.unlock();
        }
    }
    
    public void removeListener(final StatusListener listener) {
        Objects.requireNonNull(listener, "listener");
        this.listenerWriteLock.lock();
        try {
            this.listeners.remove(listener);
            closeListenerSafely(listener);
        }
        finally {
            this.listenerWriteLock.unlock();
        }
    }
    
    @Deprecated
    public void updateListenerLevel(final Level level) {
        Objects.requireNonNull(level, "level");
        this.fallbackListener.setLevel(level);
    }
    
    public Iterable<StatusListener> getListeners() {
        this.listenerReadLock.lock();
        try {
            return (Iterable<StatusListener>)Collections.unmodifiableCollection((Collection<?>)this.listeners);
        }
        finally {
            this.listenerReadLock.unlock();
        }
    }
    
    public void reset() {
        this.listenerWriteLock.lock();
        try {
            final Iterator<StatusListener> listenerIterator = this.listeners.iterator();
            while (listenerIterator.hasNext()) {
                final StatusListener listener = listenerIterator.next();
                closeListenerSafely(listener);
                listenerIterator.remove();
            }
        }
        finally {
            this.listenerWriteLock.unlock();
        }
        this.fallbackListener.close();
        this.buffer.clear();
    }
    
    private static void closeListenerSafely(final StatusListener listener) {
        try {
            listener.close();
        }
        catch (final IOException error) {
            final String message = String.format("failed closing listener: %s", listener);
            final RuntimeException extendedError = new RuntimeException(message, error);
            extendedError.printStackTrace(System.err);
        }
    }
    
    @Deprecated
    public List<StatusData> getStatusData() {
        return Collections.unmodifiableList((List<? extends StatusData>)new ArrayList<StatusData>(this.buffer));
    }
    
    @Deprecated
    public void clear() {
        this.buffer.clear();
    }
    
    @Override
    public Level getLevel() {
        Level leastSpecificLevel = this.fallbackListener.getStatusLevel();
        for (int listenerIndex = 0; listenerIndex < this.listeners.size(); ++listenerIndex) {
            final StatusListener listener = this.listeners.get(listenerIndex);
            final Level listenerLevel = listener.getStatusLevel();
            if (listenerLevel.isLessSpecificThan(leastSpecificLevel)) {
                leastSpecificLevel = listenerLevel;
            }
        }
        return leastSpecificLevel;
    }
    
    @SuppressFBWarnings({ "INFORMATION_EXPOSURE_THROUGH_AN_ERROR_MESSAGE" })
    @Override
    public void logMessage(final String fqcn, final Level level, final Marker marker, final Message message, final Throwable throwable) {
        try {
            final StatusData statusData = this.createStatusData(fqcn, level, message, throwable);
            this.buffer(statusData);
            this.notifyListeners(statusData);
        }
        catch (final Exception error) {
            error.printStackTrace(System.err);
        }
    }
    
    private void buffer(final StatusData statusData) {
        if (this.config.bufferCapacity == 0) {
            return;
        }
        this.buffer.add(statusData);
        while (this.buffer.size() >= this.config.bufferCapacity) {
            this.buffer.remove();
        }
    }
    
    private void notifyListeners(final StatusData statusData) {
        this.listenerReadLock.lock();
        boolean foundListeners;
        try {
            foundListeners = !this.listeners.isEmpty();
            this.listeners.forEach(listener -> this.notifyListener(listener, statusData));
        }
        finally {
            this.listenerReadLock.unlock();
        }
        if (!foundListeners) {
            this.notifyListener(this.fallbackListener, statusData);
        }
    }
    
    private void notifyListener(final StatusListener listener, final StatusData statusData) {
        final boolean levelEnabled = this.isLevelEnabled(listener.getStatusLevel(), statusData.getLevel());
        if (levelEnabled) {
            listener.log(statusData);
        }
    }
    
    private StatusData createStatusData(@Nullable final String fqcn, final Level level, final Message message, @Nullable final Throwable throwable) {
        final StackTraceElement caller = getStackTraceElement(fqcn);
        final Instant instant = Instant.now();
        return new StatusData(caller, level, message, throwable, null, this.config.instantFormatter, instant);
    }
    
    @Nullable
    private static StackTraceElement getStackTraceElement(@Nullable final String fqcn) {
        if (fqcn == null) {
            return null;
        }
        boolean next = false;
        final StackTraceElement[] stackTrace2;
        final StackTraceElement[] stackTrace = stackTrace2 = Thread.currentThread().getStackTrace();
        for (final StackTraceElement element : stackTrace2) {
            final String className = element.getClassName();
            if (next && !fqcn.equals(className)) {
                return element;
            }
            if (fqcn.equals(className)) {
                next = true;
            }
            else if ("?".equals(className)) {
                break;
            }
        }
        return null;
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Throwable throwable) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object... params) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7, final Object p8) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7, final Object p8, final Object p9) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final CharSequence message, final Throwable throwable) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final Object message, final Throwable throwable) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level level, final Marker marker, final Message message, final Throwable throwable) {
        return this.isEnabled(level, marker);
    }
    
    @Override
    public boolean isEnabled(final Level messageLevel, final Marker marker) {
        Objects.requireNonNull(messageLevel, "messageLevel");
        final Level loggerLevel = this.getLevel();
        return this.isLevelEnabled(loggerLevel, messageLevel);
    }
    
    private boolean isLevelEnabled(final Level filteringLevel, final Level messageLevel) {
        return this.config.debugEnabled || filteringLevel.isLessSpecificThan(messageLevel);
    }
    
    static {
        DEFAULT_FALLBACK_LISTENER_LEVEL = Level.ERROR;
    }
    
    public static final class Config
    {
        private static final Config INSTANCE;
        final boolean debugEnabled;
        final int bufferCapacity;
        @Nullable
        final Level fallbackListenerLevel;
        @Nullable
        final DateTimeFormatter instantFormatter;
        
        public Config(final boolean debugEnabled, final int bufferCapacity, @Nullable final DateTimeFormatter instantFormatter) {
            this.debugEnabled = debugEnabled;
            if (bufferCapacity < 0) {
                throw new IllegalArgumentException("was expecting a positive `bufferCapacity`, found: " + bufferCapacity);
            }
            this.bufferCapacity = bufferCapacity;
            this.fallbackListenerLevel = null;
            this.instantFormatter = instantFormatter;
        }
        
        private Config() {
            this(PropertiesUtilsDouble.readAllAvailableProperties());
        }
        
        Config(final Properties... propertiesList) {
            this(normalizeProperties(propertiesList));
        }
        
        private Config(final Map<String, Object> normalizedProperties) {
            this.debugEnabled = readDebugEnabled(normalizedProperties);
            this.bufferCapacity = readBufferCapacity(normalizedProperties);
            this.fallbackListenerLevel = readFallbackListenerLevel(normalizedProperties);
            this.instantFormatter = readInstantFormatter(normalizedProperties);
        }
        
        public static Config getInstance() {
            return Config.INSTANCE;
        }
        
        private static boolean readDebugEnabled(final Map<String, Object> normalizedProperties) {
            final String debug = PropertiesUtilsDouble.readProperty(normalizedProperties, "log4j2.debug");
            return debug != null && !"false".equalsIgnoreCase(debug);
        }
        
        private static int readBufferCapacity(final Map<String, Object> normalizedProperties) {
            final String propertyName = "log4j2.status.entries";
            final String capacityString = PropertiesUtilsDouble.readProperty(normalizedProperties, "log4j2.status.entries");
            final int defaultCapacity = 0;
            int effectiveCapacity = 0;
            if (capacityString != null) {
                try {
                    final int capacity = Integer.parseInt(capacityString);
                    if (capacity < 0) {
                        final String message = String.format("was expecting a positive buffer capacity, found: %d", capacity);
                        throw new IllegalArgumentException(message);
                    }
                    effectiveCapacity = capacity;
                }
                catch (final Exception error) {
                    final String message = String.format("Failed reading the buffer capacity from the `%s` property: `%s`. Falling back to the default: %d.", "log4j2.status.entries", capacityString, 0);
                    final IllegalArgumentException extendedError = new IllegalArgumentException(message, error);
                    extendedError.printStackTrace(System.err);
                }
            }
            return effectiveCapacity;
        }
        
        private static Level readFallbackListenerLevel(final Map<String, Object> normalizedProperties) {
            final String propertyName = "log4j2.StatusLogger.level";
            final String level = PropertiesUtilsDouble.readProperty(normalizedProperties, "log4j2.StatusLogger.level");
            final Level defaultLevel = StatusLogger.DEFAULT_FALLBACK_LISTENER_LEVEL;
            try {
                return (level != null) ? Level.valueOf(level) : defaultLevel;
            }
            catch (final Exception error) {
                final String message = String.format("Failed reading the level from the `%s` property: `%s`. Falling back to the default: `%s`.", "log4j2.StatusLogger.level", level, defaultLevel);
                final IllegalArgumentException extendedError = new IllegalArgumentException(message, error);
                extendedError.printStackTrace(System.err);
                return defaultLevel;
            }
        }
        
        @Nullable
        private static DateTimeFormatter readInstantFormatter(final Map<String, Object> normalizedProperties) {
            final String formatPropertyName = "log4j2.StatusLogger.dateFormat";
            final String format = PropertiesUtilsDouble.readProperty(normalizedProperties, "log4j2.StatusLogger.dateFormat");
            if (format == null) {
                return null;
            }
            DateTimeFormatter formatter;
            try {
                formatter = DateTimeFormatter.ofPattern(format);
            }
            catch (final Exception error) {
                final String message = String.format("failed reading the instant format from the `%s` property: `%s`", "log4j2.StatusLogger.dateFormat", format);
                final IllegalArgumentException extendedError = new IllegalArgumentException(message, error);
                extendedError.printStackTrace(System.err);
                return null;
            }
            final String zonePropertyName = "log4j2.StatusLogger.dateFormatZone";
            final String zoneIdString = PropertiesUtilsDouble.readProperty(normalizedProperties, "log4j2.StatusLogger.dateFormatZone");
            ZoneId zoneId;
            final ZoneId defaultZoneId = zoneId = ZoneId.systemDefault();
            if (zoneIdString != null) {
                try {
                    zoneId = ZoneId.of(zoneIdString);
                }
                catch (final Exception error2) {
                    final String message2 = String.format("Failed reading the instant formatting zone ID from the `%s` property: `%s`. Falling back to the default: `%s`.", "log4j2.StatusLogger.dateFormatZone", zoneIdString, defaultZoneId);
                    final IllegalArgumentException extendedError2 = new IllegalArgumentException(message2, error2);
                    extendedError2.printStackTrace(System.err);
                }
            }
            return formatter.withZone(zoneId);
        }
        
        static {
            INSTANCE = new Config();
        }
    }
    
    static final class PropertiesUtilsDouble
    {
        @Nullable
        static String readProperty(final Map<String, Object> normalizedProperties, final String propertyName) {
            final String normalizedPropertyName = normalizePropertyName(propertyName);
            final Object value = normalizedProperties.get(normalizedPropertyName);
            return (value instanceof String) ? ((String)value) : null;
        }
        
        static Map<String, Object> readAllAvailableProperties() {
            final Properties systemProperties = System.getProperties();
            final Properties environmentProperties = readEnvironmentProperties();
            final Properties fileProvidedProperties = readPropertiesFile("log4j2.StatusLogger.properties");
            return normalizeProperties(systemProperties, environmentProperties, fileProvidedProperties);
        }
        
        private static Properties readEnvironmentProperties() {
            final Properties properties = new Properties();
            properties.putAll(System.getenv());
            return properties;
        }
        
        static Properties readPropertiesFile(final String propertiesFileName) {
            final Properties properties = new Properties();
            final String resourceName = '/' + propertiesFileName;
            final URL url = StatusLogger.class.getResource(resourceName);
            if (url == null) {
                return properties;
            }
            try (final InputStream stream = url.openStream()) {
                properties.load(stream);
            }
            catch (final IOException error) {
                final String message = String.format("failed reading properties from `%s`", propertiesFileName);
                final RuntimeException extendedError = new RuntimeException(message, error);
                extendedError.printStackTrace(System.err);
            }
            return properties;
        }
        
        private static Map<String, Object> normalizeProperties(final Properties... propertiesList) {
            final Map<String, Object> map = new HashMap<String, Object>();
            for (final Properties properties : propertiesList) {
                properties.forEach((name, value) -> {
                    final boolean relevant = isRelevantPropertyName(name);
                    if (relevant) {
                        final String normalizedName = normalizePropertyName((String)name);
                        map.put(normalizedName, value);
                    }
                    return;
                });
            }
            return map;
        }
        
        private static boolean isRelevantPropertyName(@Nullable final Object propertyName) {
            return propertyName instanceof String && ((String)propertyName).matches("^(?i)log4j.*");
        }
        
        private static String normalizePropertyName(final String propertyName) {
            return propertyName.replaceAll("[._-]", "").replaceAll("\\P{InBasic_Latin}", ".").toLowerCase(Locale.US).replaceAll("^log4j2", "log4j");
        }
    }
    
    private static final class InstanceHolder
    {
        private static volatile StatusLogger INSTANCE;
        
        static {
            InstanceHolder.INSTANCE = new StatusLogger();
        }
    }
}
