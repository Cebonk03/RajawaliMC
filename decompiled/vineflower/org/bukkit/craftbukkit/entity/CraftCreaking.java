package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.Optionull;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Creaking;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftCreaking extends CraftMonster implements Creaking {
   public CraftCreaking(CraftServer server, net.minecraft.world.entity.monster.creaking.Creaking entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.creaking.Creaking getHandle() {
      return (net.minecraft.world.entity.monster.creaking.Creaking)super.entity;
   }

   @Override
   public @Nullable Location getHome() {
      return Optionull.map(this.getHandle().getHomePos(), pos -> CraftLocation.toBukkit(pos, this.getHandle().level()));
   }

   @Override
   public void activate(Player player) {
      Preconditions.checkArgument(player != null, "player cannot be null");
      this.getHandle().activate(((CraftPlayer)player).getHandle());
   }

   @Override
   public void deactivate() {
      this.getHandle().deactivate();
   }

   @Override
   public boolean isActive() {
      return this.getHandle().isActive();
   }
}
