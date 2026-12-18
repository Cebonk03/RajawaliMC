// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Directional;

public interface Chest extends Directional, Waterlogged
{
    @NotNull
    Type getType();
    
    void setType(@NotNull final Type p0);
    
    public enum Type
    {
        SINGLE, 
        LEFT, 
        RIGHT;
    }
}
