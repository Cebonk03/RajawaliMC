// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface Beehive extends Directional
{
    int getHoneyLevel();
    
    void setHoneyLevel(final int p0);
    
    int getMaximumHoneyLevel();
}
