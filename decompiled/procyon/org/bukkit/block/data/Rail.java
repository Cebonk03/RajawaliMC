// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import java.util.Set;
import org.jetbrains.annotations.NotNull;

public interface Rail extends Waterlogged
{
    @NotNull
    Shape getShape();
    
    void setShape(@NotNull final Shape p0);
    
    @NotNull
    Set<Shape> getShapes();
    
    public enum Shape
    {
        NORTH_SOUTH, 
        EAST_WEST, 
        ASCENDING_EAST, 
        ASCENDING_WEST, 
        ASCENDING_NORTH, 
        ASCENDING_SOUTH, 
        SOUTH_EAST, 
        SOUTH_WEST, 
        NORTH_WEST, 
        NORTH_EAST;
    }
}
