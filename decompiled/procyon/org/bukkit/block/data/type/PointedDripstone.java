// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;

public interface PointedDripstone extends Waterlogged
{
    @NotNull
    BlockFace getVerticalDirection();
    
    void setVerticalDirection(@NotNull final BlockFace p0);
    
    @NotNull
    Set<BlockFace> getVerticalDirections();
    
    @NotNull
    Thickness getThickness();
    
    void setThickness(@NotNull final Thickness p0);
    
    public enum Thickness
    {
        TIP_MERGE, 
        TIP, 
        FRUSTUM, 
        MIDDLE, 
        BASE;
    }
}
