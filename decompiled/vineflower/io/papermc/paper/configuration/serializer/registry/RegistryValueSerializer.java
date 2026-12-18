package io.papermc.paper.configuration.serializer.registry;

import io.leangen.geantyref.TypeToken;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.configurate.serialize.SerializationException;

public final class RegistryValueSerializer<T> extends RegistryEntrySerializer<T, T> {
   public RegistryValueSerializer(
      TypeToken<T> type, RegistryAccess registryAccess, ResourceKey<? extends Registry<T>> registryKey, boolean omitMinecraftNamespace
   ) {
      super(type, registryAccess, registryKey, omitMinecraftNamespace);
   }

   public RegistryValueSerializer(Class<T> type, RegistryAccess registryAccess, ResourceKey<? extends Registry<T>> registryKey, boolean omitMinecraftNamespace) {
      super(type, registryAccess, registryKey, omitMinecraftNamespace);
   }

   @Override
   protected T convertFromResourceKey(ResourceKey<T> key) throws SerializationException {
      T value = this.registry().getValue(key);
      if (value == null) {
         throw new SerializationException("Missing value in " + this.registry() + " with key " + key.identifier());
      } else {
         return value;
      }
   }

   @Override
   protected ResourceKey<T> convertToResourceKey(T value) {
      return this.registry().getResourceKey(value).orElseThrow();
   }
}
