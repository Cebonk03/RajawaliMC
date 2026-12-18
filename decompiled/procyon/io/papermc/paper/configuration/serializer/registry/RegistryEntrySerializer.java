// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.registry;

import net.minecraft.resources.Identifier;
import java.util.function.Predicate;
import java.lang.reflect.AnnotatedType;
import org.spongepowered.configurate.serialize.SerializationException;
import io.leangen.geantyref.TypeToken;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.configurate.serialize.ScalarSerializer;

abstract class RegistryEntrySerializer<T, R> extends ScalarSerializer.Annotated<T>
{
    private final RegistryAccess registryAccess;
    private final ResourceKey<? extends Registry<R>> registryKey;
    private final boolean omitMinecraftNamespace;
    
    protected RegistryEntrySerializer(final TypeToken<T> type, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<R>> registryKey, final boolean omitMinecraftNamespace) {
        super((TypeToken)type);
        this.registryAccess = registryAccess;
        this.registryKey = registryKey;
        this.omitMinecraftNamespace = omitMinecraftNamespace;
    }
    
    protected RegistryEntrySerializer(final Class<T> type, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<R>> registryKey, final boolean omitMinecraftNamespace) {
        super((Class)type);
        this.registryAccess = registryAccess;
        this.registryKey = registryKey;
        this.omitMinecraftNamespace = omitMinecraftNamespace;
    }
    
    protected final Registry<R> registry() {
        return this.registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends R>>)this.registryKey);
    }
    
    protected abstract T convertFromResourceKey(final ResourceKey<R> p0) throws SerializationException;
    
    public final T deserialize(final AnnotatedType type, final Object obj) throws SerializationException {
        return this.convertFromResourceKey(this.deserializeKey(obj));
    }
    
    protected abstract ResourceKey<R> convertToResourceKey(final T p0);
    
    protected final Object serialize(final AnnotatedType type, final T item, final Predicate<Class<?>> typeSupported) {
        final ResourceKey<R> key = this.convertToResourceKey(item);
        if (this.omitMinecraftNamespace && key.identifier().getNamespace().equals("minecraft")) {
            return key.identifier().getPath();
        }
        return key.identifier().toString();
    }
    
    private ResourceKey<R> deserializeKey(final Object input) throws SerializationException {
        final Identifier key = Identifier.tryParse(input.toString());
        if (key == null) {
            throw new SerializationException("Could not create a key from " + String.valueOf(input));
        }
        return ResourceKey.create(this.registryKey, key);
    }
}
