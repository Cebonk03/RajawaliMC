// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.cache;

import com.google.common.annotations.J2ktIncompatible;
import java.io.Serializable;
import com.google.common.util.concurrent.ListenableFutureTask;
import java.util.concurrent.Executor;
import com.google.common.base.Supplier;
import com.google.common.base.Function;
import java.util.Map;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.util.concurrent.Futures;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public abstract class CacheLoader<K, V>
{
    protected CacheLoader() {
    }
    
    public abstract V load(final K key) throws Exception;
    
    @GwtIncompatible
    public ListenableFuture<V> reload(final K key, final V oldValue) throws Exception {
        Preconditions.checkNotNull(key);
        Preconditions.checkNotNull(oldValue);
        return (ListenableFuture<V>)Futures.immediateFuture(this.load(key));
    }
    
    public Map<K, V> loadAll(final Iterable<? extends K> keys) throws Exception {
        throw new UnsupportedLoadingOperationException();
    }
    
    public static <K, V> CacheLoader<K, V> from(final Function<K, V> function) {
        return new FunctionToCacheLoader<K, V>(function);
    }
    
    public static <V> CacheLoader<Object, V> from(final Supplier<V> supplier) {
        return (CacheLoader<Object, V>)new SupplierToCacheLoader((Supplier<Object>)supplier);
    }
    
    @GwtIncompatible
    public static <K, V> CacheLoader<K, V> asyncReloading(final CacheLoader<K, V> loader, final Executor executor) {
        Preconditions.checkNotNull(loader);
        Preconditions.checkNotNull(executor);
        return new CacheLoader<K, V>() {
            @Override
            public V load(final K key) throws Exception {
                return loader.load(key);
            }
            
            @Override
            public ListenableFuture<V> reload(final K key, final V oldValue) {
                final ListenableFutureTask<V> task = (ListenableFutureTask<V>)ListenableFutureTask.create(() -> {
                    final Object val$loader = loader;
                    return loader.reload(key, oldValue).get();
                });
                executor.execute((Runnable)task);
                return (ListenableFuture<V>)task;
            }
            
            @Override
            public Map<K, V> loadAll(final Iterable<? extends K> keys) throws Exception {
                return loader.loadAll(keys);
            }
        };
    }
    
    private static final class FunctionToCacheLoader<K, V> extends CacheLoader<K, V> implements Serializable
    {
        private final Function<K, V> computingFunction;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        FunctionToCacheLoader(final Function<K, V> computingFunction) {
            this.computingFunction = Preconditions.checkNotNull(computingFunction);
        }
        
        @Override
        public V load(final K key) {
            return this.computingFunction.apply(Preconditions.checkNotNull(key));
        }
    }
    
    private static final class SupplierToCacheLoader<V> extends CacheLoader<Object, V> implements Serializable
    {
        private final Supplier<V> computingSupplier;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        SupplierToCacheLoader(final Supplier<V> computingSupplier) {
            this.computingSupplier = Preconditions.checkNotNull(computingSupplier);
        }
        
        @Override
        public V load(final Object key) {
            Preconditions.checkNotNull(key);
            return this.computingSupplier.get();
        }
    }
    
    public static final class UnsupportedLoadingOperationException extends UnsupportedOperationException
    {
        UnsupportedLoadingOperationException() {
        }
    }
    
    public static final class InvalidCacheLoadException extends RuntimeException
    {
        public InvalidCacheLoadException(final String message) {
            super(message);
        }
    }
}
