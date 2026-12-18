// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import io.papermc.paper.block.TileStateInventoryHolder;

public interface Lectern extends TileStateInventoryHolder
{
    int getPage();
    
    void setPage(final int p0);
}
