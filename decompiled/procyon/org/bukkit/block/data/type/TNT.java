// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface TNT extends BlockData
{
    boolean isUnstable();
    
    void setUnstable(final boolean p0);
}
