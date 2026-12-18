// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Collection;
import java.util.Set;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.GwtCompatible;
import java.util.Map;

@GwtCompatible
public interface BiMap<K, V> extends Map<K, V>
{
    @CanIgnoreReturnValue
    V put(@ParametricNullness final K key, @ParametricNullness final V value);
    
    @CanIgnoreReturnValue
    V forcePut(@ParametricNullness final K key, @ParametricNullness final V value);
    
    void putAll(final Map<? extends K, ? extends V> map);
    
    Set<V> values();
    
    BiMap<V, K> inverse();
}
