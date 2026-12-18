// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Directional;

public interface Repeater extends Directional, Powerable
{
    int getDelay();
    
    void setDelay(final int p0);
    
    int getMinimumDelay();
    
    int getMaximumDelay();
    
    boolean isLocked();
    
    void setLocked(final boolean p0);
}
