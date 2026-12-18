// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface RespawnAnchor extends BlockData
{
    int getCharges();
    
    void setCharges(final int p0);
    
    int getMaximumCharges();
}
