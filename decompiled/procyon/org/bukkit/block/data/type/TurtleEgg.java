// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Hatchable;

public interface TurtleEgg extends Hatchable
{
    int getEggs();
    
    void setEggs(final int p0);
    
    int getMinimumEggs();
    
    int getMaximumEggs();
}
