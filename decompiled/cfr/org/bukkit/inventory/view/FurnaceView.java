/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;

public interface FurnaceView
extends InventoryView {
    @Override
    @NotNull
    public FurnaceInventory getTopInventory();

    public float getCookTime();

    public float getBurnTime();

    public boolean isBurning();

    public void setCookTime(int var1, int var2);

    public void setBurnTime(int var1, int var2);
}

