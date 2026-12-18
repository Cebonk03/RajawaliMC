package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Recipe;

public class CraftInventoryCrafting extends CraftInventory implements CraftingInventory {
   private final Container resultInventory;

   public CraftInventoryCrafting(CraftingContainer inventory, Container resultInventory) {
      super(inventory);
      this.resultInventory = resultInventory;
   }

   public Container getResultInventory() {
      return this.resultInventory;
   }

   public CraftingContainer getMatrixInventory() {
      return (CraftingContainer)super.inventory;
   }

   @Override
   public int getSize() {
      return this.getResultInventory().getContainerSize() + this.getMatrixInventory().getContainerSize();
   }

   @Override
   public void setContents(org.bukkit.inventory.ItemStack[] items) {
      Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());
      this.setContents(items[0], Arrays.copyOfRange(items, 1, items.length));
   }

   @Override
   public org.bukkit.inventory.ItemStack[] getContents() {
      org.bukkit.inventory.ItemStack[] items = new org.bukkit.inventory.ItemStack[this.getSize()];
      List<ItemStack> mcResultItems = this.getResultInventory().getContents();
      int i = 0;

      for (i = 0; i < mcResultItems.size(); i++) {
         items[i] = CraftItemStack.asCraftMirror(mcResultItems.get(i));
      }

      List<ItemStack> mcItems = this.getMatrixInventory().getContents();

      for (int j = 0; j < mcItems.size(); j++) {
         items[i + j] = CraftItemStack.asCraftMirror(mcItems.get(j));
      }

      return items;
   }

   public void setContents(org.bukkit.inventory.ItemStack result, org.bukkit.inventory.ItemStack[] contents) {
      this.setResult(result);
      this.setMatrix(contents);
   }

   public CraftItemStack getItem(int index) {
      if (index < this.getResultInventory().getContainerSize()) {
         ItemStack item = this.getResultInventory().getItem(index);
         return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
      } else {
         ItemStack item = this.getMatrixInventory().getItem(index - this.getResultInventory().getContainerSize());
         return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
      }
   }

   @Override
   public void setItem(int index, org.bukkit.inventory.ItemStack item) {
      if (index < this.getResultInventory().getContainerSize()) {
         this.getResultInventory().setItem(index, CraftItemStack.asNMSCopy(item));
      } else {
         this.getMatrixInventory().setItem(index - this.getResultInventory().getContainerSize(), CraftItemStack.asNMSCopy(item));
      }
   }

   @Override
   public org.bukkit.inventory.ItemStack[] getMatrix() {
      List<ItemStack> matrix = this.getMatrixInventory().getContents();
      return this.asCraftMirror(matrix);
   }

   @Override
   public org.bukkit.inventory.ItemStack getResult() {
      ItemStack item = this.getResultInventory().getItem(0);
      return !item.isEmpty() ? CraftItemStack.asCraftMirror(item) : null;
   }

   @Override
   public void setMatrix(org.bukkit.inventory.ItemStack[] contents) {
      Preconditions.checkArgument(
         contents.length <= this.getMatrixInventory().getContainerSize(),
         "Invalid inventory size (%s); expected %s or less",
         contents.length,
         this.getMatrixInventory().getContainerSize()
      );

      for (int i = 0; i < this.getMatrixInventory().getContainerSize(); i++) {
         if (i < contents.length) {
            this.getMatrixInventory().setItem(i, CraftItemStack.asNMSCopy(contents[i]));
         } else {
            this.getMatrixInventory().setItem(i, ItemStack.EMPTY);
         }
      }
   }

   @Override
   public void setResult(org.bukkit.inventory.ItemStack item) {
      List<ItemStack> contents = this.getResultInventory().getContents();
      contents.set(0, CraftItemStack.asNMSCopy(item));
   }

   @Override
   public Recipe getRecipe() {
      RecipeHolder<?> recipe = this.getMatrixInventory().getCurrentRecipe();
      return recipe == null ? null : recipe.toBukkitRecipe();
   }
}
