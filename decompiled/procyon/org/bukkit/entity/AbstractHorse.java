// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AbstractHorseInventory;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryHolder;

public interface AbstractHorse extends Vehicle, InventoryHolder, Tameable
{
    @Deprecated(since = "1.11", forRemoval = true)
    @NotNull
    Horse.Variant getVariant();
    
    @Deprecated(since = "1.11", forRemoval = true)
    @Contract("_ -> fail")
    void setVariant(final Horse.Variant p0);
    
    int getDomestication();
    
    void setDomestication(final int p0);
    
    int getMaxDomestication();
    
    void setMaxDomestication(final int p0);
    
    double getJumpStrength();
    
    void setJumpStrength(final double p0);
    
    @Deprecated(forRemoval = true)
    boolean isEatingHaystack();
    
    @Deprecated(forRemoval = true)
    void setEatingHaystack(final boolean p0);
    
    @NotNull
    AbstractHorseInventory getInventory();
    
    boolean isEatingGrass();
    
    void setEatingGrass(final boolean p0);
    
    boolean isRearing();
    
    void setRearing(final boolean p0);
    
    boolean isEating();
    
    void setEating(final boolean p0);
}
