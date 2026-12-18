// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import org.jetbrains.annotations.NotNull;

public interface Bisected extends BlockData
{
    @NotNull
    Half getHalf();
    
    void setHalf(@NotNull final Half p0);
    
    public enum Half
    {
        TOP, 
        BOTTOM;
    }
}
