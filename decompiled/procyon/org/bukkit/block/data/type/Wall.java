// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;

public interface Wall extends Waterlogged
{
    boolean isUp();
    
    void setUp(final boolean p0);
    
    @NotNull
    Height getHeight(@NotNull final BlockFace p0);
    
    void setHeight(@NotNull final BlockFace p0, @NotNull final Height p1);
    
    public enum Height
    {
        NONE, 
        LOW, 
        TALL;
    }
}
