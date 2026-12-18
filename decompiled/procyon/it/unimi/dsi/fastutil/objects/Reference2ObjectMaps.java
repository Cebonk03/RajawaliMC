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

public final class Reference2ObjectMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Reference2ObjectMaps() {
    }
    
    public static <K, V> ObjectIterator<Reference2ObjectMap.Entry<K, V>> fastIterator(final Reference2ObjectMap<K, V> map) {
        final ObjectSet<Reference2ObjectMap.Entry<K, V>> entries = map.reference2ObjectEntrySet();
        return (entries instanceof Reference2ObjectMap.FastEntrySet) ? ((Reference2ObjectMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <K, V> void fastForEach(final Reference2ObjectMap<K, V> map, final Consumer<? super Reference2ObjectMap.Entry<K, V>> consumer) {
        final ObjectSet<Reference2ObjectMap.Entry<K, V>> entries = map.reference2ObjectEntrySet();
        if (entries instanceof Reference2ObjectMap.FastEntrySet) {
            ((Reference2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <K, V> ObjectIterable<Reference2ObjectMap.Entry<K, V>> fastIterable(final Reference2ObjectMap<K, V> map) {
        final ObjectSet<Reference2ObjectMap.Entry<K, V>> entries = map.reference2ObjectEntrySet();
        return (entries instanceof Reference2ObjectMap.FastEntrySet) ? new ObjectIterable<Reference2ObjectMap.Entry<K, V>>() {
            @Override
            public ObjectIterator<Reference2ObjectMap.Entry<K, V>> iterator() {
                return ((Reference2ObjectMap.FastEntrySet)entries).fastIterator();
            }
            
            @Override
            public ObjectSpliterator<Reference2ObjectMap.Entry<K, V>> spliterator() {
                return entries.spliterator();
            }
            
            @Override
            public void forEach(final Consumer<? super Reference2ObjectMap.Entry<K, V>> consumer) {
                ((Reference2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
            }
        } : entries;
    }
    
    public static <K, V> Reference2ObjectMap<K, V> emptyMap() {
        return Reference2ObjectMaps.EMPTY_MAP;
    }
    
    public static <K, V> Reference2ObjectMap<K, V> singleton(final K key, final V value) {
        return (Reference2ObjectMap<K, V>)new Reference2ObjectMaps.Singleton((Object)key, (Object)value);
    }
    
    public static <K, V> Reference2ObjectMap<K, V> synchronize(final Reference2ObjectMap<K, V> m) {
        return (Reference2ObjectMap<K, V>)new Reference2ObjectMaps.SynchronizedMap((Reference2ObjectMap)m);
    }
    
    public static <K, V> Reference2ObjectMap<K, V> synchronize(final Reference2ObjectMap<K, V> m, final Object sync) {
        return (Reference2ObjectMap<K, V>)new Reference2ObjectMaps.SynchronizedMap((Reference2ObjectMap)m, sync);
    }
    
    public static <K, V> Reference2ObjectMap<K, V> unmodifiable(final Reference2ObjectMap<? extends K, ? extends V> m) {
        return (Reference2ObjectMap<K, V>)new Reference2ObjectMaps.UnmodifiableMap((Reference2ObjectMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<K, V> extends Reference2ObjectFunctions.EmptyFunction<K, V> implements Reference2ObjectMap<K, V>, Serializable, Cloneable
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
        
        public ObjectSet<Entry<K, V>> reference2ObjectEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public ReferenceSet<K> keySet() {
            return ReferenceSets.emptySet();
        }
        
        public ObjectCollection<V> values() {
            return (ObjectCollection<V>)ObjectSets.emptySet();
        }
        
        public Object clone() {
            return Reference2ObjectMaps.EMPTY_MAP;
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
