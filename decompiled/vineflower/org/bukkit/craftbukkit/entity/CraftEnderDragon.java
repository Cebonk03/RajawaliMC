package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import org.bukkit.boss.DragonBattle;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.boss.CraftDragonBattle;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.ComplexEntityPart;
import org.bukkit.entity.EnderDragon;

public class CraftEnderDragon extends CraftMob implements EnderDragon, CraftEnemy {
   public CraftEnderDragon(CraftServer server, net.minecraft.world.entity.boss.enderdragon.EnderDragon entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.boss.enderdragon.EnderDragon getHandle() {
      return (net.minecraft.world.entity.boss.enderdragon.EnderDragon)super.entity;
   }

   @Override
   public Set<ComplexEntityPart> getParts() {
      ImmutableSet.Builder<ComplexEntityPart> builder = ImmutableSet.builder();

      for (EnderDragonPart part : this.getHandle().getSubEntities()) {
         builder.add((ComplexEntityPart)part.getBukkitEntity());
      }

      return builder.build();
   }

   @Override
   public EnderDragon.Phase getPhase() {
      return EnderDragon.Phase.values()[this.getHandle().getEntityData().get(net.minecraft.world.entity.boss.enderdragon.EnderDragon.DATA_PHASE)];
   }

   @Override
   public void setPhase(EnderDragon.Phase phase) {
      this.getHandle().getPhaseManager().setPhase(getMinecraftPhase(phase));
   }

   public static EnderDragon.Phase getBukkitPhase(EnderDragonPhase phase) {
      return EnderDragon.Phase.values()[phase.getId()];
   }

   public static EnderDragonPhase getMinecraftPhase(EnderDragon.Phase phase) {
      return EnderDragonPhase.getById(phase.ordinal());
   }

   @Override
   public BossBar getBossBar() {
      DragonBattle battle = this.getDragonBattle();
      return battle != null ? battle.getBossBar() : null;
   }

   @Override
   public DragonBattle getDragonBattle() {
      return this.getHandle().getDragonFight() != null ? new CraftDragonBattle(this.getHandle().getDragonFight()) : null;
   }

   @Override
   public int getDeathAnimationTicks() {
      return this.getHandle().dragonDeathTime;
   }

   @Override
   public Location getPodium() {
      return CraftLocation.toBukkit(this.getHandle().getPodium(), this.getWorld());
   }

   @Override
   public void setPodium(Location location) {
      if (location == null) {
         this.getHandle().setPodium(null);
      } else {
         Preconditions.checkArgument(
            location.getWorld() == null || location.getWorld().equals(this.getWorld()), "You cannot set a podium in a different world to where the dragon is"
         );
         this.getHandle().setPodium(CraftLocation.toBlockPosition(location));
      }
   }
}
