// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal;

import java.util.HashMap;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.function.BiFunction;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Collection;
import java.util.Objects;
import java.util.Iterator;
import java.lang.ref.Reference;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.WeakHashMap;
import java.lang.ref.ReferenceQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import org.apache.logging.log4j.core.Logger;
import java.lang.ref.WeakReference;
import org.apache.logging.log4j.message.MessageFactory;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class InternalLoggerRegistry
{
    private final Map<MessageFactory, Map<String, WeakReference<Logger>>> loggerRefByNameByMessageFactory;
    private final ReadWriteLock lock;
    private final Lock readLock;
    private final Lock writeLock;
    private final ReferenceQueue<Logger> staleLoggerRefs;
    
    public InternalLoggerRegistry() {
        this.loggerRefByNameByMessageFactory = new WeakHashMap<MessageFactory, Map<String, WeakReference<Logger>>>();
        this.lock = new ReentrantReadWriteLock();
        this.readLock = this.lock.readLock();
        this.writeLock = this.lock.writeLock();
        this.staleLoggerRefs = new ReferenceQueue<Logger>();
    }
    
    private void expungeStaleEntries() {
        final Reference<? extends Logger> loggerRef = this.staleLoggerRefs.poll();
        if (loggerRef != null) {
            this.writeLock.lock();
            try {
                while (this.staleLoggerRefs.poll() != null) {}
                final Iterator<Map.Entry<MessageFactory, Map<String, WeakReference<Logger>>>> loggerRefByNameByMessageFactoryEntryIt = this.loggerRefByNameByMessageFactory.entrySet().iterator();
                while (loggerRefByNameByMessageFactoryEntryIt.hasNext()) {
                    final Map.Entry<MessageFactory, Map<String, WeakReference<Logger>>> loggerRefByNameByMessageFactoryEntry = loggerRefByNameByMessageFactoryEntryIt.next();
                    final Map<String, WeakReference<Logger>> loggerRefByName = loggerRefByNameByMessageFactoryEntry.getValue();
                    loggerRefByName.values().removeIf(weakRef -> weakRef.get() == null);
                    if (loggerRefByName.isEmpty()) {
                        loggerRefByNameByMessageFactoryEntryIt.remove();
                    }
                }
            }
            finally {
                this.writeLock.unlock();
            }
        }
    }
    
    public Logger getLogger(final String name, final MessageFactory messageFactory) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(messageFactory, "messageFactory");
        this.expungeStaleEntries();
        this.readLock.lock();
        try {
            final Map<String, WeakReference<Logger>> loggerRefByName = this.loggerRefByNameByMessageFactory.get(messageFactory);
            if (loggerRefByName != null) {
                final WeakReference<Logger> loggerRef = loggerRefByName.get(name);
                if (loggerRef != null) {
                    return loggerRef.get();
                }
            }
            return null;
        }
        finally {
            this.readLock.unlock();
        }
    }
    
    public Collection<Logger> getLoggers() {
        this.expungeStaleEntries();
        this.readLock.lock();
        try {
            return (Collection)this.loggerRefByNameByMessageFactory.values().stream().flatMap(loggerRefByName -> loggerRefByName.values().stream()).flatMap(loggerRef -> {
                final Logger logger = (Logger)loggerRef.get();
                return (logger != null) ? Stream.of(logger) : Stream.empty();
            }).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList());
        }
        finally {
            this.readLock.unlock();
        }
    }
    
    public boolean hasLogger(final String name, final MessageFactory messageFactory) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(messageFactory, "messageFactory");
        return this.getLogger(name, messageFactory) != null;
    }
    
    public boolean hasLogger(final String name, final Class<? extends MessageFactory> messageFactoryClass) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(messageFactoryClass, "messageFactoryClass");
        this.expungeStaleEntries();
        this.readLock.lock();
        try {
            return this.loggerRefByNameByMessageFactory.entrySet().stream().filter(entry -> messageFactoryClass.equals(entry.getKey().getClass())).anyMatch(entry -> entry.getValue().containsKey(name));
        }
        finally {
            this.readLock.unlock();
        }
    }
    
    public Logger computeIfAbsent(final String name, final MessageFactory messageFactory, final BiFunction<String, MessageFactory, Logger> loggerSupplier) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(messageFactory, "messageFactory");
        Objects.requireNonNull(loggerSupplier, "loggerSupplier");
        Logger logger = this.getLogger(name, messageFactory);
        if (logger != null) {
            return logger;
        }
        final Logger newLogger = loggerSupplier.apply(name, messageFactory);
        final String loggerName = newLogger.getName();
        final MessageFactory loggerMessageFactory = newLogger.getMessageFactory();
        if (!loggerName.equals(name) || !loggerMessageFactory.equals(messageFactory)) {
            StatusLogger.getLogger().error("Newly registered logger with name `{}` and message factory `{}`, is requested to be associated with a different name `{}` or message factory `{}`.\nEffectively the message factory of the logger will be used and the other one will be ignored.\nThis generally hints a problem at the logger context implementation.\nPlease report this using the Log4j project issue tracker.", loggerName, loggerMessageFactory, name, messageFactory);
        }
        this.writeLock.lock();
        try {
            Map<String, WeakReference<Logger>> loggerRefByName = this.loggerRefByNameByMessageFactory.get(messageFactory);
            if (loggerRefByName == null) {
                this.loggerRefByNameByMessageFactory.put(messageFactory, loggerRefByName = new HashMap<String, WeakReference<Logger>>());
            }
            final WeakReference<Logger> loggerRef = loggerRefByName.get(name);
            if (loggerRef == null || (logger = loggerRef.get()) == null) {
                loggerRefByName.put(name, new WeakReference<Logger>(logger = newLogger, this.staleLoggerRefs));
            }
            return logger;
        }
        finally {
            this.writeLock.unlock();
        }
    }
}
