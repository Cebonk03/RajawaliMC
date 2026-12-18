package org.bukkit.entity;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Pig extends Steerable, Vehicle {
   Pig.Variant getVariant();

   void setVariant(Pig.Variant var1);

   interface Variant extends Keyed {
      Pig.Variant COLD = getVariant("cold");
      Pig.Variant TEMPERATE = getVariant("temperate");
      Pig.Variant WARM = getVariant("warm");

      private static Pig.Variant getVariant(String key) {
         return RegistryAccess.registryAccess().getRegistry(RegistryKey.PIG_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
      }
   }
}
