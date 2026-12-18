// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.ints.IntCollection;
import java.util.Map;
import java.io.Serializable;
import java.util.function.Consumer;

public final class Reference2IntMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Reference2IntMaps() {
    }
    
    public static <K> ObjectIterator<Reference2IntMap.Entry<K>> fastIterator(final Reference2IntMap<K> map) {
        final ObjectSet<Reference2IntMap.Entry<K>> entries = map.reference2IntEntrySet();
        return (entries instanceof Reference2IntMap.FastEntrySet) ? ((Reference2IntMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <K> void fastForEach(final Reference2IntMap<K> map, final Consumer<? super Reference2IntMap.Entry<K>> consumer) {
        final ObjectSet<Reference2IntMap.Entry<K>> entries = map.reference2IntEntrySet();
        if (entries instanceof Reference2IntMap.FastEntrySet) {
            ((Reference2IntMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <K> ObjectIterable<Reference2IntMap.Entry<K>> fastIterable(final Reference2IntMap<K> map) {
        final ObjectSet<Reference2IntMap.Entry<K>> entries = map.reference2IntEntrySet();
        return (ObjectIterable<Reference2IntMap.Entry<K>>)((entries instanceof Reference2IntMap.FastEntrySet) ? new Reference2IntMaps.Reference2IntMaps$1((ObjectSet)entries) : entries);
    }
    
    public static <K> Reference2IntMap<K> emptyMap() {
        return Reference2IntMaps.EMPTY_MAP;
    }
    
    public static <K> Reference2IntMap<K> singleton(final K key, final int value) {
        return (Reference2IntMap<K>)new Reference2IntMaps.Singleton((Object)key, value);
    }
    
    public static <K> Reference2IntMap<K> singleton(final K key, final Integer value) {
        return (Reference2IntMap<K>)new Reference2IntMaps.Singleton((Object)key, (int)value);
    }
    
    public static <K> Reference2IntMap<K> synchronize(final Reference2IntMap<K> m) {
        return (Reference2IntMap<K>)new Reference2IntMaps.SynchronizedMap((Reference2IntMap)m);
    }
    
    public static <K> Reference2IntMap<K> synchronize(final Reference2IntMap<K> m, final Object sync) {
        return (Reference2IntMap<K>)new Reference2IntMaps.SynchronizedMap((Reference2IntMap)m, sync);
    }
    
    public static <K> Reference2IntMap<K> unmodifiable(final Reference2IntMap<? extends K> m) {
        return (Reference2IntMap<K>)new Reference2IntMaps.UnmodifiableMap((Reference2IntMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<K> extends Reference2IntFunctions.EmptyFunction<K> implements Reference2IntMap<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyMap() {
        }
        
        public boolean containsValue(final int v) {
            return false;
        }
        
        @Deprecated
        public Integer getOrDefault(final Object key, final Integer defaultValue) {
            return defaultValue;
        }
        
        public int getOrDefault(final Object key, final int defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final ObjectIntBiConsumer<? super K> consumer) {
        }
        
        @Deprecated
        public boolean containsValue(final Object ov) {
            return false;
        }
        
        public void putAll(final Map<? extends K, ? extends Integer> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<K>> reference2IntEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public ReferenceSet<K> keySet() {
            return ReferenceSets.emptySet();
        }
        
        public IntCollection values() {
            return IntSets.emptySet();
        }
        
        public Object clone() {
            return Reference2IntMaps.EMPTY_MAP;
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
