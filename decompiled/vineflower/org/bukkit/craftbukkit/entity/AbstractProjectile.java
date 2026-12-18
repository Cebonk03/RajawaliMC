package org.bukkit.craftbukkit.entity;

import java.util.UUID;
import net.minecraft.Optionull;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Projectile;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public abstract class AbstractProjectile extends CraftEntity implements Projectile {
   public AbstractProjectile(CraftServer server, Entity entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.projectile.Projectile getHandle() {
      return (net.minecraft.world.entity.projectile.Projectile)super.entity;
   }

   @Override
   public boolean doesBounce() {
      return false;
   }

   @Override
   public void setBounce(boolean doesBounce) {
   }

   @Override
   public boolean hasLeftShooter() {
      return this.getHandle().leftOwner;
   }

   @Override
   public void setHasLeftShooter(boolean leftShooter) {
      this.getHandle().leftOwner = leftShooter;
   }

   @Override
   public boolean hasBeenShot() {
      return this.getHandle().hasBeenShot;
   }

   @Override
   public void setHasBeenShot(boolean beenShot) {
      this.getHandle().hasBeenShot = beenShot;
   }

   @Override
   public boolean canHitEntity(org.bukkit.entity.Entity entity) {
      return this.getHandle().canHitEntityPublic(((CraftEntity)entity).getHandle());
   }

   @Override
   public void hitEntity(org.bukkit.entity.Entity entity) {
      this.getHandle().preHitTargetOrDeflectSelf(new EntityHitResult(((CraftEntity)entity).getHandle()));
   }

   @Override
   public void hitEntity(org.bukkit.entity.Entity entity, Vector vector) {
      this.getHandle().preHitTargetOrDeflectSelf(new EntityHitResult(((CraftEntity)entity).getHandle(), new Vec3(vector.getX(), vector.getY(), vector.getZ())));
   }

   @Override
   public final ProjectileSource getShooter() {
      this.getHandle().refreshProjectileSource(true);
      return this.getHandle().projectileSource;
   }

   @Override
   public final void setShooter(ProjectileSource shooter) {
      if (shooter instanceof CraftEntity craftEntity) {
         this.getHandle().setOwner(craftEntity.getHandle());
      } else {
         this.getHandle().setOwner(null);
      }

      this.getHandle().projectileSource = shooter;
   }

   @Override
   public UUID getOwnerUniqueId() {
      return Optionull.map(this.getHandle().owner, EntityReference::getUUID);
   }
}
