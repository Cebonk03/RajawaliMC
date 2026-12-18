/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.AbstractHorseInventory;
import org.bukkit.inventory.ArmoredSaddledMountInventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface ArmoredHorseInventory
extends AbstractHorseInventory,
ArmoredSaddledMountInventory {
    @Override
    public @Nullable ItemStack getArmor();

    @Override
    public void setArmor(@Nullable ItemStack var1);
}

