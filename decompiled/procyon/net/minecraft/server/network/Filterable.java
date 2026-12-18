// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.Optional;

record Filterable<T>(T raw, Optional<T> filtered) {
    public static <T> Codec<Filterable<T>> codec(final Codec<T> codec) {
        final Codec<Filterable<T>> codec2 = RecordCodecBuilder.create(instance -> instance.group(codec.fieldOf("raw").forGetter(Filterable::raw), codec.optionalFieldOf("filtered").forGetter(Filterable::filtered)).apply(instance, Filterable::new));
        final Codec<Filterable<T>> codec3 = codec.xmap((Function<? super T, ? extends Filterable<T>>)Filterable::passThrough, (Function<? super Filterable<T>, ? extends T>)Filterable::raw);
        return Codec.withAlternative(codec2, codec3);
    }
    
    public static <B extends ByteBuf, T> StreamCodec<B, Filterable<T>> streamCodec(final StreamCodec<B, T> codec) {
        return (StreamCodec<B, Filterable<T>>)StreamCodec.composite((StreamCodec<? super B, T>)codec, Filterable::raw, (StreamCodec<? super B, Optional>)codec.apply(ByteBufCodecs::optional), Filterable::filtered, Filterable::new);
    }
    
    public static <T> Filterable<T> passThrough(final T value) {
        return new Filterable<T>(value, Optional.empty());
    }
    
    public static Filterable<String> from(final FilteredText filteredText) {
        return new Filterable<String>(filteredText.raw(), filteredText.isFiltered() ? Optional.of(filteredText.filteredOrEmpty()) : Optional.empty());
    }
    
    public T get(final boolean filtered) {
        return filtered ? this.filtered.orElse(this.raw) : this.raw;
    }
    
    public <U> Filterable<U> map(final Function<T, U> mappingFunction) {
        return new Filterable<U>(mappingFunction.apply(this.raw), this.filtered.map((Function<? super T, ? extends U>)mappingFunction));
    }
    
    public <U> Optional<Filterable<U>> resolve(final Function<T, Optional<U>> resolver) {
        final Optional<U> optional = resolver.apply(this.raw);
        if (optional.isEmpty()) {
            return Optional.empty();
        }
        if (this.filtered.isPresent()) {
            final Optional<U> optional2 = resolver.apply(this.filtered.get());
            return optional2.isEmpty() ? Optional.empty() : Optional.of(new Filterable<U>(optional.get(), optional2));
        }
        return Optional.of(new Filterable<U>(optional.get(), Optional.empty()));
    }
}
