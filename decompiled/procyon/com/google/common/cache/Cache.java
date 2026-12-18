// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.cache;

import java.util.concurrent.ConcurrentMap;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Callable;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.CompatibleWith;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.DoNotMock;

@DoNotMock("Use CacheBuilder.newBuilder().build()")
@GwtCompatible
public interface Cache<K, V>
{
    @CanIgnoreReturnValue
    V getIfPresent(@CompatibleWith("K") final Object key);
    
    @CanIgnoreReturnValue
    V get(final K key, final Callable<? extends V> loader) throws ExecutionException;
    
    ImmutableMap<K, V> getAllPresent(final Iterable<?> keys);
    
    void put(final K key, final V value);
    
    void putAll(final Map<? extends K, ? extends V> m);
    
    void invalidate(@CompatibleWith("K") final Object key);
    
    void invalidateAll(final Iterable<?> keys);
    
    void invalidateAll();
    
    long size();
    
    CacheStats stats();
    
    ConcurrentMap<K, V> asMap();
    
    void cleanUp();
}
