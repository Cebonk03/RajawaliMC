/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SaddledHorseInventory;
import org.jetbrains.annotations.Nullable;

public interface LlamaInventory
extends SaddledHorseInventory {
    @Nullable
    public ItemStack getDecor();

    public void setDecor(@Nullable ItemStack var1);
}

