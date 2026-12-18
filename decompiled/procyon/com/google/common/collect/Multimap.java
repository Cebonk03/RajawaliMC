// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.base.Preconditions;
import java.util.function.BiConsumer;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.CompatibleWith;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.DoNotMock;

@DoNotMock("Use ImmutableMultimap, HashMultimap, or another implementation")
@GwtCompatible
public interface Multimap<K, V>
{
    int size();
    
    boolean isEmpty();
    
    boolean containsKey(@CompatibleWith("K") final Object key);
    
    boolean containsValue(@CompatibleWith("V") final Object value);
    
    boolean containsEntry(@CompatibleWith("K") final Object key, @CompatibleWith("V") final Object value);
    
    @CanIgnoreReturnValue
    boolean put(@ParametricNullness final K key, @ParametricNullness final V value);
    
    @CanIgnoreReturnValue
    boolean remove(@CompatibleWith("K") final Object key, @CompatibleWith("V") final Object value);
    
    @CanIgnoreReturnValue
    boolean putAll(@ParametricNullness final K key, final Iterable<? extends V> values);
    
    @CanIgnoreReturnValue
    boolean putAll(final Multimap<? extends K, ? extends V> multimap);
    
    @CanIgnoreReturnValue
    Collection<V> replaceValues(@ParametricNullness final K key, final Iterable<? extends V> values);
    
    @CanIgnoreReturnValue
    Collection<V> removeAll(@CompatibleWith("K") final Object key);
    
    void clear();
    
    Collection<V> get(@ParametricNullness final K key);
    
    Set<K> keySet();
    
    Multiset<K> keys();
    
    Collection<V> values();
    
    Collection<Map.Entry<K, V>> entries();
    
    default void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        this.entries().forEach(entry -> action.accept(entry.getKey(), entry.getValue()));
    }
    
    Map<K, Collection<V>> asMap();
    
    boolean equals(final Object obj);
    
    int hashCode();
}
