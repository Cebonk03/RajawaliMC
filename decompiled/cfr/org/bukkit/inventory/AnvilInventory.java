/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface AnvilInventory
extends Inventory {
    @Deprecated(forRemoval=true, since="1.21")
    @Nullable
    public String getRenameText();

    @Deprecated(forRemoval=true, since="1.21")
    public int getRepairCostAmount();

    @Deprecated(forRemoval=true, since="1.21")
    public void setRepairCostAmount(int var1);

    @Deprecated(forRemoval=true, since="1.21")
    public int getRepairCost();

    @Deprecated(forRemoval=true, since="1.21")
    public void setRepairCost(int var1);

    @Deprecated(forRemoval=true, since="1.21")
    public int getMaximumRepairCost();

    @Deprecated(forRemoval=true, since="1.21")
    public void setMaximumRepairCost(int var1);

    @Nullable
    default public ItemStack getFirstItem() {
        return this.getItem(0);
    }

    default public void setFirstItem(@Nullable ItemStack firstItem) {
        this.setItem(0, firstItem);
    }

    @Nullable
    default public ItemStack getSecondItem() {
        return this.getItem(1);
    }

    default public void setSecondItem(@Nullable ItemStack secondItem) {
        this.setItem(1, secondItem);
    }

    @Nullable
    default public ItemStack getResult() {
        return this.getItem(2);
    }

    default public void setResult(@Nullable ItemStack result) {
        this.setItem(2, result);
    }
}

