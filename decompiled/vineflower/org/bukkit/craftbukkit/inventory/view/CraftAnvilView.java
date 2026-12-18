package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.AnvilMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryAnvil;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.Nullable;

public class CraftAnvilView extends CraftInventoryView<AnvilMenu, AnvilInventory> implements AnvilView {
   public CraftAnvilView(HumanEntity player, AnvilInventory viewing, AnvilMenu container) {
      super(player, viewing, container);
   }

   @Nullable
   @Override
   public String getRenameText() {
      return ((AnvilMenu)super.container).itemName;
   }

   @Override
   public int getRepairItemCountCost() {
      return ((AnvilMenu)super.container).repairItemCountCost;
   }

   @Override
   public int getRepairCost() {
      return ((AnvilMenu)super.container).getCost();
   }

   @Override
   public int getMaximumRepairCost() {
      return ((AnvilMenu)super.container).maximumRepairCost;
   }

   @Override
   public void setRepairItemCountCost(int cost) {
      ((AnvilMenu)super.container).repairItemCountCost = cost;
   }

   @Override
   public void setRepairCost(int cost) {
      ((AnvilMenu)super.container).cost.set(cost);
   }

   @Override
   public void setMaximumRepairCost(int cost) {
      ((AnvilMenu)super.container).maximumRepairCost = cost;
   }

   @Override
   public boolean bypassesEnchantmentLevelRestriction() {
      return ((AnvilMenu)super.container).bypassEnchantmentLevelRestriction;
   }

   @Override
   public void bypassEnchantmentLevelRestriction(boolean bypassEnchantmentLevelRestriction) {
      ((AnvilMenu)super.container).bypassEnchantmentLevelRestriction = bypassEnchantmentLevelRestriction;
   }

   public void updateFromLegacy(CraftInventoryAnvil legacy) {
      if (legacy.isRepairCostSet()) {
         this.setRepairCost(legacy.getRepairCost());
      }

      if (legacy.isRepairCostAmountSet()) {
         this.setRepairItemCountCost(legacy.getRepairCostAmount());
      }

      if (legacy.isMaximumRepairCostSet()) {
         this.setMaximumRepairCost(legacy.getMaximumRepairCost());
      }
   }
}
