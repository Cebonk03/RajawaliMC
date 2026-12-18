// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;

public interface Dropper extends Container, LootableBlockInventory
{
    void drop();
}
