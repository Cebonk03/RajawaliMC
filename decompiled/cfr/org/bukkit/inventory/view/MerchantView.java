/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.jetbrains.annotations.NotNull;

public interface MerchantView
extends InventoryView {
    @Override
    @NotNull
    public MerchantInventory getTopInventory();

    @NotNull
    public Merchant getMerchant();
}

