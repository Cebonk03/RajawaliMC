/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import org.bukkit.entity.Raider;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Witch
extends Raider,
RangedEntity {
    public boolean isDrinkingPotion();

    public int getPotionUseTimeLeft();

    public void setPotionUseTimeLeft(int var1);

    @NotNull
    public ItemStack getDrinkingPotion();

    public void setDrinkingPotion(@Nullable ItemStack var1);
}

