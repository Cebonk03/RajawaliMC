// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;

public interface Crafter extends Container, LootableBlockInventory
{
    int getCraftingTicks();
    
    void setCraftingTicks(final int p0);
    
    boolean isSlotDisabled(final int p0);
    
    void setSlotDisabled(final int p0, final boolean p1);
    
    boolean isTriggered();
    
    void setTriggered(final boolean p0);
}
