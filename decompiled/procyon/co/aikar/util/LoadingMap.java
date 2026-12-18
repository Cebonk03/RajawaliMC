// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.util;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Set;
import java.util.IdentityHashMap;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.function.Function;
import java.util.Map;
import java.util.AbstractMap;

@Deprecated(forRemoval = true)
public class LoadingMap<K, V> extends AbstractMap<K, V>
{
    private final Map<K, V> backingMap;
    private final Function<K, V> loader;
    
    public LoadingMap(@NotNull final Map<K, V> backingMap, @NotNull final Function<K, V> loader) {
        this.backingMap = backingMap;
        this.loader = loader;
    }
    
    @NotNull
    public static <K, V> Map<K, V> of(@NotNull final Map<K, V> backingMap, @NotNull final Function<K, V> loader) {
        return new LoadingMap<K, V>(backingMap, loader);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newAutoMap(@NotNull final Map<K, V> backingMap, @Nullable final Class<? extends K> keyClass, @NotNull final Class<? extends V> valueClass) {
        return new LoadingMap<K, V>(backingMap, new AutoInstantiatingLoader<K, V>(keyClass, valueClass));
    }
    
    @NotNull
    public static <K, V> Map<K, V> newAutoMap(@NotNull final Map<K, V> backingMap, @NotNull final Class<? extends V> valueClass) {
        return newAutoMap(backingMap, null, valueClass);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashAutoMap(@Nullable final Class<? extends K> keyClass, @NotNull final Class<? extends V> valueClass) {
        return newAutoMap(new HashMap<K, V>(), keyClass, valueClass);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashAutoMap(@NotNull final Class<? extends V> valueClass) {
        return newHashAutoMap((Class<? extends K>)null, valueClass);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashAutoMap(@Nullable final Class<? extends K> keyClass, @NotNull final Class<? extends V> valueClass, final int initialCapacity, final float loadFactor) {
        return newAutoMap(new HashMap<K, V>(initialCapacity, loadFactor), keyClass, valueClass);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashAutoMap(@NotNull final Class<? extends V> valueClass, final int initialCapacity, final float loadFactor) {
        return newHashAutoMap((Class<? extends K>)null, valueClass, initialCapacity, loadFactor);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashMap(@NotNull final Function<K, V> loader) {
        return new LoadingMap<K, V>(new HashMap<K, V>(), loader);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashMap(@NotNull final Function<K, V> loader, final int initialCapacity) {
        return new LoadingMap<K, V>(new HashMap<K, V>(initialCapacity), loader);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newHashMap(@NotNull final Function<K, V> loader, final int initialCapacity, final float loadFactor) {
        return new LoadingMap<K, V>(new HashMap<K, V>(initialCapacity, loadFactor), loader);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newIdentityHashMap(@NotNull final Function<K, V> loader) {
        return new LoadingMap<K, V>(new IdentityHashMap<K, V>(), loader);
    }
    
    @NotNull
    public static <K, V> Map<K, V> newIdentityHashMap(@NotNull final Function<K, V> loader, final int initialCapacity) {
        return new LoadingMap<K, V>(new IdentityHashMap<K, V>(initialCapacity), loader);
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
        return this.backingMap.containsKey(key);
    }
    
    @Override
    public boolean containsValue(@Nullable final Object value) {
        return this.backingMap.containsValue(value);
    }
    
    @Nullable
    @Override
    public V get(@Nullable final Object key) {
        final V v = this.backingMap.get(key);
        if (v != null) {
            return v;
        }
        return this.backingMap.computeIfAbsent((K)key, (Function<? super K, ? extends V>)this.loader);
    }
    
    @Nullable
    @Override
    public V put(@Nullable final K key, @Nullable final V value) {
        return this.backingMap.put(key, value);
    }
    
    @Nullable
    @Override
    public V remove(@Nullable final Object key) {
        return this.backingMap.remove(key);
    }
    
    @Override
    public void putAll(@NotNull final Map<? extends K, ? extends V> m) {
        this.backingMap.putAll(m);
    }
    
    @Override
    public void clear() {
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
    
    @Override
    public boolean equals(@Nullable final Object o) {
        return this.backingMap.equals(o);
    }
    
    @Override
    public int hashCode() {
        return this.backingMap.hashCode();
    }
    
    @NotNull
    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return this.backingMap.entrySet();
    }
    
    @NotNull
    public LoadingMap<K, V> clone() {
        return new LoadingMap<K, V>(this.backingMap, this.loader);
    }
    
    private static class AutoInstantiatingLoader<K, V> implements Function<K, V>
    {
        final Constructor<? extends V> constructor;
        private final Class<? extends V> valueClass;
        
        AutoInstantiatingLoader(@Nullable final Class<? extends K> keyClass, @NotNull final Class<? extends V> valueClass) {
            try {
                this.valueClass = valueClass;
                if (keyClass != null) {
                    this.constructor = valueClass.getConstructor(keyClass);
                }
                else {
                    this.constructor = null;
                }
            }
            catch (final NoSuchMethodException e) {
                throw new IllegalStateException(valueClass.getName() + " does not have a constructor for " + ((keyClass != null) ? keyClass.getName() : null));
            }
        }
        
        @NotNull
        @Override
        public V apply(@Nullable final K input) {
            try {
                return (this.constructor != null) ? this.constructor.newInstance(input) : this.valueClass.newInstance();
            }
            catch (final Exception e) {
                throw new ExceptionInInitializerError(e);
            }
        }
        
        @Override
        public int hashCode() {
            return super.hashCode();
        }
        
        @Override
        public boolean equals(final Object object) {
            return false;
        }
    }
    
    public abstract static class Feeder<T> implements Function<T, T>
    {
        @Nullable
        @Override
        public T apply(@Nullable final Object input) {
            return this.apply();
        }
        
        @Nullable
        public abstract T apply();
    }
}
