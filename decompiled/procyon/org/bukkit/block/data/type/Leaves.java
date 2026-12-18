// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;

public interface Leaves extends Waterlogged
{
    boolean isPersistent();
    
    void setPersistent(final boolean p0);
    
    int getDistance();
    
    void setDistance(final int p0);
    
    int getMaximumDistance();
    
    int getMinimumDistance();
}
