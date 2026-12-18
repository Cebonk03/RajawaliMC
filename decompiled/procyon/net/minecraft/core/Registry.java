// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.tags.TagLoader;
import java.util.Iterator;
import com.mojang.datafixers.DataFixUtils;
import java.util.List;
import net.minecraft.tags.TagKey;
import java.util.stream.StreamSupport;
import net.minecraft.util.RandomSource;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Stream;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Keyable;

public interface Registry<T> extends Keyable, HolderLookup.RegistryLookup<T>, IdMap<T>
{
    ResourceKey<? extends Registry<T>> key();
    
    default Codec<T> byNameCodec() {
        return this.referenceHolderWithLifecycle().flatComapMap((Function<? super Holder.Reference<T>, ? extends T>)Holder.Reference::value, object -> this.safeCastToReference(this.wrapAsHolder(object)));
    }
    
    default Codec<Holder<T>> holderByNameCodec() {
        return this.referenceHolderWithLifecycle().flatComapMap(reference -> reference, (Function<? super Holder<T>, ? extends DataResult<? extends Holder.Reference<T>>>)this::safeCastToReference);
    }
    
    default Codec<Holder.Reference<T>> referenceHolderWithLifecycle() {
        final Codec<Holder.Reference<T>> codec = Identifier.CODEC.comapFlatMap(identifier -> this.get(identifier).map((Function<? super Holder.Reference<T>, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown registry key in " + String.valueOf(this.key()) + ": " + String.valueOf(identifier))), reference -> reference.key().identifier());
        return ExtraCodecs.overrideLifecycle(codec, reference -> this.registrationInfo(reference.key()).map((Function<? super RegistrationInfo, ? extends Lifecycle>)RegistrationInfo::lifecycle).orElse(Lifecycle.experimental()));
    }
    
    default DataResult<Holder.Reference<T>> safeCastToReference(final Holder<T> value) {
        DataResult<Holder.Reference<T>> dataResult;
        if (value instanceof final Holder.Reference reference2) {
            final Holder.Reference<T> reference = reference2;
            dataResult = DataResult.success(reference);
        }
        else {
            dataResult = DataResult.error(() -> "Unregistered holder in " + String.valueOf(this.key()) + ": " + String.valueOf(value));
        }
        return dataResult;
    }
    
    default <U> Stream<U> keys(final DynamicOps<U> ops) {
        return this.keySet().stream().map(identifier -> ops.createString(identifier.toString()));
    }
    
    Identifier getKey(final T p0);
    
    Optional<ResourceKey<T>> getResourceKey(final T p0);
    
    int getId(final T p0);
    
    T getValue(final ResourceKey<T> p0);
    
    T getValue(final Identifier p0);
    
    Optional<RegistrationInfo> registrationInfo(final ResourceKey<T> p0);
    
    default Optional<T> getOptional(final Identifier key) {
        return Optional.ofNullable(this.getValue(key));
    }
    
    default Optional<T> getOptional(final ResourceKey<T> registryKey) {
        return Optional.ofNullable((T)this.getValue((ResourceKey<T>)registryKey));
    }
    
    Optional<Holder.Reference<T>> getAny();
    
    default T getValueOrThrow(final ResourceKey<T> key) {
        final T value = this.getValue(key);
        if (value == null) {
            throw new IllegalStateException("Missing key in " + String.valueOf(this.key()) + ": " + String.valueOf(key));
        }
        return value;
    }
    
    Set<Identifier> keySet();
    
    Set<Map.Entry<ResourceKey<T>, T>> entrySet();
    
    Set<ResourceKey<T>> registryKeySet();
    
    Optional<Holder.Reference<T>> getRandom(final RandomSource p0);
    
    default Stream<T> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }
    
    boolean containsKey(final Identifier p0);
    
    boolean containsKey(final ResourceKey<T> p0);
    
    default <T> T register(final Registry<? super T> registry, final String name, final T value) {
        return register(registry, Identifier.parse(name), value);
    }
    
    default <V, T extends V> T register(final Registry<V> registry, final Identifier key, final T value) {
        return register(registry, ResourceKey.create(registry.key(), key), value);
    }
    
    default <V, T extends V> T register(final Registry<V> registry, final ResourceKey<V> key, final T value) {
        ((WritableRegistry)registry).register(key, value, RegistrationInfo.BUILT_IN);
        return value;
    }
    
    default <R, T extends R> Holder.Reference<T> registerForHolder(final Registry<R> registry, final ResourceKey<R> key, final T value) {
        return ((WritableRegistry)registry).register(key, value, RegistrationInfo.BUILT_IN);
    }
    
    default <R, T extends R> Holder.Reference<T> registerForHolder(final Registry<R> registry, final Identifier key, final T value) {
        return registerForHolder(registry, ResourceKey.create(registry.key(), key), value);
    }
    
    Registry<T> freeze();
    
    Holder.Reference<T> createIntrusiveHolder(final T p0);
    
    Optional<Holder.Reference<T>> get(final int p0);
    
    Optional<Holder.Reference<T>> get(final Identifier p0);
    
    Holder<T> wrapAsHolder(final T p0);
    
    default Iterable<Holder<T>> getTagOrEmpty(final TagKey<T> key) {
        return DataFixUtils.orElse(this.get(key), (Iterable<Holder<T>>)List.of());
    }
    
    Stream<HolderSet.Named<T>> getTags();
    
    default IdMap<Holder<T>> asHolderIdMap() {
        return new IdMap<Holder<T>>() {
            @Override
            public int getId(final Holder<T> value) {
                return Registry.this.getId(value.value());
            }
            
            @Override
            public Holder<T> byId(final int id) {
                return Registry.this.get(id).orElse(null);
            }
            
            @Override
            public int size() {
                return Registry.this.size();
            }
            
            @Override
            public Iterator<Holder<T>> iterator() {
                return Registry.this.listElements().map(holder -> holder).iterator();
            }
        };
    }
    
    PendingTags<T> prepareTagReload(final TagLoader.LoadResult<T> p0);
    
    public interface PendingTags<T>
    {
        ResourceKey<? extends Registry<? extends T>> key();
        
        HolderLookup.RegistryLookup<T> lookup();
        
        void apply();
        
        int size();
    }
}
