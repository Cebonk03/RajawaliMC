// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface Snow extends BlockData
{
    int getLayers();
    
    void setLayers(final int p0);
    
    int getMinimumLayers();
    
    int getMaximumLayers();
}
