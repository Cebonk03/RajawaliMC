// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.Map;
import java.io.Serializable;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

public final class Long2LongMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Long2LongMaps() {
    }
    
    public static ObjectIterator<Long2LongMap.Entry> fastIterator(final Long2LongMap map) {
        final ObjectSet<Long2LongMap.Entry> entries = map.long2LongEntrySet();
        return (entries instanceof Long2LongMap.FastEntrySet) ? ((Long2LongMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static void fastForEach(final Long2LongMap map, final Consumer<? super Long2LongMap.Entry> consumer) {
        final ObjectSet<Long2LongMap.Entry> entries = map.long2LongEntrySet();
        if (entries instanceof Long2LongMap.FastEntrySet) {
            ((Long2LongMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static ObjectIterable<Long2LongMap.Entry> fastIterable(final Long2LongMap map) {
        final ObjectSet<Long2LongMap.Entry> entries = map.long2LongEntrySet();
        return (ObjectIterable<Long2LongMap.Entry>)((entries instanceof Long2LongMap.FastEntrySet) ? new Long2LongMaps.Long2LongMaps$1((ObjectSet)entries) : entries);
    }
    
    public static Long2LongMap singleton(final long key, final long value) {
        return (Long2LongMap)new Long2LongMaps.Singleton(key, value);
    }
    
    public static Long2LongMap singleton(final Long key, final Long value) {
        return (Long2LongMap)new Long2LongMaps.Singleton((long)key, (long)value);
    }
    
    public static Long2LongMap synchronize(final Long2LongMap m) {
        return (Long2LongMap)new Long2LongMaps.SynchronizedMap(m);
    }
    
    public static Long2LongMap synchronize(final Long2LongMap m, final Object sync) {
        return (Long2LongMap)new Long2LongMaps.SynchronizedMap(m, sync);
    }
    
    public static Long2LongMap unmodifiable(final Long2LongMap m) {
        return (Long2LongMap)new Long2LongMaps.UnmodifiableMap(m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap extends Long2LongFunctions.EmptyFunction implements Long2LongMap, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyMap() {
        }
        
        public boolean containsValue(final long v) {
            return false;
        }
        
        @Deprecated
        public Long getOrDefault(final Object key, final Long defaultValue) {
            return defaultValue;
        }
        
        public long getOrDefault(final long key, final long defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final LongLongBiConsumer consumer) {
        }
        
        @Deprecated
        public boolean containsValue(final Object ov) {
            return false;
        }
        
        public void putAll(final Map<? extends Long, ? extends Long> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry> long2LongEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public LongSet keySet() {
            return LongSets.emptySet();
        }
        
        public LongCollection values() {
            return LongSets.emptySet();
        }
        
        public Object clone() {
            return Long2LongMaps.EMPTY_MAP;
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
