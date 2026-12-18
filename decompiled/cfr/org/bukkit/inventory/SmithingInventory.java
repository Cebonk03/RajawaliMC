/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.Nullable;

public interface SmithingInventory
extends Inventory {
    @Nullable
    public ItemStack getResult();

    public void setResult(@Nullable ItemStack var1);

    @Nullable
    public Recipe getRecipe();

    @Nullable
    default public ItemStack getInputTemplate() {
        return this.getItem(0);
    }

    default public void setInputTemplate(@Nullable ItemStack itemStack) {
        this.setItem(0, itemStack);
    }

    @Nullable
    default public ItemStack getInputEquipment() {
        return this.getItem(1);
    }

    default public void setInputEquipment(@Nullable ItemStack itemStack) {
        this.setItem(1, itemStack);
    }

    @Nullable
    default public ItemStack getInputMineral() {
        return this.getItem(2);
    }

    default public void setInputMineral(@Nullable ItemStack itemStack) {
        this.setItem(2, itemStack);
    }
}

