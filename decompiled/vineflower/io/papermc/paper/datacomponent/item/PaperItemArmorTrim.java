package io.papermc.paper.datacomponent.item;

import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperItemArmorTrim(ArmorTrim impl) implements ItemArmorTrim, Handleable<ArmorTrim> {
   public ArmorTrim getHandle() {
      return this.impl;
   }

   @Override
   public org.bukkit.inventory.meta.trim.ArmorTrim armorTrim() {
      return new org.bukkit.inventory.meta.trim.ArmorTrim(
         CraftTrimMaterial.minecraftHolderToBukkit(this.impl.material()), CraftTrimPattern.minecraftHolderToBukkit(this.impl.pattern())
      );
   }

   static final class BuilderImpl implements ItemArmorTrim.Builder {
      private org.bukkit.inventory.meta.trim.ArmorTrim armorTrim;

      BuilderImpl(org.bukkit.inventory.meta.trim.ArmorTrim armorTrim) {
         this.armorTrim = armorTrim;
      }

      @Override
      public ItemArmorTrim.Builder armorTrim(org.bukkit.inventory.meta.trim.ArmorTrim armorTrim) {
         this.armorTrim = armorTrim;
         return this;
      }

      public ItemArmorTrim build() {
         return new PaperItemArmorTrim(
            new ArmorTrim(
               CraftTrimMaterial.bukkitToMinecraftHolder(this.armorTrim.getMaterial()), CraftTrimPattern.bukkitToMinecraftHolder(this.armorTrim.getPattern())
            )
         );
      }
   }
}
