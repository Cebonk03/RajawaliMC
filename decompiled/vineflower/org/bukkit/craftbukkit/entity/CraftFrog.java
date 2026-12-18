package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Frog;

public class CraftFrog extends CraftAnimals implements Frog {
   public CraftFrog(CraftServer server, net.minecraft.world.entity.animal.frog.Frog entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.frog.Frog getHandle() {
      return (net.minecraft.world.entity.animal.frog.Frog)super.entity;
   }

   @Override
   public Entity getTongueTarget() {
      return this.getHandle().getTongueTarget().map(net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
   }

   @Override
   public void setTongueTarget(Entity target) {
      if (target == null) {
         this.getHandle().eraseTongueTarget();
      } else {
         this.getHandle().setTongueTarget(((CraftEntity)target).getHandle());
      }
   }

   @Override
   public Frog.Variant getVariant() {
      return CraftFrog.CraftVariant.minecraftHolderToBukkit(this.getHandle().getVariant());
   }

   @Override
   public void setVariant(Frog.Variant variant) {
      Preconditions.checkArgument(variant != null, "variant cannot be null");
      this.getHandle().setVariant(CraftFrog.CraftVariant.bukkitToMinecraftHolder(variant));
   }

   public static class CraftVariant extends OldEnumHolderable<Frog.Variant, FrogVariant> implements Frog.Variant {
      private static int count = 0;

      public static Frog.Variant minecraftHolderToBukkit(Holder<FrogVariant> minecraft) {
         return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.FROG_VARIANT);
      }

      public static Holder<FrogVariant> bukkitToMinecraftHolder(Frog.Variant bukkit) {
         return CraftRegistry.bukkitToMinecraftHolder(bukkit);
      }

      public CraftVariant(Holder<FrogVariant> holder) {
         super(holder, count++);
      }
   }
}
