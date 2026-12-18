// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SideChaining extends BlockData
{
    ChainPart getSideChain();
    
    void setSideChain(final ChainPart p0);
    
    public enum ChainPart
    {
        UNCONNECTED, 
        RIGHT, 
        CENTER, 
        LEFT;
    }
}
