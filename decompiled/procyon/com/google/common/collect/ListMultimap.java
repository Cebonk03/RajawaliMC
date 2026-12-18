// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Collection;
import java.util.Map;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.List;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public interface ListMultimap<K, V> extends Multimap<K, V>
{
    List<V> get(@ParametricNullness final K key);
    
    @CanIgnoreReturnValue
    List<V> removeAll(final Object key);
    
    @CanIgnoreReturnValue
    List<V> replaceValues(@ParametricNullness final K key, final Iterable<? extends V> values);
    
    Map<K, Collection<V>> asMap();
    
    boolean equals(final Object obj);
}
