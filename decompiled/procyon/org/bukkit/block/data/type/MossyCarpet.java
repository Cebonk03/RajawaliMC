// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;

public interface MossyCarpet extends BlockData
{
    boolean isBottom();
    
    void setBottom(final boolean p0);
    
    @NotNull
    Wall.Height getHeight(@NotNull final BlockFace p0);
    
    void setHeight(@NotNull final BlockFace p0, @NotNull final Wall.Height p1);
    
    @Deprecated
    public enum Height
    {
        NONE, 
        LOW, 
        TALL;
    }
}
