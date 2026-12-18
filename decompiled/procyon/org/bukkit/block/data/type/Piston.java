// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface Piston extends Directional
{
    boolean isExtended();
    
    void setExtended(final boolean p0);
}
