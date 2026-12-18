package io.papermc.paper.entity;

import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftFish;
import org.jetbrains.annotations.NotNull;

public class PaperSchoolableFish extends CraftFish implements SchoolableFish {
   public PaperSchoolableFish(CraftServer server, AbstractSchoolingFish entity) {
      super(server, entity);
   }

   public AbstractSchoolingFish getHandle() {
      return (AbstractSchoolingFish)super.entity;
   }

   @Override
   public void startFollowing(@NotNull SchoolableFish fish) {
      if (this.getHandle().isFollower()) {
         this.stopFollowing();
      }

      this.getHandle().startFollowing(((PaperSchoolableFish)fish).getHandle());
   }

   @Override
   public void stopFollowing() {
      this.getHandle().stopFollowing();
   }

   @Override
   public int getSchoolSize() {
      return this.getHandle().schoolSize;
   }

   @Override
   public int getMaxSchoolSize() {
      return this.getHandle().getMaxSchoolSize();
   }

   @Override
   public SchoolableFish getSchoolLeader() {
      AbstractSchoolingFish leader = this.getHandle().leader;
      return leader == null ? null : (SchoolableFish)leader.getBukkitEntity();
   }
}
