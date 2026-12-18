// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import com.google.common.collect.Interners;
import java.util.Optional;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.google.common.collect.Interner;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

record TagKey<T>(ResourceKey<? extends Registry<T>> registry, Identifier location) {
    private static final Interner<TagKey<?>> VALUES;
    
    public static <T> Codec<TagKey<T>> codec(final ResourceKey<? extends Registry<T>> registry) {
        return Identifier.CODEC.xmap(path -> create((ResourceKey<? extends Registry<Object>>)registry, path), (Function<? super TagKey<T>, ? extends Identifier>)TagKey::location);
    }
    
    public static <T> Codec<TagKey<T>> hashedCodec(final ResourceKey<? extends Registry<T>> registry) {
        return Codec.STRING.comapFlatMap(location -> location.startsWith("#") ? Identifier.read(location.substring(1)).map(path -> create((ResourceKey<? extends Registry<Object>>)registry, path)) : DataResult.error(() -> "Not a tag id"), tagKey -> "#" + String.valueOf(tagKey.location));
    }
    
    public static <T> StreamCodec<ByteBuf, TagKey<T>> streamCodec(final ResourceKey<? extends Registry<T>> registry) {
        return Identifier.STREAM_CODEC.map(location -> create((ResourceKey<? extends Registry<Object>>)registry, location), (Function<? super TagKey<T>, ? extends Identifier>)TagKey::location);
    }
    
    public static <T> TagKey<T> create(final ResourceKey<? extends Registry<T>> registry, final Identifier location) {
        return (TagKey)TagKey.VALUES.intern(new TagKey<Object>(registry, location));
    }
    
    public boolean isFor(final ResourceKey<? extends Registry<?>> registry) {
        return this.registry == registry;
    }
    
    public <E> Optional<TagKey<E>> cast(final ResourceKey<? extends Registry<E>> registry) {
        return this.isFor(registry) ? Optional.of(this) : Optional.empty();
    }
    
    @Override
    public String toString() {
        return "TagKey[" + String.valueOf(this.registry.identifier()) + " / " + String.valueOf(this.location);
    }
    
    static {
        VALUES = Interners.newWeakInterner();
    }
}
