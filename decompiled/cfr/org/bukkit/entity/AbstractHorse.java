/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Horse;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vehicle;
import org.bukkit.inventory.AbstractHorseInventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface AbstractHorse
extends Vehicle,
InventoryHolder,
Tameable {
    @Deprecated(since="1.11", forRemoval=true)
    @NotNull
    public Horse.Variant getVariant();

    @Deprecated(since="1.11", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setVariant(Horse.Variant var1);

    public int getDomestication();

    public void setDomestication(int var1);

    public int getMaxDomestication();

    public void setMaxDomestication(int var1);

    public double getJumpStrength();

    public void setJumpStrength(double var1);

    @Deprecated(forRemoval=true)
    public boolean isEatingHaystack();

    @Deprecated(forRemoval=true)
    public void setEatingHaystack(boolean var1);

    @Override
    @NotNull
    public AbstractHorseInventory getInventory();

    public boolean isEatingGrass();

    public void setEatingGrass(boolean var1);

    public boolean isRearing();

    public void setRearing(boolean var1);

    public boolean isEating();

    public void setEating(boolean var1);
}

