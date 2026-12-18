// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Orientation;
import org.bukkit.block.data.BlockData;

public interface Crafter extends BlockData
{
    boolean isCrafting();
    
    void setCrafting(final boolean p0);
    
    boolean isTriggered();
    
    void setTriggered(final boolean p0);
    
    @NotNull
    org.bukkit.block.Orientation getOrientation();
    
    void setOrientation(@NotNull final org.bukkit.block.Orientation p0);
    
    @Deprecated
    public enum Orientation
    {
        DOWN_EAST, 
        DOWN_NORTH, 
        DOWN_SOUTH, 
        DOWN_WEST, 
        UP_EAST, 
        UP_NORTH, 
        UP_SOUTH, 
        UP_WEST, 
        WEST_UP, 
        EAST_UP, 
        NORTH_UP, 
        SOUTH_UP;
    }
}
