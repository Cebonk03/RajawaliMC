/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.AnvilMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryAnvil;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.Nullable;

public class CraftAnvilView
extends CraftInventoryView<AnvilMenu, AnvilInventory>
implements AnvilView {
    private static transient /* synthetic */ String XlxMSKpbOj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftAnvilView(HumanEntity player, AnvilInventory viewing, AnvilMenu container) {
        super(player, viewing, container);
    }

    @Override
    @Nullable
    public String getRenameText() {
        return ((AnvilMenu)this.container).itemName;
    }

    @Override
    public int getRepairItemCountCost() {
        return ((AnvilMenu)this.container).repairItemCountCost;
    }

    @Override
    public int getRepairCost() {
        return ((AnvilMenu)this.container).getCost();
    }

    @Override
    public int getMaximumRepairCost() {
        return ((AnvilMenu)this.container).maximumRepairCost;
    }

    @Override
    public void setRepairItemCountCost(int cost) {
        ((AnvilMenu)this.container).repairItemCountCost = cost;
    }

    @Override
    public void setRepairCost(int cost) {
        ((AnvilMenu)this.container).cost.set(cost);
    }

    @Override
    public void setMaximumRepairCost(int cost) {
        ((AnvilMenu)this.container).maximumRepairCost = cost;
    }

    @Override
    public boolean bypassesEnchantmentLevelRestriction() {
        return ((AnvilMenu)this.container).bypassEnchantmentLevelRestriction;
    }

    @Override
    public void bypassEnchantmentLevelRestriction(boolean bypassEnchantmentLevelRestriction) {
        ((AnvilMenu)this.container).bypassEnchantmentLevelRestriction = bypassEnchantmentLevelRestriction;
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

