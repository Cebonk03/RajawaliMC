// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;

public interface Hopper extends Container, LootableBlockInventory
{
    void setTransferCooldown(final int p0);
    
    int getTransferCooldown();
}
