// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.common.base.Preconditions;
import java.util.Map;

final class MapRetrievalCache<K, V> extends MapIteratorCache<K, V>
{
    private transient volatile MapRetrievalCache.CacheEntry<K, V> cacheEntry1;
    private transient volatile MapRetrievalCache.CacheEntry<K, V> cacheEntry2;
    
    MapRetrievalCache(final Map<K, V> backingMap) {
        super(backingMap);
    }
    
    @Override
    V get(final Object key) {
        Preconditions.checkNotNull(key);
        V value = this.getIfCached(key);
        if (value != null) {
            return value;
        }
        value = this.getWithoutCaching(key);
        if (value != null) {
            this.addToCache(key, value);
        }
        return value;
    }
    
    @Override
    V getIfCached(final Object key) {
        final V value = super.getIfCached(key);
        if (value != null) {
            return value;
        }
        MapRetrievalCache.CacheEntry<K, V> entry = this.cacheEntry1;
        if (entry != null && entry.key == key) {
            return (V)entry.value;
        }
        entry = this.cacheEntry2;
        if (entry != null && entry.key == key) {
            this.addToCache(entry);
            return (V)entry.value;
        }
        return null;
    }
    
    @Override
    void clearCache() {
        super.clearCache();
        this.cacheEntry1 = null;
        this.cacheEntry2 = null;
    }
    
    private void addToCache(final K key, final V value) {
        this.addToCache((MapRetrievalCache.CacheEntry<K, V>)new MapRetrievalCache.CacheEntry((Object)key, (Object)value));
    }
    
    private void addToCache(final MapRetrievalCache.CacheEntry<K, V> entry) {
        this.cacheEntry2 = this.cacheEntry1;
        this.cacheEntry1 = entry;
    }
}
