package org.bukkit.craftbukkit.block;

import io.papermc.paper.util.OldEnumHolderable;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftBiome extends OldEnumHolderable<org.bukkit.block.Biome, Biome> implements org.bukkit.block.Biome {
   private static int count = 0;

   public static org.bukkit.block.Biome minecraftHolderToBukkit(Holder<Biome> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.BIOME);
   }

   public static @Nullable Holder<Biome> bukkitToMinecraftHolder(org.bukkit.block.Biome bukkit) {
      return bukkit == org.bukkit.block.Biome.CUSTOM ? null : CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public CraftBiome(Holder<Biome> holder) {
      super(holder, count++);
   }

   @Deprecated(forRemoval = true, since = "1.21.5")
   @ScheduledForRemoval(inVersion = "1.22")
   public static class LegacyCustomBiomeImpl implements org.bukkit.block.Biome {
      private static final NamespacedKey LEGACY_CUSTOM_KEY = new NamespacedKey("minecraft", "custom");
      private final int ordinal = CraftBiome.count++;

      @Override
      public NamespacedKey getKey() {
         return LEGACY_CUSTOM_KEY;
      }

      public int compareTo(org.bukkit.block.Biome other) {
         return this.ordinal - other.ordinal();
      }

      @Override
      public String name() {
         return "CUSTOM";
      }

      @Override
      public int ordinal() {
         return this.ordinal;
      }

      @Override
      public boolean equals(Object object) {
         if (object != null && this.getClass() == object.getClass()) {
            CraftBiome.LegacyCustomBiomeImpl that = (CraftBiome.LegacyCustomBiomeImpl)object;
            return this.ordinal == that.ordinal;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hashCode(this.ordinal);
      }

      @Override
      public String toString() {
         return "CUSTOM";
      }
   }
}
