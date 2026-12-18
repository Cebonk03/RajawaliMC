package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ocelot;

public class CraftOcelot extends CraftAnimals implements Ocelot {
   public CraftOcelot(CraftServer server, net.minecraft.world.entity.animal.feline.Ocelot ocelot) {
      super(server, ocelot);
   }

   public net.minecraft.world.entity.animal.feline.Ocelot getHandle() {
      return (net.minecraft.world.entity.animal.feline.Ocelot)super.entity;
   }

   @Override
   public boolean isTrusting() {
      return this.getHandle().isTrusting();
   }

   @Override
   public void setTrusting(boolean trust) {
      this.getHandle().setTrusting(trust);
   }

   @Override
   public Ocelot.Type getCatType() {
      return Ocelot.Type.WILD_OCELOT;
   }

   @Override
   public void setCatType(Ocelot.Type type) {
      throw new UnsupportedOperationException("Cats are now a different entity!");
   }
}
