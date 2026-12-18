// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface Sapling extends BlockData
{
    int getStage();
    
    void setStage(final int p0);
    
    int getMaximumStage();
}
