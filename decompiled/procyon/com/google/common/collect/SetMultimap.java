// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Collection;
import java.util.Map;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Set;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public interface SetMultimap<K, V> extends Multimap<K, V>
{
    Set<V> get(@ParametricNullness final K key);
    
    @CanIgnoreReturnValue
    Set<V> removeAll(final Object key);
    
    @CanIgnoreReturnValue
    Set<V> replaceValues(@ParametricNullness final K key, final Iterable<? extends V> values);
    
    Set<Map.Entry<K, V>> entries();
    
    Map<K, Collection<V>> asMap();
    
    boolean equals(final Object obj);
}
