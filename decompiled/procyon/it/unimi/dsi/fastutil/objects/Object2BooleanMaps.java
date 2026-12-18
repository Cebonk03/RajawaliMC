// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.booleans.BooleanSets;
import it.unimi.dsi.fastutil.booleans.BooleanCollection;
import java.util.Map;
import java.io.Serializable;
import java.util.function.Consumer;

public final class Object2BooleanMaps
{
    public static final EmptyMap EMPTY_MAP;
    
    private Object2BooleanMaps() {
    }
    
    public static <K> ObjectIterator<Object2BooleanMap.Entry<K>> fastIterator(final Object2BooleanMap<K> map) {
        final ObjectSet<Object2BooleanMap.Entry<K>> entries = map.object2BooleanEntrySet();
        return (entries instanceof Object2BooleanMap.FastEntrySet) ? ((Object2BooleanMap.FastEntrySet)entries).fastIterator() : entries.iterator();
    }
    
    public static <K> void fastForEach(final Object2BooleanMap<K> map, final Consumer<? super Object2BooleanMap.Entry<K>> consumer) {
        final ObjectSet<Object2BooleanMap.Entry<K>> entries = map.object2BooleanEntrySet();
        if (entries instanceof Object2BooleanMap.FastEntrySet) {
            ((Object2BooleanMap.FastEntrySet)entries).fastForEach(consumer);
        }
        else {
            entries.forEach(consumer);
        }
    }
    
    public static <K> ObjectIterable<Object2BooleanMap.Entry<K>> fastIterable(final Object2BooleanMap<K> map) {
        final ObjectSet<Object2BooleanMap.Entry<K>> entries = map.object2BooleanEntrySet();
        return (ObjectIterable<Object2BooleanMap.Entry<K>>)((entries instanceof Object2BooleanMap.FastEntrySet) ? new Object2BooleanMaps.Object2BooleanMaps$1((ObjectSet)entries) : entries);
    }
    
    public static <K> Object2BooleanMap<K> emptyMap() {
        return Object2BooleanMaps.EMPTY_MAP;
    }
    
    public static <K> Object2BooleanMap<K> singleton(final K key, final boolean value) {
        return (Object2BooleanMap<K>)new Object2BooleanMaps.Singleton((Object)key, value);
    }
    
    public static <K> Object2BooleanMap<K> singleton(final K key, final Boolean value) {
        return (Object2BooleanMap<K>)new Object2BooleanMaps.Singleton((Object)key, (boolean)value);
    }
    
    public static <K> Object2BooleanMap<K> synchronize(final Object2BooleanMap<K> m) {
        return (Object2BooleanMap<K>)new Object2BooleanMaps.SynchronizedMap((Object2BooleanMap)m);
    }
    
    public static <K> Object2BooleanMap<K> synchronize(final Object2BooleanMap<K> m, final Object sync) {
        return (Object2BooleanMap<K>)new Object2BooleanMaps.SynchronizedMap((Object2BooleanMap)m, sync);
    }
    
    public static <K> Object2BooleanMap<K> unmodifiable(final Object2BooleanMap<? extends K> m) {
        return (Object2BooleanMap<K>)new Object2BooleanMaps.UnmodifiableMap((Object2BooleanMap)m);
    }
    
    static {
        EMPTY_MAP = new EmptyMap();
    }
    
    public static class EmptyMap<K> extends Object2BooleanFunctions.EmptyFunction<K> implements Object2BooleanMap<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyMap() {
        }
        
        public boolean containsValue(final boolean v) {
            return false;
        }
        
        @Deprecated
        public Boolean getOrDefault(final Object key, final Boolean defaultValue) {
            return defaultValue;
        }
        
        public boolean getOrDefault(final Object key, final boolean defaultValue) {
            return defaultValue;
        }
        
        public void forEach(final ObjectBooleanBiConsumer<? super K> consumer) {
        }
        
        @Deprecated
        public boolean containsValue(final Object ov) {
            return false;
        }
        
        public void putAll(final Map<? extends K, ? extends Boolean> m) {
            throw new UnsupportedOperationException();
        }
        
        public ObjectSet<Entry<K>> object2BooleanEntrySet() {
            return ObjectSets.emptySet();
        }
        
        public ObjectSet<K> keySet() {
            return ObjectSets.emptySet();
        }
        
        public BooleanCollection values() {
            return (BooleanCollection)BooleanSets.emptySet();
        }
        
        public Object clone() {
            return Object2BooleanMaps.EMPTY_MAP;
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
