package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Tadpole;

public class CraftTadpole extends CraftFish implements Tadpole {
   public CraftTadpole(CraftServer server, net.minecraft.world.entity.animal.frog.Tadpole entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.frog.Tadpole getHandle() {
      return (net.minecraft.world.entity.animal.frog.Tadpole)super.entity;
   }

   @Override
   public int getAge() {
      return this.getHandle().age;
   }

   @Override
   public void setAge(int age) {
      this.getHandle().age = age;
   }

   @Override
   public void setAgeLock(boolean lock) {
      this.getHandle().ageLocked = lock;
   }

   @Override
   public boolean getAgeLock() {
      return this.getHandle().ageLocked;
   }
}
