// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Waterlogged;

public interface Slab extends Waterlogged
{
    @NotNull
    Type getType();
    
    void setType(@NotNull final Type p0);
    
    public enum Type
    {
        TOP, 
        BOTTOM, 
        DOUBLE;
    }
}
