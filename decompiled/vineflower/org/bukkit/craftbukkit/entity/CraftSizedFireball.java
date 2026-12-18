package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.SizedFireball;
import org.bukkit.inventory.ItemStack;

public class CraftSizedFireball extends CraftFireball implements SizedFireball {
   public CraftSizedFireball(CraftServer server, Fireball entity) {
      super(server, entity);
   }

   public Fireball getHandle() {
      return (Fireball)super.entity;
   }

   @Override
   public ItemStack getDisplayItem() {
      return this.getHandle().getItem().isEmpty() ? new ItemStack(Material.FIRE_CHARGE) : CraftItemStack.asBukkitCopy(this.getHandle().getItem());
   }

   @Override
   public void setDisplayItem(ItemStack item) {
      this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
   }
}
