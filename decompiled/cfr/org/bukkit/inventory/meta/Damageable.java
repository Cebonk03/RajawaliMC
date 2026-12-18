/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Damageable
extends ItemMeta {
    public boolean hasDamage();

    public int getDamage();

    public void setDamage(int var1);

    public boolean hasDamageValue();

    public void resetDamage();

    public boolean hasMaxDamage();

    public int getMaxDamage();

    public void setMaxDamage(@Nullable Integer var1);

    @Override
    @NotNull
    public Damageable clone();
}

