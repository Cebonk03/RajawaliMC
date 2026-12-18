// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.function.BiFunction;
import it.unimi.dsi.fastutil.ints.IntCollections;
import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.ints.IntCollection;
import java.util.Map;
import java.io.Serializable;
import java.util.function.Consumer;

public final class Object2IntMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Object2IntMaps() {
    }
    
    public static <K> ObjectIterator<Object2IntMap.Entry<K>> fastIterator(final Object2IntMap<K> map) {
        final ObjectSet<Object2IntMap.Entry<K>> entries = map.object2IntEntrySet();
        return (entries instanceof Object2IntMap.FastEntrySet) ? ((Object2IntMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <K> void fastForEach(final Object2IntMap<K> map, final Consumer<? super Object2IntMap.Entry<K>> consumer) {
        final ObjectSet<Object2IntMap.Entry<K>> entries = map.object2IntEntrySet();
        if (entries instanceof Object2IntMap.FastEntrySet) {
            ((Object2IntMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <K> ObjectIterable<Object2IntMap.Entry<K>> fastIterable(final Object2IntMap<K> map) {
        final ObjectSet<Object2IntMap.Entry<K>> entries = map.object2IntEntrySet();
        return (ObjectIterable<Object2IntMap.Entry<K>>)((entries instanceof Object2IntMap.FastEntrySet) ? new Object2IntMaps.Object2IntMaps$1((ObjectSet)entries) : entries);
    }
    
    public static <K> Object2IntMap<K> emptyMap() {
        return Object2IntMaps.EMPTY_MAP;
    }
    
    public static <K> Object2IntMap<K> singleton(final K key, final int value) {
        return (Object2IntMap<K>)new Object2IntMaps.Singleton((Object)key, value);
    }
    
    public static <K> Object2IntMap<K> singleton(final K key, final Integer value) {
        return (Object2IntMap<K>)new Object2IntMaps.Singleton((Object)key, (int)value);
    }
    
    public static <K> Object2IntMap<K> synchronize(final Object2IntMap<K> m) {
        return (Object2IntMap<K>)new Object2IntMaps.SynchronizedMap((Object2IntMap)m);
    }
    
    public static <K> Object2IntMap<K> synchronize(final Object2IntMap<K> m, final Object sync) {
        return (Object2IntMap<K>)new Object2IntMaps.SynchronizedMap((Object2IntMap)m, sync);
    }
    
    public static <K> Object2IntMap<K> unmodifiable(final Object2IntMap<? extends K> m) {
        return new UnmodifiableMap<K>(m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<K> extends Object2IntFunctions.EmptyFunction<K> implements Object2IntMap<K>, Serializable, Cloneable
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
        
        public ObjectSet<Entry<K>> object2IntEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public ObjectSet<K> keySet() {
            return ObjectSets.emptySet();
        }
        
        public IntCollection values() {
            return IntSets.emptySet();
        }
        
        public Object clone() {
            return Object2IntMaps.EMPTY_MAP;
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
    
    public static class UnmodifiableMap<K> extends Object2IntFunctions.UnmodifiableFunction<K> implements Object2IntMap<K>, Serializable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        protected final Object2IntMap<? extends K> map;
        protected transient ObjectSet<Entry<K>> entries;
        protected transient ObjectSet<K> keys;
        protected transient IntCollection values;
        
        protected UnmodifiableMap(final Object2IntMap<? extends K> m) {
            super((Object2IntFunction)m);
            this.map = m;
        }
        
        public boolean containsValue(final int v) {
            return this.map.containsValue(v);
        }
        
        @Deprecated
        public boolean containsValue(final Object ov) {
            return this.map.containsValue(ov);
        }
        
        public void putAll(final Map<? extends K, ? extends Integer> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<K>> object2IntEntrySet() {
            if (this.entries == null) {
                this.entries = ObjectSets.unmodifiable((ObjectSet<? extends Entry<K>>)this.map.object2IntEntrySet());
            }
            return this.entries;
        }
        
        @Deprecated
        public ObjectSet<Map.Entry<K, Integer>> entrySet() {
            return (ObjectSet<Map.Entry<K, Integer>>)this.object2IntEntrySet();
        }
        
        public ObjectSet<K> keySet() {
            if (this.keys == null) {
                this.keys = ObjectSets.unmodifiable(this.map.keySet());
            }
            return this.keys;
        }
        
        public IntCollection values() {
            if (this.values == null) {
                this.values = IntCollections.unmodifiable(this.map.values());
            }
            return this.values;
        }
        
        public boolean isEmpty() {
            return this.map.isEmpty();
        }
        
        public int hashCode() {
            return this.map.hashCode();
        }
        
        public boolean equals(final Object o) {
            return o == this || this.map.equals(o);
        }
        
        public int getOrDefault(final Object key, final int defaultValue) {
            return this.map.getOrDefault(key, defaultValue);
        }
        
        public void forEach(final ObjectIntBiConsumer<? super K> action) {
            this.map.forEach(action);
        }
        
        public void replaceAll(final BiFunction<? super K, ? super Integer, ? extends Integer> function) {
            throw new UnsupportedOperationException();
        }
        
        public int putIfAbsent(final K key, final int value) {
            throw new UnsupportedOperationException();
        }
        
        public boolean remove(final Object key, final int value) {
            throw new UnsupportedOperationException();
        }
        
        public int replace(final K key, final int value) {
            throw new UnsupportedOperationException();
        }
        
        public boolean replace(final K key, final int oldValue, final int newValue) {
            throw new UnsupportedOperationException();
        }
        
        public int computeIfAbsent(final K key, final ToIntFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public int computeIfAbsent(final K key, final Object2IntFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public int computeIntIfPresent(final K key, final BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public int computeInt(final K key, final BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public int merge(final K key, final int value, final BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Integer getOrDefault(final Object key, final Integer defaultValue) {
            return this.map.getOrDefault(key, defaultValue);
        }
        
        @Deprecated
        public boolean remove(final Object key, final Object value) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Integer replace(final K key, final Integer value) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public boolean replace(final K key, final Integer oldValue, final Integer newValue) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Integer putIfAbsent(final K key, final Integer value) {
            throw new UnsupportedOperationException();
        }
        
        public Integer computeIfAbsent(final K key, final java.util.function.Function<? super K, ? extends Integer> mappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public Integer computeIfPresent(final K key, final BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        public Integer compute(final K key, final BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Integer merge(final K key, final Integer value, final BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
    }
}
