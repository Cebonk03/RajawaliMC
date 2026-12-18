// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import org.bukkit.block.Block;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface LootableBlockInventory extends LootableInventory
{
    Block getBlock();
}
