// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;

public interface SculkShrieker extends Waterlogged
{
    boolean isCanSummon();
    
    void setCanSummon(final boolean p0);
    
    boolean isShrieking();
    
    void setShrieking(final boolean p0);
}
