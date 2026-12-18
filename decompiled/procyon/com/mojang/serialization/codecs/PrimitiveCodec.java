// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;

public interface PrimitiveCodec<A> extends Codec<A>
{
     <T> DataResult<A> read(final DynamicOps<T> p0, final T p1);
    
     <T> T write(final DynamicOps<T> p0, final A p1);
    
    default <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
        return this.read((DynamicOps<Object>)ops, input).map(r -> Pair.of(r, ops.empty()));
    }
    
    default <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T prefix) {
        return ops.mergeToPrimitive(prefix, this.write(ops, input));
    }
}
