// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import java.util.Objects;
import net.minecraft.util.Mth;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.function.Supplier;
import com.mojang.brigadier.StringReader;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public interface MinMaxBounds<T extends Number & Comparable<T>>
{
    public static final SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(Component.translatable("argument.range.empty"));
    public static final SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(Component.translatable("argument.range.swapped"));
    
    Bounds<T> bounds();
    
    default Optional<T> min() {
        return this.bounds().min;
    }
    
    default Optional<T> max() {
        return this.bounds().max;
    }
    
    default boolean isAny() {
        return this.bounds().isAny();
    }
    
    record Bounds<T extends Number & Comparable<T>>(Optional<T> min, Optional<T> max) {
        public boolean isAny() {
            return this.min().isEmpty() && this.max().isEmpty();
        }
        
        public DataResult<Bounds<T>> validateSwappedBoundsInCodec() {
            return this.areSwapped() ? DataResult.error(() -> "Swapped bounds in range: " + String.valueOf(this.min()) + " is higher than " + String.valueOf(this.max())) : DataResult.success(this);
        }
        
        public boolean areSwapped() {
            return this.min.isPresent() && this.max.isPresent() && this.min.get().compareTo((T)this.max.get()) > 0;
        }
        
        public Optional<T> asPoint() {
            final Optional<T> optional = this.min();
            final Optional<T> optional2 = this.max();
            return optional.equals(optional2) ? optional : Optional.empty();
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> any() {
            return new Bounds<T>(Optional.empty(), Optional.empty());
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> exactly(final T value) {
            final Optional<T> optional = Optional.of(value);
            return new Bounds<T>(optional, optional);
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> between(final T min, final T max) {
            return new Bounds<T>(Optional.of(min), Optional.of(max));
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> atLeast(final T min) {
            return new Bounds<T>(Optional.of(min), Optional.empty());
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> atMost(final T max) {
            return new Bounds<T>(Optional.empty(), Optional.of(max));
        }
        
        public <U extends Number & Comparable<U>> Bounds<U> map(final Function<T, U> mapper) {
            return new Bounds<U>(this.min.map((Function<? super T, ? extends U>)mapper), this.max.map((Function<? super T, ? extends U>)mapper));
        }
        
        static <T extends Number & Comparable<T>> Codec<Bounds<T>> createCodec(final Codec<T> valueCodec) {
            final Codec<Bounds<T>> codec = RecordCodecBuilder.create(instance -> instance.group(valueCodec.optionalFieldOf("min").forGetter(Bounds::min), valueCodec.optionalFieldOf("max").forGetter(Bounds::max)).apply(instance, Bounds::new));
            return Codec.either(codec, valueCodec).xmap(either -> either.map(bounds -> bounds, object -> exactly(object)), bounds -> {
                final Optional<T> point = bounds.asPoint();
                return point.isPresent() ? Either.right(point.get()) : Either.left(bounds);
            });
        }
        
        static <B extends ByteBuf, T extends Number & Comparable<T>> StreamCodec<B, Bounds<T>> createStreamCodec(final StreamCodec<B, T> valueCodec) {
            return new StreamCodec<B, Bounds<T>>() {
                private static final int MIN_FLAG = 1;
                private static final int MAX_FLAG = 2;
                
                @Override
                public Bounds<T> decode(final B buffer) {
                    final byte _byte = buffer.readByte();
                    final Optional<T> optional = ((_byte & 0x1) != 0x0) ? Optional.of(valueCodec.decode(buffer)) : Optional.empty();
                    final Optional<T> optional2 = ((_byte & 0x2) != 0x0) ? Optional.of(valueCodec.decode(buffer)) : Optional.empty();
                    return new Bounds<T>(optional, optional2);
                }
                
                @Override
                public void encode(final B buffer, final Bounds<T> value) {
                    final Optional<T> optional = value.min();
                    final Optional<T> optional2 = value.max();
                    buffer.writeByte((optional.isPresent() ? 1 : 0) | (optional2.isPresent() ? 2 : 0));
                    optional.ifPresent(min -> {
                        final Object val$valueCodec = valueCodec;
                        valueCodec.encode(buffer, min);
                        return;
                    });
                    optional2.ifPresent(max -> {
                        final Object val$valueCodec2 = valueCodec;
                        valueCodec.encode(buffer, max);
                    });
                }
            };
        }
        
        public static <T extends Number & Comparable<T>> Bounds<T> fromReader(final StringReader reader, final Function<String, T> converter, final Supplier<DynamicCommandExceptionType> errorGetter) throws CommandSyntaxException {
            if (!reader.canRead()) {
                throw MinMaxBounds.ERROR_EMPTY.createWithContext(reader);
            }
            final int cursor = reader.getCursor();
            try {
                final Optional<T> number = readNumber(reader, converter, errorGetter);
                Optional<T> number2;
                if (reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.') {
                    reader.skip();
                    reader.skip();
                    number2 = readNumber(reader, converter, errorGetter);
                }
                else {
                    number2 = number;
                }
                if (number.isEmpty() && number2.isEmpty()) {
                    throw MinMaxBounds.ERROR_EMPTY.createWithContext(reader);
                }
                return new Bounds<T>(number, number2);
            }
            catch (final CommandSyntaxException var6) {
                reader.setCursor(cursor);
                throw new CommandSyntaxException(var6.getType(), var6.getRawMessage(), var6.getInput(), cursor);
            }
        }
        
        private static <T extends Number> Optional<T> readNumber(final StringReader reader, final Function<String, T> converter, final Supplier<DynamicCommandExceptionType> errorGetter) throws CommandSyntaxException {
            final int cursor = reader.getCursor();
            while (reader.canRead() && isAllowedInputChar(reader)) {
                reader.skip();
            }
            final String sub = reader.getString().substring(cursor, reader.getCursor());
            if (sub.isEmpty()) {
                return Optional.empty();
            }
            try {
                return Optional.of(converter.apply(sub));
            }
            catch (final NumberFormatException var6) {
                throw errorGetter.get().createWithContext(reader, sub);
            }
        }
        
        private static boolean isAllowedInputChar(final StringReader reader) {
            final char c = reader.peek();
            return (c >= '0' && c <= '9') || c == '-' || (c == '.' && (!reader.canRead(2) || reader.peek(1) != '.'));
        }
    }
    
    record Doubles(Bounds<Double> bounds, Bounds<Double> boundsSqr) implements MinMaxBounds<Double> {
        public static final Doubles ANY;
        public static final Codec<Doubles> CODEC;
        public static final StreamCodec<ByteBuf, Doubles> STREAM_CODEC;
        
        private Doubles(final Bounds<Double> bounds) {
            this(bounds, bounds.map(Mth::square));
        }
        
        public static Doubles exactly(final double value) {
            return new Doubles(Bounds.exactly(value));
        }
        
        public static Doubles between(final double min, final double max) {
            return new Doubles(Bounds.between(min, max));
        }
        
        public static Doubles atLeast(final double min) {
            return new Doubles(Bounds.atLeast(min));
        }
        
        public static Doubles atMost(final double max) {
            return new Doubles(Bounds.atMost(max));
        }
        
        public boolean matches(final double value) {
            return (!this.bounds.min.isPresent() || this.bounds.min.get() <= value) && (this.bounds.max.isEmpty() || this.bounds.max.get() >= value);
        }
        
        public boolean matchesSqr(final double value) {
            return (!this.boundsSqr.min.isPresent() || this.boundsSqr.min.get() <= value) && (this.boundsSqr.max.isEmpty() || this.boundsSqr.max.get() >= value);
        }
        
        public static Doubles fromReader(final StringReader reader) throws CommandSyntaxException {
            final int cursor = reader.getCursor();
            final Function<String, Double> converter = Double::parseDouble;
            final BuiltInExceptionProvider built_IN_EXCEPTIONS = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            Objects.requireNonNull(built_IN_EXCEPTIONS);
            final Bounds<Double> bounds = Bounds.fromReader(reader, converter, built_IN_EXCEPTIONS::readerInvalidDouble);
            if (bounds.areSwapped()) {
                reader.setCursor(cursor);
                throw Doubles.ERROR_SWAPPED.createWithContext(reader);
            }
            return new Doubles(bounds);
        }
        
        static {
            ANY = new Doubles(Bounds.any());
            CODEC = Bounds.createCodec(Codec.DOUBLE).validate(Bounds::validateSwappedBoundsInCodec).xmap((Function<? super Bounds<Double>, ? extends Doubles>)Doubles::new, (Function<? super Doubles, ? extends Bounds<Double>>)Doubles::bounds);
            STREAM_CODEC = Bounds.createStreamCodec(ByteBufCodecs.DOUBLE).map((Function<? super Bounds<Double>, ? extends Doubles>)Doubles::new, (Function<? super Doubles, ? extends Bounds<Double>>)Doubles::bounds);
        }
    }
    
    record FloatDegrees(Bounds<Float> bounds) implements MinMaxBounds<Float> {
        public static final FloatDegrees ANY;
        public static final Codec<FloatDegrees> CODEC;
        public static final StreamCodec<ByteBuf, FloatDegrees> STREAM_CODEC;
        
        public static FloatDegrees fromReader(final StringReader reader) throws CommandSyntaxException {
            final Function<String, Float> converter = Float::parseFloat;
            final BuiltInExceptionProvider built_IN_EXCEPTIONS = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            Objects.requireNonNull(built_IN_EXCEPTIONS);
            final Bounds<Float> bounds = Bounds.fromReader(reader, converter, built_IN_EXCEPTIONS::readerInvalidFloat);
            return new FloatDegrees(bounds);
        }
        
        static {
            ANY = new FloatDegrees(Bounds.any());
            CODEC = Bounds.createCodec(Codec.FLOAT).xmap((Function<? super Bounds<Float>, ? extends FloatDegrees>)FloatDegrees::new, (Function<? super FloatDegrees, ? extends Bounds<Float>>)FloatDegrees::bounds);
            STREAM_CODEC = Bounds.createStreamCodec(ByteBufCodecs.FLOAT).map((Function<? super Bounds<Float>, ? extends FloatDegrees>)FloatDegrees::new, (Function<? super FloatDegrees, ? extends Bounds<Float>>)FloatDegrees::bounds);
        }
    }
    
    record Ints(Bounds<Integer> bounds, Bounds<Long> boundsSqr) implements MinMaxBounds<Integer> {
        public static final Ints ANY;
        public static final Codec<Ints> CODEC;
        public static final StreamCodec<ByteBuf, Ints> STREAM_CODEC;
        
        private Ints(final Bounds<Integer> bounds) {
            this(bounds, bounds.map(integer -> Mth.square((long)integer)));
        }
        
        public static Ints exactly(final int value) {
            return new Ints(Bounds.exactly(value));
        }
        
        public static Ints between(final int min, final int max) {
            return new Ints(Bounds.between(min, max));
        }
        
        public static Ints atLeast(final int min) {
            return new Ints(Bounds.atLeast(min));
        }
        
        public static Ints atMost(final int max) {
            return new Ints(Bounds.atMost(max));
        }
        
        public boolean matches(final int value) {
            return (!this.bounds.min.isPresent() || this.bounds.min.get() <= value) && (this.bounds.max.isEmpty() || this.bounds.max.get() >= value);
        }
        
        public boolean matchesSqr(final long value) {
            return (!this.boundsSqr.min.isPresent() || this.boundsSqr.min.get() <= value) && (this.boundsSqr.max.isEmpty() || this.boundsSqr.max.get() >= value);
        }
        
        public static Ints fromReader(final StringReader reader) throws CommandSyntaxException {
            final int cursor = reader.getCursor();
            final Function<String, Integer> converter = Integer::parseInt;
            final BuiltInExceptionProvider built_IN_EXCEPTIONS = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            Objects.requireNonNull(built_IN_EXCEPTIONS);
            final Bounds<Integer> bounds = Bounds.fromReader(reader, converter, built_IN_EXCEPTIONS::readerInvalidInt);
            if (bounds.areSwapped()) {
                reader.setCursor(cursor);
                throw Ints.ERROR_SWAPPED.createWithContext(reader);
            }
            return new Ints(bounds);
        }
        
        static {
            ANY = new Ints(Bounds.any());
            CODEC = Bounds.createCodec(Codec.INT).validate(Bounds::validateSwappedBoundsInCodec).xmap((Function<? super Bounds<Integer>, ? extends Ints>)Ints::new, (Function<? super Ints, ? extends Bounds<Integer>>)Ints::bounds);
            STREAM_CODEC = Bounds.createStreamCodec(ByteBufCodecs.INT).map((Function<? super Bounds<Integer>, ? extends Ints>)Ints::new, (Function<? super Ints, ? extends Bounds<Integer>>)Ints::bounds);
        }
    }
}
