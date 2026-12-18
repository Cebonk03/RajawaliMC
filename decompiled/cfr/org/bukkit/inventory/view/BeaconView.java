/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.BeaconInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface BeaconView
extends InventoryView {
    @Override
    @NotNull
    public BeaconInventory getTopInventory();

    public int getTier();

    @Nullable
    public PotionEffectType getPrimaryEffect();

    @Nullable
    public PotionEffectType getSecondaryEffect();

    public void setPrimaryEffect(@Nullable PotionEffectType var1);

    public void setSecondaryEffect(@Nullable PotionEffectType var1);
}

