package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperSchoolableFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Salmon;

public class CraftSalmon extends PaperSchoolableFish implements Salmon {
   public CraftSalmon(CraftServer server, net.minecraft.world.entity.animal.fish.Salmon entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.fish.Salmon getHandle() {
      return (net.minecraft.world.entity.animal.fish.Salmon)super.entity;
   }

   @Override
   public Salmon.Variant getVariant() {
      return Salmon.Variant.values()[this.getHandle().getVariant().ordinal()];
   }

   @Override
   public void setVariant(Salmon.Variant variant) {
      Preconditions.checkArgument(variant != null, "variant cannot be null");
      this.getHandle().setVariant(net.minecraft.world.entity.animal.fish.Salmon.Variant.values()[variant.ordinal()]);
   }
}
