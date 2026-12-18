package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.WanderingTrader;

public class CraftWanderingTrader extends CraftAbstractVillager implements WanderingTrader {
   public CraftWanderingTrader(CraftServer server, net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader getHandle() {
      return (net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader)super.entity;
   }

   @Override
   public int getDespawnDelay() {
      return this.getHandle().getDespawnDelay();
   }

   @Override
   public void setDespawnDelay(int despawnDelay) {
      this.getHandle().setDespawnDelay(despawnDelay);
   }

   @Override
   public void setCanDrinkPotion(boolean bool) {
      this.getHandle().canDrinkPotion = bool;
   }

   @Override
   public boolean canDrinkPotion() {
      return this.getHandle().canDrinkPotion;
   }

   @Override
   public void setCanDrinkMilk(boolean bool) {
      this.getHandle().canDrinkMilk = bool;
   }

   @Override
   public boolean canDrinkMilk() {
      return this.getHandle().canDrinkMilk;
   }

   @Override
   public Location getWanderingTowards() {
      BlockPos pos = this.getHandle().getWanderTarget();
      return pos == null ? null : CraftLocation.toBukkit(pos, this.getHandle().level());
   }

   @Override
   public void setWanderingTowards(Location location) {
      BlockPos pos = null;
      if (location != null) {
         pos = CraftLocation.toBlockPosition(location);
      }

      this.getHandle().setWanderTarget(pos);
   }
}
