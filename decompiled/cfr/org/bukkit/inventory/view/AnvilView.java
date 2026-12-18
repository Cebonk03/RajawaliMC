/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AnvilView
extends InventoryView {
    @Override
    @NotNull
    public AnvilInventory getTopInventory();

    @Nullable
    public String getRenameText();

    public int getRepairItemCountCost();

    public int getRepairCost();

    public int getMaximumRepairCost();

    public void setRepairItemCountCost(int var1);

    public void setRepairCost(int var1);

    public void setMaximumRepairCost(int var1);

    public boolean bypassesEnchantmentLevelRestriction();

    public void bypassEnchantmentLevelRestriction(boolean var1);
}

