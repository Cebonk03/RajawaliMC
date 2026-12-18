// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.HolderLookup;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import com.mojang.datafixers.util.Either;

record EitherHolder<T>(Either<Holder<T>, ResourceKey<T>> contents) {
    public EitherHolder(final Holder<T> holder) {
        this(Either.left(holder));
    }
    
    public EitherHolder(final ResourceKey<T> key) {
        this(Either.right(key));
    }
    
    public static <T> Codec<EitherHolder<T>> codec(final ResourceKey<Registry<T>> registryKey, final Codec<Holder<T>> codec) {
        return Codec.either(codec, ResourceKey.codec((ResourceKey<? extends Registry<Object>>)registryKey).comapFlatMap(key -> DataResult.error(() -> "Cannot parse as key without registry"), (Function<? super Object, ? extends ResourceKey<Object>>)Function.identity())).xmap((Function<? super Either<Holder<T>, Object>, ? extends EitherHolder<T>>)EitherHolder::new, (Function<? super EitherHolder<T>, ? extends Either<Holder<T>, Object>>)EitherHolder::contents);
    }
    
    public static <T> StreamCodec<RegistryFriendlyByteBuf, EitherHolder<T>> streamCodec(final ResourceKey<Registry<T>> registryKey, final StreamCodec<RegistryFriendlyByteBuf, Holder<T>> streamCodec) {
        return (StreamCodec<RegistryFriendlyByteBuf, EitherHolder<T>>)StreamCodec.composite(ByteBufCodecs.either((StreamCodec<? super RegistryFriendlyByteBuf, Holder<T>>)streamCodec, (StreamCodec<? super RegistryFriendlyByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)registryKey)), EitherHolder::contents, EitherHolder::new);
    }
    
    public Optional<T> unwrap(final Registry<T> registry) {
        final Either<Holder<T>, ResourceKey<T>> contents = this.contents;
        final Function<Object, Optional<Object>> function = holder -> Optional.of(holder.value());
        Objects.requireNonNull(registry);
        return (Optional<T>)contents.map((Function<? super Holder<T>, ?>)function, (Function<? super ResourceKey<T>, ?>)registry::getOptional);
    }
    
    public Optional<Holder<T>> unwrap(final HolderLookup.Provider registries) {
        return this.contents.map((Function<? super Holder<T>, ? extends Optional<Holder<T>>>)Optional::of, resourceKey -> registries.get((ResourceKey<Object>)resourceKey).map(reference -> reference));
    }
    
    public Optional<ResourceKey<T>> key() {
        return this.contents.map((Function<? super Holder<T>, ? extends Optional<ResourceKey<T>>>)Holder::unwrapKey, (Function<? super ResourceKey<T>, ? extends Optional<ResourceKey<T>>>)Optional::of);
    }
}
