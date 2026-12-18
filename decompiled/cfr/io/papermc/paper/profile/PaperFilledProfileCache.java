/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.profile;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spigotmc.SpigotConfig;

@NullMarked
public final class PaperFilledProfileCache {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, GameProfile> byName = new HashMap<String, GameProfile>();
    private final Map<UUID, GameProfile> byId = new HashMap<UUID, GameProfile>();
    private final Map<UUID, Long> lastOperation = new ConcurrentHashMap<UUID, Long>();
    private final AtomicLong operationCount = new AtomicLong(0L);
    private final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().name(this.getClass().getSimpleName() + "-cleanup-", 0L).daemon(true).uncaughtExceptionHandler((thread, throwable) -> LOGGER.warn("Uncaught exception in thread {}", (Object)thread.getName(), (Object)throwable)).factory());
    private static transient /* synthetic */ String rAzyOSsefG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperFilledProfileCache() {
        this.cleanupExecutor.scheduleAtFixedRate(() -> {
            if (this.tryCancelCleanup()) {
                return;
            }
            this.performCleanup();
        }, 15L, 15L, TimeUnit.SECONDS);
    }

    public void updateIfCached(GameProfile profile) {
        if (this.getIfCached(profile.id()) != null) {
            this.add(profile);
        }
    }

    public void add(GameProfile profile) {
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public @Nullable GameProfile getIfCached(UUID uuid) {
        try {
            this.lock.readLock().lock();
            GameProfile profile = this.byId.get(uuid);
            if (profile != null) {
                this.lastOperation.put(uuid, this.operationCount.getAndIncrement());
            }
            GameProfile gameProfile = profile;
            return gameProfile;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public @Nullable GameProfile getIfCached(String name) {
        try {
            this.lock.readLock().lock();
            GameProfile profile = this.byName.get(name);
            if (profile != null) {
                this.lastOperation.put(profile.id(), this.operationCount.getAndIncrement());
            }
            GameProfile gameProfile = profile;
            return gameProfile;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }

    private int maxSize() {
        return SpigotConfig.userCacheCap;
    }

    private boolean tryCancelCleanup() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null && (!server.isRunning() || server.hasStopped())) {
            this.cleanupExecutor.shutdown();
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void performCleanup() {
        int maxSize = this.maxSize();
        if (this.lastOperation.size() <= maxSize) {
            return;
        }
        try {
            this.lock.writeLock().lock();
            List<UUID> list = this.lastOperation.entrySet().stream().sorted(Map.Entry.comparingByValue()).map(Map.Entry::getKey).toList();
            Iterator<UUID> iterator = list.iterator();
            while (iterator.hasNext() && this.lastOperation.size() > maxSize) {
                UUID uuid = iterator.next();
                this.lastOperation.remove(uuid);
                GameProfile profile = this.byId.remove(uuid);
                this.byName.remove(profile.name());
            }
        }
        finally {
            this.lock.writeLock().unlock();
        }
    }
}

