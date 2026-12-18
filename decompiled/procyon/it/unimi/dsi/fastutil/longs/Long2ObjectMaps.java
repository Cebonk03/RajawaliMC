// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.BiFunction;
import java.io.IOException;
import java.io.ObjectOutputStream;
import it.unimi.dsi.fastutil.objects.ObjectCollections;
import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.Map;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Spliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

public final class Long2ObjectMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Long2ObjectMaps() {
    }
    
    public static <V> ObjectIterator<Long2ObjectMap.Entry<V>> fastIterator(final Long2ObjectMap<V> map) {
        final ObjectSet<Long2ObjectMap.Entry<V>> entries = map.long2ObjectEntrySet();
        return (entries instanceof Long2ObjectMap.FastEntrySet) ? ((Long2ObjectMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <V> void fastForEach(final Long2ObjectMap<V> map, final Consumer<? super Long2ObjectMap.Entry<V>> consumer) {
        final ObjectSet<Long2ObjectMap.Entry<V>> entries = map.long2ObjectEntrySet();
        if (entries instanceof Long2ObjectMap.FastEntrySet) {
            ((Long2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <V> ObjectIterable<Long2ObjectMap.Entry<V>> fastIterable(final Long2ObjectMap<V> map) {
        final ObjectSet<Long2ObjectMap.Entry<V>> entries = map.long2ObjectEntrySet();
        return (entries instanceof Long2ObjectMap.FastEntrySet) ? new ObjectIterable<Long2ObjectMap.Entry<V>>() {
            @Override
            public ObjectIterator<Long2ObjectMap.Entry<V>> iterator() {
                return ((Long2ObjectMap.FastEntrySet)entries).fastIterator();
            }
            
            @Override
            public ObjectSpliterator<Long2ObjectMap.Entry<V>> spliterator() {
                return entries.spliterator();
            }
            
            @Override
            public void forEach(final Consumer<? super Long2ObjectMap.Entry<V>> consumer) {
                ((Long2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
            }
        } : entries;
    }
    
    public static <V> Long2ObjectMap<V> emptyMap() {
        return Long2ObjectMaps.EMPTY_MAP;
    }
    
    public static <V> Long2ObjectMap<V> singleton(final long key, final V value) {
        return (Long2ObjectMap<V>)new Long2ObjectMaps.Singleton(key, (Object)value);
    }
    
    public static <V> Long2ObjectMap<V> singleton(final Long key, final V value) {
        return (Long2ObjectMap<V>)new Long2ObjectMaps.Singleton((long)key, (Object)value);
    }
    
    public static <V> Long2ObjectMap<V> synchronize(final Long2ObjectMap<V> m) {
        return new SynchronizedMap<V>(m);
    }
    
    public static <V> Long2ObjectMap<V> synchronize(final Long2ObjectMap<V> m, final Object sync) {
        return new SynchronizedMap<V>(m, sync);
    }
    
    public static <V> Long2ObjectMap<V> unmodifiable(final Long2ObjectMap<? extends V> m) {
        return (Long2ObjectMap<V>)new Long2ObjectMaps.UnmodifiableMap((Long2ObjectMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<V> extends Long2ObjectFunctions.EmptyFunction<V> implements Long2ObjectMap<V>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyMap() {
        }
        
        public boolean containsValue(final Object v) {
            return false;
        }
        
        @Deprecated
        public V getOrDefault(final Object key, final V defaultValue) {
            return defaultValue;
        }
        
        public V getOrDefault(final long key, final V defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final LongObjectBiConsumer<? super V> consumer) {
        }
        
        public void putAll(final Map<? extends Long, ? extends V> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<V>> long2ObjectEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public LongSet keySet() {
            return LongSets.emptySet();
        }
        
        public ObjectCollection<V> values() {
            return (ObjectCollection<V>)ObjectSets.emptySet();
        }
        
        public Object clone() {
            return Long2ObjectMaps.EMPTY_MAP;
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
    
    public static class SynchronizedMap<V> extends Long2ObjectFunctions.SynchronizedFunction<V> implements Long2ObjectMap<V>, Serializable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        protected final Long2ObjectMap<V> map;
        protected transient ObjectSet<Entry<V>> entries;
        protected transient LongSet keys;
        protected transient ObjectCollection<V> values;
        
        protected SynchronizedMap(final Long2ObjectMap<V> m, final Object sync) {
            super((Long2ObjectFunction)m, sync);
            this.map = m;
        }
        
        protected SynchronizedMap(final Long2ObjectMap<V> m) {
            super((Long2ObjectFunction)m);
            this.map = m;
        }
        
        public boolean containsValue(final Object v) {
            synchronized (this.sync) {
                return this.map.containsValue(v);
            }
        }
        
        public void putAll(final Map<? extends Long, ? extends V> m) {
            synchronized (this.sync) {
                this.map.putAll((Map<?, ?>)m);
            }
        }
        
        public ObjectSet<Entry<V>> long2ObjectEntrySet() {
            synchronized (this.sync) {
                if (this.entries == null) {
                    this.entries = ObjectSets.synchronize(this.map.long2ObjectEntrySet(), this.sync);
                }
                return this.entries;
            }
        }
        
        @Deprecated
        public ObjectSet<Map.Entry<Long, V>> entrySet() {
            return (ObjectSet<Map.Entry<Long, V>>)this.long2ObjectEntrySet();
        }
        
        public LongSet keySet() {
            synchronized (this.sync) {
                if (this.keys == null) {
                    this.keys = LongSets.synchronize(this.map.keySet(), this.sync);
                }
                return this.keys;
            }
        }
        
        public ObjectCollection<V> values() {
            synchronized (this.sync) {
                if (this.values == null) {
                    this.values = ObjectCollections.synchronize((ObjectCollection)this.map.values(), this.sync);
                }
                return this.values;
            }
        }
        
        public boolean isEmpty() {
            synchronized (this.sync) {
                return this.map.isEmpty();
            }
        }
        
        public int hashCode() {
            synchronized (this.sync) {
                return this.map.hashCode();
            }
        }
        
        public boolean equals(final Object o) {
            if (o == this) {
                return true;
            }
            synchronized (this.sync) {
                return this.map.equals(o);
            }
        }
        
        private void writeObject(final ObjectOutputStream s) throws IOException {
            synchronized (this.sync) {
                s.defaultWriteObject();
            }
        }
        
        public V getOrDefault(final long key, final V defaultValue) {
            synchronized (this.sync) {
                return this.map.getOrDefault(key, defaultValue);
            }
        }
        
        public void forEach(final LongObjectBiConsumer<? super V> action) {
            synchronized (this.sync) {
                this.map.forEach(action);
            }
        }
        
        public void replaceAll(final BiFunction<? super Long, ? super V, ? extends V> function) {
            synchronized (this.sync) {
                this.map.replaceAll((BiFunction<? super Object, ? super Object, ?>)function);
            }
        }
        
        public V putIfAbsent(final long key, final V value) {
            synchronized (this.sync) {
                return this.map.putIfAbsent(key, value);
            }
        }
        
        public boolean remove(final long key, final Object value) {
            synchronized (this.sync) {
                return this.map.remove(key, value);
            }
        }
        
        public V replace(final long key, final V value) {
            synchronized (this.sync) {
                return this.map.replace(key, value);
            }
        }
        
        public boolean replace(final long key, final V oldValue, final V newValue) {
            synchronized (this.sync) {
                return this.map.replace(key, oldValue, newValue);
            }
        }
        
        public V computeIfAbsent(final long key, final LongFunction<? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        public V computeIfAbsent(final long key, final Long2ObjectFunction<? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        public V computeIfPresent(final long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfPresent(key, remappingFunction);
            }
        }
        
        public V compute(final long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.compute(key, remappingFunction);
            }
        }
        
        public V merge(final long key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.merge(key, value, remappingFunction);
            }
        }
        
        @Deprecated
        public V getOrDefault(final Object key, final V defaultValue) {
            synchronized (this.sync) {
                return this.map.getOrDefault(key, defaultValue);
            }
        }
        
        @Deprecated
        public boolean remove(final Object key, final Object value) {
            synchronized (this.sync) {
                return this.map.remove(key, value);
            }
        }
        
        @Deprecated
        public V replace(final Long key, final V value) {
            synchronized (this.sync) {
                return this.map.replace(key, value);
            }
        }
        
        @Deprecated
        public boolean replace(final Long key, final V oldValue, final V newValue) {
            synchronized (this.sync) {
                return this.map.replace(key, oldValue, newValue);
            }
        }
        
        @Deprecated
        public V putIfAbsent(final Long key, final V value) {
            synchronized (this.sync) {
                return this.map.putIfAbsent(key, value);
            }
        }
        
        @Deprecated
        public V computeIfAbsent(final Long key, final java.util.function.Function<? super Long, ? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        @Deprecated
        public V computeIfPresent(final Long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfPresent(key, remappingFunction);
            }
        }
        
        @Deprecated
        public V compute(final Long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.compute(key, remappingFunction);
            }
        }
        
        @Deprecated
        public V merge(final Long key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.merge(key, value, remappingFunction);
            }
        }
    }
}
