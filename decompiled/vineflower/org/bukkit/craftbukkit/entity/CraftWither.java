package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.bukkit.boss.BossBar;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Wither;

public class CraftWither extends CraftMonster implements Wither, CraftRangedEntity<WitherBoss> {
   private BossBar bossBar;

   public CraftWither(CraftServer server, WitherBoss entity) {
      super(server, entity);
      if (entity.bossEvent != null) {
         this.bossBar = new CraftBossBar(entity.bossEvent);
      }
   }

   public WitherBoss getHandle() {
      return (WitherBoss)super.entity;
   }

   @Override
   public BossBar getBossBar() {
      return this.bossBar;
   }

   @Override
   public void setTarget(Wither.Head head, LivingEntity livingEntity) {
      Preconditions.checkArgument(head != null, "head cannot be null");
      int entityId = livingEntity != null ? livingEntity.getEntityId() : 0;
      this.getHandle().setAlternativeTarget(head.ordinal(), entityId);
   }

   @Override
   public LivingEntity getTarget(Wither.Head head) {
      Preconditions.checkArgument(head != null, "head cannot be null");
      int entityId = this.getHandle().getAlternativeTarget(head.ordinal());
      if (entityId == 0) {
         return null;
      }

      Entity target = this.getHandle().level().getEntity(entityId);
      return target != null ? (LivingEntity)target.getBukkitEntity() : null;
   }

   @Override
   public int getInvulnerabilityTicks() {
      return this.getHandle().getInvulnerableTicks();
   }

   @Override
   public void setInvulnerabilityTicks(int ticks) {
      Preconditions.checkArgument(ticks >= 0, "ticks must be >=0");
      this.getHandle().setInvulnerableTicks(ticks);
   }

   @Override
   public boolean isCharged() {
      return this.getHandle().isPowered();
   }

   @Override
   public int getInvulnerableTicks() {
      return this.getHandle().getInvulnerableTicks();
   }

   @Override
   public void setInvulnerableTicks(int ticks) {
      this.getHandle().setInvulnerableTicks(ticks);
   }

   @Override
   public boolean canTravelThroughPortals() {
      return this.getHandle().canUsePortal(false);
   }

   @Override
   public void setCanTravelThroughPortals(boolean value) {
      this.getHandle().setCanTravelThroughPortals(value);
   }

   @Override
   public void enterInvulnerabilityPhase() {
      this.getHandle().makeInvulnerable();
   }
}
