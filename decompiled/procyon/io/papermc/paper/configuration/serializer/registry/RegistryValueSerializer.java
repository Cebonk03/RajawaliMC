// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.registry;

import org.spongepowered.configurate.serialize.SerializationException;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;
import io.leangen.geantyref.TypeToken;

public final class RegistryValueSerializer<T> extends RegistryEntrySerializer<T, T>
{
    public RegistryValueSerializer(final TypeToken<T> type, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryKey, final boolean omitMinecraftNamespace) {
        super(type, registryAccess, (ResourceKey<? extends Registry<Object>>)registryKey, omitMinecraftNamespace);
    }
    
    public RegistryValueSerializer(final Class<T> type, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryKey, final boolean omitMinecraftNamespace) {
        super(type, registryAccess, (ResourceKey<? extends Registry<Object>>)registryKey, omitMinecraftNamespace);
    }
    
    @Override
    protected T convertFromResourceKey(final ResourceKey<T> key) throws SerializationException {
        final T value = this.registry().getValue(key);
        if (value == null) {
            throw new SerializationException("Missing value in " + String.valueOf(this.registry()) + " with key " + String.valueOf(key.identifier()));
        }
        return value;
    }
    
    @Override
    protected ResourceKey<T> convertToResourceKey(final T value) {
        return this.registry().getResourceKey(value).orElseThrow();
    }
}
