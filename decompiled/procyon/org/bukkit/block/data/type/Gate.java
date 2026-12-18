// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.Directional;

public interface Gate extends Directional, Openable, Powerable
{
    boolean isInWall();
    
    void setInWall(final boolean p0);
}
