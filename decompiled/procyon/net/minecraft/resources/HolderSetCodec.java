// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import java.util.Iterator;
import java.util.ArrayList;
import net.minecraft.core.HolderOwner;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.tags.TagKey;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.Codec;

public class HolderSetCodec<E> implements Codec<HolderSet<E>>
{
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<Holder<E>> elementCodec;
    private final Codec<List<Holder<E>>> homogenousListCodec;
    private final Codec<Either<TagKey<E>, List<Holder<E>>>> registryAwareCodec;
    
    private static <E> Codec<List<Holder<E>>> homogenousList(final Codec<Holder<E>> holderCodec, final boolean disallowInline) {
        final Codec<List<Holder<E>>> codec = holderCodec.listOf().validate(ExtraCodecs.ensureHomogenous(Holder::kind));
        return disallowInline ? codec : ExtraCodecs.compactListCodec(holderCodec, codec);
    }
    
    public static <E> Codec<HolderSet<E>> create(final ResourceKey<? extends Registry<E>> registryKey, final Codec<Holder<E>> holderCodec, final boolean disallowInline) {
        return new HolderSetCodec<E>(registryKey, holderCodec, disallowInline);
    }
    
    private HolderSetCodec(final ResourceKey<? extends Registry<E>> registryKey, final Codec<Holder<E>> elementCodec, final boolean disallowInline) {
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
        this.homogenousListCodec = homogenousList(elementCodec, disallowInline);
        this.registryAwareCodec = Codec.either(TagKey.hashedCodec(registryKey), this.homogenousListCodec);
    }
    
    @Override
    public <T> DataResult<Pair<HolderSet<E>, T>> decode(final DynamicOps<T> ops, final T input) {
        if (ops instanceof final RegistryOps registryOps2) {
            final RegistryOps<T> registryOps = registryOps2;
            final Optional<HolderGetter<E>> optional = registryOps.getter((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
            if (optional.isPresent()) {
                final HolderGetter<E> holderGetter = optional.get();
                return this.registryAwareCodec.decode(ops, input).flatMap(pair -> {
                    final DataResult<HolderSet<E>> dataResult = pair.getFirst().map(tagKey -> lookupTag(holderGetter, (TagKey<Object>)tagKey), list -> DataResult.success(HolderSet.direct((List<? extends Holder<Object>>)list)));
                    return dataResult.map(holderSet -> Pair.of(holderSet, pair.getSecond()));
                });
            }
        }
        return (DataResult<Pair<HolderSet<E>, T>>)this.decodeWithoutRegistry((DynamicOps<Object>)ops, input);
    }
    
    private static <E> DataResult<HolderSet<E>> lookupTag(final HolderGetter<E> input, final TagKey<E> tagKey) {
        return input.get(tagKey).map((Function<? super HolderSet.Named<E>, ? extends DataResult<HolderSet<E>>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Missing tag: '" + String.valueOf(tagKey.location()) + "' in '" + String.valueOf(tagKey.registry().identifier())));
    }
    
    @Override
    public <T> DataResult<T> encode(final HolderSet<E> input, final DynamicOps<T> ops, final T prefix) {
        if (ops instanceof final RegistryOps registryOps2) {
            final RegistryOps<T> registryOps = registryOps2;
            final Optional<HolderOwner<E>> optional = registryOps.owner((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
            if (optional.isPresent()) {
                if (!input.canSerializeIn(optional.get())) {
                    return DataResult.error(() -> "HolderSet " + String.valueOf(input) + " is not valid in current registry set");
                }
                return this.registryAwareCodec.encode(input.unwrap().mapRight((Function<? super List<Holder<E>>, ? extends List<Holder<E>>>)List::copyOf), ops, prefix);
            }
        }
        return (DataResult<T>)this.encodeWithoutRegistry(input, (DynamicOps<Object>)ops, prefix);
    }
    
    private <T> DataResult<Pair<HolderSet<E>, T>> decodeWithoutRegistry(final DynamicOps<T> ops, final T input) {
        return this.elementCodec.listOf().decode(ops, input).flatMap(pair -> {
            final List<Holder.Direct<E>> list = new ArrayList<Holder.Direct<E>>();
            pair.getFirst().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Holder<E> holder = iterator.next();
                if (holder instanceof final Holder.Direct direct) {
                    final Holder.Direct<E> direct = direct;
                    list.add(direct);
                }
                else {
                    return DataResult.error(() -> "Can't decode element " + String.valueOf(holder) + " without registry");
                }
            }
            return (DataResult<Object>)DataResult.success(new Pair(HolderSet.direct((List<? extends Holder<Object>>)list), pair.getSecond()));
        });
    }
    
    private <T> DataResult<T> encodeWithoutRegistry(final HolderSet<E> input, final DynamicOps<T> ops, final T prefix) {
        return this.homogenousListCodec.encode(input.stream().toList(), ops, prefix);
    }
}
