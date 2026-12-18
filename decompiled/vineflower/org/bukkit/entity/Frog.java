package org.bukkit.entity;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.Locale;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.util.OldEnum;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

public interface Frog extends Animals {
   @Nullable
   Entity getTongueTarget();

   void setTongueTarget(@Nullable Entity var1);

   @NotNull
   Frog.Variant getVariant();

   void setVariant(@NotNull Frog.Variant var1);

   interface Variant extends OldEnum<Frog.Variant>, Keyed {
      Frog.Variant COLD = getVariant("cold");
      Frog.Variant TEMPERATE = getVariant("temperate");
      Frog.Variant WARM = getVariant("warm");

      @NotNull
      private static Frog.Variant getVariant(@NotNull String key) {
         return RegistryAccess.registryAccess().getRegistry(RegistryKey.FROG_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
      }

      @Deprecated(since = "1.21", forRemoval = true)
      @NotNull
      @ScheduledForRemoval(inVersion = "1.22")
      static Frog.Variant valueOf(@NotNull String name) {
         Frog.Variant variant = RegistryAccess.registryAccess()
            .getRegistry(RegistryKey.FROG_VARIANT)
            .get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
         Preconditions.checkArgument(variant != null, "No frog variant found with the name %s", name);
         return variant;
      }

      @Deprecated(since = "1.21", forRemoval = true)
      @NotNull
      @ScheduledForRemoval(inVersion = "1.22")
      static Frog.Variant[] values() {
         return Lists.newArrayList(RegistryAccess.registryAccess().getRegistry(RegistryKey.FROG_VARIANT)).toArray(new Frog.Variant[0]);
      }
   }
}
