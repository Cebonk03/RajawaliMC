package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.animal.cow.CowVariant;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Cow;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftCow extends CraftAbstractCow implements Cow {
   public CraftCow(CraftServer server, net.minecraft.world.entity.animal.cow.Cow entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.cow.Cow getHandle() {
      return (net.minecraft.world.entity.animal.cow.Cow)super.entity;
   }

   @Override
   public Cow.Variant getVariant() {
      return CraftCow.CraftVariant.minecraftHolderToBukkit(this.getHandle().getVariant());
   }

   @Override
   public void setVariant(Cow.Variant variant) {
      Preconditions.checkArgument(variant != null, "variant cannot be null");
      this.getHandle().setVariant(CraftCow.CraftVariant.bukkitToMinecraftHolder(variant));
   }

   public static class CraftVariant extends HolderableBase<CowVariant> implements Cow.Variant {
      public static Cow.Variant minecraftHolderToBukkit(Holder<CowVariant> minecraft) {
         return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.COW_VARIANT);
      }

      public static Holder<CowVariant> bukkitToMinecraftHolder(Cow.Variant bukkit) {
         return CraftRegistry.bukkitToMinecraftHolder(bukkit);
      }

      public CraftVariant(Holder<CowVariant> holder) {
         super(holder);
      }
   }
}
