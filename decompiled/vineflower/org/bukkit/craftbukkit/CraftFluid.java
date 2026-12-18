package org.bukkit.craftbukkit;

import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftFluid extends OldEnumHolderable<org.bukkit.Fluid, Fluid> implements org.bukkit.Fluid {
   private static int count = 0;

   public static org.bukkit.Fluid minecraftToBukkit(Fluid minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.FLUID);
   }

   public static Fluid bukkitToMinecraft(org.bukkit.Fluid bukkit) {
      return CraftRegistry.bukkitToMinecraft(bukkit);
   }

   public CraftFluid(Holder<Fluid> holder) {
      super(holder, count++);
   }
}
