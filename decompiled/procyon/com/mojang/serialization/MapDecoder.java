// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Optional;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.ArrayList;

public interface MapDecoder<A> extends Keyable
{
     <T> DataResult<A> decode(final DynamicOps<T> p0, final MapLike<T> p1);
    
    default <T> DataResult<A> compressedDecode(final DynamicOps<T> ops, final T input) {
        if (!ops.compressMaps()) {
            final MapLike<T> map;
            return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(map -> this.decode(ops, (MapLike<Object>)map));
        }
        final Optional<Consumer<Consumer<T>>> inputList = ops.getList(input).result();
        if (!inputList.isPresent()) {
            return DataResult.error(() -> "Input is not a list");
        }
        final KeyCompressor<T> compressor = this.compressor(ops);
        final List<T> entries = new ArrayList<T>();
        final Consumer consumer = inputList.get();
        final List<T> obj = entries;
        Objects.requireNonNull((ArrayList)obj);
        consumer.accept(obj::add);
        final MapLike<T> map = (MapLike<T>)new MapDecoder.MapDecoder$1(this, (List)entries, (KeyCompressor)compressor);
        return this.decode(ops, map);
    }
    
     <T> KeyCompressor<T> compressor(final DynamicOps<T> p0);
    
    default Decoder<A> decoder() {
        return (Decoder<A>)new MapDecoder.MapDecoder$2(this);
    }
    
    default <B> MapDecoder<B> flatMap(final Function<? super A, ? extends DataResult<? extends B>> function) {
        return new Implementation<B>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return MapDecoder.this.keys(ops);
            }
            
            @Override
            public <T> DataResult<B> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return MapDecoder.this.decode(ops, input).flatMap(b -> {
                    final Object val$function = function;
                    return function.apply(b).map(Function.identity());
                });
            }
            
            @Override
            public String toString() {
                return MapDecoder.this.toString() + "[flatMapped]";
            }
        };
    }
    
    default <B> MapDecoder<B> map(final Function<? super A, ? extends B> function) {
        return new Implementation<B>() {
            @Override
            public <T> DataResult<B> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return MapDecoder.this.decode(ops, input).map((Function<? super A, ? extends B>)function);
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return MapDecoder.this.keys(ops);
            }
            
            @Override
            public String toString() {
                return MapDecoder.this.toString() + "[mapped]";
            }
        };
    }
    
    default <E> MapDecoder<E> ap(final MapDecoder<Function<? super A, ? extends E>> decoder) {
        return (MapDecoder<E>)new MapDecoder.MapDecoder$5(this, (MapDecoder)decoder);
    }
    
    default MapDecoder<A> withLifecycle(final Lifecycle lifecycle) {
        return new Implementation<A>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return MapDecoder.this.keys(ops);
            }
            
            @Override
            public <T> DataResult<A> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return MapDecoder.this.decode(ops, input).setLifecycle(lifecycle);
            }
            
            @Override
            public String toString() {
                return MapDecoder.this.toString();
            }
        };
    }
    
    public abstract static class Implementation<A> extends CompressorHolder implements MapDecoder<A>
    {
    }
}
