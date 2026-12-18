package org.bukkit.craftbukkit.inventory.trim;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.Holderable;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import org.bukkit.craftbukkit.CraftRegistry;
import org.jetbrains.annotations.NotNull;

public class CraftTrimPattern extends HolderableBase<TrimPattern> implements org.bukkit.inventory.meta.trim.TrimPattern {
   public static org.bukkit.inventory.meta.trim.TrimPattern minecraftHolderToBukkit(Holder<TrimPattern> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.TRIM_PATTERN);
   }

   public static Holder<TrimPattern> bukkitToMinecraftHolder(org.bukkit.inventory.meta.trim.TrimPattern bukkit) {
      return CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public static Object bukkitToObject(org.bukkit.inventory.meta.trim.TrimPattern bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return ((CraftTrimPattern)bukkit).toBukkitSerializationObject(TrimPattern.DIRECT_CODEC);
   }

   public static org.bukkit.inventory.meta.trim.TrimPattern objectToBukkit(Object object) {
      Preconditions.checkArgument(object != null);
      return Holderable.fromBukkitSerializationObject(object, TrimPattern.CODEC, RegistryKey.TRIM_PATTERN);
   }

   public CraftTrimPattern(Holder<TrimPattern> handle) {
      super(handle);
   }

   @NotNull
   @Override
   public String getTranslationKey() {
      if (!(this.getHandle().description().getContents() instanceof TranslatableContents)) {
         throw new UnsupportedOperationException("Description isn't translatable!");
      } else {
         return ((TranslatableContents)this.getHandle().description().getContents()).getKey();
      }
   }

   @Override
   public Component description() {
      return PaperAdventure.asAdventure(this.getHandle().description());
   }
}
