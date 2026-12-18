/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SaddledMountInventory;
import org.jetbrains.annotations.Nullable;

public interface AbstractHorseInventory
extends SaddledMountInventory {
    @Override
    @Nullable
    public ItemStack getSaddle();

    @Override
    public void setSaddle(@Nullable ItemStack var1);
}

