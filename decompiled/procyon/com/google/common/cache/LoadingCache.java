// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.cache;

import java.util.concurrent.ConcurrentMap;
import com.google.common.collect.ImmutableMap;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.concurrent.ExecutionException;
import com.google.common.annotations.GwtCompatible;
import com.google.common.base.Function;

@GwtCompatible
public interface LoadingCache<K, V> extends Cache<K, V>, Function<K, V>
{
    @CanIgnoreReturnValue
    V get(final K key) throws ExecutionException;
    
    @CanIgnoreReturnValue
    V getUnchecked(final K key);
    
    @CanIgnoreReturnValue
    ImmutableMap<K, V> getAll(final Iterable<? extends K> keys) throws ExecutionException;
    
    @Deprecated
    V apply(final K key);
    
    void refresh(final K key);
    
    ConcurrentMap<K, V> asMap();
}
