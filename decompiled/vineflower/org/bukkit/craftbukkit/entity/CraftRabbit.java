package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Rabbit;

public class CraftRabbit extends CraftAnimals implements Rabbit {
   public CraftRabbit(CraftServer server, net.minecraft.world.entity.animal.rabbit.Rabbit entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.rabbit.Rabbit getHandle() {
      return (net.minecraft.world.entity.animal.rabbit.Rabbit)super.entity;
   }

   @Override
   public Rabbit.Type getRabbitType() {
      return Rabbit.Type.values()[this.getHandle().getVariant().ordinal()];
   }

   @Override
   public void setRabbitType(Rabbit.Type type) {
      this.getHandle().setVariant(net.minecraft.world.entity.animal.rabbit.Rabbit.Variant.values()[type.ordinal()]);
   }

   @Override
   public void setMoreCarrotTicks(int ticks) {
      this.getHandle().moreCarrotTicks = ticks;
   }

   @Override
   public int getMoreCarrotTicks() {
      return this.getHandle().moreCarrotTicks;
   }
}
