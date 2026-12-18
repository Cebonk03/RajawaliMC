// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.util;

import java.util.Collection;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.AbstractMap;

@Deprecated(forRemoval = true)
public class MRUMapCache<K, V> extends AbstractMap<K, V>
{
    final Map<K, V> backingMap;
    Object cacheKey;
    V cacheValue;
    
    public MRUMapCache(@NotNull final Map<K, V> backingMap) {
        this.backingMap = backingMap;
    }
    
    @Override
    public int size() {
        return this.backingMap.size();
    }
    
    @Override
    public boolean isEmpty() {
        return this.backingMap.isEmpty();
    }
    
    @Override
    public boolean containsKey(@Nullable final Object key) {
        return (key != null && key.equals(this.cacheKey)) || this.backingMap.containsKey(key);
    }
    
    @Override
    public boolean containsValue(@Nullable final Object value) {
        return (value != null && value == this.cacheValue) || this.backingMap.containsValue(value);
    }
    
    @Nullable
    @Override
    public V get(@Nullable final Object key) {
        if (this.cacheKey != null && this.cacheKey.equals(key)) {
            return this.cacheValue;
        }
        this.cacheKey = key;
        return this.cacheValue = this.backingMap.get(key);
    }
    
    @Nullable
    @Override
    public V put(@Nullable final K key, @Nullable final V value) {
        this.cacheKey = key;
        return this.cacheValue = this.backingMap.put(key, value);
    }
    
    @Nullable
    @Override
    public V remove(@Nullable final Object key) {
        if (key != null && key.equals(this.cacheKey)) {
            this.cacheKey = null;
        }
        return this.backingMap.remove(key);
    }
    
    @Override
    public void putAll(@NotNull final Map<? extends K, ? extends V> m) {
        this.backingMap.putAll(m);
    }
    
    @Override
    public void clear() {
        this.cacheKey = null;
        this.cacheValue = null;
        this.backingMap.clear();
    }
    
    @NotNull
    @Override
    public Set<K> keySet() {
        return this.backingMap.keySet();
    }
    
    @NotNull
    @Override
    public Collection<V> values() {
        return this.backingMap.values();
    }
    
    @NotNull
    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return this.backingMap.entrySet();
    }
    
    @NotNull
    public static <K, V> Map<K, V> of(@NotNull final Map<K, V> map) {
        return new MRUMapCache<K, V>(map);
    }
}
