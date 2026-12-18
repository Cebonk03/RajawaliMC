package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperBucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Fish;

public class CraftFish extends CraftWaterMob implements Fish, PaperBucketable {
   public CraftFish(CraftServer server, AbstractFish entity) {
      super(server, entity);
   }

   public AbstractFish getHandle() {
      return (AbstractFish)super.entity;
   }
}
