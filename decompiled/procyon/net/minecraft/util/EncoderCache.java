// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.nbt.Tag;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.CacheBuilder;
import com.mojang.serialization.DataResult;
import com.google.common.cache.LoadingCache;

public class EncoderCache
{
    final LoadingCache<Key<?, ?>, DataResult<?>> cache;
    
    public EncoderCache(final int maxSize) {
        this.cache = CacheBuilder.newBuilder().maximumSize(maxSize).concurrencyLevel(1).softValues().build((CacheLoader<? super Key<?, ?>, DataResult<?>>)new CacheLoader<Key<?, ?>, DataResult<?>>(this) {
            @Override
            public DataResult<?> load(final Key<?, ?> key) {
                return key.resolve();
            }
        });
    }
    
    public <A> Codec<A> wrap(final Codec<A> codec) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                return codec.decode(ops, input);
            }
            
            @Override
            public <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T value) {
                return EncoderCache.this.cache.getUnchecked(new Key<Object, Object>(codec, input, (DynamicOps<Object>)ops)).map(object -> {
                    Object copy;
                    if (object instanceof final Tag tag) {
                        copy = tag.copy();
                    }
                    else {
                        copy = object;
                    }
                    return copy;
                });
            }
        };
    }
    
    record Key<A, T>(Codec<A> codec, A value, DynamicOps<T> ops) {
        public DataResult<T> resolve() {
            return this.codec.encodeStart(this.ops, this.value);
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof Key) {
                    final Key<?, ?> key = (Key<?, ?>)other;
                    if (this.codec == key.codec && this.value.equals(key.value) && this.ops.equals(key.ops)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            int i = System.identityHashCode(this.codec);
            i = 31 * i + this.value.hashCode();
            return 31 * i + this.ops.hashCode();
        }
    }
}
