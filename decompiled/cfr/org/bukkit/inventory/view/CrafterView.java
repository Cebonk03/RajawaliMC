/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.CrafterInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;

public interface CrafterView
extends InventoryView {
    @Override
    @NotNull
    public CrafterInventory getTopInventory();

    public boolean isSlotDisabled(int var1);

    public boolean isPowered();

    public void setSlotDisabled(int var1, boolean var2);
}

