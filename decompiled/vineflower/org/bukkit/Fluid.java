package org.bukkit;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.papermc.paper.registry.RegistryKey;
import java.util.Locale;
import org.bukkit.util.OldEnum;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

public interface Fluid extends OldEnum<Fluid>, Keyed {
   Fluid EMPTY = getFluid("empty");
   Fluid FLOWING_LAVA = getFluid("flowing_lava");
   Fluid FLOWING_WATER = getFluid("flowing_water");
   Fluid LAVA = getFluid("lava");
   Fluid WATER = getFluid("water");

   @NotNull
   private static Fluid getFluid(@NotNull String key) {
      return Registry.FLUID.getOrThrow(NamespacedKey.minecraft(key));
   }

   @Deprecated(since = "1.21.3", forRemoval = true)
   @NotNull
   @ScheduledForRemoval(inVersion = "1.22")
   static Fluid valueOf(@NotNull String name) {
      Fluid fluid = Bukkit.getUnsafe().get(RegistryKey.FLUID, NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
      Preconditions.checkArgument(fluid != null, "No fluid found with the name %s", name);
      return fluid;
   }

   @Deprecated(since = "1.21.3", forRemoval = true)
   @NotNull
   @ScheduledForRemoval(inVersion = "1.22")
   static Fluid[] values() {
      return Lists.newArrayList(Registry.FLUID).toArray(new Fluid[0]);
   }
}
