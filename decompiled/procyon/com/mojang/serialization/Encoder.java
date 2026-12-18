// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.stream.Stream;
import java.util.function.Function;
import com.mojang.serialization.codecs.FieldEncoder;

public interface Encoder<A>
{
     <T> DataResult<T> encode(final A p0, final DynamicOps<T> p1, final T p2);
    
    default <T> DataResult<T> encodeStart(final DynamicOps<T> ops, final A input) {
        return this.encode(input, ops, ops.empty());
    }
    
    default MapEncoder<A> fieldOf(final String name) {
        return new FieldEncoder<A>(name, this);
    }
    
    default <B> Encoder<B> comap(final Function<? super B, ? extends A> function) {
        return new Encoder<B>() {
            @Override
            public <T> DataResult<T> encode(final B input, final DynamicOps<T> ops, final T prefix) {
                return Encoder.this.encode(function.apply(input), ops, prefix);
            }
            
            @Override
            public String toString() {
                return Encoder.this.toString() + "[comapped]";
            }
        };
    }
    
    default <B> Encoder<B> flatComap(final Function<? super B, ? extends DataResult<? extends A>> function) {
        return new Encoder<B>() {
            @Override
            public <T> DataResult<T> encode(final B input, final DynamicOps<T> ops, final T prefix) {
                return function.apply(input).flatMap(a -> Encoder.this.encode(a, ops, prefix));
            }
            
            @Override
            public String toString() {
                return Encoder.this.toString() + "[flatComapped]";
            }
        };
    }
    
    default Encoder<A> withLifecycle(final Lifecycle lifecycle) {
        return (Encoder<A>)new Encoder.Encoder$3(this, lifecycle);
    }
    
    default <A> MapEncoder<A> empty() {
        return new MapEncoder.Implementation<A>() {
            @Override
            public <T> RecordBuilder<T> encode(final A input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return prefix;
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.empty();
            }
            
            @Override
            public String toString() {
                return "EmptyEncoder";
            }
        };
    }
    
    default <A> Encoder<A> error(final String error) {
        return (Encoder<A>)new Encoder.Encoder$5(error);
    }
}
