// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;

public interface SeaPickle extends Waterlogged
{
    int getPickles();
    
    void setPickles(final int p0);
    
    int getMinimumPickles();
    
    int getMaximumPickles();
}
