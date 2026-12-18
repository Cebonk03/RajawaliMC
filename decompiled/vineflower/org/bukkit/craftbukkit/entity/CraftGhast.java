package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ghast;

public class CraftGhast extends CraftMob implements Ghast, CraftEnemy {
   public CraftGhast(CraftServer server, net.minecraft.world.entity.monster.Ghast entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.Ghast getHandle() {
      return (net.minecraft.world.entity.monster.Ghast)super.entity;
   }

   @Override
   public boolean isCharging() {
      return this.getHandle().isCharging();
   }

   @Override
   public void setCharging(boolean flag) {
      this.getHandle().setCharging(flag);
   }

   @Override
   public int getExplosionPower() {
      return this.getHandle().getExplosionPower();
   }

   @Override
   public void setExplosionPower(int explosionPower) {
      Preconditions.checkArgument(explosionPower >= 0 && explosionPower <= 127, "The explosion power has to be between 0 and 127");
      this.getHandle().setExplosionPower(explosionPower);
   }
}
