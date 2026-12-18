// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface Farmland extends BlockData
{
    int getMoisture();
    
    void setMoisture(final int p0);
    
    int getMaximumMoisture();
}
