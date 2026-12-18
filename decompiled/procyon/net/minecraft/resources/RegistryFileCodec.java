// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.HolderGetter;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.HolderOwner;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public final class RegistryFileCodec<E> implements Codec<Holder<E>>
{
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<E> elementCodec;
    private final boolean allowInline;
    
    public static <E> RegistryFileCodec<E> create(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec) {
        return create(registryKey, elementCodec, true);
    }
    
    public static <E> RegistryFileCodec<E> create(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, final boolean allowInline) {
        return new RegistryFileCodec<E>(registryKey, elementCodec, allowInline);
    }
    
    private RegistryFileCodec(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, final boolean allowInline) {
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
        this.allowInline = allowInline;
    }
    
    @Override
    public <T> DataResult<T> encode(final Holder<E> input, final DynamicOps<T> ops, final T prefix) {
        if (ops instanceof final RegistryOps registryOps2) {
            final RegistryOps<?> registryOps = registryOps2;
            final Optional<HolderOwner<E>> optional = registryOps.owner((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
            if (optional.isPresent()) {
                if (!input.canSerializeIn(optional.get())) {
                    return DataResult.error(() -> "Element " + String.valueOf(input) + " is not valid in current registry set");
                }
                return input.unwrap().map(resourceKey -> Identifier.CODEC.encode(resourceKey.identifier(), ops, prefix), element -> this.elementCodec.encode(element, ops, prefix));
            }
        }
        return this.elementCodec.encode(input.value(), ops, prefix);
    }
    
    @Override
    public <T> DataResult<Pair<Holder<E>, T>> decode(final DynamicOps<T> ops, final T input) {
        if (!(ops instanceof RegistryOps)) {
            return this.elementCodec.decode(ops, input).map(pair1 -> pair1.mapFirst(Holder::direct));
        }
        final RegistryOps<?> registryOps = (RegistryOps)ops;
        final Optional<HolderGetter<E>> optional = registryOps.getter((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
        if (optional.isEmpty()) {
            return DataResult.error(() -> "Registry does not exist: " + String.valueOf(this.registryKey));
        }
        final HolderGetter<E> holderGetter = optional.get();
        final DataResult<Pair<Identifier, T>> dataResult = Identifier.CODEC.decode(ops, input);
        if (dataResult.result().isEmpty()) {
            return this.allowInline ? this.elementCodec.decode(ops, input).map(pair1 -> pair1.mapFirst(Holder::direct)) : DataResult.error(() -> "Inline definitions not allowed here");
        }
        final Pair<Identifier, T> pair = dataResult.result().get();
        final ResourceKey<E> resourceKey = ResourceKey.create(this.registryKey, (Identifier)pair.getFirst());
        return holderGetter.get(resourceKey).map((Function<? super Holder.Reference<E>, ? extends DataResult<Object>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Failed to get element " + String.valueOf(resourceKey))).map(holder -> Pair.of(holder, pair.getSecond())).setLifecycle(Lifecycle.stable());
    }
    
    @Override
    public String toString() {
        return "RegistryFileCodec[" + String.valueOf(this.registryKey) + " " + String.valueOf(this.elementCodec);
    }
}
