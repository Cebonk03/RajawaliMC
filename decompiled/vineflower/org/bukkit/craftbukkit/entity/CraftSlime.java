package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Slime;

public class CraftSlime extends CraftMob implements Slime, CraftEnemy {
   public CraftSlime(CraftServer server, net.minecraft.world.entity.monster.Slime entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.Slime getHandle() {
      return (net.minecraft.world.entity.monster.Slime)super.entity;
   }

   @Override
   public int getSize() {
      return this.getHandle().getSize();
   }

   @Override
   public void setSize(int size) {
      this.getHandle().setSize(size, this.getHandle().isAlive());
   }

   @Override
   public boolean canWander() {
      return this.getHandle().canWander();
   }

   @Override
   public void setWander(boolean canWander) {
      this.getHandle().setWander(canWander);
   }
}
