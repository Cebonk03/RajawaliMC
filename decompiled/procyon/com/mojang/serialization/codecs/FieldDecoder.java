// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.Objects;
import java.util.stream.Stream;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.MapDecoder;

public final class FieldDecoder<A> extends MapDecoder.Implementation<A>
{
    protected final String name;
    private final Decoder<A> elementCodec;
    
    public FieldDecoder(final String name, final Decoder<A> elementCodec) {
        this.name = name;
        this.elementCodec = elementCodec;
    }
    
    @Override
    public <T> DataResult<A> decode(final DynamicOps<T> ops, final MapLike<T> input) {
        final T value = input.get(this.name);
        if (value == null) {
            return DataResult.error(() -> "No key " + this.name + " in " + String.valueOf(input));
        }
        return this.elementCodec.parse(ops, value);
    }
    
    @Override
    public <T> Stream<T> keys(final DynamicOps<T> ops) {
        return Stream.of(ops.createString(this.name));
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final FieldDecoder<?> that = (FieldDecoder<?>)o;
        return Objects.equals(this.name, that.name) && Objects.equals(this.elementCodec, that.elementCodec);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.elementCodec);
    }
    
    @Override
    public String toString() {
        return "FieldDecoder[" + this.name + ": " + String.valueOf(this.elementCodec);
    }
}
