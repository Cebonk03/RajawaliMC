package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.bukkit.entity.ZombieNautilus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@Experimental
@NonExtendable
public interface ZombieNautilusVariantRegistryEntry {
   ClientTextureAsset clientTextureAsset();

   ZombieNautilusVariantRegistryEntry.Model model();

   @Experimental
   @NonExtendable
   interface Builder extends ZombieNautilusVariantRegistryEntry, RegistryBuilder<ZombieNautilus.Variant> {
      @Contract(value = "_ -> this", mutates = "this")
      ZombieNautilusVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset var1);

      @Contract(value = "_ -> this", mutates = "this")
      ZombieNautilusVariantRegistryEntry.Builder model(ZombieNautilusVariantRegistryEntry.Model var1);
   }

   enum Model {
      NORMAL,
      WARM;
   }
}
