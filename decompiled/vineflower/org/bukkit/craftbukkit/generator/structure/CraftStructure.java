package org.bukkit.craftbukkit.generator.structure;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.generator.structure.StructureType;

public class CraftStructure extends org.bukkit.generator.structure.Structure implements Holderable<Structure> {
   private final Holder<Structure> holder;

   public static org.bukkit.generator.structure.Structure minecraftToBukkit(Structure minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE);
   }

   public static Structure bukkitToMinecraft(org.bukkit.generator.structure.Structure bukkit) {
      return CraftRegistry.bukkitToMinecraft(bukkit);
   }

   public static org.bukkit.generator.structure.Structure minecraftHolderToBukkit(Holder<Structure> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.STRUCTURE);
   }

   public static Holder<Structure> bukkitToMinecraftHolder(org.bukkit.generator.structure.Structure bukkit) {
      return CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public CraftStructure(Holder<Structure> holder) {
      this.holder = holder;
   }

   @Override
   public Holder<Structure> getHolder() {
      return this.holder;
   }

   @Override
   public StructureType getStructureType() {
      return CraftStructureType.minecraftToBukkit(this.getHandle().type());
   }

   @Override
   public NamespacedKey getKey() {
      return Holderable.super.getKey();
   }

   @Override
   public int hashCode() {
      return Holderable.super.implHashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return Holderable.super.implEquals(obj);
   }

   @Override
   public String toString() {
      return Holderable.super.implToString();
   }
}
