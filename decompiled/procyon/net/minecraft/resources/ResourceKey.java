// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import com.google.common.collect.MapMaker;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import java.util.concurrent.ConcurrentMap;

public class ResourceKey<T>
{
    private static final ConcurrentMap<InternKey, ResourceKey<?>> VALUES;
    private final Identifier registryName;
    private final Identifier identifier;
    
    public static <T> Codec<ResourceKey<T>> codec(final ResourceKey<? extends Registry<T>> registryKey) {
        return Identifier.CODEC.xmap(path -> create((ResourceKey<? extends Registry<Object>>)registryKey, path), (Function<? super ResourceKey<T>, ? extends Identifier>)ResourceKey::identifier);
    }
    
    public static <T> StreamCodec<ByteBuf, ResourceKey<T>> streamCodec(final ResourceKey<? extends Registry<T>> registryKey) {
        return Identifier.STREAM_CODEC.map(location -> create((ResourceKey<? extends Registry<Object>>)registryKey, location), (Function<? super ResourceKey<T>, ? extends Identifier>)ResourceKey::identifier);
    }
    
    public static <T> ResourceKey<T> create(final ResourceKey<? extends Registry<T>> registryKey, final Identifier location) {
        return create(registryKey.identifier, location);
    }
    
    public static <T> ResourceKey<Registry<T>> createRegistryKey(final Identifier location) {
        return create(Registries.ROOT_REGISTRY_NAME, location);
    }
    
    private static <T> ResourceKey<T> create(final Identifier registryName, final Identifier location) {
        return (ResourceKey<T>)ResourceKey.VALUES.computeIfAbsent(new InternKey(registryName, location), key -> new ResourceKey(key.registry, key.identifier));
    }
    
    private ResourceKey(final Identifier registryName, final Identifier identifier) {
        this.registryName = registryName;
        this.identifier = identifier;
    }
    
    @Override
    public String toString() {
        return "ResourceKey[" + String.valueOf(this.registryName) + " / " + String.valueOf(this.identifier);
    }
    
    public boolean isFor(final ResourceKey<? extends Registry<?>> registryKey) {
        return this.registryName.equals(registryKey.identifier());
    }
    
    public <E> Optional<ResourceKey<E>> cast(final ResourceKey<? extends Registry<E>> registryKey) {
        return this.isFor(registryKey) ? Optional.of(this) : Optional.empty();
    }
    
    public Identifier identifier() {
        return this.identifier;
    }
    
    public Identifier registry() {
        return this.registryName;
    }
    
    public ResourceKey<Registry<T>> registryKey() {
        return createRegistryKey(this.registryName);
    }
    
    static {
        VALUES = new MapMaker().weakValues().makeMap();
    }
    
    record InternKey(Identifier registry, Identifier identifier) {}
}
