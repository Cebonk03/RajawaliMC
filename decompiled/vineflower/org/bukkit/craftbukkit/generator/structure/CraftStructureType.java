package org.bukkit.craftbukkit.generator.structure;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;

public class CraftStructureType extends org.bukkit.generator.structure.StructureType implements Holderable<StructureType<?>> {
   private final Holder<StructureType<?>> holder;

   public static org.bukkit.generator.structure.StructureType minecraftToBukkit(StructureType<?> minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE_TYPE);
   }

   public static StructureType<?> bukkitToMinecraft(org.bukkit.generator.structure.StructureType bukkit) {
      return CraftRegistry.bukkitToMinecraft(bukkit);
   }

   public CraftStructureType(Holder<StructureType<?>> holder) {
      this.holder = holder;
   }

   @Override
   public Holder<StructureType<?>> getHolder() {
      return this.holder;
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
