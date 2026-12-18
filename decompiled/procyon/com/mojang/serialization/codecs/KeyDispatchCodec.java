// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.stream.Stream;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;

public class KeyDispatchCodec<K, V> extends MapCodec<V>
{
    private static final String COMPRESSED_VALUE_KEY = "value";
    private final MapCodec<K> keyCodec;
    private final Function<? super V, ? extends DataResult<? extends K>> type;
    private final Function<? super K, ? extends DataResult<? extends MapDecoder<? extends V>>> decoder;
    private final Function<? super V, ? extends DataResult<? extends MapEncoder<V>>> encoder;
    
    protected KeyDispatchCodec(final MapCodec<K> keyCodec, final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapDecoder<? extends V>>> decoder, final Function<? super V, ? extends DataResult<? extends MapEncoder<V>>> encoder) {
        this.keyCodec = keyCodec;
        this.type = type;
        this.decoder = decoder;
        this.encoder = encoder;
    }
    
    public KeyDispatchCodec(final MapCodec<K> keyCodec, final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapCodec<? extends V>>> codec) {
        this((MapCodec)keyCodec, (Function)type, (Function)codec, v -> getCodec((Function<? super Object, ? extends DataResult<?>>)type, (Function<? super Object, ? extends DataResult<? extends MapEncoder<?>>>)codec, v));
    }
    
    @Override
    public <T> DataResult<V> decode(final DynamicOps<T> ops, final MapLike<T> input) {
        return this.keyCodec.decode(ops, input).flatMap(type -> ((DataResult)this.decoder.apply((Object)type)).flatMap(elementDecoder -> {
            if (ops.compressMaps()) {
                final Object value = input.get(ops.createString("value"));
                if (value == null) {
                    return DataResult.error(() -> "Input does not have a \"value\" entry: " + String.valueOf(input));
                }
                else {
                    return elementDecoder.decoder().parse(ops, value).map((Function<? super Object, ?>)Function.identity());
                }
            }
            else {
                return elementDecoder.decode(ops, input).map((Function<? super Object, ?>)Function.identity());
            }
        }));
    }
    
    @Override
    public <T> RecordBuilder<T> encode(final V input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
        final DataResult<? extends MapEncoder<V>> encoderResult = (DataResult<? extends MapEncoder<V>>)this.encoder.apply(input);
        final DataResult<? extends K> typeResult = (DataResult<? extends K>)this.type.apply(input);
        final RecordBuilder<T> builder = prefix.withErrorsFrom(encoderResult).withErrorsFrom(typeResult);
        if (encoderResult.isError() || typeResult.isError()) {
            return builder;
        }
        final MapEncoder<V> elementEncoder = (MapEncoder<V>)encoderResult.getOrThrow();
        final K type = (K)typeResult.getOrThrow();
        if (ops.compressMaps()) {
            return this.keyCodec.encode(type, ops, builder).add("value", elementEncoder.encoder().encodeStart(ops, input));
        }
        final RecordBuilder<T> encodedContents = elementEncoder.encode(input, ops, builder);
        return this.keyCodec.encode(type, ops, encodedContents);
    }
    
    @Override
    public <T> Stream<T> keys(final DynamicOps<T> ops) {
        return Stream.concat((Stream<? extends T>)this.keyCodec.keys((DynamicOps<? extends T>)ops), (Stream<? extends T>)Stream.of(ops.createString("value")));
    }
    
    private static <K, V> DataResult<? extends MapEncoder<V>> getCodec(final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapEncoder<? extends V>>> encoder, final V input) {
        return ((DataResult)type.apply(input)).flatMap(key -> encoder.apply(key).map(Function.identity())).map(c -> c);
    }
    
    @Override
    public String toString() {
        return "KeyDispatchCodec[" + this.keyCodec.toString() + " " + String.valueOf(this.type) + " " + String.valueOf(this.decoder);
    }
}
