// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.impl;

import org.apache.logging.log4j.core.util.Builder;
import org.apache.logging.log4j.core.util.DummyNanoClock;
import org.apache.logging.log4j.core.util.ClockFactory;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import org.apache.logging.log4j.util.StackLocatorUtil;
import org.apache.logging.log4j.util.ReadOnlyStringMap;
import org.apache.logging.log4j.core.time.Instant;
import org.apache.logging.log4j.core.async.InternalAsyncUtil;
import org.apache.logging.log4j.message.ReusableMessage;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.Objects;
import java.util.Iterator;
import org.apache.logging.log4j.message.LoggerNameAwareMessage;
import org.apache.logging.log4j.message.TimestampMessage;
import java.util.Map;
import org.apache.logging.log4j.core.config.Property;
import java.util.List;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.util.StringMap;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.core.time.MutableInstant;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.ContextDataInjector;
import org.apache.logging.log4j.core.util.NanoClock;
import org.apache.logging.log4j.core.util.Clock;
import org.apache.logging.log4j.core.LogEvent;

public class Log4jLogEvent implements LogEvent
{
    private static final long serialVersionUID = -8393305700508709443L;
    private static Clock CLOCK;
    private static volatile NanoClock nanoClock;
    private static final ContextDataInjector CONTEXT_DATA_INJECTOR;
    private final String loggerFqcn;
    private final Level level;
    private final String loggerName;
    private final Marker marker;
    private final transient Throwable thrown;
    private final transient long nanoTime;
    private final MutableInstant instant;
    private boolean endOfBatch;
    private boolean includeLocation;
    private StackTraceElement source;
    private String threadName;
    private long threadId;
    private int threadPriority;
    private Message message;
    private final StringMap contextData;
    private final ThreadContext.ContextStack contextStack;
    private ThrowableProxy thrownProxy;
    
    public static Builder newBuilder() {
        return new Builder();
    }
    
    public Log4jLogEvent() {
        this("", null, "", null, null, null, null, null, 0L, null, 0, null, Log4jLogEvent.CLOCK, Log4jLogEvent.nanoClock.nanoTime());
    }
    
    @Deprecated
    public Log4jLogEvent(final long timestamp) {
        this("", null, "", null, null, null, null, null, 0L, null, 0, null, timestamp, 0, Log4jLogEvent.nanoClock.nanoTime());
    }
    
    @Deprecated
    public Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable t) {
        this(loggerName, marker, loggerFQCN, level, message, null, t);
    }
    
    public Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final List<Property> properties, final Throwable t) {
        this(loggerName, marker, loggerFQCN, level, message, t, createContextData(properties), (ThreadContext.getDepth() == 0) ? null : ThreadContext.cloneStack(), 0L, null, 0, null, Log4jLogEvent.CLOCK, Log4jLogEvent.nanoClock.nanoTime());
    }
    
    public Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final StackTraceElement source, final Level level, final Message message, final List<Property> properties, final Throwable t) {
        this(loggerName, marker, loggerFQCN, level, message, t, createContextData(properties), (ThreadContext.getDepth() == 0) ? null : ThreadContext.cloneStack(), 0L, null, 0, source, Log4jLogEvent.CLOCK, Log4jLogEvent.nanoClock.nanoTime());
    }
    
    @Deprecated
    public Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable t, final Map<String, String> mdc, final ThreadContext.ContextStack ndc, final String threadName, final StackTraceElement location, final long timestampMillis) {
        this(loggerName, marker, loggerFQCN, level, message, t, createContextData(mdc), ndc, 0L, threadName, 0, location, timestampMillis, 0, Log4jLogEvent.nanoClock.nanoTime());
    }
    
    @Deprecated
    public static Log4jLogEvent createEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable thrown, final ThrowableProxy ignoredThrownProxy, final Map<String, String> mdc, final ThreadContext.ContextStack ndc, final String threadName, final StackTraceElement location, final long timestamp) {
        final Log4jLogEvent result = new Log4jLogEvent(loggerName, marker, loggerFQCN, level, message, thrown, createContextData(mdc), ndc, 0L, threadName, 0, location, timestamp, 0, Log4jLogEvent.nanoClock.nanoTime());
        return result;
    }
    
    private Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable thrown, final StringMap contextData, final ThreadContext.ContextStack contextStack, final long threadId, final String threadName, final int threadPriority, final StackTraceElement source, final long timestampMillis, final int nanoOfMillisecond, final long nanoTime) {
        this(loggerName, marker, loggerFQCN, level, message, thrown, contextData, contextStack, threadId, threadName, threadPriority, source, nanoTime);
        final long millis = (message instanceof TimestampMessage) ? ((TimestampMessage)message).getTimestamp() : timestampMillis;
        this.instant.initFromEpochMilli(millis, nanoOfMillisecond);
    }
    
    private Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable thrown, final StringMap contextData, final ThreadContext.ContextStack contextStack, final long threadId, final String threadName, final int threadPriority, final StackTraceElement source, final Clock clock, final long nanoTime) {
        this(loggerName, marker, loggerFQCN, level, message, thrown, contextData, contextStack, threadId, threadName, threadPriority, source, nanoTime);
        if (message instanceof TimestampMessage) {
            this.instant.initFromEpochMilli(((TimestampMessage)message).getTimestamp(), 0);
        }
        else {
            this.instant.initFrom(clock);
        }
    }
    
    private Log4jLogEvent(final String loggerName, final Marker marker, final String loggerFQCN, final Level level, final Message message, final Throwable thrown, final StringMap contextData, final ThreadContext.ContextStack contextStack, final long threadId, final String threadName, final int threadPriority, final StackTraceElement source, final long nanoTime) {
        this.instant = new MutableInstant();
        this.loggerName = loggerName;
        this.marker = marker;
        this.loggerFqcn = loggerFQCN;
        this.level = ((level == null) ? Level.OFF : level);
        this.message = message;
        this.thrown = thrown;
        this.contextData = ((contextData == null) ? ContextDataFactory.createContextData() : contextData);
        this.contextStack = ((contextStack == null) ? ThreadContext.EMPTY_STACK : contextStack);
        this.threadId = threadId;
        this.threadName = threadName;
        this.threadPriority = threadPriority;
        this.source = source;
        if (message instanceof LoggerNameAwareMessage) {
            ((LoggerNameAwareMessage)message).setLoggerName(loggerName);
        }
        this.nanoTime = nanoTime;
    }
    
    private static StringMap createContextData(final Map<String, String> contextMap) {
        final StringMap result = ContextDataFactory.createContextData();
        if (contextMap != null) {
            for (final Map.Entry<String, String> entry : contextMap.entrySet()) {
                result.putValue(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }
    
    private static StringMap createContextData(final List<Property> properties) {
        final StringMap reusable = ContextDataFactory.createContextData();
        return Log4jLogEvent.CONTEXT_DATA_INJECTOR.injectContextData(properties, reusable);
    }
    
    public static NanoClock getNanoClock() {
        return Log4jLogEvent.nanoClock;
    }
    
    public static void setNanoClock(final NanoClock nanoClock) {
        Log4jLogEvent.nanoClock = Objects.requireNonNull(nanoClock, "NanoClock must be non-null");
        StatusLogger.getLogger().trace("Using {} for nanosecond timestamps.", nanoClock.getClass().getSimpleName());
    }
    
    public Builder asBuilder() {
        return new Builder(this);
    }
    
    @Override
    public Log4jLogEvent toImmutable() {
        if (this.getMessage() instanceof ReusableMessage) {
            this.makeMessageImmutable();
        }
        this.populateLazilyInitializedFields();
        return this;
    }
    
    private void populateLazilyInitializedFields() {
        this.getSource();
        this.getThreadId();
        this.getThreadPriority();
        this.getThreadName();
    }
    
    @Override
    public Level getLevel() {
        return this.level;
    }
    
    @Override
    public String getLoggerName() {
        return this.loggerName;
    }
    
    @Override
    public Message getMessage() {
        return this.message;
    }
    
    public void makeMessageImmutable() {
        this.message = ((this.message instanceof ReusableMessage) ? ((ReusableMessage)this.message).memento() : InternalAsyncUtil.makeMessageImmutable(this.message));
    }
    
    @Override
    public long getThreadId() {
        if (this.threadId == 0L) {
            this.threadId = Thread.currentThread().getId();
        }
        return this.threadId;
    }
    
    @Override
    public String getThreadName() {
        if (this.threadName == null) {
            this.threadName = Thread.currentThread().getName();
        }
        return this.threadName;
    }
    
    @Override
    public int getThreadPriority() {
        if (this.threadPriority == 0) {
            this.threadPriority = Thread.currentThread().getPriority();
        }
        return this.threadPriority;
    }
    
    @Override
    public long getTimeMillis() {
        return this.instant.getEpochMillisecond();
    }
    
    @Override
    public Instant getInstant() {
        return this.instant;
    }
    
    @Override
    public Throwable getThrown() {
        return this.thrown;
    }
    
    @Override
    public ThrowableProxy getThrownProxy() {
        return (this.thrownProxy != null) ? this.thrownProxy : ((this.thrown != null) ? new ThrowableProxy(this.thrown) : null);
    }
    
    @Override
    public Marker getMarker() {
        return this.marker;
    }
    
    @Override
    public String getLoggerFqcn() {
        return this.loggerFqcn;
    }
    
    @Override
    public ReadOnlyStringMap getContextData() {
        return this.contextData;
    }
    
    @Override
    public Map<String, String> getContextMap() {
        return this.contextData.toMap();
    }
    
    @Override
    public ThreadContext.ContextStack getContextStack() {
        return this.contextStack;
    }
    
    @Override
    public StackTraceElement getSource() {
        if (this.source != null) {
            return this.source;
        }
        if (this.loggerFqcn == null || !this.includeLocation) {
            return null;
        }
        return this.source = StackLocatorUtil.calcLocation(this.loggerFqcn);
    }
    
    @Override
    public boolean isIncludeLocation() {
        return this.includeLocation;
    }
    
    @Override
    public void setIncludeLocation(final boolean includeLocation) {
        this.includeLocation = includeLocation;
    }
    
    @Override
    public boolean isEndOfBatch() {
        return this.endOfBatch;
    }
    
    @Override
    public void setEndOfBatch(final boolean endOfBatch) {
        this.endOfBatch = endOfBatch;
    }
    
    @Override
    public long getNanoTime() {
        return this.nanoTime;
    }
    
    protected Object writeReplace() {
        return new Log4jLogEvent.LogEventProxy(this, this.includeLocation);
    }
    
    public static Serializable serialize(final LogEvent event, final boolean includeLocation) {
        if (event instanceof Log4jLogEvent) {
            return (Serializable)new Log4jLogEvent.LogEventProxy((Log4jLogEvent)event, includeLocation);
        }
        return (Serializable)new Log4jLogEvent.LogEventProxy(event, includeLocation);
    }
    
    public static Serializable serialize(final Log4jLogEvent event, final boolean includeLocation) {
        return (Serializable)new Log4jLogEvent.LogEventProxy(event, includeLocation);
    }
    
    public static boolean canDeserialize(final Serializable event) {
        return event instanceof Log4jLogEvent.LogEventProxy;
    }
    
    public static Log4jLogEvent deserialize(final Serializable event) {
        Objects.requireNonNull(event, "Event cannot be null");
        if (event instanceof Log4jLogEvent.LogEventProxy) {
            final Log4jLogEvent.LogEventProxy proxy = (Log4jLogEvent.LogEventProxy)event;
            final Log4jLogEvent result = new Log4jLogEvent(Log4jLogEvent.LogEventProxy.access$300(proxy), Log4jLogEvent.LogEventProxy.access$400(proxy), Log4jLogEvent.LogEventProxy.access$500(proxy), Log4jLogEvent.LogEventProxy.access$600(proxy), Log4jLogEvent.LogEventProxy.access$700(proxy), Log4jLogEvent.LogEventProxy.access$800(proxy), Log4jLogEvent.LogEventProxy.access$900(proxy), Log4jLogEvent.LogEventProxy.access$1000(proxy), Log4jLogEvent.LogEventProxy.access$1100(proxy), Log4jLogEvent.LogEventProxy.access$1200(proxy), Log4jLogEvent.LogEventProxy.access$1300(proxy), Log4jLogEvent.LogEventProxy.access$1400(proxy), Log4jLogEvent.LogEventProxy.access$1500(proxy), Log4jLogEvent.LogEventProxy.access$1600(proxy), Log4jLogEvent.LogEventProxy.access$1700(proxy));
            result.setEndOfBatch(Log4jLogEvent.LogEventProxy.access$1800(proxy));
            result.setIncludeLocation(Log4jLogEvent.LogEventProxy.access$1900(proxy));
            return result;
        }
        throw new IllegalArgumentException("Event is not a serialized LogEvent: " + event.toString());
    }
    
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Proxy required");
    }
    
    public static LogEvent createMemento(final LogEvent logEvent) {
        return new Builder(logEvent).build();
    }
    
    public static Log4jLogEvent createMemento(final LogEvent event, final boolean includeLocation) {
        if (event.isIncludeLocation() && !includeLocation) {
            event.setIncludeLocation(false);
            final Log4jLogEvent memento = (Log4jLogEvent)createMemento(event);
            event.setIncludeLocation(true);
            return memento;
        }
        return (Log4jLogEvent)createMemento(event);
    }
    
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        final String n = this.loggerName.isEmpty() ? "root" : this.loggerName;
        sb.append("Logger=").append(n);
        sb.append(" Level=").append(this.level.name());
        sb.append(" Message=").append((this.message == null) ? null : this.message.getFormattedMessage());
        return sb.toString();
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Log4jLogEvent that = (Log4jLogEvent)o;
        if (this.endOfBatch != that.endOfBatch) {
            return false;
        }
        if (this.includeLocation != that.includeLocation) {
            return false;
        }
        if (!this.instant.equals(that.instant)) {
            return false;
        }
        if (this.nanoTime != that.nanoTime) {
            return false;
        }
        Label_0118: {
            if (this.loggerFqcn != null) {
                if (this.loggerFqcn.equals(that.loggerFqcn)) {
                    break Label_0118;
                }
            }
            else if (that.loggerFqcn == null) {
                break Label_0118;
            }
            return false;
        }
        Label_0151: {
            if (this.level != null) {
                if (this.level.equals(that.level)) {
                    break Label_0151;
                }
            }
            else if (that.level == null) {
                break Label_0151;
            }
            return false;
        }
        Label_0184: {
            if (this.source != null) {
                if (this.source.equals(that.source)) {
                    break Label_0184;
                }
            }
            else if (that.source == null) {
                break Label_0184;
            }
            return false;
        }
        Label_0219: {
            if (this.marker != null) {
                if (this.marker.equals(that.marker)) {
                    break Label_0219;
                }
            }
            else if (that.marker == null) {
                break Label_0219;
            }
            return false;
        }
        Label_0254: {
            if (this.contextData != null) {
                if (this.contextData.equals(that.contextData)) {
                    break Label_0254;
                }
            }
            else if (that.contextData == null) {
                break Label_0254;
            }
            return false;
        }
        if (!this.message.equals(that.message)) {
            return false;
        }
        if (!this.loggerName.equals(that.loggerName)) {
            return false;
        }
        Label_0319: {
            if (this.contextStack != null) {
                if (this.contextStack.equals(that.contextStack)) {
                    break Label_0319;
                }
            }
            else if (that.contextStack == null) {
                break Label_0319;
            }
            return false;
        }
        if (this.threadId != that.threadId) {
            return false;
        }
        Label_0366: {
            if (this.threadName != null) {
                if (this.threadName.equals(that.threadName)) {
                    break Label_0366;
                }
            }
            else if (that.threadName == null) {
                break Label_0366;
            }
            return false;
        }
        if (this.threadPriority != that.threadPriority) {
            return false;
        }
        if (this.thrown != null) {
            if (this.thrown.equals(that.thrown)) {
                return true;
            }
        }
        else if (that.thrown == null) {
            return true;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        int result = (this.loggerFqcn != null) ? this.loggerFqcn.hashCode() : 0;
        result = 31 * result + ((this.marker != null) ? this.marker.hashCode() : 0);
        result = 31 * result + ((this.level != null) ? this.level.hashCode() : 0);
        result = 31 * result + this.loggerName.hashCode();
        result = 31 * result + this.message.hashCode();
        result = 31 * result + this.instant.hashCode();
        result = 31 * result + (int)(this.nanoTime ^ this.nanoTime >>> 32);
        result = 31 * result + ((this.thrown != null) ? this.thrown.hashCode() : 0);
        result = 31 * result + ((this.contextData != null) ? this.contextData.hashCode() : 0);
        result = 31 * result + ((this.contextStack != null) ? this.contextStack.hashCode() : 0);
        result = 31 * result + (int)(this.threadId ^ this.threadId >>> 32);
        result = 31 * result + ((this.threadName != null) ? this.threadName.hashCode() : 0);
        result = 31 * result + this.threadPriority;
        result = 31 * result + ((this.source != null) ? this.source.hashCode() : 0);
        result = 31 * result + (this.includeLocation ? 1 : 0);
        result = 31 * result + (this.endOfBatch ? 1 : 0);
        return result;
    }
    
    static {
        Log4jLogEvent.CLOCK = ClockFactory.getClock();
        Log4jLogEvent.nanoClock = new DummyNanoClock();
        CONTEXT_DATA_INJECTOR = ContextDataInjectorFactory.createInjector();
    }
    
    public static class Builder implements org.apache.logging.log4j.core.util.Builder<LogEvent>
    {
        private String loggerFqcn;
        private Level level;
        private String loggerName;
        private Marker marker;
        private Throwable thrown;
        private boolean endOfBatch;
        private boolean includeLocation;
        private long nanoTime;
        private final MutableInstant instant;
        private StackTraceElement source;
        private String threadName;
        private long threadId;
        private int threadPriority;
        private Message message;
        private StringMap contextData;
        private ThreadContext.ContextStack contextStack;
        
        public Builder() {
            this.instant = new MutableInstant();
            this.contextData = createContextData(null);
            this.contextStack = ThreadContext.getImmutableStack();
        }
        
        public Builder(final LogEvent other) {
            this.instant = new MutableInstant();
            Objects.requireNonNull(other);
            this.loggerFqcn = other.getLoggerFqcn();
            this.level = other.getLevel();
            this.loggerName = other.getLoggerName();
            this.marker = other.getMarker();
            this.thrown = other.getThrown();
            this.endOfBatch = other.isEndOfBatch();
            this.includeLocation = other.isIncludeLocation();
            this.nanoTime = other.getNanoTime();
            this.instant.initFrom(other.getInstant());
            this.threadId = other.getThreadId();
            this.threadPriority = other.getThreadPriority();
            this.threadName = other.getThreadName();
            this.source = other.getSource();
            final Message message = other.getMessage();
            this.message = ((message instanceof ReusableMessage) ? ((ReusableMessage)message).memento() : InternalAsyncUtil.makeMessageImmutable(message));
            final ReadOnlyStringMap contextData = other.getContextData();
            this.contextData = (StringMap)((contextData instanceof StringMap && ((StringMap)contextData).isFrozen()) ? contextData : ((contextData != null) ? ContextDataFactory.createContextData(contextData) : ContextDataFactory.emptyFrozenContextData()));
            this.contextStack = other.getContextStack();
        }
        
        public Builder setLevel(final Level level) {
            this.level = level;
            return this;
        }
        
        public Builder setLoggerFqcn(final String loggerFqcn) {
            this.loggerFqcn = loggerFqcn;
            return this;
        }
        
        public Builder setLoggerName(final String loggerName) {
            this.loggerName = loggerName;
            return this;
        }
        
        public Builder setMarker(final Marker marker) {
            this.marker = marker;
            return this;
        }
        
        public Builder setMessage(final Message message) {
            this.message = message;
            return this;
        }
        
        public Builder setThrown(final Throwable thrown) {
            this.thrown = thrown;
            return this;
        }
        
        public Builder setTimeMillis(final long timeMillis) {
            this.instant.initFromEpochMilli(timeMillis, 0);
            return this;
        }
        
        public Builder setInstant(final Instant instant) {
            this.instant.initFrom(instant);
            return this;
        }
        
        @Deprecated
        public Builder setThrownProxy(final ThrowableProxy thrownProxy) {
            return this;
        }
        
        @Deprecated
        public Builder setContextMap(final Map<String, String> contextMap) {
            this.contextData = ContextDataFactory.createContextData();
            if (contextMap != null) {
                for (final Map.Entry<String, String> entry : contextMap.entrySet()) {
                    this.contextData.putValue(entry.getKey(), entry.getValue());
                }
            }
            return this;
        }
        
        public Builder setContextData(final StringMap contextData) {
            this.contextData = contextData;
            return this;
        }
        
        public Builder setContextStack(final ThreadContext.ContextStack contextStack) {
            this.contextStack = contextStack;
            return this;
        }
        
        public Builder setThreadId(final long threadId) {
            this.threadId = threadId;
            return this;
        }
        
        public Builder setThreadName(final String threadName) {
            this.threadName = threadName;
            return this;
        }
        
        public Builder setThreadPriority(final int threadPriority) {
            this.threadPriority = threadPriority;
            return this;
        }
        
        public Builder setSource(final StackTraceElement source) {
            this.source = source;
            return this;
        }
        
        public Builder setIncludeLocation(final boolean includeLocation) {
            this.includeLocation = includeLocation;
            return this;
        }
        
        public Builder setEndOfBatch(final boolean endOfBatch) {
            this.endOfBatch = endOfBatch;
            return this;
        }
        
        public Builder setNanoTime(final long nanoTime) {
            this.nanoTime = nanoTime;
            return this;
        }
        
        @Override
        public Log4jLogEvent build() {
            this.initTimeFields();
            final Log4jLogEvent result = new Log4jLogEvent(this.loggerName, this.marker, this.loggerFqcn, this.level, this.message, this.thrown, this.contextData, this.contextStack, this.threadId, this.threadName, this.threadPriority, this.source, this.instant.getEpochMillisecond(), this.instant.getNanoOfMillisecond(), this.nanoTime, null);
            result.setIncludeLocation(this.includeLocation);
            result.setEndOfBatch(this.endOfBatch);
            return result;
        }
        
        private void initTimeFields() {
            if (this.instant.getEpochMillisecond() == 0L) {
                this.instant.initFrom(Log4jLogEvent.CLOCK);
            }
        }
    }
}
