// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import java.util.function.Function;
import java.util.function.IntFunction;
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
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

public final class Int2ObjectMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Int2ObjectMaps() {
    }
    
    public static <V> ObjectIterator<Int2ObjectMap.Entry<V>> fastIterator(final Int2ObjectMap<V> map) {
        final ObjectSet<Int2ObjectMap.Entry<V>> entries = map.int2ObjectEntrySet();
        return (entries instanceof Int2ObjectMap.FastEntrySet) ? ((Int2ObjectMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <V> void fastForEach(final Int2ObjectMap<V> map, final Consumer<? super Int2ObjectMap.Entry<V>> consumer) {
        final ObjectSet<Int2ObjectMap.Entry<V>> entries = map.int2ObjectEntrySet();
        if (entries instanceof Int2ObjectMap.FastEntrySet) {
            ((Int2ObjectMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <V> ObjectIterable<Int2ObjectMap.Entry<V>> fastIterable(final Int2ObjectMap<V> map) {
        final ObjectSet<Int2ObjectMap.Entry<V>> entries = map.int2ObjectEntrySet();
        return (ObjectIterable<Int2ObjectMap.Entry<V>>)((entries instanceof Int2ObjectMap.FastEntrySet) ? new Int2ObjectMaps.Int2ObjectMaps$1((ObjectSet)entries) : entries);
    }
    
    public static <V> Int2ObjectMap<V> emptyMap() {
        return Int2ObjectMaps.EMPTY_MAP;
    }
    
    public static <V> Int2ObjectMap<V> singleton(final int key, final V value) {
        return (Int2ObjectMap<V>)new Int2ObjectMaps.Singleton(key, (Object)value);
    }
    
    public static <V> Int2ObjectMap<V> singleton(final Integer key, final V value) {
        return (Int2ObjectMap<V>)new Int2ObjectMaps.Singleton((int)key, (Object)value);
    }
    
    public static <V> Int2ObjectMap<V> synchronize(final Int2ObjectMap<V> m) {
        return new SynchronizedMap<V>(m);
    }
    
    public static <V> Int2ObjectMap<V> synchronize(final Int2ObjectMap<V> m, final Object sync) {
        return new SynchronizedMap<V>(m, sync);
    }
    
    public static <V> Int2ObjectMap<V> unmodifiable(final Int2ObjectMap<? extends V> m) {
        return (Int2ObjectMap<V>)new Int2ObjectMaps.UnmodifiableMap((Int2ObjectMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<V> extends Int2ObjectFunctions.EmptyFunction<V> implements Int2ObjectMap<V>, Serializable, Cloneable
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
        
        public V getOrDefault(final int key, final V defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final IntObjectBiConsumer<? super V> consumer) {
        }
        
        public void putAll(final Map<? extends Integer, ? extends V> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<V>> int2ObjectEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public IntSet keySet() {
            return IntSets.emptySet();
        }
        
        public ObjectCollection<V> values() {
            return (ObjectCollection<V>)ObjectSets.emptySet();
        }
        
        public Object clone() {
            return Int2ObjectMaps.EMPTY_MAP;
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
    
    public static class SynchronizedMap<V> extends Int2ObjectFunctions.SynchronizedFunction<V> implements Int2ObjectMap<V>, Serializable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        protected final Int2ObjectMap<V> map;
        protected transient ObjectSet<Entry<V>> entries;
        protected transient IntSet keys;
        protected transient ObjectCollection<V> values;
        
        protected SynchronizedMap(final Int2ObjectMap<V> m, final Object sync) {
            super((Int2ObjectFunction)m, sync);
            this.map = m;
        }
        
        protected SynchronizedMap(final Int2ObjectMap<V> m) {
            super((Int2ObjectFunction)m);
            this.map = m;
        }
        
        public boolean containsValue(final Object v) {
            synchronized (this.sync) {
                return this.map.containsValue(v);
            }
        }
        
        public void putAll(final Map<? extends Integer, ? extends V> m) {
            synchronized (this.sync) {
                this.map.putAll((Map<?, ?>)m);
            }
        }
        
        public ObjectSet<Entry<V>> int2ObjectEntrySet() {
            synchronized (this.sync) {
                if (this.entries == null) {
                    this.entries = ObjectSets.synchronize(this.map.int2ObjectEntrySet(), this.sync);
                }
                return this.entries;
            }
        }
        
        @Deprecated
        public ObjectSet<Map.Entry<Integer, V>> entrySet() {
            return (ObjectSet<Map.Entry<Integer, V>>)this.int2ObjectEntrySet();
        }
        
        public IntSet keySet() {
            synchronized (this.sync) {
                if (this.keys == null) {
                    this.keys = IntSets.synchronize(this.map.keySet(), this.sync);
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
        
        public V getOrDefault(final int key, final V defaultValue) {
            synchronized (this.sync) {
                return this.map.getOrDefault(key, defaultValue);
            }
        }
        
        public void forEach(final IntObjectBiConsumer<? super V> action) {
            synchronized (this.sync) {
                this.map.forEach(action);
            }
        }
        
        public void replaceAll(final BiFunction<? super Integer, ? super V, ? extends V> function) {
            synchronized (this.sync) {
                this.map.replaceAll((BiFunction<? super Object, ? super Object, ?>)function);
            }
        }
        
        public V putIfAbsent(final int key, final V value) {
            synchronized (this.sync) {
                return this.map.putIfAbsent(key, value);
            }
        }
        
        public boolean remove(final int key, final Object value) {
            synchronized (this.sync) {
                return this.map.remove(key, value);
            }
        }
        
        public V replace(final int key, final V value) {
            synchronized (this.sync) {
                return this.map.replace(key, value);
            }
        }
        
        public boolean replace(final int key, final V oldValue, final V newValue) {
            synchronized (this.sync) {
                return this.map.replace(key, oldValue, newValue);
            }
        }
        
        public V computeIfAbsent(final int key, final IntFunction<? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        public V computeIfAbsent(final int key, final Int2ObjectFunction<? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        public V computeIfPresent(final int key, final BiFunction<? super Integer, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfPresent(key, remappingFunction);
            }
        }
        
        public V compute(final int key, final BiFunction<? super Integer, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.compute(key, remappingFunction);
            }
        }
        
        public V merge(final int key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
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
        public V replace(final Integer key, final V value) {
            synchronized (this.sync) {
                return this.map.replace(key, value);
            }
        }
        
        @Deprecated
        public boolean replace(final Integer key, final V oldValue, final V newValue) {
            synchronized (this.sync) {
                return this.map.replace(key, oldValue, newValue);
            }
        }
        
        @Deprecated
        public V putIfAbsent(final Integer key, final V value) {
            synchronized (this.sync) {
                return this.map.putIfAbsent(key, value);
            }
        }
        
        @Deprecated
        public V computeIfAbsent(final Integer key, final java.util.function.Function<? super Integer, ? extends V> mappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfAbsent(key, mappingFunction);
            }
        }
        
        @Deprecated
        public V computeIfPresent(final Integer key, final BiFunction<? super Integer, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.computeIfPresent(key, remappingFunction);
            }
        }
        
        @Deprecated
        public V compute(final Integer key, final BiFunction<? super Integer, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.compute(key, remappingFunction);
            }
        }
        
        @Deprecated
        public V merge(final Integer key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            synchronized (this.sync) {
                return this.map.merge(key, value, remappingFunction);
            }
        }
    }
}
