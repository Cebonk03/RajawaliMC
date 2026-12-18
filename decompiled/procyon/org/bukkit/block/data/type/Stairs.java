// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Bisected;

public interface Stairs extends Bisected, Directional, Waterlogged
{
    @NotNull
    Shape getShape();
    
    void setShape(@NotNull final Shape p0);
    
    public enum Shape
    {
        STRAIGHT, 
        INNER_LEFT, 
        INNER_RIGHT, 
        OUTER_LEFT, 
        OUTER_RIGHT;
    }
}
