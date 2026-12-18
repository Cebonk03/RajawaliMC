package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import net.minecraft.world.Container;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SaddledMountInventory;

public class CraftInventorySaddledMount extends CraftInventory implements SaddledMountInventory {
   private final Container bodyArmorInventory;
   private final Container saddleInventory;

   public CraftInventorySaddledMount(Container inventory, Container bodyArmorInventory, Container saddleInventory) {
      super(inventory);
      this.bodyArmorInventory = bodyArmorInventory;
      this.saddleInventory = saddleInventory;
   }

   @Override
   public ItemStack getSaddle() {
      return this.getItem(0);
   }

   @Override
   public void setSaddle(ItemStack stack) {
      this.setItem(0, stack);
   }

   public Container getMainInventory() {
      return super.inventory;
   }

   public Container getArmorInventory() {
      return this.bodyArmorInventory;
   }

   public Container getSaddleInventory() {
      return this.saddleInventory;
   }

   public ItemStack getArmor() {
      return this.getItem(1);
   }

   public void setArmor(ItemStack armor) {
      this.setItem(1, armor);
   }

   @Override
   public int getSize() {
      return this.getMainInventory().getContainerSize() + this.getArmorInventory().getContainerSize() + this.getSaddleInventory().getContainerSize();
   }

   @Override
   public boolean isEmpty() {
      return this.getMainInventory().isEmpty() && this.getArmorInventory().isEmpty() && this.getSaddleInventory().isEmpty();
   }

   @Override
   public ItemStack[] getContents() {
      ItemStack[] items = new ItemStack[this.getSize()];
      items[0] = this.getSaddle();
      items[1] = this.getArmor();

      for (int i = 2; i < items.length; i++) {
         net.minecraft.world.item.ItemStack item = this.getMainInventory().getItem(i - 2);
         items[i] = item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
      }

      return items;
   }

   @Override
   public void setContents(ItemStack[] items) {
      Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());
      this.setSaddle(ArrayUtils.get(items, 0));
      this.setArmor(ArrayUtils.get(items, 1));

      for (int i = 2; i < this.getSize(); i++) {
         net.minecraft.world.item.ItemStack item = i >= items.length ? net.minecraft.world.item.ItemStack.EMPTY : CraftItemStack.asNMSCopy(items[i]);
         this.getMainInventory().setItem(i - 2, item);
      }
   }

   @Override
   public ItemStack getItem(int index) {
      if (index == 0) {
         net.minecraft.world.item.ItemStack item = this.getSaddleInventory().getItem(0);
         return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
      }

      if (index == 1) {
         net.minecraft.world.item.ItemStack item = this.getArmorInventory().getItem(0);
         return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
      }

      int shiftedIndex = index;
      if (index > 0) {
         shiftedIndex--;
      }

      if (index > 1) {
         shiftedIndex--;
      }

      net.minecraft.world.item.ItemStack item = this.getMainInventory().getItem(shiftedIndex);
      return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
   }

   @Override
   public void setItem(int index, ItemStack item) {
      if (index == 0) {
         this.getSaddleInventory().setItem(0, CraftItemStack.asNMSCopy(item));
      } else if (index == 1) {
         this.getArmorInventory().setItem(0, CraftItemStack.asNMSCopy(item));
      } else {
         int shiftedIndex = index;
         if (index > 0) {
            shiftedIndex--;
         }

         if (index > 1) {
            shiftedIndex--;
         }

         this.getMainInventory().setItem(shiftedIndex, CraftItemStack.asNMSCopy(item));
      }
   }
}
