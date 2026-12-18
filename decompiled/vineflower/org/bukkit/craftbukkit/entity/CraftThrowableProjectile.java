package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.inventory.ItemStack;

public abstract class CraftThrowableProjectile extends CraftProjectile implements ThrowableProjectile {
   public CraftThrowableProjectile(CraftServer server, ThrowableItemProjectile entity) {
      super(server, entity);
   }

   public ThrowableItemProjectile getHandle() {
      return (ThrowableItemProjectile)super.entity;
   }

   @Override
   public ItemStack getItem() {
      return this.getHandle().getItem().isEmpty()
         ? CraftItemStack.asBukkitCopy(new net.minecraft.world.item.ItemStack(this.getHandle().getDefaultItem()))
         : CraftItemStack.asBukkitCopy(this.getHandle().getItem());
   }

   @Override
   public void setItem(ItemStack item) {
      this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
   }
}
