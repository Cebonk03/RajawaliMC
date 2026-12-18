// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import java.util.Map;
import java.util.function.BiConsumer;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.function.Consumer;

public final class Object2ObjectMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Object2ObjectMaps() {
    }
    
    public static <K, V> ObjectIterator<Object2ObjectMap.Entry<K, V>> fastIterator(final Object2ObjectMap<K, V> map) {
        final ObjectSet<Object2ObjectMap.Entry<K, V>> entries = map.object2ObjectEntrySet();
        return (entries instanceof Object2ObjectMap.FastEntrySet) ? ((Object2ObjectMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <K, V> void fastForEach(final Object2ObjectMap<K, V> map, final Consumer<? super Object2ObjectMap.Entry<K, V>> consumer) {
        final ObjectSet<Object2ObjectMap.Entry<K, V>> entries = map.object2ObjectEntrySet();
        if (entries instanceof Object2ObjectMap.FastEntrySet) {
            ((Object2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <K, V> ObjectIterable<Object2ObjectMap.Entry<K, V>> fastIterable(final Object2ObjectMap<K, V> map) {
        final ObjectSet<Object2ObjectMap.Entry<K, V>> entries = map.object2ObjectEntrySet();
        return (entries instanceof Object2ObjectMap.FastEntrySet) ? new ObjectIterable<Object2ObjectMap.Entry<K, V>>() {
            @Override
            public ObjectIterator<Object2ObjectMap.Entry<K, V>> iterator() {
                return ((Object2ObjectMap.FastEntrySet)entries).fastIterator();
            }
            
            @Override
            public ObjectSpliterator<Object2ObjectMap.Entry<K, V>> spliterator() {
                return entries.spliterator();
            }
            
            @Override
            public void forEach(final Consumer<? super Object2ObjectMap.Entry<K, V>> consumer) {
                ((Object2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
            }
        } : entries;
    }
    
    public static <K, V> Object2ObjectMap<K, V> emptyMap() {
        return Object2ObjectMaps.EMPTY_MAP;
    }
    
    public static <K, V> Object2ObjectMap<K, V> singleton(final K key, final V value) {
        return (Object2ObjectMap<K, V>)new Object2ObjectMaps.Singleton((Object)key, (Object)value);
    }
    
    public static <K, V> Object2ObjectMap<K, V> synchronize(final Object2ObjectMap<K, V> m) {
        return (Object2ObjectMap<K, V>)new Object2ObjectMaps.SynchronizedMap((Object2ObjectMap)m);
    }
    
    public static <K, V> Object2ObjectMap<K, V> synchronize(final Object2ObjectMap<K, V> m, final Object sync) {
        return (Object2ObjectMap<K, V>)new Object2ObjectMaps.SynchronizedMap((Object2ObjectMap)m, sync);
    }
    
    public static <K, V> Object2ObjectMap<K, V> unmodifiable(final Object2ObjectMap<? extends K, ? extends V> m) {
        return (Object2ObjectMap<K, V>)new Object2ObjectMaps.UnmodifiableMap((Object2ObjectMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<K, V> extends Object2ObjectFunctions.EmptyFunction<K, V> implements Object2ObjectMap<K, V>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyMap() {
        }
        
        public boolean containsValue(final Object v) {
            return false;
        }
        
        public V getOrDefault(final Object key, final V defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final BiConsumer<? super K, ? super V> consumer) {
        }
        
        public void putAll(final Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<K, V>> object2ObjectEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public ObjectSet<K> keySet() {
            return ObjectSets.emptySet();
        }
        
        public ObjectCollection<V> values() {
            return (ObjectCollection<V>)ObjectSets.emptySet();
        }
        
        public Object clone() {
            return Object2ObjectMaps.EMPTY_MAP;
        }
        
        public boolean isEmpty() {
            return true;
        }
        
        public int hashCode() {
            return 0;
        }
        
        public boolean equals(final Object o) {
            return o instanceof Map && ((Map)o).isEmpty();
        }
        
        public String toString() {
            return "{}";
        }
    }
}
