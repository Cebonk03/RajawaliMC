package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Witch;
import org.bukkit.inventory.ItemStack;

public class CraftWitch extends CraftRaider implements Witch, CraftRangedEntity<net.minecraft.world.entity.monster.Witch> {
   public CraftWitch(CraftServer server, net.minecraft.world.entity.monster.Witch entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.Witch getHandle() {
      return (net.minecraft.world.entity.monster.Witch)super.entity;
   }

   @Override
   public boolean isDrinkingPotion() {
      return this.getHandle().isDrinkingPotion();
   }

   @Override
   public int getPotionUseTimeLeft() {
      return this.getHandle().usingTime;
   }

   @Override
   public void setPotionUseTimeLeft(int ticks) {
      this.getHandle().usingTime = ticks;
   }

   @Override
   public ItemStack getDrinkingPotion() {
      return CraftItemStack.asCraftMirror(this.getHandle().getMainHandItem());
   }

   @Override
   public void setDrinkingPotion(ItemStack potion) {
      Preconditions.checkArgument(potion == null || potion.getType().isEmpty() || potion.getType() == Material.POTION, "must be potion, air, or null");
      this.getHandle().setDrinkingPotion(CraftItemStack.asNMSCopy(potion));
   }
}
