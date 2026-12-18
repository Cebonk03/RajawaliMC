package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import io.papermc.paper.entity.PaperShearable;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Snowman;

public class CraftSnowman extends CraftGolem implements Snowman, CraftRangedEntity<SnowGolem>, PaperShearable {
   public CraftSnowman(CraftServer server, SnowGolem entity) {
      super(server, entity);
   }

   public SnowGolem getHandle() {
      return (SnowGolem)super.entity;
   }

   @Override
   public boolean isDerp() {
      return !this.getHandle().hasPumpkin();
   }

   @Override
   public void setDerp(boolean derpMode) {
      this.getHandle().setPumpkin(!derpMode);
   }
}
