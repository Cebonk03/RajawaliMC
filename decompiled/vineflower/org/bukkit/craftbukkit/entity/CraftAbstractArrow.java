package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.phys.AABB;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.projectiles.ProjectileSource;

public abstract class CraftAbstractArrow extends AbstractProjectile implements AbstractArrow {
   public CraftAbstractArrow(CraftServer server, net.minecraft.world.entity.projectile.arrow.AbstractArrow entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.projectile.arrow.AbstractArrow getHandle() {
      return (net.minecraft.world.entity.projectile.arrow.AbstractArrow)super.entity;
   }

   @Override
   public void setKnockbackStrength(int knockbackStrength) {
   }

   @Override
   public int getKnockbackStrength() {
      return 0;
   }

   @Override
   public double getDamage() {
      return this.getHandle().baseDamage;
   }

   @Override
   public void setDamage(double damage) {
      Preconditions.checkArgument(damage >= 0.0, "Damage value (%s) must be positive", damage);
      this.getHandle().setBaseDamage(damage);
   }

   @Override
   public int getPierceLevel() {
      return this.getHandle().getPierceLevel();
   }

   @Override
   public void setPierceLevel(int pierceLevel) {
      Preconditions.checkArgument(0 <= pierceLevel && pierceLevel <= 127, "Pierce level (%s) out of range, expected 0 < level < 127", pierceLevel);
      this.getHandle().setPierceLevel((byte)pierceLevel);
   }

   @Override
   public boolean isCritical() {
      return this.getHandle().isCritArrow();
   }

   @Override
   public void setCritical(boolean critical) {
      this.getHandle().setCritArrow(critical);
   }

   @Override
   public boolean isInBlock() {
      return this.getHandle().isInGround();
   }

   @Override
   public Block getAttachedBlock() {
      return Iterables.getFirst(this.getAttachedBlocks(), null);
   }

   @Override
   public List<Block> getAttachedBlocks() {
      return !this.isInBlock()
         ? ImmutableList.of()
         : ImmutableList.copyOf(
            new BlockCollisions<>(
               this.getHandle().level(),
               (Entity)null,
               new AABB(this.getHandle().position(), this.getHandle().position()).inflate(0.06),
               false,
               (mutableBlockPos, voxelShape) -> CraftBlock.at(this.getHandle().level(), mutableBlockPos)
            )
         );
   }

   @Override
   public AbstractArrow.PickupStatus getPickupStatus() {
      return AbstractArrow.PickupStatus.values()[this.getHandle().pickup.ordinal()];
   }

   @Override
   public void setPickupStatus(AbstractArrow.PickupStatus status) {
      Preconditions.checkArgument(status != null, "PickupStatus cannot be null");
      this.getHandle().pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.byOrdinal(status.ordinal());
   }

   @Override
   public void setTicksLived(int value) {
      super.setTicksLived(value);
      this.getHandle().life = value;
   }

   @Override
   public boolean isShotFromCrossbow() {
      ItemStack firedFromWeapon = this.getHandle().getWeaponItem();
      return firedFromWeapon != null && firedFromWeapon.is(Items.CROSSBOW);
   }

   @Override
   public void setShotFromCrossbow(boolean shotFromCrossbow) {
   }

   @Override
   public org.bukkit.inventory.ItemStack getItem() {
      return CraftItemStack.asBukkitCopy(this.getHandle().pickupItemStack);
   }

   @Override
   public void setItem(org.bukkit.inventory.ItemStack item) {
      Preconditions.checkArgument(item != null, "ItemStack cannot be null");
      this.getHandle().pickupItemStack = CraftItemStack.asNMSCopy(item);
   }

   @Override
   public org.bukkit.inventory.ItemStack getWeapon() {
      return this.getHandle().getWeaponItem() == null ? null : CraftItemStack.asBukkitCopy(this.getHandle().getWeaponItem());
   }

   @Override
   public void setWeapon(org.bukkit.inventory.ItemStack item) {
      Preconditions.checkArgument(item != null, "ItemStack cannot be null");
      this.getHandle().firedFromWeapon = CraftItemStack.asNMSCopy(item);
   }

   public CraftItemStack getItemStack() {
      return CraftItemStack.asCraftMirror(this.getHandle().getPickupItem());
   }

   @Override
   public void setItemStack(org.bukkit.inventory.ItemStack stack) {
      Preconditions.checkArgument(stack != null, "ItemStack cannot be null");
      this.getHandle().setPickupItemStack(CraftItemStack.asNMSCopy(stack));
   }

   @Override
   public void setLifetimeTicks(int ticks) {
      this.getHandle().life = ticks;
   }

   @Override
   public int getLifetimeTicks() {
      return this.getHandle().life;
   }

   @Override
   public Sound getHitSound() {
      return CraftSound.minecraftToBukkit(this.getHandle().getHitGroundSoundEvent());
   }

   @Override
   public void setHitSound(Sound sound) {
      this.getHandle().setSoundEvent(CraftSound.bukkitToMinecraft(sound));
   }

   @Override
   public void setNoPhysics(boolean noPhysics) {
      this.getHandle().setNoPhysics(noPhysics);
   }

   @Override
   public void setShooter(ProjectileSource shooter, boolean resetPickupStatus) {
      if (shooter instanceof CraftEntity craftEntity) {
         this.getHandle().setOwner(craftEntity.getHandle(), resetPickupStatus);
      } else {
         this.getHandle().setOwner(null, resetPickupStatus);
      }

      this.getHandle().projectileSource = shooter;
   }
}
