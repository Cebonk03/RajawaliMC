package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Spider;

public class CraftSpider extends CraftMonster implements Spider {
   public CraftSpider(CraftServer server, net.minecraft.world.entity.monster.spider.Spider entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.spider.Spider getHandle() {
      return (net.minecraft.world.entity.monster.spider.Spider)super.entity;
   }
}
