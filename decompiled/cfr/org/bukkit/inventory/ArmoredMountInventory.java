/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MountInventory;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface ArmoredMountInventory
extends MountInventory {
    public @Nullable ItemStack getArmor();

    public void setArmor(@Nullable ItemStack var1);
}

