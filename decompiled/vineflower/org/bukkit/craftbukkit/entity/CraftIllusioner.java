package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Illusioner;

public class CraftIllusioner extends CraftSpellcaster implements Illusioner, CraftRangedEntity<net.minecraft.world.entity.monster.illager.Illusioner> {
   public CraftIllusioner(CraftServer server, net.minecraft.world.entity.monster.illager.Illusioner entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.illager.Illusioner getHandle() {
      return (net.minecraft.world.entity.monster.illager.Illusioner)super.entity;
   }
}
