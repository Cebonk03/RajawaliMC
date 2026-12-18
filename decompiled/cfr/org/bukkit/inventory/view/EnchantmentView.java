/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public interface EnchantmentView
extends InventoryView {
    @Override
    @NotNull
    public EnchantingInventory getTopInventory();

    public int getEnchantmentSeed();

    public void setEnchantmentSeed(int var1);

    public @Nullable EnchantmentOffer @NotNull [] getOffers();

    public void setOffers(@Nullable EnchantmentOffer @NotNull [] var1) throws IllegalArgumentException;
}

