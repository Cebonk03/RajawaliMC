// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.atomic.AtomicInteger;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;

@ApiStatus.Internal
public class LockingClassLoaderGroup implements PluginClassLoaderGroup
{
    private final PluginClassLoaderGroup parent;
    private final Map<String, ClassLockEntry> classLoadLock;
    
    public LockingClassLoaderGroup(final PluginClassLoaderGroup parent) {
        this.classLoadLock = new HashMap<String, ClassLockEntry>();
        this.parent = parent;
    }
    
    @Nullable
    @Override
    public Class<?> getClassByName(final String name, final boolean resolve, final ConfiguredPluginClassLoader requester) {
        final ClassLockEntry lock;
        synchronized (this.classLoadLock) {
            lock = this.classLoadLock.computeIfAbsent(name, x -> {
                new ClassLockEntry(new AtomicInteger(0), new ReentrantReadWriteLock());
                return;
            });
            lock.count.incrementAndGet();
        }
        lock.reentrantReadWriteLock.writeLock().lock();
        try {
            return this.parent.getClassByName(name, resolve, requester);
        }
        finally {
            synchronized (this.classLoadLock) {
                lock.reentrantReadWriteLock.writeLock().unlock();
                if (lock.count.get() == 1) {
                    this.classLoadLock.remove(name);
                }
                else {
                    lock.count.decrementAndGet();
                }
            }
        }
    }
    
    @Override
    public void remove(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.parent.remove(configuredPluginClassLoader);
    }
    
    @Override
    public void add(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.parent.add(configuredPluginClassLoader);
    }
    
    @Override
    public ClassLoaderAccess getAccess() {
        return this.parent.getAccess();
    }
    
    public PluginClassLoaderGroup getParent() {
        return this.parent;
    }
    
    @Override
    public String toString() {
        return "LockingClassLoaderGroup{parent=" + String.valueOf(this.parent) + ", classLoadLock=" + String.valueOf(this.classLoadLock);
    }
    
    record ClassLockEntry(AtomicInteger count, ReentrantReadWriteLock reentrantReadWriteLock) {}
}
