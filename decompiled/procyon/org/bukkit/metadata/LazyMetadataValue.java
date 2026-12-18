// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import org.jetbrains.annotations.Nullable;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import java.lang.ref.SoftReference;
import java.util.concurrent.Callable;

@Deprecated
public class LazyMetadataValue extends MetadataValueAdapter
{
    private Callable<Object> lazyValue;
    private CacheStrategy cacheStrategy;
    private SoftReference<Object> internalValue;
    private static final Object ACTUALLY_NULL;
    
    public LazyMetadataValue(@NotNull final Plugin owningPlugin, @NotNull final Callable<Object> lazyValue) {
        this(owningPlugin, CacheStrategy.CACHE_AFTER_FIRST_EVAL, lazyValue);
    }
    
    public LazyMetadataValue(@NotNull final Plugin owningPlugin, @NotNull final CacheStrategy cacheStrategy, @NotNull final Callable<Object> lazyValue) {
        super(owningPlugin);
        Preconditions.checkArgument(cacheStrategy != null, (Object)"cacheStrategy cannot be null");
        Preconditions.checkArgument(lazyValue != null, (Object)"lazyValue cannot be null");
        this.internalValue = new SoftReference<Object>(null);
        this.lazyValue = lazyValue;
        this.cacheStrategy = cacheStrategy;
    }
    
    protected LazyMetadataValue(@NotNull final Plugin owningPlugin) {
        super(owningPlugin);
    }
    
    @Nullable
    @Override
    public Object value() {
        this.eval();
        final Object value = this.internalValue.get();
        if (value == LazyMetadataValue.ACTUALLY_NULL) {
            return null;
        }
        return value;
    }
    
    private synchronized void eval() throws MetadataEvaluationException {
        if (this.cacheStrategy != CacheStrategy.NEVER_CACHE) {
            if (this.internalValue.get() != null) {
                return;
            }
        }
        try {
            Object value = this.lazyValue.call();
            if (value == null) {
                value = LazyMetadataValue.ACTUALLY_NULL;
            }
            this.internalValue = new SoftReference<Object>(value);
        }
        catch (final Exception e) {
            throw new MetadataEvaluationException(e);
        }
    }
    
    @Override
    public synchronized void invalidate() {
        if (this.cacheStrategy != CacheStrategy.CACHE_ETERNALLY) {
            this.internalValue.clear();
        }
    }
    
    static {
        ACTUALLY_NULL = new Object();
    }
    
    public enum CacheStrategy
    {
        CACHE_AFTER_FIRST_EVAL, 
        NEVER_CACHE, 
        CACHE_ETERNALLY;
    }
}
