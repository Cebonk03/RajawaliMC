// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import com.mojang.serialization.Lifecycle;
import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.HolderOwner;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public final class RegistryFixedCodec<E> implements Codec<Holder<E>>
{
    private final ResourceKey<? extends Registry<E>> registryKey;
    
    public static <E> RegistryFixedCodec<E> create(final ResourceKey<? extends Registry<E>> registryKey) {
        return new RegistryFixedCodec<E>(registryKey);
    }
    
    private RegistryFixedCodec(final ResourceKey<? extends Registry<E>> registryKey) {
        this.registryKey = registryKey;
    }
    
    @Override
    public <T> DataResult<T> encode(final Holder<E> holder, final DynamicOps<T> ops, final T value) {
        if (ops instanceof final RegistryOps registryOps2) {
            final RegistryOps<?> registryOps = registryOps2;
            final Optional<HolderOwner<E>> optional = registryOps.owner((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
            if (optional.isPresent()) {
                if (!holder.canSerializeIn(optional.get())) {
                    return DataResult.error(() -> "Element " + String.valueOf(holder) + " is not valid in current registry set");
                }
                return holder.unwrap().map(resourceKey -> Identifier.CODEC.encode(resourceKey.identifier(), ops, value), object -> DataResult.error(() -> "Elements from registry " + String.valueOf(this.registryKey) + " can't be serialized to a value"));
            }
        }
        return DataResult.error(() -> "Can't access registry " + String.valueOf(this.registryKey));
    }
    
    @Override
    public <T> DataResult<Pair<Holder<E>, T>> decode(final DynamicOps<T> ops, final T value) {
        if (ops instanceof final RegistryOps registryOps2) {
            final RegistryOps<?> registryOps = registryOps2;
            final Optional<HolderGetter<E>> optional = registryOps.getter((ResourceKey<? extends Registry<? extends E>>)this.registryKey);
            if (optional.isPresent()) {
                return Identifier.CODEC.decode(ops, value).flatMap(pair -> {
                    final Identifier identifier = pair.getFirst();
                    return optional.get().get(ResourceKey.create((ResourceKey<? extends Registry<Object>>)this.registryKey, identifier)).map((Function<? super Holder.Reference<Object>, ? extends DataResult>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Failed to get element " + String.valueOf(identifier))).map(reference -> Pair.of(reference, pair.getSecond())).setLifecycle(Lifecycle.stable());
                });
            }
        }
        return DataResult.error(() -> "Can't access registry " + String.valueOf(this.registryKey));
    }
    
    @Override
    public String toString() {
        return "RegistryFixedCodec[" + String.valueOf(this.registryKey);
    }
}
