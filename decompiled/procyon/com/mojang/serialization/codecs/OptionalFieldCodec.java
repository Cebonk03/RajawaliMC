// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.Objects;
import java.util.stream.Stream;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

public class OptionalFieldCodec<A> extends MapCodec<Optional<A>>
{
    private final String name;
    private final Codec<A> elementCodec;
    private final boolean lenient;
    
    public OptionalFieldCodec(final String name, final Codec<A> elementCodec, final boolean lenient) {
        this.name = name;
        this.elementCodec = elementCodec;
        this.lenient = lenient;
    }
    
    @Override
    public <T> DataResult<Optional<A>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
        final T value = input.get(this.name);
        if (value == null) {
            return DataResult.success(Optional.empty());
        }
        final DataResult<A> parsed = this.elementCodec.parse(ops, value);
        if (parsed.isError() && this.lenient) {
            return DataResult.success(Optional.empty());
        }
        return parsed.map((Function<? super A, ? extends Optional<A>>)Optional::of).setPartial(parsed.resultOrPartial());
    }
    
    @Override
    public <T> RecordBuilder<T> encode(final Optional<A> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
        if (input.isPresent()) {
            return prefix.add(this.name, this.elementCodec.encodeStart(ops, input.get()));
        }
        return prefix;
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
        final OptionalFieldCodec<?> that = (OptionalFieldCodec<?>)o;
        return Objects.equals(this.name, that.name) && Objects.equals(this.elementCodec, that.elementCodec) && this.lenient == that.lenient;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.elementCodec, this.lenient);
    }
    
    @Override
    public String toString() {
        return "OptionalFieldCodec[" + this.name + ": " + String.valueOf(this.elementCodec);
    }
}
