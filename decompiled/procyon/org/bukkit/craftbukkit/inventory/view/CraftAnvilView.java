// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import org.bukkit.craftbukkit.inventory.CraftInventoryAnvil;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.inventory.AnvilInventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftAnvilView extends CraftInventoryView<AnvilMenu, AnvilInventory> implements AnvilView
{
    public CraftAnvilView(final HumanEntity player, final AnvilInventory viewing, final AnvilMenu container) {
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
    public void setRepairItemCountCost(final int cost) {
        ((AnvilMenu)super.container).repairItemCountCost = cost;
    }
    
    @Override
    public void setRepairCost(final int cost) {
        ((AnvilMenu)super.container).cost.set(cost);
    }
    
    @Override
    public void setMaximumRepairCost(final int cost) {
        ((AnvilMenu)super.container).maximumRepairCost = cost;
    }
    
    @Override
    public boolean bypassesEnchantmentLevelRestriction() {
        return ((AnvilMenu)super.container).bypassEnchantmentLevelRestriction;
    }
    
    @Override
    public void bypassEnchantmentLevelRestriction(final boolean bypassEnchantmentLevelRestriction) {
        ((AnvilMenu)super.container).bypassEnchantmentLevelRestriction = bypassEnchantmentLevelRestriction;
    }
    
    public void updateFromLegacy(final CraftInventoryAnvil legacy) {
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
