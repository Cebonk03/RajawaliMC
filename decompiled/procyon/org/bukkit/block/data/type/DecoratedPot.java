// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Directional;

public interface DecoratedPot extends Directional, Waterlogged
{
    boolean isCracked();
    
    void setCracked(final boolean p0);
}
