// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.Inventory;
import com.destroystokyo.paper.loottable.LootableBlockInventory;

public interface Chest extends Container, LootableBlockInventory, Lidded
{
    @NotNull
    Inventory getBlockInventory();
    
    boolean isBlocked();
}
