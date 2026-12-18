package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.view.FurnaceView;

public class CraftFurnaceView extends CraftInventoryView<AbstractFurnaceMenu, FurnaceInventory> implements FurnaceView {
   public CraftFurnaceView(HumanEntity player, FurnaceInventory viewing, AbstractFurnaceMenu container) {
      super(player, viewing, container);
   }

   @Override
   public float getCookTime() {
      return ((AbstractFurnaceMenu)super.container).getBurnProgress();
   }

   @Override
   public float getBurnTime() {
      return ((AbstractFurnaceMenu)super.container).getLitProgress();
   }

   @Override
   public boolean isBurning() {
      return ((AbstractFurnaceMenu)super.container).isLit();
   }

   @Override
   public void setCookTime(int cookProgress, int cookDuration) {
      ((AbstractFurnaceMenu)super.container).setData(2, cookProgress);
      ((AbstractFurnaceMenu)super.container).setData(3, cookDuration);
   }

   @Override
   public void setBurnTime(int burnProgress, int burnDuration) {
      ((AbstractFurnaceMenu)super.container).setData(0, burnProgress);
      ((AbstractFurnaceMenu)super.container).setData(1, burnDuration);
   }
}
