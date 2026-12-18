/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.LecternInventory;
import org.jetbrains.annotations.NotNull;

public interface LecternView
extends InventoryView {
    @Override
    @NotNull
    public LecternInventory getTopInventory();

    public int getPage();

    public void setPage(int var1);
}

