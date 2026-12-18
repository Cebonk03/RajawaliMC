// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.registry;

import java.util.function.Function;
import org.spongepowered.configurate.serialize.SerializationException;
import com.google.common.base.Preconditions;
import io.leangen.geantyref.TypeFactory;
import java.lang.reflect.Type;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;
import io.leangen.geantyref.TypeToken;
import net.minecraft.core.Holder;

public final class RegistryHolderSerializer<T> extends RegistryEntrySerializer<Holder<T>, T>
{
    public RegistryHolderSerializer(final TypeToken<T> typeToken, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryKey, final boolean omitMinecraftNamespace) {
        super(TypeToken.get(TypeFactory.parameterizedClass((Class)Holder.class, new Type[] { typeToken.getType() })), registryAccess, registryKey, omitMinecraftNamespace);
    }
    
    public RegistryHolderSerializer(final Class<T> type, final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryKey, final boolean omitMinecraftNamespace) {
        this(TypeToken.get((Class)type), registryAccess, (ResourceKey)registryKey, omitMinecraftNamespace);
        Preconditions.checkArgument(type.getTypeParameters().length == 0, "%s must have 0 type parameters", type);
    }
    
    @Override
    protected Holder<T> convertFromResourceKey(final ResourceKey<T> key) throws SerializationException {
        return this.registry().get(key).orElseThrow(() -> new SerializationException("Missing holder in " + String.valueOf(this.registry().key()) + " with key " + String.valueOf(key)));
    }
    
    @Override
    protected ResourceKey<T> convertToResourceKey(final Holder<T> value) {
        return value.unwrap().map((Function<? super ResourceKey<T>, ? extends ResourceKey<T>>)Function.identity(), r -> this.registry().getResourceKey((T)r).orElseThrow());
    }
}
