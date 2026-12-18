// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Directional;

public interface DriedGhast extends Directional, Waterlogged
{
    int getHydration();
    
    void setHydration(final int p0);
    
    int getMaximumHydration();
}
