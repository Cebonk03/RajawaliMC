// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.profile;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.Comparator;
import net.minecraft.server.MinecraftServer;
import org.spigotmc.SpigotConfig;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicLong;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import org.slf4j.Logger;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class PaperFilledProfileCache
{
    private static final Logger LOGGER;
    private final ReadWriteLock lock;
    private final Map<String, GameProfile> byName;
    private final Map<UUID, GameProfile> byId;
    private final Map<UUID, Long> lastOperation;
    private final AtomicLong operationCount;
    private final ScheduledExecutorService cleanupExecutor;
    
    public PaperFilledProfileCache() {
        this.lock = new ReentrantReadWriteLock();
        this.byName = new HashMap<String, GameProfile>();
        this.byId = new HashMap<UUID, GameProfile>();
        this.lastOperation = new ConcurrentHashMap<UUID, Long>();
        this.operationCount = new AtomicLong(0L);
        (this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().name(this.getClass().getSimpleName() + "-cleanup-", 0L).daemon(true).uncaughtExceptionHandler((thread, throwable) -> PaperFilledProfileCache.LOGGER.warn("Uncaught exception in thread {}", thread.getName(), throwable)).factory())).scheduleAtFixedRate(() -> {
            if (!this.tryCancelCleanup()) {
                this.performCleanup();
            }
        }, 15L, 15L, TimeUnit.SECONDS);
    }
    
    public void updateIfCached(final GameProfile profile) {
        if (this.getIfCached(profile.id()) != null) {
            this.add(profile);
        }
    }
    
    public void add(final GameProfile profile) {
        try {
            this.lock.writeLock().lock();
            this.byName.put(profile.name(), profile);
            this.byId.put(profile.id(), profile);
            this.lastOperation.put(profile.id(), this.operationCount.getAndIncrement());
        }
        finally {
            this.lock.writeLock().unlock();
        }
    }
    
    public GameProfile getIfCached(final UUID uuid) {
        try {
            this.lock.readLock().lock();
            final GameProfile profile = this.byId.get(uuid);
            if (profile != null) {
                this.lastOperation.put(uuid, this.operationCount.getAndIncrement());
            }
            return profile;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }
    
    public GameProfile getIfCached(final String name) {
        try {
            this.lock.readLock().lock();
            final GameProfile profile = this.byName.get(name);
            if (profile != null) {
                this.lastOperation.put(profile.id(), this.operationCount.getAndIncrement());
            }
            return profile;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }
    
    private int maxSize() {
        return SpigotConfig.userCacheCap;
    }
    
    private boolean tryCancelCleanup() {
        final MinecraftServer server = MinecraftServer.getServer();
        if (server != null && (!server.isRunning() || server.hasStopped())) {
            this.cleanupExecutor.shutdown();
            return true;
        }
        return false;
    }
    
    private void performCleanup() {
        final int maxSize = this.maxSize();
        if (this.lastOperation.size() <= maxSize) {
            return;
        }
        try {
            this.lock.writeLock().lock();
            final List<UUID> list = this.lastOperation.entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByValue()).map((Function<? super Object, ? extends UUID>)Map.Entry::getKey).toList();
            final Iterator<UUID> iterator = list.iterator();
            while (iterator.hasNext() && this.lastOperation.size() > maxSize) {
                final UUID uuid = iterator.next();
                this.lastOperation.remove(uuid);
                final GameProfile profile = this.byId.remove(uuid);
                this.byName.remove(profile.name());
            }
        }
        finally {
            this.lock.writeLock().unlock();
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
