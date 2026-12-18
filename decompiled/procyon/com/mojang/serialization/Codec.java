// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import com.google.common.base.Suppliers;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Consumer;
import java.util.Objects;
import com.mojang.serialization.codecs.OptionalFieldCodec;
import java.util.Optional;
import com.mojang.serialization.codecs.DispatchedMapCodec;
import java.util.Map;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import com.mojang.serialization.codecs.SimpleMapCodec;
import com.mojang.serialization.codecs.CompoundListCodec;
import com.mojang.serialization.codecs.ListCodec;
import java.util.List;
import com.mojang.serialization.codecs.EitherMapCodec;
import com.mojang.serialization.codecs.PairMapCodec;
import java.util.function.Function;
import com.mojang.serialization.codecs.XorCodec;
import com.mojang.serialization.codecs.EitherCodec;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.codecs.PairCodec;
import java.util.stream.Stream;
import java.util.function.Supplier;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import java.util.stream.LongStream;
import java.util.stream.IntStream;
import java.nio.ByteBuffer;
import com.mojang.serialization.codecs.PrimitiveCodec;

public interface Codec<A> extends Encoder<A>, Decoder<A>
{
    public static final PrimitiveCodec<Boolean> BOOL = new PrimitiveCodec<Boolean>() {
        @Override
        public <T> DataResult<Boolean> read(final DynamicOps<T> ops, final T input) {
            return ops.getBooleanValue(input);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Boolean value) {
            return ops.createBoolean(value);
        }
        
        @Override
        public String toString() {
            return "Bool";
        }
    };
    public static final PrimitiveCodec<Byte> BYTE = new PrimitiveCodec<Byte>() {
        @Override
        public <T> DataResult<Byte> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Byte>)Number::byteValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Byte value) {
            return ops.createByte(value);
        }
        
        @Override
        public String toString() {
            return "Byte";
        }
    };
    public static final PrimitiveCodec<Short> SHORT = new PrimitiveCodec<Short>() {
        @Override
        public <T> DataResult<Short> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Short>)Number::shortValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Short value) {
            return ops.createShort(value);
        }
        
        @Override
        public String toString() {
            return "Short";
        }
    };
    public static final PrimitiveCodec<Integer> INT = new PrimitiveCodec<Integer>() {
        @Override
        public <T> DataResult<Integer> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Integer>)Number::intValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Integer value) {
            return ops.createInt(value);
        }
        
        @Override
        public String toString() {
            return "Int";
        }
    };
    public static final PrimitiveCodec<Long> LONG = new PrimitiveCodec<Long>() {
        @Override
        public <T> DataResult<Long> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Long>)Number::longValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Long value) {
            return ops.createLong(value);
        }
        
        @Override
        public String toString() {
            return "Long";
        }
    };
    public static final PrimitiveCodec<Float> FLOAT = new PrimitiveCodec<Float>() {
        @Override
        public <T> DataResult<Float> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Float>)Number::floatValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Float value) {
            return ops.createFloat(value);
        }
        
        @Override
        public String toString() {
            return "Float";
        }
    };
    public static final PrimitiveCodec<Double> DOUBLE = new PrimitiveCodec<Double>() {
        @Override
        public <T> DataResult<Double> read(final DynamicOps<T> ops, final T input) {
            return ops.getNumberValue(input).map((Function<? super Number, ? extends Double>)Number::doubleValue);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final Double value) {
            return ops.createDouble(value);
        }
        
        @Override
        public String toString() {
            return "Double";
        }
    };
    public static final PrimitiveCodec<String> STRING = new PrimitiveCodec<String>() {
        @Override
        public <T> DataResult<String> read(final DynamicOps<T> ops, final T input) {
            return ops.getStringValue(input);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final String value) {
            return ops.createString(value);
        }
        
        @Override
        public String toString() {
            return "String";
        }
    };
    public static final PrimitiveCodec<ByteBuffer> BYTE_BUFFER = new PrimitiveCodec<ByteBuffer>() {
        @Override
        public <T> DataResult<ByteBuffer> read(final DynamicOps<T> ops, final T input) {
            return ops.getByteBuffer(input);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final ByteBuffer value) {
            return ops.createByteList(value);
        }
        
        @Override
        public String toString() {
            return "ByteBuffer";
        }
    };
    public static final PrimitiveCodec<IntStream> INT_STREAM = new PrimitiveCodec<IntStream>() {
        @Override
        public <T> DataResult<IntStream> read(final DynamicOps<T> ops, final T input) {
            return ops.getIntStream(input);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final IntStream value) {
            return ops.createIntList(value);
        }
        
        @Override
        public String toString() {
            return "IntStream";
        }
    };
    public static final PrimitiveCodec<LongStream> LONG_STREAM = new PrimitiveCodec<LongStream>() {
        @Override
        public <T> DataResult<LongStream> read(final DynamicOps<T> ops, final T input) {
            return ops.getLongStream(input);
        }
        
        @Override
        public <T> T write(final DynamicOps<T> ops, final LongStream value) {
            return ops.createLongList(value);
        }
        
        @Override
        public String toString() {
            return "LongStream";
        }
    };
    public static final Codec<Dynamic<?>> PASSTHROUGH = new Codec<Dynamic<?>>() {
        @Override
        public <T> DataResult<Pair<Dynamic<?>, T>> decode(final DynamicOps<T> ops, final T input) {
            return DataResult.success(Pair.of((Dynamic<?>)new Dynamic<Object>(ops, input), ops.empty()));
        }
        
        @Override
        public <T> DataResult<T> encode(final Dynamic<?> input, final DynamicOps<T> ops, final T prefix) {
            if (input.getValue() == input.getOps().empty()) {
                return DataResult.success(prefix, Lifecycle.experimental());
            }
            final T casted = input.convert(ops).getValue();
            if (prefix == ops.empty()) {
                return DataResult.success(casted, Lifecycle.experimental());
            }
            final DataResult<T> toMap = ops.getMap(casted).flatMap(map -> ops.mergeToMap(prefix, map));
            return toMap.result().map((Function<? super T, ? extends DataResult<T>>)DataResult::success).orElseGet(() -> {
                final DataResult<Object> toList = ops.getStream(casted).flatMap(stream -> ops.mergeToList(prefix, stream.collect(Collectors.toList())));
                return (DataResult<?>)toList.result().map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Don't know how to merge " + String.valueOf(prefix) + " and " + String.valueOf(casted), prefix, Lifecycle.experimental()));
            });
        }
        
        @Override
        public String toString() {
            return "passthrough";
        }
    };
    public static final MapCodec<Unit> EMPTY = MapCodec.unit(Unit.INSTANCE);
    
    default Codec<A> withLifecycle(final Lifecycle lifecycle) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T prefix) {
                return Codec.this.encode(input, ops, prefix).setLifecycle(lifecycle);
            }
            
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                return (DataResult<Pair<A, T>>)Codec.this.decode(ops, input).setLifecycle(lifecycle);
            }
            
            @Override
            public String toString() {
                return Codec.this.toString();
            }
        };
    }
    
    default Codec<A> stable() {
        return this.withLifecycle(Lifecycle.stable());
    }
    
    default Codec<A> deprecated(final int since) {
        return this.withLifecycle(Lifecycle.deprecated(since));
    }
    
    default <A> Codec<A> of(final Encoder<A> encoder, final Decoder<A> decoder) {
        return of(encoder, decoder, "Codec[" + String.valueOf(encoder) + " " + String.valueOf(decoder));
    }
    
    default <A> Codec<A> of(final Encoder<A> encoder, final Decoder<A> decoder, final String name) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                return decoder.decode(ops, input);
            }
            
            @Override
            public <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T prefix) {
                return encoder.encode(input, ops, prefix);
            }
            
            @Override
            public String toString() {
                return name;
            }
        };
    }
    
    default <A> MapCodec<A> of(final MapEncoder<A> encoder, final MapDecoder<A> decoder) {
        return of(encoder, decoder, () -> "MapCodec[" + String.valueOf(encoder) + " " + String.valueOf(decoder));
    }
    
    default <A> MapCodec<A> of(final MapEncoder<A> encoder, final MapDecoder<A> decoder, final Supplier<String> name) {
        return new MapCodec<A>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.concat((Stream<? extends T>)encoder.keys(ops), (Stream<? extends T>)decoder.keys(ops));
            }
            
            @Override
            public <T> DataResult<A> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return decoder.decode(ops, input);
            }
            
            @Override
            public <T> RecordBuilder<T> encode(final A input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return encoder.encode(input, ops, prefix);
            }
            
            @Override
            public String toString() {
                return name.get();
            }
        };
    }
    
    default <F, S> Codec<Pair<F, S>> pair(final Codec<F> first, final Codec<S> second) {
        return (Codec<Pair<F, S>>)new PairCodec((Codec)first, (Codec)second);
    }
    
    default <F, S> Codec<Either<F, S>> either(final Codec<F> first, final Codec<S> second) {
        return new EitherCodec<F, S>(first, second);
    }
    
    default <F, S> Codec<Either<F, S>> xor(final Codec<F> first, final Codec<S> second) {
        return new XorCodec<F, S>(first, second);
    }
    
    default <T> Codec<T> withAlternative(final Codec<T> primary, final Codec<? extends T> alternative) {
        return primary.withAlternative(alternative);
    }
    
    default Codec<A> withAlternative(final Codec<? extends A> alternative) {
        return (Codec<A>)either((Codec<Object>)this, alternative).xmap((Function<? super Either<Object, ? extends Either<Object, ? extends A>>, ? extends Either<Object, ? extends Either<Object, ? extends A>>>)Either::unwrap, (Function<? super Either<Object, ? extends Either<Object, ? extends A>>, ? extends Either<Object, ? extends Either<Object, ? extends A>>>)Either::left);
    }
    
    default <T, U> Codec<T> withAlternative(final Codec<T> primary, final Codec<U> alternative, final Function<U, T> converter) {
        return primary.withAlternative(alternative, converter);
    }
    
    default <U> Codec<A> withAlternative(final Codec<U> alternative, final Function<U, A> converter) {
        return (Codec<A>)either((Codec<Object>)this, alternative).xmap(either -> either.map(v -> v, converter), (Function<? super Either<Object, U>, ? extends Either<Object, U>>)Either::left);
    }
    
    default <F, S> MapCodec<Pair<F, S>> mapPair(final MapCodec<F> first, final MapCodec<S> second) {
        return (MapCodec<Pair<F, S>>)new PairMapCodec((MapCodec<Object>)first, (MapCodec<Object>)second);
    }
    
    default <F, S> MapCodec<Either<F, S>> mapEither(final MapCodec<F> first, final MapCodec<S> second) {
        return (MapCodec<Either<F, S>>)new EitherMapCodec((MapCodec<Object>)first, (MapCodec<Object>)second);
    }
    
    default <E> Codec<List<E>> list(final Codec<E> elementCodec) {
        return list(elementCodec, 0, Integer.MAX_VALUE);
    }
    
    default <E> Codec<List<E>> list(final Codec<E> elementCodec, final int minSize, final int maxSize) {
        return new ListCodec<E>(elementCodec, minSize, maxSize);
    }
    
    default <K, V> Codec<List<Pair<K, V>>> compoundList(final Codec<K> keyCodec, final Codec<V> elementCodec) {
        return (Codec<List<Pair<K, V>>>)new CompoundListCodec((Codec)keyCodec, (Codec)elementCodec);
    }
    
    default <K, V> SimpleMapCodec<K, V> simpleMap(final Codec<K> keyCodec, final Codec<V> elementCodec, final Keyable keys) {
        return new SimpleMapCodec<K, V>(keyCodec, elementCodec, keys);
    }
    
    default <K, V> UnboundedMapCodec<K, V> unboundedMap(final Codec<K> keyCodec, final Codec<V> elementCodec) {
        return new UnboundedMapCodec<K, V>(keyCodec, elementCodec);
    }
    
    default <K, V> Codec<Map<K, V>> dispatchedMap(final Codec<K> keyCodec, final Function<K, Codec<? extends V>> valueCodecFunction) {
        return new DispatchedMapCodec<K, V>(keyCodec, valueCodecFunction);
    }
    
    default <E> Codec<E> stringResolver(final Function<E, String> toString, final Function<String, E> fromString) {
        return Codec.STRING.flatXmap(name -> Optional.ofNullable(fromString.apply(name)).map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown element name:" + name)), e -> Optional.ofNullable((Object)toString.apply(e)).map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Element with unknown name: " + String.valueOf(e))));
    }
    
    default <F> MapCodec<Optional<F>> optionalField(final String name, final Codec<F> elementCodec, final boolean lenient) {
        return (MapCodec<Optional<F>>)new OptionalFieldCodec(name, (Codec<Object>)elementCodec, lenient);
    }
    
    default <A> Codec<A> recursive(final String name, final Function<Codec<A>, Codec<A>> wrapped) {
        return new RecursiveCodec<A>(name, wrapped);
    }
    
    default <A> Codec<A> lazyInitialized(final Supplier<Codec<A>> delegate) {
        return new RecursiveCodec<A>(delegate.toString(), self -> delegate.get());
    }
    
    default Codec<List<A>> listOf() {
        return list(this);
    }
    
    default Codec<List<A>> listOf(final int minSize, final int maxSize) {
        return list(this, minSize, maxSize);
    }
    
    default Codec<List<A>> sizeLimitedListOf(final int maxSize) {
        return this.listOf(0, maxSize);
    }
    
    default <S> Codec<S> xmap(final Function<? super A, ? extends S> to, final Function<? super S, ? extends A> from) {
        return of(this.comap((Function<? super S, ?>)from), this.map((Function<? super Object, ? extends S>)to), this.toString() + "[xmapped]");
    }
    
    default <S> Codec<S> comapFlatMap(final Function<? super A, ? extends DataResult<? extends S>> to, final Function<? super S, ? extends A> from) {
        return of(this.comap((Function<? super S, ?>)from), this.flatMap((Function<? super Object, ? extends DataResult<? extends S>>)to), this.toString() + "[comapFlatMapped]");
    }
    
    default <S> Codec<S> flatComapMap(final Function<? super A, ? extends S> to, final Function<? super S, ? extends DataResult<? extends A>> from) {
        return of(this.flatComap((Function<? super S, ? extends DataResult<?>>)from), this.map((Function<? super Object, ? extends S>)to), this.toString() + "[flatComapMapped]");
    }
    
    default <S> Codec<S> flatXmap(final Function<? super A, ? extends DataResult<? extends S>> to, final Function<? super S, ? extends DataResult<? extends A>> from) {
        return of(this.flatComap((Function<? super S, ? extends DataResult<?>>)from), this.flatMap((Function<? super Object, ? extends DataResult<? extends S>>)to), this.toString() + "[flatXmapped]");
    }
    
    default MapCodec<A> fieldOf(final String name) {
        return MapCodec.of(super.fieldOf(name), super.fieldOf(name), () -> "Field[" + name + ": " + this.toString());
    }
    
    default MapCodec<Optional<A>> optionalFieldOf(final String name) {
        return optionalField(name, this, false);
    }
    
    default MapCodec<A> optionalFieldOf(final String name, final A defaultValue) {
        return this.optionalFieldOf(name, defaultValue, false);
    }
    
    default MapCodec<A> optionalFieldOf(final String name, final A defaultValue, final Lifecycle lifecycleOfDefault) {
        return this.optionalFieldOf(name, Lifecycle.experimental(), defaultValue, lifecycleOfDefault);
    }
    
    default MapCodec<A> optionalFieldOf(final String name, final Lifecycle fieldLifecycle, final A defaultValue, final Lifecycle lifecycleOfDefault) {
        return this.optionalFieldOf(name, fieldLifecycle, defaultValue, lifecycleOfDefault, false);
    }
    
    default MapCodec<Optional<A>> lenientOptionalFieldOf(final String name) {
        return optionalField(name, this, true);
    }
    
    default MapCodec<A> lenientOptionalFieldOf(final String name, final A defaultValue) {
        return this.optionalFieldOf(name, defaultValue, true);
    }
    
    default MapCodec<A> lenientOptionalFieldOf(final String name, final A defaultValue, final Lifecycle lifecycleOfDefault) {
        return this.lenientOptionalFieldOf(name, Lifecycle.experimental(), defaultValue, lifecycleOfDefault);
    }
    
    default MapCodec<A> lenientOptionalFieldOf(final String name, final Lifecycle fieldLifecycle, final A defaultValue, final Lifecycle lifecycleOfDefault) {
        return this.optionalFieldOf(name, fieldLifecycle, defaultValue, lifecycleOfDefault, true);
    }
    
    default MapCodec<A> optionalFieldOf(final String name, final A defaultValue, final boolean lenient) {
        return optionalField(name, (Codec<Object>)this, lenient).xmap(o -> o.orElse(defaultValue), a -> Objects.equals(a, defaultValue) ? Optional.empty() : Optional.of(a));
    }
    
    default MapCodec<A> optionalFieldOf(final String name, final Lifecycle fieldLifecycle, final A defaultValue, final Lifecycle lifecycleOfDefault, final boolean lenient) {
        return optionalField(name, (Codec<Object>)this, lenient).stable().flatXmap(o -> o.map(v -> DataResult.success(v, fieldLifecycle)).orElse(DataResult.success(defaultValue, lifecycleOfDefault)), a -> Objects.equals(a, defaultValue) ? DataResult.success(Optional.empty(), lifecycleOfDefault) : DataResult.success(Optional.of(a), fieldLifecycle));
    }
    
    default Codec<A> mapResult(final ResultFunction<A> function) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T prefix) {
                return function.coApply(ops, input, Codec.this.encode(input, ops, prefix));
            }
            
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                return function.apply(ops, input, Codec.this.decode(ops, input));
            }
            
            @Override
            public String toString() {
                return String.valueOf(Codec.this) + "[mapResult " + String.valueOf(function);
            }
        };
    }
    
    default Codec<A> orElse(final Consumer<String> onError, final A value) {
        return this.orElse(DataFixUtils.consumerToFunction(onError), value);
    }
    
    default Codec<A> orElse(final UnaryOperator<String> onError, final A value) {
        return this.mapResult((ResultFunction<A>)new Codec.Codec$5(this, (UnaryOperator)onError, (Object)value));
    }
    
    default Codec<A> orElseGet(final Consumer<String> onError, final Supplier<? extends A> value) {
        return this.orElseGet(DataFixUtils.consumerToFunction(onError), value);
    }
    
    default Codec<A> orElseGet(final UnaryOperator<String> onError, final Supplier<? extends A> value) {
        return this.mapResult((ResultFunction<A>)new Codec.Codec$6(this, (UnaryOperator)onError, (Supplier)value));
    }
    
    default Codec<A> orElse(final A value) {
        return this.mapResult((ResultFunction<A>)new Codec.Codec$7(this, (Object)value));
    }
    
    default Codec<A> orElseGet(final Supplier<? extends A> value) {
        return this.mapResult((ResultFunction<A>)new Codec.Codec$8(this, (Supplier)value));
    }
    
    default Codec<A> promotePartial(final Consumer<String> onError) {
        return of(this, super.promotePartial(onError));
    }
    
    default <E> Codec<E> dispatch(final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return this.dispatch("type", type, codec);
    }
    
    default <E> Codec<E> dispatch(final String typeKey, final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return this.fieldOf(typeKey).dispatch(type, codec);
    }
    
    default <E> Codec<E> dispatchStable(final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return this.fieldOf("type").dispatchStable(type, codec);
    }
    
    default <E> Codec<E> partialDispatch(final String typeKey, final Function<? super E, ? extends DataResult<? extends A>> type, final Function<? super A, ? extends DataResult<? extends MapCodec<? extends E>>> codec) {
        return this.fieldOf(typeKey).partialDispatch(type, codec);
    }
    
    default <E> MapCodec<E> dispatchMap(final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return this.dispatchMap("type", type, codec);
    }
    
    default <E> MapCodec<E> dispatchMap(final String typeKey, final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return this.fieldOf(typeKey).dispatchMap(type, codec);
    }
    
    default Codec<A> validate(final Function<A, DataResult<A>> checker) {
        return this.flatXmap((Function<? super A, ? extends DataResult<? extends A>>)checker, (Function<? super A, ? extends DataResult<? extends A>>)checker);
    }
    
    default <N extends Number & Comparable<N>> Function<N, DataResult<N>> checkRange(final N minInclusive, final N maxInclusive) {
        return (Function<N, DataResult<N>>)(value -> {
            if (((Comparable)value).compareTo(minInclusive) >= 0 && ((Comparable)value).compareTo(maxInclusive) <= 0) {
                return DataResult.success(value);
            }
            else {
                return DataResult.error(() -> "Value " + String.valueOf(value) + " outside of range [" + String.valueOf(minInclusive) + ":" + String.valueOf(maxInclusive));
            }
        });
    }
    
    default Codec<Integer> intRange(final int minInclusive, final int maxInclusive) {
        final Function<Integer, DataResult<Integer>> checker = checkRange(minInclusive, maxInclusive);
        return Codec.INT.flatXmap((Function<? super Integer, ? extends DataResult<? extends Integer>>)checker, (Function<? super Integer, ? extends DataResult<? extends Integer>>)checker);
    }
    
    default Codec<Float> floatRange(final float minInclusive, final float maxInclusive) {
        final Function<Float, DataResult<Float>> checker = checkRange(minInclusive, maxInclusive);
        return Codec.FLOAT.flatXmap((Function<? super Float, ? extends DataResult<? extends Float>>)checker, (Function<? super Float, ? extends DataResult<? extends Float>>)checker);
    }
    
    default Codec<Double> doubleRange(final double minInclusive, final double maxInclusive) {
        final Function<Double, DataResult<Double>> checker = checkRange(minInclusive, maxInclusive);
        return Codec.DOUBLE.flatXmap((Function<? super Double, ? extends DataResult<? extends Double>>)checker, (Function<? super Double, ? extends DataResult<? extends Double>>)checker);
    }
    
    default Codec<String> string(final int minSize, final int maxSize) {
        return Codec.STRING.validate(value -> {
            final int length = value.length();
            if (length < minSize) {
                return DataResult.error(() -> "String \"" + value + "\" is too short: " + length + ", expected range [" + minSize + "-" + maxSize);
            }
            else if (length > maxSize) {
                return DataResult.error(() -> "String \"" + value + "\" is too long: " + length + ", expected range [" + minSize + "-" + maxSize);
            }
            else {
                return (DataResult<Object>)DataResult.success(value);
            }
        });
    }
    
    default Codec<String> sizeLimitedString(final int maxSize) {
        return string(0, maxSize);
    }
    
    public static class RecursiveCodec<T> implements Codec<T>
    {
        private final String name;
        private final Supplier<Codec<T>> wrapped;
        
        private RecursiveCodec(final String name, final Function<Codec<T>, Codec<T>> wrapped) {
            this.name = name;
            this.wrapped = (Supplier<Codec<T>>)Suppliers.memoize(() -> wrapped.apply(this));
        }
        
        @Override
        public <S> DataResult<Pair<T, S>> decode(final DynamicOps<S> ops, final S input) {
            return this.wrapped.get().decode(ops, input);
        }
        
        @Override
        public <S> DataResult<S> encode(final T input, final DynamicOps<S> ops, final S prefix) {
            return this.wrapped.get().encode(input, ops, prefix);
        }
        
        @Override
        public String toString() {
            return "RecursiveCodec[" + this.name;
        }
    }
    
    public interface ResultFunction<A>
    {
         <T> DataResult<Pair<A, T>> apply(final DynamicOps<T> p0, final T p1, final DataResult<Pair<A, T>> p2);
        
         <T> DataResult<T> coApply(final DynamicOps<T> p0, final A p1, final DataResult<T> p2);
    }
}
