// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util;

import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.Date;
import org.apache.logging.log4j.core.config.ConfigurationFileWatcher;
import java.io.File;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.apache.logging.log4j.util.ServiceLoaderUtil;
import java.util.ServiceLoader;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
import java.util.List;
import org.apache.logging.log4j.core.config.ConfigurationScheduler;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ConcurrentMap;
import org.apache.logging.log4j.Logger;
import aQute.bnd.annotation.spi.ServiceConsumer;
import org.apache.logging.log4j.core.AbstractLifeCycle;

@ServiceConsumer(value = WatchEventService.class, resolution = "optional", cardinality = "multiple")
public class WatchManager extends AbstractLifeCycle
{
    private static final Logger logger;
    private final ConcurrentMap<Source, WatchManager.ConfigurationMonitor> watchers;
    private int intervalSeconds;
    private ScheduledFuture<?> future;
    private final ConfigurationScheduler scheduler;
    private final List<WatchEventService> eventServiceList;
    private final UUID id;
    
    public WatchManager(final ConfigurationScheduler scheduler) {
        this.watchers = new ConcurrentHashMap<Source, WatchManager.ConfigurationMonitor>();
        this.intervalSeconds = 0;
        this.id = LocalUUID.get();
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.eventServiceList = ServiceLoaderUtil.safeStream(WatchEventService.class, (ServiceLoader<? extends WatchEventService>)ServiceLoader.load((Class<? extends S>)WatchEventService.class), WatchManager.logger).collect((Collector<? super WatchEventService, ?, List<WatchEventService>>)Collectors.toList());
    }
    
    public void checkFiles() {
        new WatchManager.WatchRunnable(this, (WatchManager.WatchManager$1)null).run();
    }
    
    public Map<Source, Watcher> getConfigurationWatchers() {
        final Map<Source, Watcher> map = new HashMap<Source, Watcher>(this.watchers.size());
        for (final Map.Entry<Source, WatchManager.ConfigurationMonitor> entry : this.watchers.entrySet()) {
            map.put(entry.getKey(), entry.getValue().getWatcher());
        }
        return map;
    }
    
    public UUID getId() {
        return this.id;
    }
    
    public int getIntervalSeconds() {
        return this.intervalSeconds;
    }
    
    @Deprecated
    public Map<File, FileWatcher> getWatchers() {
        final Map<File, FileWatcher> map = new HashMap<File, FileWatcher>(this.watchers.size());
        for (final Map.Entry<Source, WatchManager.ConfigurationMonitor> entry : this.watchers.entrySet()) {
            if (entry.getValue().getWatcher() instanceof ConfigurationFileWatcher) {
                map.put(entry.getKey().getFile(), (FileWatcher)entry.getValue().getWatcher());
            }
            else {
                map.put(entry.getKey().getFile(), (FileWatcher)new WrappedFileWatcher((FileWatcher)entry.getValue().getWatcher()));
            }
        }
        return map;
    }
    
    public boolean hasEventListeners() {
        return !this.eventServiceList.isEmpty();
    }
    
    private String millisToString(final long millis) {
        return new Date(millis).toString();
    }
    
    public void reset() {
        WatchManager.logger.debug("Resetting {}", this);
        for (final Source source : this.watchers.keySet()) {
            this.reset(source);
        }
    }
    
    public void reset(final File file) {
        if (file == null) {
            return;
        }
        final Source source = new Source(file);
        this.reset(source);
    }
    
    public void reset(final Source source) {
        if (source == null) {
            return;
        }
        final WatchManager.ConfigurationMonitor monitor = this.watchers.get(source);
        if (monitor != null) {
            final Watcher watcher = monitor.getWatcher();
            if (watcher.isModified()) {
                final long lastModifiedMillis = watcher.getLastModified();
                if (WatchManager.logger.isDebugEnabled()) {
                    WatchManager.logger.debug("Resetting file monitor for '{}' from {} ({}) to {} ({})", source.getLocation(), this.millisToString(WatchManager.ConfigurationMonitor.access$200(monitor)), WatchManager.ConfigurationMonitor.access$200(monitor), this.millisToString(lastModifiedMillis), lastModifiedMillis);
                }
                WatchManager.ConfigurationMonitor.access$400(monitor, lastModifiedMillis);
            }
        }
    }
    
    public void setIntervalSeconds(final int intervalSeconds) {
        if (!this.isStarted()) {
            if (this.intervalSeconds > 0 && intervalSeconds == 0) {
                this.scheduler.decrementScheduledItems();
            }
            else if (this.intervalSeconds == 0 && intervalSeconds > 0) {
                this.scheduler.incrementScheduledItems();
            }
            this.intervalSeconds = intervalSeconds;
        }
    }
    
    @Override
    public void start() {
        super.start();
        if (this.intervalSeconds > 0) {
            this.future = this.scheduler.scheduleWithFixedDelay((Runnable)new WatchManager.WatchRunnable(this, (WatchManager.WatchManager$1)null), this.intervalSeconds, this.intervalSeconds, TimeUnit.SECONDS);
        }
        for (final WatchEventService service : this.eventServiceList) {
            service.subscribe(this);
        }
    }
    
    @Override
    public boolean stop(final long timeout, final TimeUnit timeUnit) {
        this.setStopping();
        for (final WatchEventService service : this.eventServiceList) {
            service.unsubscribe(this);
        }
        final boolean stopped = this.stop(this.future);
        this.setStopped();
        return stopped;
    }
    
    @Override
    public String toString() {
        return "WatchManager [intervalSeconds=" + this.intervalSeconds + ", watchers=" + this.watchers + ", scheduler=" + this.scheduler + ", future=" + this.future + "]";
    }
    
    public void unwatch(final Source source) {
        WatchManager.logger.debug("Unwatching configuration {}", source);
        this.watchers.remove(source);
    }
    
    public void unwatchFile(final File file) {
        this.unwatch(new Source(file));
    }
    
    public void watch(final Source source, final Watcher watcher) {
        watcher.watching(source);
        final long lastModified = watcher.getLastModified();
        if (WatchManager.logger.isDebugEnabled()) {
            WatchManager.logger.debug("Watching configuration '{}' for lastModified {} ({})", source, this.millisToString(lastModified), lastModified);
        }
        this.watchers.put(source, new WatchManager.ConfigurationMonitor(lastModified, watcher));
    }
    
    public void watchFile(final File file, final FileWatcher fileWatcher) {
        Watcher watcher;
        if (fileWatcher instanceof Watcher) {
            watcher = (Watcher)fileWatcher;
        }
        else {
            watcher = (Watcher)new WrappedFileWatcher(fileWatcher);
        }
        final Source source = new Source(file);
        this.watch(source, watcher);
    }
    
    static {
        logger = StatusLogger.getLogger();
    }
    
    private static class LocalUUID
    {
        private static final long LOW_MASK = 4294967295L;
        private static final long MID_MASK = 281470681743360L;
        private static final long HIGH_MASK = 1152640029630136320L;
        private static final int SHIFT_2 = 16;
        private static final int SHIFT_4 = 32;
        private static final int SHIFT_6 = 48;
        private static final int HUNDRED_NANOS_PER_MILLI = 10000;
        private static final long NUM_100NS_INTERVALS_SINCE_UUID_EPOCH = 122192928000000000L;
        private static final AtomicInteger COUNT;
        private static final long TYPE1 = 4096L;
        
        public static UUID get() {
            final long time = System.currentTimeMillis() * 10000L + 122192928000000000L + LocalUUID.COUNT.incrementAndGet() % 10000;
            final long timeLow = (time & 0xFFFFFFFFL) << 32;
            final long timeMid = (time & 0xFFFF00000000L) >> 16;
            final long timeHi = (time & 0xFFF000000000000L) >> 48;
            final long most = timeLow | timeMid | 0x1000L | timeHi;
            return new UUID(most, LocalUUID.COUNT.incrementAndGet());
        }
        
        static {
            COUNT = new AtomicInteger(0);
        }
    }
}
