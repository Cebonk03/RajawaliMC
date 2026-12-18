// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.util;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Function;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

@Deprecated(forRemoval = true)
public class LoadingIntMap<V> extends Int2ObjectOpenHashMap<V>
{
    private final com.google.common.base.Function<Integer, V> loader;
    
    public LoadingIntMap(@NotNull final com.google.common.base.Function<Integer, V> loader) {
        this.loader = loader;
    }
    
    public LoadingIntMap(final int expectedSize, @NotNull final com.google.common.base.Function<Integer, V> loader) {
        super(expectedSize);
        this.loader = loader;
    }
    
    public LoadingIntMap(final int expectedSize, final float loadFactor, @NotNull final com.google.common.base.Function<Integer, V> loader) {
        super(expectedSize, loadFactor);
        this.loader = loader;
    }
    
    @Nullable
    @Override
    public V get(final int key) {
        V res = super.get(key);
        if (res == null) {
            res = this.loader.apply(key);
            if (res != null) {
                this.put(key, res);
            }
        }
        return res;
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
